package io.github.phs314.quicktts.synthesis.application.port.out;

import io.github.phs314.quicktts.synthesis.application.exception.SpeechSynthesisException;
import io.github.phs314.quicktts.synthesis.domain.vo.VoiceId;
import java.util.ArrayList;
import java.util.List;

/** 지표와 로그 대신 쓰는 대역. 대신 읽은 기록을 순서대로 모아 둔다. */
public class FakeVoiceFallbackRecordPort implements VoiceFallbackRecordPort {

    public record Fallback(VoiceId failed, VoiceId fallback) {
    }

    private final List<Fallback> recorded = new ArrayList<>();

    @Override
    public void record(VoiceId failed, VoiceId fallback, SpeechSynthesisException cause) {
        recorded.add(new Fallback(failed, fallback));
    }

    public List<Fallback> recorded() {
        return List.copyOf(recorded);
    }
}
