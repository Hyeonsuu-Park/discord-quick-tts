# 오류 코드는 컨텍스트마다 도메인의 말로 두고, 공개 오류 코드로는 웹 어댑터가 바꾼다

- 상태: 채택
- 날짜: 2026-12-26

ADR 0025 는 예외가 클라이언트와 나누는 `ApiErrorCode`(`libs/api-contract`)를 직접 들게 했습니다. 고칠 곳이 적다는 이유였습니다. 그 뒤로 사정이 바뀌었습니다.

- **`ApiErrorCode` 는 이제 바꿀 수 없는 공개 약속입니다.** ADR 0076 부터 이미 나간 코드는 지우지 못하고 CI 가 막습니다. 도메인의 말은 언제든 고쳐 쓰는데, 둘이 같은 상수라서 한쪽을 바꾸려면 다른 쪽이 걸렸습니다.
- **도메인의 구분이 공개 코드에 눌렸습니다.** 음성을 못 만든 것, 받은 음성을 틀 수 없는 것, 목소리 목록을 못 받은 것이 모두 `speech-synthesis-failed` 였습니다. 클라이언트에는 같은 안내여도 우리에게는 다른 실패입니다.
- **웹에 나가지 않는 실패도 공개 코드를 만들어야 했습니다.** `unknown-voice` 와 `not-bot-owner` 는 디스코드에서만 생기는데 공개 약속에 들어 있습니다.
- **의존 규칙에 예외가 있었습니다.** ADR 0035 의 도메인 허용 목록에 API 약속이 끼어 있었습니다.

## 결정

1. **오류 코드는 컨텍스트마다 `domain` 의 enum 으로 둡니다.** `SpeechErrorCode`, `SettingsErrorCode`, `IdentityErrorCode`, `GuildErrorCode` 이고, 함께 쓰는 것은 `SharedErrorCode` 입니다. 모두 `shared/domain/ErrorCode` 를 구현하고 코드마다 종류(`ErrorKind`)를 하나 가집니다. `BusinessException` 은 종류와 문자열 대신 `ErrorCode` 하나를 받습니다.
2. **공개 오류 코드로는 웹 어댑터가 바꿉니다.** 웹으로 나가는 오류가 있는 컨텍스트가 `adapter/in/web` 에 `ApiErrorCodeMapping` 구현(`SpeechApiErrorCodeMapping`, `IdentityApiErrorCodeMapping`)을 두고, `shared/adapter/in/web/ApiErrorCodes` 가 모아서 씁니다. `shared` 는 컨텍스트를 모르므로 표를 한곳에 둘 수 없습니다.
   - 표는 `default` 없는 `switch` 로 적습니다. 오류 코드를 더하고 표를 잊으면 컴파일되지 않습니다.
   - 표가 없는 컨텍스트(`settings`, `guild`)의 오류가 웹으로 나가면 로그를 남기고 `unexpected-failure` 로 알립니다.
3. **웹 어댑터가 스스로 막은 요청은 `BusinessException` 이 아닙니다.** 기기 토큰이 틀린 요청과 사용량 제한은 유스케이스에 닿기 전에 막히므로, HTTP 상태와 공개 코드를 바로 가지는 `ApiException`(`shared/adapter/in/web`)을 상속합니다. 쓰는 곳이 없어진 종류 `UNAUTHENTICATED` 는 뺐습니다.
4. **다른 컨텍스트의 실패는 부르는 쪽 어댑터가 자기 말로 바꿉니다.** speech 가 settings 에 목소리를 묻다 실패하면 `UserVoiceSettingsAdapter` 가 `UserVoiceUnavailableException` 으로 바꿉니다. 바꾸지 않으면 settings 의 오류 코드가 speech 의 웹 API 까지 새어 나갑니다.
5. **`libs/api-contract` 는 웹 어댑터와 `config` 만 압니다.** `ArchitectureTest` 의 도메인 허용 목록에서 API 약속을 빼고, `onlyWebAdaptersUseApiContract` 를 더했습니다.
6. **synthesis 서비스도 같습니다.** 컨텍스트가 하나라 `SynthesisErrorCode` 하나로 두고, 표는 `SynthesisExceptionHandler` 안에 있습니다.

## 결과

- 클라이언트가 받는 상태 코드와 `code` 값, 지표 `quicktts.quickchat.speak` 의 `error` 값, 감사 기록의 `reason` 값은 그대로입니다. 목소리를 알아내지 못한 실패만 `detail` 문구가 "읽을 목소리를 알아내지 못했습니다." 로 바뀝니다.
- 도메인의 오류 이름을 바꾸거나 나눠도 공개 약속은 움직이지 않습니다.
- 새 오류를 웹으로 내보내려면 예외와 컨텍스트의 enum, 표를 고칩니다. 공개 코드가 새로 필요하면 `ApiErrorCode` 도 고칩니다. ADR 0025 보다 고칠 곳이 늘지만, 표를 잊으면 컴파일러가 알려 줍니다.
- `unknown-voice` 와 `not-bot-owner` 는 이제 아무도 싣지 않지만, 이미 나간 약속이라 `ApiErrorCode` 에 남겨 둡니다(ADR 0076).

## 고르지 않은 것

- 도메인 enum 에 공개 코드 문자열을 함께 적기: 표가 없어 짧지만, 도메인이 공개 약속을 아는 것은 그대로입니다.
- enum 이름을 규칙으로 바꾸기(`VOICE_CHANNEL_IN_USE` → `voice-channel-in-use`): 도메인 이름만 고쳐도 공개 코드가 바뀝니다. 막으려던 일이 조용히 일어납니다.
- 오류 코드 enum 하나를 `shared` 에 두기: 공유 커널이 모든 컨텍스트의 실패를 알게 됩니다.
- 예외 클래스마다 `@ExceptionHandler` 두기: 예외를 더할 때마다 처리기를 고치게 되어 ADR 0025 가 없앤 모양으로 돌아갑니다.
