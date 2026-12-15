package com.yoao.boot.common;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * 分页查询请求对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "分页请求")
public class PageRequest extends BaseRequest {

    /*** 默认的排序字段 */
    public static final String ORDER_BY_COLUMN = "orderByColumn";
    public static final String SORT_NAME = "sort";

    /**
     * 当前页码，从 1 开始。
     */
    @Min(value = 1, message = "页码不能小于1")
    @Schema(description = "当前页码", example = "1", defaultValue = "1")
    private long pageNum = 1L;

    /**
     * 每页返回的数据条数。
     */
    @Min(value = 1, message = "每页条数不能小于1")
    @Schema(description = "每页条数", example = "10", defaultValue = "10")
    private long pageSize = 10L;


    @Schema(description = "排序字段，传实体属性名，如 createTime")
    private String orderBy;

    @Schema(description = "ASC=true|DESC=false；默认：DESC", example = "false")
    private Boolean sort;

    public String getOrderByColumn(Class<?> resultClazz) {
        if (StringUtils.isEmpty(orderBy)) {
            return null;
        }
        try {
            Field field = resultClazz.getDeclaredField(orderBy);
            if (field == null) {
                return null;
            }
            TableField tableField = field.getAnnotation(TableField.class);
            if (tableField != null) {
                return tableField.value();
            }
        } catch (Exception e) {
            return null;
        }
        return orderBy.replaceAll("[A-Z]", "_$0").toLowerCase();
    }


    public String getOrderByColumn(Class<?> resultClazz, String defaultOrderByColumn) {
        String orderByColumn = getOrderByColumn(resultClazz);
        if (StringUtils.isEmpty(orderByColumn)) {
            return defaultOrderByColumn;
        }
        return orderByColumn;
    }


    public Map<String, Object> toBeanMap(Class<?> resultClazz) {
        Map<String, Object> map = this.toBeanMap();
        map.put(ORDER_BY_COLUMN, getOrderByColumn(resultClazz));
        return map;
    }

    public Map<String, Object> toBeanMap(Class<?> resultClazz, String defaultOrderByColumn) {
        return toBeanMap(resultClazz, defaultOrderByColumn, Boolean.FALSE);
    }

    public Map<String, Object> toBeanMap(Class<?> resultClazz, String defaultOrderByColumn, Boolean sort) {
        Map<String, Object> map = this.toBeanMap();
        String orderByColumn = getOrderByColumn(resultClazz);
        if (StringUtils.isEmpty(orderByColumn)) {
            this.sort = sort;
            map.put(ORDER_BY_COLUMN, defaultOrderByColumn);
            map.put(SORT_NAME, sort);
        } else {
            map.put(ORDER_BY_COLUMN, orderByColumn);
        }
        return map;
    }

    public Map<String, Object> toBeanMap(Class<?> resultClazz, String defaultOrderByColumn, String orderByColumnName) {
        Map<String, Object> map = this.toBeanMap();
        map.put(orderByColumnName, getOrderByColumn(resultClazz, defaultOrderByColumn));
        return map;
    }

    public Map<String, Object> toBeanMap(Class<?> resultClazz, String defaultOrderByColumn, String orderByColumnName, Boolean sort) {
        this.sort = sort;
        Map<String, Object> map = this.toBeanMap();
        map.put(orderByColumnName, getOrderByColumn(resultClazz, defaultOrderByColumn));
        return map;
    }
}
