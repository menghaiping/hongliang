package com.yoao.boot.common;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * signatureutils缁勪欢銆?
 */
public class SignatureUtils {

    private static final Pattern TOKEN_PATTERN = Pattern.compile("\\d+|\\D+");

    /**
     * 鏋勫缓銆?
     */
    public static String buildSignature(Map<String, String> params, String secretKey) {
        List<Map.Entry<String, String>> entries = new ArrayList<Map.Entry<String, String>>();
        if (params != null) {
            entries.addAll(params.entrySet());
        }
        entries.removeIf(entry -> entry.getKey() == null || entry.getKey().trim().isEmpty() || entry.getValue() == null || "signature".equals(entry.getKey()));
        entries.sort((left, right) -> compareKeys(left.getKey(), right.getKey()));

        StringBuilder builder = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> entry : entries) {
            if (!first) {
                builder.append("&");
            }
            builder.append(entry.getKey()).append("=").append(entry.getValue());
            first = false;
        }
        builder.append(secretKey == null ? "" : secretKey);
        return md5(builder.toString());
    }

    /**
     * 澶勭悊5銆?
     */
    public static String md5(String value) {
        try {
            /**
             * 銆?
             */
            MessageDigest digest = MessageDigest.getInstance("MD5");
            /**
             * 銆?
             */
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            /**
             * 銆?
             */
            StringBuilder builder = new StringBuilder();
            for (byte item : bytes) {
                /**
                 * 銆?
                 */
                String hex = Integer.toHexString(item & 0xff);
                if (hex.length() == 1) {
                    builder.append('0');
                }
                builder.append(hex);
            }
            return builder.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("MD5 signature build failed", ex);
        }
    }

    /**
     * 澶勭悊銆?
     */
    public static Map<String, String> flattenMap(Map<String, Object> source) {
        Map<String, String> result = new LinkedHashMap<String, String>();
        flatten("", source, result);
        return result;
    }

    /**
     * 澶勭悊鏁版嵁銆?
     */
    @SuppressWarnings("unchecked")
    private static void flatten(String prefix, Object value, Map<String, String> target) {
        if (value == null) {
            return;
        }
        if (value instanceof Map) {
            /**
             * 銆?
             */
            Map<String, Object> map = (Map<String, Object>) value;
            /**
             * 銆?
             */
            List<String> keys = new ArrayList<String>(map.keySet());
            Collections.sort(keys);
            for (String key : keys) {
                /**
                 * 涓嬫prefix銆?
                 */
                String nextPrefix = prefix == null || prefix.isEmpty() ? key : prefix + "." + key;
                flatten(nextPrefix, map.get(key), target);
            }
            return;
        }
        if (value instanceof Iterable) {
            /**
             * 銆?
             */
            int index = 0;
            for (Object item : (Iterable<?>) value) {
                flatten(prefix + "[" + index + "]", item, target);
                index++;
            }
            return;
        }
        target.put(prefix, String.valueOf(value));
    }

    /**
     * 鏁板瓧鎰熺煡鎺掑簭銆?
     */
    private static int compareKeys(String left, String right) {
        if (left == null) {
            return right == null ? 0 : -1;
        }
        if (right == null) {
            return 1;
        }
        List<String> leftTokens = tokenize(left);
        List<String> rightTokens = tokenize(right);
        int limit = Math.min(leftTokens.size(), rightTokens.size());
        for (int index = 0; index < limit; index++) {
            String leftToken = leftTokens.get(index);
            String rightToken = rightTokens.get(index);
            boolean leftNumeric = isDigits(leftToken);
            boolean rightNumeric = isDigits(rightToken);
            if (leftNumeric && rightNumeric) {
                int result = new BigInteger(leftToken).compareTo(new BigInteger(rightToken));
                if (result != 0) {
                    return result;
                }
                continue;
            }
            int result = leftToken.compareTo(rightToken);
            if (result != 0) {
                return result;
            }
        }
        return Integer.compare(leftTokens.size(), rightTokens.size());
    }

    /**
     * 鍒囧垎銆?
     */
    private static List<String> tokenize(String key) {
        List<String> result = new ArrayList<String>();
        Matcher matcher = TOKEN_PATTERN.matcher(key);
        while (matcher.find()) {
            result.add(matcher.group());
        }
        return result;
    }

    /**
     * 鏄惁鏁板瓧銆?
     */
    private static boolean isDigits(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        for (int index = 0; index < value.length(); index++) {
            if (!Character.isDigit(value.charAt(index))) {
                return false;
            }
        }
        return true;
    }
}