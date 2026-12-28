package io.github.phs314.quicktts.synthesis.application.service;

import io.github.phs314.quicktts.synthesis.application.exception.SpeechSynthesisException;
import io.github.phs314.quicktts.synthesis.application.port.in.SynthesizeSpeechUseCase;
import io.github.phs314.quicktts.synthesis.application.port.in.command.SynthesizeSpeechCommand;
import io.github.phs314.quicktts.synthesis.application.port.in.dto.AudioDto;
import io.github.phs314.quicktts.synthesis.application.port.out.SpeechSynthesizerPort;
import io.github.phs314.quicktts.synthesis.application.port.out.VoiceFallbackRecordPort;
import io.github.phs314.quicktts.synthesis.domain.vo.Audio;
import io.github.phs314.quicktts.synthesis.domain.vo.SpokenText;
import io.github.phs314.quicktts.synthesis.domain.vo.VoiceId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SynthesizeSpeechService implements SynthesizeSpeechUseCase {

    private final SpeechSynthesizerPort speechSynthesizerPort;
    private final VoiceFallbackRecordPort voiceFallbackRecordPort;

    @Override
    public AudioDto synthesize(SynthesizeSpeechCommand command) {
        return AudioDto.from(synthesizeWithFallback(command.text(), command.voiceId()));
    }

    /** 고른 목소리로 읽지 못하면 대신 읽을 목소리로 한 번만 더 읽어서, 아무 소리도 안 나는 일을 줄인다 (ADR 0085). */
    private Audio synthesizeWithFallback(SpokenText text, VoiceId voiceId) {
        try {
            return speechSynthesizerPort.synthesize(text, voiceId);
        } catch (SpeechSynthesisException e) {
            VoiceId fallback = speechSynthesizerPort.getVoiceCatalog().fallbackFor(voiceId).orElseThrow(() -> e);
            voiceFallbackRecordPort.record(voiceId, fallback, e);
            return speechSynthesizerPort.synthesize(text, fallback);
        }
    }
}
