package com.varad.secure_share.util;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.util.Base64;

public class AESUtil {

    private static final String ALGORITHM = "AES";

    public static SecretKey generateKey()
            throws Exception {

        KeyGenerator keyGenerator =
                KeyGenerator.getInstance(ALGORITHM);

        keyGenerator.init(256);

        return keyGenerator.generateKey();
    }

    public static byte[] encrypt(
            byte[] data,
            SecretKey secretKey)
            throws Exception {

        Cipher cipher =
                Cipher.getInstance(ALGORITHM);

        cipher.init(
                Cipher.ENCRYPT_MODE,
                secretKey);

        return cipher.doFinal(data);
    }

    public static byte[] decrypt(
            byte[] data,
            SecretKey secretKey)
            throws Exception {

        Cipher cipher =
                Cipher.getInstance(ALGORITHM);

        cipher.init(
                Cipher.DECRYPT_MODE,
                secretKey);

        return cipher.doFinal(data);
    }

    public static String keyToString(
            SecretKey key) {

        return Base64.getEncoder()
                .encodeToString(
                        key.getEncoded());
    }

    public static SecretKey stringToKey(
            String key) {

        byte[] decoded =
                Base64.getDecoder()
                        .decode(key);

        return new javax.crypto.spec.SecretKeySpec(
                decoded,
                ALGORITHM);
    }
}