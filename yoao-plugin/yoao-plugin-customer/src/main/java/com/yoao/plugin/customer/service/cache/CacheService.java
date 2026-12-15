package com.yoao.plugin.customer.service.cache;

import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.cache.SystemCacheCommon;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @ClassName SystemCacheService
 * @Author CYS
 * @Date 2026/7/16 14:00
 * @Description
 **/

@Service
public class CacheService {

    @Autowired
    private RedisCacheService redisCacheService;

    public String getOrgNameByCode(String code) {
        if(StringUtils.isBlank(code)){
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.ORG_NAME_MODULE, SystemCacheCommon.codeKey(code));
        return value != null ? (String) value : "";
    }

    public String getRoleNameByCode(String code) {
        if(StringUtils.isBlank(code)){
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.ROLE_NAME_MODULE, SystemCacheCommon.codeKey(code));
        return value != null ? (String) value : "";
    }

    public String getDictNameByCode(String code) {
        if(StringUtils.isBlank(code)){
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.DICT_NAME_MODULE, SystemCacheCommon.codeKey(code));
        return value != null ? (String) value : "";
    }
    public String getDictValueByCode(String code) {
        if(StringUtils.isBlank(code)){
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
        if(StringUtils.isBlank(code)){
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.USER_NAME_MODULE, SystemCacheCommon.codeKey(code));
        return value != null ? (String) value : "";
    }

    public String getUserNameById(Long id) {
        if(Objects.isNull(id)){
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.USER_NAME_MODULE, SystemCacheCommon.idKey(id));
        return value != null ? (String) value : "";
    }

    public String getUserMobileValueById(Long id) {
        if(Objects.isNull(id)){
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


    public String getOrgCoordinatesByCode(String code) {
        if(StringUtils.isBlank(code)){
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.ORG_MODULE, SystemCacheCommon.codeKey(code));
        if (value == null) {
            return "";
        }
        try {
            Class<?> clazz = value.getClass();
            java.lang.reflect.Field coordinatesField = clazz.getDeclaredField("coordinates");
            coordinatesField.setAccessible(true);
            Object fieldValue = coordinatesField.get(value);
            return fieldValue != null ? fieldValue.toString() : "";
        } catch (Exception e) {
            return "";
        }
    }

    public String getUserCodeByMobile(String phone) {
        if(StringUtils.isBlank(phone)){
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.USER_MODULE, SystemCacheCommon.mobileKey(phone));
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


    public String getUserNameByPhone(String phone) {
        if(StringUtils.isBlank(phone)){
            return "";
        }
        Object value = redisCacheService.get(SystemCacheCommon.USER_NAME_MODULE, SystemCacheCommon.mobileKey(phone));
        return value != null ? (String) value : "";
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
}
