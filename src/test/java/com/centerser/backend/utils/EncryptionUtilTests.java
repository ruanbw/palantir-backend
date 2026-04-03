package com.centerser.backend.utils;

import org.junit.jupiter.api.Test;

public class EncryptionUtilTests {

    @Test
    public void testEncryptToSalt() {
        String password = "123456";
        String encrypted = EncryptionUtil.encryptToSalt(password);
        System.out.println(encrypted);
    }
}
