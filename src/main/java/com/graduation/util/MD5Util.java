package com.graduation.util;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5加密工具类
 */
public class MD5Util {

    /**
     * MD5加密
     * @param input 明文字符串
     * @return 32位小写MD5哈希值
     */
    public static String encrypt(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }

        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] messageDigest = md.digest(input.getBytes());

            // 转换为32位小写十六进制字符串
            BigInteger number = new BigInteger(1, messageDigest);
            String hashtext = number.toString(16);
            while (hashtext.length() < 32) {
                hashtext = "0" + hashtext;
            }
            return hashtext;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }

    /**
     * 验证密码
     * @param input 明文密码
     * @param encryptedPassword 密文密码
     * @return 是否匹配
     */
    public static boolean verify(String input, String encryptedPassword) {
        return encrypt(input).equals(encryptedPassword);
    }

    /**
     * 默认密码 "admin" 的MD5值
     */
    public static String getDefaultPassword() {
        return encrypt("admin");
    }

    /**
     * 生成随机密码的MD5值
     * @param length 随机密码长度
     * @return MD5加密后的密码
     */
    public static String generateRandomPassword(int length) {
        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return encrypt(sb.toString());
    }
}
