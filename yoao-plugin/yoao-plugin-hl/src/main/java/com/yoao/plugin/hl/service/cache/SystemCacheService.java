package com.yoao.plugin.hl.service.cache;

import com.yoao.boot.cache.DictCacheService;
import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.cache.SystemCacheCommon;
import com.yoao.plugin.hl.vo.title.ListUsernamesResp;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @ClassName SystemCacheService
 * @Author CYS
 * @Date 2026/7/16 14:00
 * @Description
 **/

@Service
public class SystemCacheService {

    @Autowired
    private RedisCacheService redisCacheService;

    @Autowired
    private DictCacheService dictCacheService;

    public String getOrgNameByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.ORG_NAME_MODULE, SystemCacheCommon.codeKey(code));
        return value != null ? (String) value : "";
    }

    public String getRoleNameByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.ROLE_NAME_MODULE, SystemCacheCommon.codeKey(code));
        return value != null ? (String) value : "";
    }

    public String getDictNameByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.DICT_NAME_MODULE, SystemCacheCommon.codeKey(code));
        return value != null ? (String) value : "";
    }

    public String getDictValueByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.DICT_MODULE, SystemCacheCommon.codeKey(code));
        if (value == null) {
            return "";
        }
        try {
            Class<?> clazz = value.getClass();
            java.lang.reflect.Field valueField = clazz.getDeclaredField("value");
            valueField.setAccessible(true);
            Object fieldValue = valueField.get(value);
            return fieldValue != null ? fieldValue.toString() : "";
        } catch (Exception e) {
            return "";
        }
    }

    public String getUserNameByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.USER_NAME_MODULE, SystemCacheCommon.codeKey(code));
        return value != null ? (String) value : "";
    }

    public String getUserNameById(Long id) {
        if (Objects.isNull(id)) {
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.USER_NAME_MODULE, SystemCacheCommon.idKey(id));
        return value != null ? (String) value : "";
    }

    public String getUserMobileValueById(Long id) {
        if (Objects.isNull(id)) {
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.USER_MODULE, SystemCacheCommon.idKey(id));
        if (value == null) {
            return "";
        }
        try {
            Class<?> clazz = value.getClass();
            java.lang.reflect.Field valueField = clazz.getDeclaredField("phone");
            valueField.setAccessible(true);
            Object fieldValue = valueField.get(value);
            return fieldValue != null ? fieldValue.toString() : "";
        } catch (Exception e) {
            return "";
        }
    }


    public String getUserCodeById(Long id) {
        if(Objects.isNull(id)){
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.USER_MODULE, SystemCacheCommon.idKey(id));
        if (value == null) {
            return "";
        }
        try {
            Class<?> clazz = value.getClass();
            java.lang.reflect.Field valueField = clazz.getDeclaredField("code");
            valueField.setAccessible(true);
            Object fieldValue = valueField.get(value);
            return fieldValue != null ? fieldValue.toString() : "";
        } catch (Exception e) {
            return "";
        }
    }
    /**
     * 从缓存批量获取 用户id -> 用户名/编码 映射
     * 仅返回缓存中存在的用户（缓存只预热了 status=1 且 deleted=0 的用户）。
     */
    public Map<Long, ListUsernamesResp> listUsernamesByIds(Collection<Long> userIds) {
        Map<Long, ListUsernamesResp> result = new HashMap<>();
        if (userIds == null || userIds.isEmpty()) {
            return result;
        }
        for (Long userId : userIds) {
            if (userId == null) {
                continue;
            }
            String username = getUserNameById(userId);
            String code = getUserCodeById(userId);
            if (StringUtils.isBlank(username) && StringUtils.isBlank(code)) {
                continue;
            }
            ListUsernamesResp resp = new ListUsernamesResp();
            resp.setId(userId);
            resp.setUsername(username);
            resp.setCode(code);
            result.put(userId, resp);
        }
        return result;
    }

    public Long getOrgIdByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        Object value = redisCacheService.get(SystemCacheCommon.ORG_MODULE, SystemCacheCommon.codeKey(code));
        if (value == null) {
            return null;
        }
        try {
            return getIdByReflection(value);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 通过反射获取对象的id字段值（支持继承）
     */
    private Long getIdByReflection(Object obj) throws Exception {
        if (obj == null) {
            return null;
        }
        
        Class<?> clazz = obj.getClass();
        java.lang.reflect.Field idField = null;
        
        // 遍历类及其父类查找id字段
        while (clazz != null && clazz != Object.class) {
            try {
                idField = clazz.getDeclaredField("id");
                break;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        
        if (idField == null) {
            return null;
        }
        
        idField.setAccessible(true);
        Object fieldValue = idField.get(obj);
        
        // 转换为Long类型
        if (fieldValue == null) {
            return null;
        }
        if (fieldValue instanceof Long) {
            return (Long) fieldValue;
        }
        if (fieldValue instanceof Number) {
            return ((Number) fieldValue).longValue();
        }
        return Long.parseLong(fieldValue.toString());
    }

    /**
     * 根据父字典编码从缓存获取所有子字典（name -> code）。
     *
     * @param parentCode 父字典编码
     * @return 子字典名称到编码的映射；缓存未命中时返回空 Map
     */
    public Map<String, String> getChildDictNameCodeMap(String parentCode) {
        if (StringUtils.isBlank(parentCode)) {
            return Collections.emptyMap();
        }
        Object cached = dictCacheService.getItems(parentCode);
        if (cached == null) {
            return Collections.emptyMap();
        }
        Map<String, String> result = new LinkedHashMap<>();
        collectChildDict(cached, result);
        return result;
    }

    /**
     * 递归收集子字典节点的 name 与 code（不包含根节点）。
     */
    @SuppressWarnings("unchecked")
    private void collectChildDict(Object node, Map<String, String> result) {
        if (node == null) {
            return;
        }
        Object children = getFieldValueByReflection(node, "children");
        if (!(children instanceof Collection)) {
            return;
        }
        for (Object child : (Collection<?>) children) {
            String name = getStringFieldByReflection(child, "name");
            String code = getStringFieldByReflection(child, "code");
            if (StringUtils.isNotBlank(name)) {
                result.putIfAbsent(name, StringUtils.defaultString(code));
            }
            collectChildDict(child, result);
        }
    }

    private String getStringFieldByReflection(Object obj, String fieldName) {
        Object value = getFieldValueByReflection(obj, fieldName);
        return value != null ? value.toString() : null;
    }

    private Object getFieldValueByReflection(Object obj, String fieldName) {
        if (obj == null) {
            return null;
        }
        try {
            Class<?> clazz = obj.getClass();
            java.lang.reflect.Field field = null;
            while (clazz != null && clazz != Object.class) {
                try {
                    field = clazz.getDeclaredField(fieldName);
                    break;
                } catch (NoSuchFieldException e) {
                    clazz = clazz.getSuperclass();
                }
            }
            if (field == null) {
                return null;
            }
            field.setAccessible(true);
            return field.get(obj);
        } catch (Exception e) {
            return null;
        }
    }
}
