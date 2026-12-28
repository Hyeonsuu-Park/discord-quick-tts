package io.github.phs314.quicktts.synthesis.adapter.out.metrics;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.phs314.quicktts.synthesis.application.exception.SpeechSynthesisException;
import io.github.phs314.quicktts.synthesis.domain.vo.VoiceId;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

class VoiceFallbackRecordMetricsAdapterTest {

    private final MeterRegistry meterRegistry = new SimpleMeterRegistry();

    /** 대시보드(deploy/k8s/components/monitoring/dashboards)가 찾는 이름과 태그라서 글자로 고정한다. */
    @Test
    void 읽지_못한_목소리별로_대신_읽은_횟수를_센다() {
        new VoiceFallbackRecordMetricsAdapter(meterRegistry).record(
                new VoiceId("edge:sunhi"), new VoiceId("google:ko"), new SpeechSynthesisException("실패"));

        assertThat(meterRegistry.get("quicktts.tts.fallback").tag("voice", "edge:sunhi").counter().count()).isEqualTo(1);
    }
}
