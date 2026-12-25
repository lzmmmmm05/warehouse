package com.tianshi.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * 密码工具：password = MD5(salt + 明文)，32 位小写；salt 为 32 位随机 hex。
 * 与 sql/02_init_data.sql 里的初始账号算法一致。
  * @author 徐培博（公共基础模块）
 */
public final class PasswordUtil {

    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /** 生成 32 位随机盐 */
    public static String randomSalt() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return toHex(bytes);
    }

    /** MD5(salt + 明文)，小写 32 位 */
    public static String encrypt(String plain, String salt) {
        if (plain == null || salt == null) {
            throw new IllegalArgumentException("明文与盐不能为空");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest((salt + plain).getBytes(StandardCharsets.UTF_8));
            return toHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 不可用", e);
        }
    }

    /** 校验明文是否匹配库里的 password */
    public static boolean matches(String plain, String salt, String storedPassword) {
        return storedPassword != null && storedPassword.equalsIgnoreCase(encrypt(plain, salt));
    }

    private static String toHex(byte[] bytes) {
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = HEX[v >>> 4];
            out[i * 2 + 1] = HEX[v & 0x0F];
        }
        return new String(out);
    }
}