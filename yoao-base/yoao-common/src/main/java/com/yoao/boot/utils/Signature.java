package com.yoao.boot.utils;

import java.util.*;

/**
 * <p> Description: Utilities for signature </p>
 *
 * @author hz
 */
public class Signature {

    public static final String SIGN_KEY = "signature";

    public static final String MD5_KEY = "MD5";

    public static String sign(StringBuilder str, String key, String signType) {
        str.append("key=").append(key);
        if (MD5_KEY.equals(signType)) {
            return HashKit.md5(str.toString()).toUpperCase();
        } else {
            return HashKit.sha1(str.toString()).toUpperCase();
        }
    }


    public static String sign(Map<String, Object> params, String key, String signType) {
        return sign(getSortedParameters(params), key, signType);
    }

    public static StringBuilder getSortedParameters(Map<String, Object> params, Boolean isNotBlank) {
        // 拼装被签名参数列表
        StringBuilder sb = new StringBuilder(128);
        List<String> list = new ArrayList<String>(10);
        Set<String> keys = params.keySet();
        for (String key : keys) {
            list.add(key);
        }
        // 参数排序
        String[] array = list.toArray(new String[list.size()]);
        if (array.length > 0) {
            Arrays.sort(array, StringComparator);
            for (String key : array) {
                if (SIGN_KEY.equals(key)) {
                    continue;
                }

                Object value = params.get(key);
                if (isNotBlank && isBlank(value)) {
                    continue;
                }
                sb.append(key);
                sb.append("=");

                // value可能需要通过JSON转换成字符串
                sb.append(value).append("&");
            }
        }
        return sb;
    }

    public static StringBuilder getSortedParameters(Map<String, Object> params) {
        return getSortedParameters(params, true);
    }

    public static final Comparator<String> StringComparator = new Comparator<String>() {

        @Override
        public int compare(String s1, String s2) {
            int n1 = s1 == null ? 0 : s1.length();
            int n2 = s2 == null ? 0 : s2.length();
            int mn = n1 < n2 ? n1 : n2;
            for (int i = 0; i < mn; i++) {
                int k = s1.charAt(i) - s2.charAt(i);
                if (k != 0) {
                    return k;
                }
            }
            return n1 - n2;
        }
    };


    public static boolean isBlank(Object s) {
        return (s == null) || (nullValue(s).length() == 0);
    }

    public static String nullValue(Object s) {
        return s == null ? "" : s.toString();
    }


}
