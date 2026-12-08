package io.github.phs314.quicktts.bot.shared.application.port.out;

/**
 * 누가 무엇을 해서 어떻게 됐는지 감사 기록으로 남긴다 (ADR 0080).
 * 유스케이스가 자기 일을 마친 자리에서 부른다. 어디에 어떻게 남는지(로그, 표)와 요청을 보낸 곳(IP)은 어댑터가 정한다.
 * 컨텍스트마다 따로 두지 않고 공유 커널에 하나만 둔다.
 */
public interface AuditPort {

    /**
     * 성공한 일은 트랜잭션 안에서 부르면 커밋된 뒤에 남는다. 롤백되면 남지 않는다.
     * 거절이나 실패는 뒤이어 예외로 롤백되므로 바로 남는다.
     */
    void record(AuditEvent event);
}
