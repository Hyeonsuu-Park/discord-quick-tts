package io.github.phs314.quicktts.synthesis.adapter.out.metrics;

import io.github.phs314.quicktts.synthesis.application.exception.SpeechSynthesisException;
import io.github.phs314.quicktts.synthesis.application.port.out.VoiceFallbackRecordPort;
import io.github.phs314.quicktts.synthesis.domain.vo.VoiceId;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 대신 읽은 횟수를 {@value #FALLBACK_METRIC} 지표로 세고 까닭을 로그로 남긴다 (ADR 0036).
 * 비공식 엔진이 막히면 이 숫자가 먼저 바뀐다.
 */
@Component
@RequiredArgsConstructor
public class VoiceFallbackRecordMetricsAdapter implements VoiceFallbackRecordPort {

    static final String FALLBACK_METRIC = "quicktts.tts.fallback";

    private static final Logger log = LoggerFactory.getLogger(VoiceFallbackRecordMetricsAdapter.class);

    private final MeterRegistry meterRegistry;

    @Override
    public void record(VoiceId failed, VoiceId fallback, SpeechSynthesisException cause) {
        log.warn("{} 목소리로 읽지 못해 {} 목소리로 대신 읽습니다.", failed.value(), fallback.value(), cause);
        meterRegistry.counter(FALLBACK_METRIC, "voice", failed.value()).increment();
    }
}
