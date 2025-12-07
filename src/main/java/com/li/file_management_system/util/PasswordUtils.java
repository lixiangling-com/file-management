package com.li.file_management_system.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 密码工具类
 */
public class PasswordUtils {
    
    private static final String ALGORITHM = "SHA-256";
    private static final int ITERATIONS = 10000;
    private static final int KEY_LENGTH = 256;
    
    /**
     * 生成盐值
     * @return 盐值
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    
    /**
     * 对密码进行哈希加密
     * @param password 密码
     * @param salt 盐值
     * @return 加密后的密码
     */
    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            md.update(Base64.getDecoder().decode(salt));
            
            byte[] hashedPassword = md.digest(password.getBytes());
            
            // 进行多次迭代哈希以增加安全性
            for (int i = 0; i < ITERATIONS; i++) {
                md.reset();
                hashedPassword = md.digest(hashedPassword);
            }
            
            return Base64.getEncoder().encodeToString(hashedPassword);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("加密算法不可用", e);
        }
    }
    
    /**
     * 验证密码是否正确
     * @param providedPassword 提供的密码
     * @param hashedPassword 加密后的密码
     * @param salt 盐值
     * @return 是否匹配
     */
    public static boolean verifyPassword(String providedPassword, String hashedPassword, String salt) {
        String hashedProvidedPassword = hashPassword(providedPassword, salt);
        return hashedProvidedPassword.equals(hashedPassword);
    }
}