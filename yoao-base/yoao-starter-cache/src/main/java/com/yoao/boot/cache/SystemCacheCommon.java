package com.yoao.boot.cache;

/**
 * @Auther: admin
 * @Date: 2026/7/16 20:00
 * @Description: SystemCacheConstants
 */
public class SystemCacheCommon {

    public SystemCacheCommon() {
    }

    public static final String USER_MODULE = "system:user";
    public static final String ORG_MODULE = "system:org";
    public static final String ROLE_MODULE = "system:role";
    public static final String DICT_MODULE = "system:dict";
    public static final String ID_PREFIX = "id:";
    public static final String CODE_PREFIX = "code:";
    public static final String MOBILE_PREFIX = "mobile:";
    public static final String USER_DETAIL_MODULE = "system:user:detail";
    public static final String ORG_DETAIL_MODULE = "system:org:detail";
    public static final String ORG_CHILDREN_MODULE = "system:org:children";
    public static final String USER_NAME_MODULE = "system:user:name";
    public static final String USER_MOBILE_MODULE = "system:user:mobile";
    public static final String ORG_NAME_MODULE = "system:org:name";
    public static final String ROLE_NAME_MODULE = "system:role:name";
    public static final String DICT_NAME_MODULE = "system:dict:name";
    public static final String USER_ORG_MODULE = "system:user:org";

    public static String idKey(Long id) {
        return ID_PREFIX + id;
    }

    public static String codeKey(String code) {
        return CODE_PREFIX + code;
    }

    public static String mobileKey(String code) {
        return MOBILE_PREFIX + code;
    }
}
