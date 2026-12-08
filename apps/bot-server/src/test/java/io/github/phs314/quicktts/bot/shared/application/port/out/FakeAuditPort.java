package io.github.phs314.quicktts.bot.shared.application.port.out;

import java.util.ArrayList;
import java.util.List;

/** 감사 로그 대신 쓰는 대역. 남긴 감사 기록을 남긴 순서대로 들고 있다. */
public class FakeAuditPort implements AuditPort {

    private final List<AuditEvent> recorded = new ArrayList<>();

    @Override
    public void record(AuditEvent event) {
        recorded.add(event);
    }

    public List<AuditEvent> recorded() {
        return List.copyOf(recorded);
    }
}
