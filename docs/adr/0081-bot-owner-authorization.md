# 봇 주인인지는 BotOwner 값 객체가 정하고, 유스케이스들이 함께 쓰는 절차는 application/support 에 둔다

- 상태: 채택
- 날짜: 2026-12-09

허용 목록 유스케이스 셋(`AddToAllowlistService`, `RemoveFromAllowlistService`, `GetAllowlistService`)이 같은 `requireOwner` 를 하나씩 들고 있었습니다. "봇 주인만 허용 목록을 다룬다"는 규칙이 서비스 세 곳에 복사되어 있었고, ADR 0080 으로 거절을 감사 기록으로 남기게 되면서 복사된 부분이 더 커졌습니다. 허용 목록 유스케이스를 하나 더 만들면 이 검사를 빠뜨리기 쉽습니다. ADR 0008 은 "두 서비스가 같은 규칙을 써야 하면 그 규칙을 도메인으로 옮긴다"고 적었는데 이 규칙은 아직 서비스에 있었습니다.

## 결정

1. **규칙은 도메인 값 객체 `guild/domain/vo/BotOwner` 에 둡니다.** `BotOwner.authorize(requester)` 는 봇 주인이 아니면 `NotBotOwnerException` 을 던집니다. `BotOwnerPort.owner()` 는 `DiscordUserId` 대신 `BotOwner` 를 돌려줍니다.
2. **`NotBotOwnerException` 은 `guild/application/exception` 에서 `guild/domain` 으로 옮깁니다.** 도메인이 던지는 예외라서 `identity` 의 `InvalidPairingCodeException` 과 같은 자리에 둡니다. 예외 종류(`PERMISSION_DENIED`)와 오류 코드(`not-bot-owner`)는 그대로입니다.
3. **봇 주인을 알아 오고 거절을 감사 기록으로 남기는 일은 `guild/application/support/BotOwnerAuthorizer` 한 곳에서 합니다.** 세 서비스는 `botOwnerAuthorizer.authorize(requester, "add")` 한 줄로 부릅니다. 출력 포트(`BotOwnerPort`, `AuditPort`)를 쓰는 일이라 도메인이 아니라 애플리케이션에 둡니다.
4. **`application/service` 에는 `OooUseCase` 를 구현한 `OooService` 만 둡니다. 유스케이스 여러 개가 함께 쓰는 절차 조각은 `application/support` 에 둡니다.** support 에 둘지는 "규칙인가, 절차인가"로 가립니다. 업무 규칙(조건문으로 무엇을 허락할지 정하는 것)이면 도메인으로 보내고, 포트를 불러 엮는 절차일 때만 support 에 둡니다. `ArchitectureTest` 가 다음을 막습니다.
   - support 는 같은 컨텍스트의 서비스와 support 끼리만 씁니다. 어댑터와 다른 컨텍스트는 쓰지 않습니다(`applicationSupportIsUsedOnlyByServices`).
   - support 는 유스케이스가 아닙니다. 입력 포트를 구현하거나 부르지 않습니다(`applicationSupportIsNotAUseCase`).
   - 트랜잭션 경계는 유스케이스 서비스만 정합니다. support 는 `@Transactional` 을 쓰지 않습니다(`applicationSupportDoesNotOpenTransactions`).
5. **support 클래스 이름은 하는 일로 짓습니다**: `...Authorizer`, `...Reader`, `...Validator`. `Helper`, `Util`, `Common`, `Manager` 처럼 무엇이든 넣을 수 있는 이름은 쓰지 않습니다. 이름 규칙은 리뷰로 지킵니다(ADR 0032).
6. **인가가 필요한 유스케이스가 늘면 선언형으로 올립니다.** 봇 주인 확인이 필요한 유스케이스가 다섯 개를 넘거나 다른 컨텍스트에도 생기면, `@RequireBotOwner` 같은 애너테이션과 인가 단계 하나로 바꾸는 것을 새 ADR 로 봅니다. 그때는 디스코드 입력 어댑터가 행위자를 넘기는 방법과 애플리케이션 계층의 스프링 애너테이션 규칙(ADR 0009)을 함께 정합니다.

## 결과

- 허용 목록 유스케이스를 더할 때 인가는 `BotOwnerAuthorizer` 를 부르는 한 줄입니다. 규칙(누가 봇 주인인가)은 `BotOwnerTest` 가, 거절 감사는 각 서비스 테스트가 확인합니다.
- `application/service` 폴더만 봐도 유스케이스 목록이 됩니다. 함께 쓰는 조각이 더 생겨도 들어갈 자리와 지킬 규칙이 정해져 있습니다.
- support 클래스는 패키지 밖에서 쓰려면 `public` 이어야 해서, 컴파일러 대신 `ArchitectureTest` 가 쓰는 곳을 막습니다.
- `guild/application/exception` 폴더가 비어서 없어집니다.
- 디스코드 명령(`AllowlistCommandListener`)은 예외를 새 패키지에서 import 할 뿐, 하는 일은 같습니다. 인바운드 어댑터는 도메인의 예외를 써도 됩니다(`ArchitectureTest.inboundAdaptersDoNotUseAggregates` 는 예외를 빼고 봅니다).

## 고르지 않은 것

- 인가 단계를 `application/service` 안에 package-private 로 두기: 컴파일러가 바깥 사용을 막아 주지만, `service` 폴더에 유스케이스가 아닌 클래스가 섞이고 그런 클래스가 늘 때 둘 자리와 규칙이 없습니다.
- 서비스마다 `requireOwner` 를 두고 도메인 판정만 쓰기(`botOwner.authorize(...)` 를 try/catch 로 감싸 감사): 감사까지 넣으면 다시 세 곳에 같은 코드가 생깁니다.
- 스프링 시큐리티 `@PreAuthorize`: 디스코드 명령은 스프링 시큐리티를 거치지 않고, 애플리케이션 계층은 스프링 애너테이션 중 `@Service`, `@Transactional` 만 씁니다(ADR 0009). 봇 주인은 디스코드가 알려 주는 업무 사실이라 도메인 규칙으로 둡니다.
- AOP(`@RequireBotOwner` 같은 애너테이션): 유스케이스가 많은 조직에서 흔히 쓰는 방식이지만, 지금은 봇 주인 확인이 셋뿐이고 무엇이 막히고 감사로 남는지가 서비스 코드에서 보이는 편이 낫습니다(ADR 0080 과 같은 이유). 늘어나면 결정 6번대로 다시 봅니다.
- 인가를 입력 포트 하나로 만들기(`AuthorizeBotOwnerUseCase`): 서비스가 다른 입력 포트를 부르게 되어 ADR 0008 과 `ArchitectureTest.servicesDoNotUseOtherUseCases` 에 어긋나고, 바깥에서 부를 일도 없습니다.
- `BotOwner` 를 애그리거트로 두기: 저장하지 않고 바뀌지 않는 값이라 값 객체입니다(ADR 0003).
