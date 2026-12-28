package io.github.phs314.quicktts.synthesis.application.port.out;

import io.github.phs314.quicktts.synthesis.application.exception.SpeechSynthesisException;
import io.github.phs314.quicktts.synthesis.domain.vo.Audio;
import io.github.phs314.quicktts.synthesis.domain.vo.SpokenText;
import io.github.phs314.quicktts.synthesis.domain.vo.Voice;
import io.github.phs314.quicktts.synthesis.domain.vo.VoiceCatalog;
import io.github.phs314.quicktts.synthesis.domain.vo.VoiceId;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TTS 엔진 대신 쓰는 대역. 바깥 서비스를 부르지 않고 "목소리:문장" 글을 음성 바이트로 돌려준다.
 * 기본 목소리는 선희, 대신 읽을 목소리는 구글이다.
 */
public class FakeSpeechSynthesizerPort implements SpeechSynthesizerPort {

    public static final Voice SUNHI = new Voice(new VoiceId("fake:sunhi"), "선희");
    public static final Voice INJOON = new Voice(new VoiceId("fake:injoon"), "인준");
    public static final Voice GOOGLE = new Voice(new VoiceId("fake:google"), "구글");

    private static final VoiceCatalog CATALOG = new VoiceCatalog(
            List.of(SUNHI, INJOON, GOOGLE), SUNHI.id(), GOOGLE.id());

    private final Set<VoiceId> failing = ConcurrentHashMap.newKeySet();

    /** 이 목소리들은 엔진이 고장 난 것처럼 음성을 만들지 못한다. */
    public void failing(Voice... voices) {
        for (Voice voice : voices) {
            failing.add(voice.id());
        }
    }

    public void reset() {
        failing.clear();
    }

    @Override
    public VoiceCatalog getVoiceCatalog() {
        return CATALOG;
    }

    @Override
    public Audio synthesize(SpokenText text, VoiceId voiceId) {
        if (failing.contains(voiceId)) {
            throw new SpeechSynthesisException("테스트용 TTS 엔진이 고장 났습니다: " + voiceId.value());
        }
        return new Audio((voiceId.value() + ":" + text.value()).getBytes(StandardCharsets.UTF_8), "mp3");
    }
}
