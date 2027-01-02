package io.github.phs314.quicktts.bot.speech.domain;

/** 음성 채널에서 문장을 읽어도 되는지 {@link BotVoiceState} 가 내린 판단. */
public enum SpeakDecision {
    ALLOWED,
    /** 봇이 같은 디스코드 서버의 다른 채널에 있고, 그 채널에 사람이 남아 있다. */
    CHANNEL_IN_USE,
    /** 읽을 차례를 기다리는 문장이 {@link BotVoiceState#MAX_WAITING} 개다. */
    QUEUE_FULL
}
