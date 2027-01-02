package io.github.phs314.quicktts.bot.speech.domain.vo;

/**
 * @param label 사용자에게 보여 줄 이름 (예: "선희 (여성)")
 */
public record VoiceChoice(VoiceId id, String label) {
}
