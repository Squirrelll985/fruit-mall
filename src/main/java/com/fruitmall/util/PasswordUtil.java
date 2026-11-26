package com.fruitmall.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * 口令摘要工具：随机盐 + SHA-256 迭代 1024 次。
 * 没有引 spring-security-crypto，是因为整个项目只用到这一个功能，
 * 多引一个依赖不划算；算法本身和加盐方式与常见做法一致。
 */
public final class PasswordUtil {

    private static final String CHARS = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final int ITERATIONS = 1024;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static String newSalt() {
        StringBuilder sb = new StringBuilder(8);
        for (int i = 0; i < 8; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    public static String encode(String rawPassword, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = (rawPassword + "::" + salt).getBytes(StandardCharsets.UTF_8);
            for (int i = 0; i < ITERATIONS; i++) {
                bytes = digest.digest(bytes);
            }
            return toHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前 JDK 不支持 SHA-256", e);
        }
    }

    public static boolean matches(String rawPassword, String salt, String stored) {
        return encode(rawPassword, salt).equalsIgnoreCase(stored);
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
