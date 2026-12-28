package io.github.phs314.quicktts.synthesis.adapter.out.tts;

import io.github.phs314.quicktts.synthesis.application.exception.SpeechSynthesisException;
import io.github.phs314.quicktts.synthesis.application.port.out.SpeechSynthesizerPort;
import io.github.phs314.quicktts.synthesis.domain.vo.Audio;
import io.github.phs314.quicktts.synthesis.domain.vo.SpokenText;
import io.github.phs314.quicktts.synthesis.domain.vo.VoiceCatalog;
import io.github.phs314.quicktts.synthesis.domain.vo.VoiceId;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;

/**
 * 여러 {@link TtsEngine} 의 목소리를 한 목록으로 내놓고, 그 목소리의 엔진으로 읽는다.
 * 무엇이 기본 목소리인지는 {@link VoiceCatalog} 가, 실패했을 때 대신 읽는 일은 유스케이스가 정한다 (ADR 0085).
 * 엔진마다 시간 제한과 차단기가 있어서, 막힌 엔진은 기다리지 않고 바로 실패한다(ADR 0070).
 * 목소리별로 걸린 시간과 성공·실패를 {@value #SYNTHESIS_METRIC} 지표로 센다.
 */
@Component
public class SpeechSynthesizerAdapter implements SpeechSynthesizerPort {

    static final String SYNTHESIS_METRIC = "quicktts.tts.synthesis";

    private final List<TtsEngine> engines;
    private final VoiceCatalog voiceCatalog;
    private final MeterRegistry meterRegistry;

    /** 다른 엔진이 막혔을 때 대신 읽을 목소리는 Google 번역이다. Edge 와 다른 회사의 엔진이라 함께 막힐 일이 적다 (ADR 0006). */
    SpeechSynthesizerAdapter(List<TtsEngine> engines, TtsProperties properties, MeterRegistry meterRegistry) {
        this.engines = engines;
        this.meterRegistry = meterRegistry;
        this.voiceCatalog = VoiceCatalog.of(
                engines.stream().flatMap(engine -> engine.voices().stream()).toList(),
                new VoiceId(properties.defaultVoice()),
                GoogleTranslateEngine.VOICE_ID);
    }

    @Override
    public VoiceCatalog getVoiceCatalog() {
        return voiceCatalog;
    }

    @Override
    public Audio synthesize(SpokenText text, VoiceId voiceId) {
        TtsEngine engine = engineOf(voiceId);
        return timed(voiceId, () -> engine.synthesize(text.value(), voiceId));
    }

    /** 엔진이 음성을 내놓는 데 걸린 시간을 목소리와 결과(success, failure)별로 잰다. 캐시에서 꺼낸 것도 센다. */
    private Audio timed(VoiceId voiceId, Supplier<Audio> synthesis) {
        Timer.Sample sample = Timer.start(meterRegistry);
        String outcome = "failure";
        try {
            Audio audio = synthesis.get();
            outcome = "success";
            return audio;
        } finally {
            sample.stop(meterRegistry.timer(SYNTHESIS_METRIC, "voice", voiceId.value(), "outcome", outcome));
        }
    }

    private TtsEngine engineOf(VoiceId voiceId) {
        return engines.stream()
                .filter(engine -> engine.offers(voiceId))
                .findFirst()
                .orElseThrow(() -> new SpeechSynthesisException("이 목소리를 낼 수 있는 엔진이 없습니다: " + voiceId.value()));
    }
}
