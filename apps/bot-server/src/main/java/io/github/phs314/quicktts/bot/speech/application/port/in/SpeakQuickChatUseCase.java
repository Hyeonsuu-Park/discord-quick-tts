package io.github.phs314.quicktts.bot.speech.application.port.in;

import io.github.phs314.quicktts.bot.speech.application.port.in.command.SpeakQuickChatCommand;

public interface SpeakQuickChatUseCase {

    /**
     * @throws io.github.phs314.quicktts.bot.speech.application.exception.AuthorNotInVoiceChannelException
     *         보낸 사용자가 봇이 있는 서버의 음성 채널에 없을 때. 음성을 만드는 동안 나갔거나 다른 디스코드 서버로 옮겼을 때도 그렇다
     * @throws io.github.phs314.quicktts.bot.speech.application.exception.VoiceChannelInUseException
     *         봇이 같은 디스코드 서버의 다른 음성 채널에서 쓰이고 있을 때
     * @throws io.github.phs314.quicktts.bot.speech.application.exception.SpeechQueueFullException
     *         그 디스코드 서버의 읽을 차례가 꽉 찼을 때
     * @throws io.github.phs314.quicktts.bot.speech.application.exception.BotCannotJoinVoiceChannelException
     *         보낸 사용자의 음성 채널에 봇이 들어갈 수 없을 때 (인원이 꽉 참, 연결 권한 없음)
     * @throws io.github.phs314.quicktts.bot.speech.application.exception.UnplayableAudioException
     *         받은 음성을 틀 수 없을 때. 음성을 만들지 못하면 synthesis 의 예외(종류 UNAVAILABLE)가 그대로 올라간다.
     */
    void speak(SpeakQuickChatCommand command);
}
