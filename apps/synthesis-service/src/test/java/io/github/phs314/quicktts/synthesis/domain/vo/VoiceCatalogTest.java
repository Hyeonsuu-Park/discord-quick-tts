package io.github.phs314.quicktts.synthesis.domain.vo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class VoiceCatalogTest {

    private static final VoiceId SUNHI = new VoiceId("edge:sunhi");
    private static final VoiceId INJOON = new VoiceId("edge:injoon");
    private static final VoiceId GOOGLE = new VoiceId("google:ko");
    private static final VoiceId UNKNOWN = new VoiceId("edge:없는-목소리");

    @Test
    void 바라는_기본_목소리를_낼_수_있으면_그것이_기본이다() {
        assertThat(VoiceCatalog.of(voices(SUNHI, INJOON), INJOON, GOOGLE).defaultVoiceId()).isEqualTo(INJOON);
    }

    @Test
    void 바라는_기본_목소리를_낼_수_없으면_첫_목소리가_기본이다() {
        assertThat(VoiceCatalog.of(voices(SUNHI, INJOON), UNKNOWN, GOOGLE).defaultVoiceId()).isEqualTo(SUNHI);
    }

    @Test
    void 낼_수_있는_목소리가_없으면_만들_수_없다() {
        assertThatThrownBy(() -> VoiceCatalog.of(List.of(), SUNHI, GOOGLE)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void 목록에_없는_목소리는_기본이_될_수_없다() {
        assertThatThrownBy(() -> new VoiceCatalog(voices(SUNHI), UNKNOWN, GOOGLE)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void 읽지_못한_목소리_대신_정해_둔_목소리로_읽는다() {
        VoiceCatalog catalog = VoiceCatalog.of(voices(SUNHI, GOOGLE), SUNHI, GOOGLE);

        assertThat(catalog.fallbackFor(SUNHI)).contains(GOOGLE);
        assertThat(catalog.fallbackFor(UNKNOWN)).contains(GOOGLE);
    }

    @Test
    void 대신_읽을_목소리가_읽지_못했으면_더_대신할_것이_없다() {
        assertThat(VoiceCatalog.of(voices(SUNHI, GOOGLE), SUNHI, GOOGLE).fallbackFor(GOOGLE)).isEmpty();
    }

    @Test
    void 대신_읽을_목소리를_낼_수_없으면_대신_읽지_않는다() {
        assertThat(VoiceCatalog.of(voices(SUNHI, INJOON), SUNHI, GOOGLE).fallbackFor(SUNHI)).isEmpty();
    }

    private static List<Voice> voices(VoiceId... ids) {
        return List.of(ids).stream().map(id -> new Voice(id, id.value())).toList();
    }
}
