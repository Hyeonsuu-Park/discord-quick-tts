# 기기 인증은 아무것도 바꾸지 않는 조회로 두고, 마지막 사용 시각은 따로 명령으로 적는다

- 상태: 채택
- 날짜: 2026-12-15

ADR 0078 은 기기 토큰을 인증할 때 한 시간에 한 번 `device.last_used_at` 을 고치기로 했고, "인증은 조회인데 쓰기가 붙는다"는 것을 받아들였습니다. 그 결과 `AuthenticateDeviceService` 는 이런 모양이 됐습니다.

- **이름과 하는 일이 다릅니다.** 입력은 `AuthenticateDeviceQuery`(ADR 0029 의 조회)인데 DB 에 씁니다. 부르는 쪽은 조회라고 믿고 아무 때나 몇 번이든 부를 수 있습니다.
- **쓰는데 트랜잭션이 없습니다.** ADR 0033 은 "DB 에 쓰는 유스케이스에는 `@Transactional`" 인데, 조회라서 붙어 있지 않았습니다.
- **읽기 전용으로 돌릴 수 없습니다.** 조회를 `readOnly` 트랜잭션이나 읽기 전용 DB(복제본)로 보내는 날, 인증이 쓰기를 하므로 바로 깨집니다. 인증은 웹 요청마다 불리는, 가장 많이 도는 조회입니다.
- **곁가지 실패가 요청을 막습니다.** 마지막 사용 시각은 오래 안 쓴 PC 를 가려내는 참고 값인데, 그걸 적다가 실패하면 인증이 예외로 끝나 사용자의 quick chat 이 500 이 됐습니다.

## 결정

1. **`AuthenticateDeviceUseCase` 는 조회입니다. 아무것도 바꾸지 않습니다.** 돌려주는 값은 `DiscordUserId` 대신 `AuthenticatedDeviceDto(deviceId, userId, needsLastUsedUpdate)` 입니다. `needsLastUsedUpdate` 는 도메인 `Device.needsLastUsedUpdate(now)` 가 정한 값이고, 적을 때가 됐는지 알려 줄 뿐 적지는 않습니다.
2. **마지막 사용 시각은 명령 유스케이스 `MarkDeviceUsedUseCase.markUsed(MarkDeviceUsedCommand)` 가 적습니다.** `MarkDeviceUsedService` 에 `@Transactional` 을 붙입니다. 적을지는 기기를 다시 읽어 도메인 규칙으로 한 번 더 정합니다. 같은 기기의 요청 여러 개가 함께 와도 한 시간에 한 번만 적게 하려는 것입니다. 그 사이 해제된 기기면 아무것도 하지 않습니다.
3. **두 유스케이스를 잇는 것은 인증 필터(`DeviceTokenAuthenticationFilter`)입니다.** 인증한 뒤 `needsLastUsedUpdate` 가 참일 때만 `markUsed` 를 부릅니다. 그래서 DB 를 한 번 더 읽는 것은 기기마다 한 시간에 한 번뿐이고, 나머지 요청은 지금처럼 조회 한 번입니다. 한 입력 어댑터가 유스케이스 여럿을 부르는 것은 ADR 0042 그대로입니다.
4. **마지막 사용 시각을 적지 못해도 요청은 막지 않습니다.** 필터가 예외를 잡아 경고 로그를 남기고 인증은 그대로 진행합니다. 적는 일은 참고 값이라 사용자의 요청보다 중요하지 않습니다.

## 결과

- 인증은 몇 번 불러도 아무것도 바뀌지 않습니다. 나중에 조회를 읽기 전용 DB 로 보내도 인증은 그대로 둘 수 있습니다.
- 쓰는 유스케이스는 모두 `@Transactional` 이 있다는 ADR 0033 이 다시 맞습니다.
- 인증 테스트는 "적지 않는다"와 "적을 때가 됐는지 알려 준다"를 보고, `MarkDeviceUsedServiceTest` 가 "한 시간에 한 번만 적는다"를 봅니다. 필터 테스트는 적을 때만 부르는지와 실패해도 넘기는지를 봅니다.
- DB 에 쓰는 횟수와 시점(기기마다 한 시간에 한 번)은 ADR 0078 과 같습니다. 적을 때는 기기를 한 번 더 읽습니다.

## 고르지 않은 것

- 이름만 Command 로 바꾸고 `@Transactional` 붙이기(`AuthenticateDeviceCommand`): 가장 작은 고침이지만, 웹 요청마다 쓰기 트랜잭션이 열리고 인증이 여전히 읽기 전용으로 갈 수 없습니다. 곁가지 실패가 요청을 막는 것도 그대로입니다.
- 필터가 매번 `markUsed` 를 부르고 서비스가 정하기: DTO 에 힌트를 두지 않아도 되지만, 모든 요청에서 DB 를 한 번 더 읽습니다.
- 조건부 UPDATE 한 문장(`where last_used_at is null or last_used_at < :threshold`)으로 매번 적기: 읽기가 없어지지만 모든 요청이 쓰기 트랜잭션이 되고, "한 시간에 한 번" 규칙이 도메인에서 SQL 로 옮겨 갑니다.
- 스프링 시큐리티의 `AuthenticationSuccessEvent` 를 내고 리스너가 적기: 스프링 시큐리티를 쓰는 곳에서 흔한 방식이지만, 이 필터는 `AuthenticationManager` 를 거치지 않고 인증을 직접 싣습니다. 이벤트 하나를 위해 그 흐름을 바꿀 만큼 얻는 것이 없습니다.
- 비동기로 적기(`@Async`, 이벤트): 요청이 기다리지 않지만, 한 시간에 한 번 한 줄이라 기다림이 거의 없고, 스레드 풀과 실패 처리가 늘어납니다.
