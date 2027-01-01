package io.github.phs314.quicktts.bot.identity.domain.vo;

import io.github.phs314.quicktts.bot.shared.domain.InvalidDomainValueException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/**
 * 비밀값이라 서버에는 해시만 저장한다.
 */
public record DeviceToken(String value) {

    private static final SecureRandom RANDOM = new SecureRandom();

    public DeviceToken {
        if (value == null || value.isBlank()) {
            throw new InvalidDomainValueException("기기 토큰이 비어 있습니다.");
        }
    }

    public static DeviceToken generate() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return new DeviceToken(Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
    }

    public DeviceTokenHash hash() {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return new DeviceTokenHash(HexFormat.of().formatHex(digest));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 을 쓸 수 없습니다.", e);
        }
    }

    @Override
    public String toString() {
        return "DeviceToken[****]";
    }
}
