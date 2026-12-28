package io.github.phs314.quicktts.synthesis.application.port.out;

import io.github.phs314.quicktts.synthesis.domain.vo.Audio;
import io.github.phs314.quicktts.synthesis.domain.vo.SpokenText;
import io.github.phs314.quicktts.synthesis.domain.vo.VoiceCatalog;
import io.github.phs314.quicktts.synthesis.domain.vo.VoiceId;

/**
 * 문장을 음성으로 바꾸는 TTS 엔진 포트. 여러 엔진의 목소리를 함께 내놓는다.
 */
public interface SpeechSynthesizerPort {

    /** 엔진들이 낼 수 있는 목소리. 디스코드 선택지에 그대로 쓰므로 25개를 넘지 않는다. */
    VoiceCatalog getVoiceCatalog();

    /**
     * 이 목소리로 한 번 읽는다. 실패했을 때 다른 목소리로 읽을지는 부르는 쪽이 정한다.
     *
     * @param text 소리 내 읽을 꼴로 다듬은 문장
     * @throws io.github.phs314.quicktts.synthesis.application.exception.SpeechSynthesisException
     *         음성 생성에 실패했거나 이 목소리를 낼 수 있는 엔진이 없을 때
     */
    Audio synthesize(SpokenText text, VoiceId voiceId);
}
