# 감사 기록은 유스케이스가 감사 포트로 남기고, 보낸 곳 IP 는 MDC 로 붙인다

- 상태: 채택
- 날짜: 2026-12-09

ADR 0075 는 감사 로그를 행동을 받은 입력 어댑터(디스코드 명령, 웹 컨트롤러)에서 남기기로 했습니다. 그 뒤 이런 문제가 보였습니다.

- **입구에 묶입니다.** 허용 목록 추가는 `/허용목록` 명령이 남기므로, 같은 유스케이스를 웹 API 나 배치로 열면 감사가 빠집니다. 감사 요건은 "어느 입구로 들어왔나"가 아니라 "무슨 일이 일어났나"에 붙습니다.
- **커밋과 어긋납니다.** 어댑터는 유스케이스가 돌아온 뒤에 남기지만 그 결과가 실제로 커밋됐는지는 모릅니다. 반대로 유스케이스 안에서 일어난 거절을 남기려면 어댑터가 예외를 잡았다가 다시 던져야 했습니다(`DeviceController`).
- **출력 어댑터가 입력 어댑터를 씁니다.** 봇이 서버에서 나가는 일은 `JoinedGuildDiscordAdapter`(adapter.out)가 `shared/adapter/in/AuditLog` 를 불러 남겼습니다.
- **정적 메서드라 테스트에서 볼 수 없습니다.** 유스케이스 테스트가 "이 일을 하면 감사 기록이 남는다"를 확인하지 못했습니다.

ADR 0075 가 유스케이스 안에서 남기기를 고르지 않은 까닭은 둘이었습니다. 웹 요청의 IP 를 유스케이스가 모르고, 감사용 출력 포트가 유스케이스마다 늘어난다는 것입니다. 이 결정은 그 둘을 아래 1·3번으로 풉니다.

## 결정

1. **감사 포트는 공유 커널에 하나만 둡니다.** `shared/application/port/out/AuditPort.record(AuditEvent)` 입니다. `AuditEvent` 는 사건(`event`), 결과(`outcome`: success, denied, failure), 행위자(`actor`: 디스코드 사용자 ID, 봇 서버가 스스로 했으면 `system`, 누군지 모르면 `anonymous`), 세부(`details`, 넣은 순서대로)를 담습니다. 컨텍스트마다 포트를 따로 만들지 않습니다.
2. **비즈니스 행동의 감사는 유스케이스(서비스)가 남깁니다.** 연결 코드 받기, 기기 등록과 거절, 기기 해제, 허용 목록 추가·삭제와 거절, 허용되지 않은 서버에서 나가기입니다. 결과를 아는 곳에서 남기고, 거절은 예외를 던지기 바로 전에 남깁니다.
3. **보낸 곳 IP 같은 입력 쪽 정보는 MDC 로 붙입니다.** `ClientAddressMdcFilter` 가 웹 요청마다 MDC(`client.ip`)에 IP 를 싣고, 감사 어댑터가 그 값을 `ip` 로 붙입니다. 유스케이스와 Command 는 IP 를 모릅니다. 키 이름은 `shared/adapter/MdcKeys` 에 둡니다.
4. **성공은 커밋된 뒤에 남깁니다.** 감사 어댑터(`shared/adapter/out/audit/AuditLogAdapter`)는 트랜잭션 안에서 받은 성공 기록을 커밋 뒤(`afterCommit`)에 씁니다. 롤백되면 남기지 않습니다. 거절과 실패는 뒤이어 예외로 롤백되므로 바로 씁니다.
5. **유스케이스에 닿기 전에 막힌 보안 사건만 웹 계층에 남깁니다.** 틀린 기기 토큰(`DeviceTokenAuthenticationEntryPoint`)과 사용량 제한(`RateLimitFilter`)입니다. 이 둘도 같은 `AuditPort` 를 씁니다. 그래서 `ArchitectureTest.inboundAdaptersUseOnlyInputPorts` 는 입력 어댑터가 출력 포트 가운데 `AuditPort`, `AuditEvent` 만은 쓸 수 있게 합니다.
6. **출력 어댑터는 입력 어댑터를 쓰지 않습니다.** `ArchitectureTest.outboundAdaptersDoNotUseInboundAdapters` 로 막습니다. `JoinedGuildPort.leaveWithNotice` 는 실제로 나갔는지를 돌려주고, 감사는 그것을 부른 서비스가 남깁니다.
7. **줄 모양은 ADR 0075 와 같고 키만 늘어납니다.** `audit event=<사건> outcome=<결과> actor=<행위자> <세부> ip=<IP>` 입니다. 사건 이름은 그대로라 `grep "audit event="` 는 그대로 됩니다.

## 결과

- 유스케이스를 어느 입구로 열든 감사가 남고, 유스케이스 테스트가 `FakeAuditPort` 로 남은 기록을 확인합니다.
- 바뀐 키(`docs/runbook.md` 의 표):
  - 모든 줄에 `outcome`, `actor` 가 붙습니다. 봇 서버가 스스로 한 일(`guild.left`)은 `actor=system`, 누군지 모르는 일(`device-token.rejected`, `device.registration-rejected`)은 `actor=anonymous` 입니다.
  - `device.registered` 는 `token-hash`(해시 앞 12자) 대신 기기 ID(`device`)와 등록한 사람(`actor`)을 남깁니다. 기기 ID 는 비밀이 아니고 DB 의 기본 키라 바로 찾을 수 있습니다.
  - `allowlist.denied` 의 `subcommand`(디스코드 말)는 `operation`(add, remove, list)이 됩니다.
  - `guild.left` 에서 `guild-name` 이 빠집니다. 서버 이름은 디스코드 어댑터만 알고, 서비스는 ID 로만 가리킵니다.
- 연결 코드 형식이 틀린 요청(`invalid-value`)은 더 이상 `device.registration-rejected` 로 남지 않습니다. 유스케이스에 닿기 전 입력 검증에서 걸리는 일이고, IP 마다 등록 횟수 제한(ADR 0069)과 `request.rate-limited` 가 몰아 넣기를 막고 남깁니다.
- 감사 기록을 DB 표에 쓰도록 바꿀 때는 `AuditLogAdapter` 대신 저장 어댑터를 하나 더 만들면 됩니다. 그때는 성공 기록을 같은 트랜잭션 안에서 써도 됩니다.

## 고르지 않은 것

- 입력 어댑터에서 남기기(ADR 0075 그대로): 위의 네 가지 문제가 남습니다.
- `@Audited` 같은 AOP: 무엇이 어떤 세부와 함께 남는지 서비스 코드에서 보이지 않고, 거절처럼 메서드 중간에서 갈리는 결과를 다루기 어렵습니다. ADR 0075 와 같은 이유입니다.
- 도메인 이벤트를 내고 감사 리스너가 받기: 감사할 일마다 이벤트가 생기고, 거절(예외로 끝나는 일)은 이벤트로 내기 어색합니다. 도메인 이벤트는 다른 컨텍스트에 알릴 일(ADR 0040, ADR 0079)에만 씁니다.
- Command 에 IP 를 실어 유스케이스로 넘기기: 웹에서만 있는 값이 모든 Command 에 들어가고, 디스코드 명령은 채울 값이 없습니다.
- 컨텍스트마다 감사 포트 두기: 하는 일이 같은 포트와 어댑터가 넷이 됩니다.
