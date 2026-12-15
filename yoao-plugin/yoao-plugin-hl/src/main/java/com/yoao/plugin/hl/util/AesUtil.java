package com.yoao.plugin.hl.util;

import com.yoao.boot.exception.BizException;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * AES 加解密工具：AES/CBC/PKCS5Padding。
 * <p>
 * 约定：密钥为 16/24/32 位字符串（UTF-8 取字节），IV 取密钥前 16 位，密文以小写十六进制输出，
 * 移动端按同样的密钥、IV、模式即可解密。
 * </p>
 *
 * @since 2026-10-22
 */
public final class AesUtil {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final int BLOCK_SIZE = 16;

    private AesUtil() {
    }

    /**
     * AES 加密，输出小写十六进制
     *
     * @param content  明文
     * @param password 密钥（16/24/32 位）
     * @return 密文（小写十六进制）；入参为空时原样返回
     */
    public static String encryptHex(String content, String password) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        try {
            byte[] key = keyBytes(password);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, ALGORITHM), new IvParameterSpec(ivBytes(key)));
            return toHex(cipher.doFinal(content.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new BizException("加密失败");
        }
    }

    /**
     * AES 解密，入参为小写十六进制密文
     *
     * @param cipherHex 密文（小写十六进制）
     * @param password  密钥（16/24/32 位）
     * @return 明文；入参为空时原样返回
     */
    public static String decryptHex(String cipherHex, String password) {
        if (cipherHex == null || cipherHex.isEmpty()) {
            return cipherHex;
        }
        try {
            byte[] key = keyBytes(password);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, ALGORITHM), new IvParameterSpec(ivBytes(key)));
            return new String(cipher.doFinal(fromHex(cipherHex)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new BizException("解密失败");
        }
    }

    private static byte[] keyBytes(String password) {
        if (password == null || password.isEmpty()) {
            throw new BizException("AES 密钥不能为空");
        }
        byte[] key = password.getBytes(StandardCharsets.UTF_8);
        if (key.length != 16 && key.length != 24 && key.length != 32) {
            throw new BizException("AES 密钥长度必须为 16/24/32 位");
        }
        return key;
    }

    private static byte[] ivBytes(byte[] key) {
        byte[] iv = new byte[BLOCK_SIZE];
        System.arraycopy(key, 0, iv, 0, BLOCK_SIZE);
        return iv;
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        int len = hex.length();
        if (len % 2 != 0) {
            throw new BizException("密文格式不正确");
        }
        byte[] bytes = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            int high = Character.digit(hex.charAt(i), 16);
            int low = Character.digit(hex.charAt(i + 1), 16);
            if (high < 0 || low < 0) {
                throw new BizException("密文格式不正确");
            }
            bytes[i / 2] = (byte) ((high << 4) | low);
        }
        return bytes;
    }

}
