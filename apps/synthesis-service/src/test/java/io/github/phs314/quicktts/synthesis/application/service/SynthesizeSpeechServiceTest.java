package io.github.phs314.quicktts.synthesis.application.service;

import static io.github.phs314.quicktts.synthesis.application.port.out.FakeSpeechSynthesizerPort.GOOGLE;
import static io.github.phs314.quicktts.synthesis.application.port.out.FakeSpeechSynthesizerPort.INJOON;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.phs314.quicktts.synthesis.application.exception.SpeechSynthesisException;
import io.github.phs314.quicktts.synthesis.application.port.in.command.SynthesizeSpeechCommand;
import io.github.phs314.quicktts.synthesis.application.port.out.FakeSpeechSynthesizerPort;
import io.github.phs314.quicktts.synthesis.application.port.out.FakeVoiceFallbackRecordPort.Fallback;
import io.github.phs314.quicktts.synthesis.application.port.out.FakeVoiceFallbackRecordPort;
import io.github.phs314.quicktts.synthesis.domain.vo.SpokenText;
import io.github.phs314.quicktts.synthesis.domain.vo.Voice;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class SynthesizeSpeechServiceTest {

    private final FakeSpeechSynthesizerPort synthesizer = new FakeSpeechSynthesizerPort();
    private final FakeVoiceFallbackRecordPort fallbacks = new FakeVoiceFallbackRecordPort();
    private final SynthesizeSpeechService service = new SynthesizeSpeechService(synthesizer, fallbacks);

    @Test
    void 고른_목소리로_읽는다() {
        assertThat(synthesize(INJOON)).isEqualTo("fake:injoon:안녕");
        assertThat(fallbacks.recorded()).isEmpty();
    }

    @Test
    void 고른_목소리로_읽지_못하면_대신_읽을_목소리로_읽고_기록한다() {
        synthesizer.failing(INJOON);

        assertThat(synthesize(INJOON)).isEqualTo("fake:google:안녕");
        assertThat(fallbacks.recorded()).containsExactly(new Fallback(INJOON.id(), GOOGLE.id()));
    }

    @Test
    void 대신_읽을_목소리로도_읽지_못하면_실패하고_시도한_것은_남는다() {
        synthesizer.failing(INJOON, GOOGLE);

        assertThatThrownBy(() -> synthesize(INJOON))
                .isInstanceOf(SpeechSynthesisException.class)
                .hasMessageContaining(GOOGLE.id().value());
        assertThat(fallbacks.recorded()).containsExactly(new Fallback(INJOON.id(), GOOGLE.id()));
    }

    @Test
    void 대신_읽을_목소리를_골랐는데_읽지_못하면_다시_읽지_않는다() {
        synthesizer.failing(GOOGLE);

        assertThatThrownBy(() -> synthesize(GOOGLE)).isInstanceOf(SpeechSynthesisException.class);
        assertThat(fallbacks.recorded()).isEmpty();
    }

    private String synthesize(Voice voice) {
        return new String(service.synthesize(new SynthesizeSpeechCommand(new SpokenText("안녕"), voice.id())).content(),
                StandardCharsets.UTF_8);
    }
}
