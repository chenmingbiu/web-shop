package com.chenmingbiu.shop.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * 密码工具：BCrypt 加盐哈希与校验（每次哈希随机加盐，库中不存明文）。
 */
public final class PasswordUtil {

    private static final int COST = 10;

    private PasswordUtil() {
    }

    /** 生成带随机盐的 BCrypt 哈希 */
    public static String hash(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(COST));
    }

    /** 校验明文密码与 BCrypt 哈希是否匹配 */
    public static boolean matches(String rawPassword, String hash) {
        if (rawPassword == null || hash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(rawPassword, hash);
        } catch (IllegalArgumentException e) {
            // 哈希格式非法（如脏数据）按不匹配处理
            return false;
        }
    }
}
