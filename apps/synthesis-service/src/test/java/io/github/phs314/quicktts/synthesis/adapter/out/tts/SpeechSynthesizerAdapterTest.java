package io.github.phs314.quicktts.synthesis.adapter.out.tts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.phs314.quicktts.synthesis.application.exception.SpeechSynthesisException;
import io.github.phs314.quicktts.synthesis.domain.vo.Audio;
import io.github.phs314.quicktts.synthesis.domain.vo.SpokenText;
import io.github.phs314.quicktts.synthesis.domain.vo.Voice;
import io.github.phs314.quicktts.synthesis.domain.vo.VoiceCatalog;
import io.github.phs314.quicktts.synthesis.domain.vo.VoiceId;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

class SpeechSynthesizerAdapterTest {

    private static final VoiceId EDGE = new VoiceId("edge:ko-KR-SunHiNeural");
    private static final SpokenText HELLO = new SpokenText("안녕");

    private final MeterRegistry meterRegistry = new SimpleMeterRegistry();

    @Test
    void 엔진들의_목소리를_한_목록으로_내놓고_설정한_기본_목소리와_Google_번역을_알려_준다() {
        VoiceCatalog catalog = synthesizer(new FakeEngine(EDGE, false), defaultVoice(EDGE.value())).getVoiceCatalog();

        assertThat(catalog.voices()).extracting(Voice::id).containsExactly(EDGE, GoogleTranslateEngine.VOICE_ID);
        assertThat(catalog.defaultVoiceId()).isEqualTo(EDGE);
        assertThat(catalog.fallbackFor(EDGE)).contains(GoogleTranslateEngine.VOICE_ID);
    }

    @Test
    void 고른_목소리의_엔진으로_읽는다() {
        SpeechSynthesizerAdapter synthesizer = synthesizer(new FakeEngine(EDGE, false), defaultVoice(EDGE.value()));

        assertThat(text(synthesizer.synthesize(HELLO, EDGE))).isEqualTo(EDGE.value() + ":안녕");
    }

    /** 대신 읽을지는 유스케이스가 정한다 (ADR 0085). */
    @Test
    void 엔진이_실패하면_다른_엔진으로_읽지_않고_실패를_센다() {
        SpeechSynthesizerAdapter synthesizer = synthesizer(new FakeEngine(EDGE, true), defaultVoice(EDGE.value()));

        assertThatThrownBy(() -> synthesizer.synthesize(HELLO, EDGE)).isInstanceOf(SpeechSynthesisException.class);
        assertThat(synthesisCount(EDGE, "failure")).isEqualTo(1);
    }

    @Test
    void 목소리별로_걸린_시간과_결과를_센다() {
        SpeechSynthesizerAdapter synthesizer = synthesizer(new FakeEngine(EDGE, false), defaultVoice(EDGE.value()));

        synthesizer.synthesize(HELLO, EDGE);

        assertThat(synthesisCount(EDGE, "success")).isEqualTo(1);
    }

    @Test
    void 없는_목소리로는_읽을_수_없다() {
        SpeechSynthesizerAdapter synthesizer = new SpeechSynthesizerAdapter(
                List.of(new FakeEngine(EDGE, false)), defaultVoice(EDGE.value()), meterRegistry);

        assertThatThrownBy(() -> synthesizer.synthesize(HELLO, new VoiceId("edge:없는-목소리")))
                .isInstanceOf(SpeechSynthesisException.class);
    }

    private SpeechSynthesizerAdapter synthesizer(TtsEngine edge, TtsProperties properties) {
        return new SpeechSynthesizerAdapter(
                List.of(edge, new FakeEngine(GoogleTranslateEngine.VOICE_ID, false)), properties, meterRegistry);
    }

    private long synthesisCount(VoiceId voiceId, String outcome) {
        return meterRegistry.get(SpeechSynthesizerAdapter.SYNTHESIS_METRIC)
                .tag("voice", voiceId.value()).tag("outcome", outcome).timer().count();
    }

    private static TtsProperties defaultVoice(String voice) {
        return new TtsProperties(voice, "143.0.3650.75", Duration.ofSeconds(4), Duration.ofSeconds(3));
    }

    private static String text(Audio audio) {
        return new String(audio.content(), StandardCharsets.UTF_8);
    }

    /** 목소리 하나만 내는 가짜 엔진. 음성 대신 "목소리:문장" 을 돌려준다. */
    private record FakeEngine(VoiceId voiceId, boolean fails) implements TtsEngine {

        @Override
        public List<Voice> voices() {
            return List.of(new Voice(voiceId, voiceId.value()));
        }

        @Override
        public Audio synthesize(String text, VoiceId requested) {
            if (fails) {
                throw new SpeechSynthesisException("실패");
            }
            return new Audio((requested.value() + ":" + text).getBytes(StandardCharsets.UTF_8), "txt");
        }
    }
}
