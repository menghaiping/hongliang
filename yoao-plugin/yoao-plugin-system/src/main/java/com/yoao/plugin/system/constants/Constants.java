package com.yoao.plugin.system.constants;

/**
 * @Auther: admin
 * @Date: 2026/7/16 20:05
 * @Description: DictConstant 字典常量
 */
public class Constants {

    private Constants() {
        // 私有构造函数，防止实例化
    }

    public static class Cache {
        private Cache() {
            // 私有构造函数，防止实例化
        }


    }

    /**
     * 通用状态字典
     */
    public final static String DICT_COMMON_STATUS = "common_status";
    public final static String DICT_COMMON_ENABLED = "common_status_enabled";
    public final static String DICT_COMMON_DISABLED = "common_status_disabled";

    /**
     * 字典下拉框中承载父级默认值的伪 key
     */
    public final static String DICT_SELECT_DEFAULT_VALUE_KEY = "defaultValue";

    /**
     * 字典下拉框缓存 key 前缀，与字典树缓存隔离
     */
    public final static String DICT_SELECT_CACHE_PREFIX = "select:dict:";
}
