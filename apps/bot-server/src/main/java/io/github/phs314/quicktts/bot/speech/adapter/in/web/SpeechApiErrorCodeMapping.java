package io.github.phs314.quicktts.bot.speech.adapter.in.web;

import io.github.phs314.quicktts.api.ApiErrorCode;
import io.github.phs314.quicktts.bot.shared.adapter.in.web.ApiErrorCodeMapping;
import io.github.phs314.quicktts.bot.shared.domain.ErrorCode;
import io.github.phs314.quicktts.bot.speech.domain.SpeechErrorCode;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class SpeechApiErrorCodeMapping implements ApiErrorCodeMapping {

    @Override
    public Optional<String> apiCodeOf(ErrorCode code) {
        return code instanceof SpeechErrorCode speech ? Optional.of(apiCodeOf(speech)) : Optional.empty();
    }

    private static String apiCodeOf(SpeechErrorCode code) {
        return switch (code) {
            case AUTHOR_NOT_IN_VOICE_CHANNEL -> ApiErrorCode.AUTHOR_NOT_IN_VOICE_CHANNEL;
            case VOICE_CHANNEL_IN_USE -> ApiErrorCode.VOICE_CHANNEL_IN_USE;
            case BOT_CANNOT_JOIN_VOICE_CHANNEL -> ApiErrorCode.BOT_CANNOT_JOIN_VOICE_CHANNEL;
            case SPEECH_QUEUE_FULL -> ApiErrorCode.SPEECH_QUEUE_FULL;
            case UNKNOWN_VOICE -> ApiErrorCode.UNKNOWN_VOICE;
            // 사용자에게는 모두 "음성을 만들지 못함" 이라 같은 코드로 알린다.
            case VOICE_CHOICES_UNAVAILABLE, SPEECH_SYNTHESIS_FAILED, UNPLAYABLE_AUDIO ->
                    ApiErrorCode.SPEECH_SYNTHESIS_FAILED;
        };
    }
}
