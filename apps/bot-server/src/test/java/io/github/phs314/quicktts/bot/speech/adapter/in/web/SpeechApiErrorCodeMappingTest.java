package io.github.phs314.quicktts.bot.speech.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.phs314.quicktts.api.ApiErrorCode;
import io.github.phs314.quicktts.bot.shared.domain.SharedErrorCode;
import io.github.phs314.quicktts.bot.speech.domain.SpeechErrorCode;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SpeechApiErrorCodeMappingTest {

    private final SpeechApiErrorCodeMapping mapping = new SpeechApiErrorCodeMapping();

    /** 이미 배포된 클라이언트가 받는 코드라서 하나씩 고정한다. */
    @Test
    void speech_의_오류_코드마다_정해진_공개_오류_코드로_바꾼다() {
        Map<SpeechErrorCode, String> expected = Map.of(
                SpeechErrorCode.AUTHOR_NOT_IN_VOICE_CHANNEL, ApiErrorCode.AUTHOR_NOT_IN_VOICE_CHANNEL,
                SpeechErrorCode.VOICE_CHANNEL_IN_USE, ApiErrorCode.VOICE_CHANNEL_IN_USE,
                SpeechErrorCode.BOT_CANNOT_JOIN_VOICE_CHANNEL, ApiErrorCode.BOT_CANNOT_JOIN_VOICE_CHANNEL,
                SpeechErrorCode.SPEECH_QUEUE_FULL, ApiErrorCode.SPEECH_QUEUE_FULL,
                SpeechErrorCode.UNKNOWN_VOICE, ApiErrorCode.UNKNOWN_VOICE,
                SpeechErrorCode.VOICE_CHOICES_UNAVAILABLE, ApiErrorCode.SPEECH_SYNTHESIS_FAILED,
                SpeechErrorCode.SPEECH_SYNTHESIS_FAILED, ApiErrorCode.SPEECH_SYNTHESIS_FAILED,
                SpeechErrorCode.UNPLAYABLE_AUDIO, ApiErrorCode.SPEECH_SYNTHESIS_FAILED);

        assertThat(expected).containsOnlyKeys(SpeechErrorCode.values());
        expected.forEach((code, apiCode) -> assertThat(mapping.apiCodeOf(code)).contains(apiCode));
    }

    @Test
    void 다른_곳의_오류_코드는_모른다() {
        assertThat(mapping.apiCodeOf(SharedErrorCode.INVALID_VALUE)).isEmpty();
    }
}
