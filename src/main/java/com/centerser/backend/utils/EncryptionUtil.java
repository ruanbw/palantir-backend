package com.centerser.backend.utils;

import org.mindrot.jbcrypt.BCrypt;

public class EncryptionUtil {

    /**
     * 加盐值加密
     *
     * @param str 需要加密的字符串
     * @return 加密后的字符串
     */
    public static String encryptToSalt(String str) {
        return BCrypt.hashpw(str, BCrypt.gensalt());
    }

    /**
     * 验证
     *
     * @param str 需要验证的密码
     * @param hash 加密后的密码
     * @return 验证结果
     */
    public static boolean checkToSalt(String str, String hash) {
        return BCrypt.checkpw(str, hash);
    }
}
