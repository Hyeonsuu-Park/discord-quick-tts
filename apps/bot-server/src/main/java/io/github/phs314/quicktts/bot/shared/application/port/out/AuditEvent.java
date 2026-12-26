package io.github.phs314.quicktts.bot.shared.application.port.out;

import io.github.phs314.quicktts.bot.shared.domain.vo.DiscordUserId;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 감사 기록 한 건 (ADR 0080). 무엇을(사건), 어떻게 됐나(결과), 누가(행위자), 무엇에(세부)를 담는다.
 * 비밀(기기 토큰, 연결 코드)은 넣지 않는다.
 *
 * <pre>{@code
 * AuditEvent.success("allowlist.added").by(requester).with("guild", guildId.value())
 * }</pre>
 *
 * @param event   사건 이름. {@code <대상>.<한 일>} 모양 (예: {@code device.registered})
 * @param outcome 결과
 * @param actor   한 사람. 디스코드 사용자 ID, 봇 서버가 스스로 했으면 {@value #SYSTEM}, 누군지 모르면 {@value #ANONYMOUS}
 * @param details 대상과 세부. 넣은 순서대로 남는다
 */
public record AuditEvent(String event, Outcome outcome, String actor, Map<String, String> details) {

    public static final String SYSTEM = "system";
    public static final String ANONYMOUS = "anonymous";

    public enum Outcome {
        /** 한 일이 이루어졌다. */
        SUCCESS,
        /** 권한이 없거나 상한에 걸려 막혔다. */
        DENIED,
        /** 틀린 코드나 토큰처럼 받은 값이 맞지 않거나, 바깥 서비스가 실패해서 이루어지지 않았다. */
        FAILURE
    }

    public AuditEvent {
        Objects.requireNonNull(event);
        Objects.requireNonNull(outcome);
        Objects.requireNonNull(actor);
        details = Collections.unmodifiableMap(new LinkedHashMap<>(details));
    }

    /** 이루어진 일. 행위자는 {@link #by} 로 정하지 않으면 봇 서버 스스로다. */
    public static AuditEvent success(String event) {
        return new AuditEvent(event, Outcome.SUCCESS, SYSTEM, Map.of());
    }

    /** 막힌 일. 행위자는 {@link #by} 로 정하지 않으면 모르는 사람이다. */
    public static AuditEvent denied(String event) {
        return new AuditEvent(event, Outcome.DENIED, ANONYMOUS, Map.of());
    }

    /** 이루어지지 않은 일. 행위자는 {@link #by} 나 {@link #bySystem} 으로 정하지 않으면 모르는 사람이다. */
    public static AuditEvent failure(String event) {
        return new AuditEvent(event, Outcome.FAILURE, ANONYMOUS, Map.of());
    }

    public AuditEvent by(DiscordUserId user) {
        return new AuditEvent(event, outcome, String.valueOf(user.value()), details);
    }

    /** 봇 서버가 스스로 하려던 일이다. */
    public AuditEvent bySystem() {
        return new AuditEvent(event, outcome, SYSTEM, details);
    }

    public AuditEvent with(String key, Object value) {
        Map<String, String> more = new LinkedHashMap<>(details);
        more.put(Objects.requireNonNull(key), Objects.toString(value));
        return new AuditEvent(event, outcome, actor, more);
    }
}
