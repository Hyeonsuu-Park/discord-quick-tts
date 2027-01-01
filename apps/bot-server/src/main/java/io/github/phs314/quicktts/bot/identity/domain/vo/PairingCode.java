package io.github.phs314.quicktts.bot.identity.domain.vo;

import io.github.phs314.quicktts.bot.shared.domain.InvalidDomainValueException;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.random.RandomGenerator;

/**
 * 헷갈리는 글자(0, O, 1, I, L)를 뺀 8자리를 {@code ABCD-EFGH} 모양으로 보여 준다.
 */
public record PairingCode(String value) {

    static final String ALPHABET = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";
    static final int LENGTH = 8;

    private static final RandomGenerator RANDOM = new SecureRandom();

    public PairingCode {
        if (value == null) {
            throw new InvalidDomainValueException("연결 코드가 비어 있습니다.");
        }
        value = normalize(value);
        if (value.length() != LENGTH || !value.chars().allMatch(c -> ALPHABET.indexOf(c) >= 0)) {
            throw new InvalidDomainValueException("연결 코드 형식이 아닙니다.");
        }
    }

    public static PairingCode generate() {
        StringBuilder code = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return new PairingCode(code.toString());
    }

    public String display() {
        return value.substring(0, LENGTH / 2) + "-" + value.substring(LENGTH / 2);
    }

    private static String normalize(String raw) {
        return raw.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
    }
}
