package com.example.waterreminder.util;

import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * PBKDF2 密码哈希工具 — 满足数据安全要求（课程目标4）。
 * <p>
 * 使用 PBKDF2WithHmacSHA256 算法，10 万次迭代，16 字节随机盐。
 * 输出格式：Base64(盐):Base64(哈希值)
 * <p>
 * Kotlin 调用示例：
 * <pre>{@code
 * val hash = PasswordHasher.hash("mypassword")
 * val ok = PasswordHasher.verify("mypassword", hash)
 * }</pre>
 */
public class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 100_000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_BYTES = 16;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * 对明文密码进行哈希，返回 "盐:哈希" 格式字符串。
     */
    public static String hash(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        byte[] salt = new byte[SALT_BYTES];
        SECURE_RANDOM.nextBytes(salt);
        byte[] hash = deriveKey(password, salt);
        return Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * 验证明文密码是否匹配已存储的哈希值。
     */
    public static boolean verify(String password, String storedHash) {
        if (password == null || storedHash == null) return false;
        String[] parts = storedHash.split(":");
        if (parts.length != 2) return false;
        try {
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expected = Base64.getDecoder().decode(parts[1]);
            byte[] actual = deriveKey(password, salt);
            return java.util.Arrays.equals(expected, actual);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * 检查密码强度（至少6位）。
     */
    public static boolean isWeakPassword(String password) {
        return password == null || password.length() < 6;
    }

    private static byte[] deriveKey(String password, byte[] salt) {
        try {
            KeySpec spec = new PBEKeySpec(
                    password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new RuntimeException("PBKDF2 密钥派生失败", e);
        }
    }
}
