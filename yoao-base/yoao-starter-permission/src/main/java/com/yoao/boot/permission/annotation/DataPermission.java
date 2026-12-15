package com.yoao.boot.permission.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据权限注解，标记需要参与数据权限控制的服务方法或 Mapper 方法。
 *
 * <p>注解本身只负责启用数据权限并标识业务权限项。生效的权限类型来自
 * 当前用户关联的数据角色，业务 SQL 负责决定数据关联字段。</p>
 */
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(DataPermissions.class)
public @interface DataPermission {

    /** Unique permission key used by data-role configuration. */
    String code();

    /** Human-readable permission name shown in the data-role console. */
    String name();
}
