package io.github.phs314.quicktts.bot.shared.application.port.out;

public interface AuditPort {

    /**
     * 성공한 일은 트랜잭션 안에서 부르면 커밋된 뒤에 남는다. 롤백되면 남지 않는다.
     * 거절이나 실패는 뒤이어 예외로 롤백되므로 바로 남는다.
     */
    void record(AuditEvent event);
}
