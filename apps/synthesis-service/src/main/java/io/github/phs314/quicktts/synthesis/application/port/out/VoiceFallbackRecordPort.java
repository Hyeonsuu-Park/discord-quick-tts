package io.github.phs314.quicktts.synthesis.application.port.out;

import io.github.phs314.quicktts.synthesis.application.exception.SpeechSynthesisException;
import io.github.phs314.quicktts.synthesis.domain.vo.VoiceId;

/**
 * 고른 목소리로 읽지 못해 다른 목소리로 대신 읽는다는 것을 운영하는 사람이 볼 수 있게 남긴다.
 */
public interface VoiceFallbackRecordPort {

    /** 대신 읽기 직전에 부른다. 대신 읽기까지 실패해도 남는다. */
    void record(VoiceId failed, VoiceId fallback, SpeechSynthesisException cause);
}
