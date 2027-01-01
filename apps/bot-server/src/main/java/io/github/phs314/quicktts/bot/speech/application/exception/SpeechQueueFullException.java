package io.github.phs314.quicktts.bot.speech.application.exception;

import io.github.phs314.quicktts.bot.shared.domain.BusinessException;
import io.github.phs314.quicktts.bot.speech.domain.SpeechErrorCode;

public class SpeechQueueFullException extends BusinessException {

    public SpeechQueueFullException(int limit) {
        super(SpeechErrorCode.SPEECH_QUEUE_FULL,
                "읽을 차례를 기다리는 문장이 " + limit + "개라서 더 받지 않습니다. 앞 문장을 읽고 나면 다시 보내 주세요.");
    }
}
