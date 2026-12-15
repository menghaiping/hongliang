package com.yoao.boot.datasource.mapper.methods;

import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import java.util.List;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlSource;

/**
 * Batch update entities by id with one single SQL statement.
 *
 * <p>Generated SQL example:
 * <pre>
 * UPDATE tbl SET
 *   col_a = CASE id WHEN 1 THEN ? WHEN 2 THEN ? ELSE col_a END,
 *   col_b = CASE id WHEN 1 THEN ? ELSE col_b END
 * WHERE id IN (1,2)
 * </pre>
 *
 * <p>Non null fields are updated, null fields keep the original column value.
 */
public class UpdateBatchById extends AbstractMethod {

    public UpdateBatchById(String methodName) {
        super(methodName);
    }

    @Override
    public MappedStatement injectMappedStatement(Class<?> mapperClass, Class<?> modelClass, TableInfo tableInfo) {
        String keyProperty = tableInfo.getKeyProperty();
        String keyColumn = tableInfo.getKeyColumn();
        if (StringUtils.isBlank(keyProperty) || StringUtils.isBlank(keyColumn)) {
            return null;
        }

        List<TableFieldInfo> fieldList = tableInfo.getFieldList();

        // Single SQL can not trigger MetaObjectHandler#updateFill,
        // so the update time column is set explicitly to keep the original behaviour.
        String updateTimeColumn = null;
        for (TableFieldInfo field : fieldList) {
            if ("updateTime".equals(field.getProperty())) {
                updateTimeColumn = field.getColumn();
                break;
            }
        }

        StringBuilder sql = new StringBuilder();
        sql.append("<script>UPDATE ").append(tableInfo.getTableName());
        sql.append(" <trim prefix=\"SET\" suffixOverrides=\",\">");
        for (TableFieldInfo field : fieldList) {
            if (updateTimeColumn != null && updateTimeColumn.equals(field.getColumn())) {
                continue;
            }
            String column = field.getColumn();
            String property = field.getProperty();
            sql.append(column).append(" = CASE ").append(keyColumn);
            // 前置一个永不为真的 WHEN 分支（WHEN NULL 在简单 CASE 中语法合法且 id = NULL 永远不成立），
            // 保证即使整批该字段都为 null（不产生任何真实 WHEN）时，CASE 依然合法，
            // 避免生成非法的 "CASE id ELSE col END"（PostgreSQL 报语法错误）；
            // 该分支永远不会命中，不影响结果，全 null 时落到 ELSE col 保留原值。
            sql.append(" WHEN NULL THEN ").append(column);
            sql.append("<foreach collection=\"list\" item=\"item\">");
            sql.append("<if test=\"item.").append(property).append(" != null\">");
            sql.append(" WHEN #{item.").append(keyProperty).append("} THEN #{item.").append(property).append("}");
            sql.append("</if>");
            sql.append("</foreach>");
            sql.append(" ELSE ").append(column).append(" END,");
        }
        if (updateTimeColumn != null) {
            sql.append(updateTimeColumn).append(" = now(),");
        }
        sql.append("</trim>");
        sql.append(" WHERE ").append(keyColumn).append(" IN ");
        sql.append("<foreach collection=\"list\" item=\"item\" open=\"(\" separator=\",\" close=\")\">");
        sql.append("#{item.").append(keyProperty).append("}");
        sql.append("</foreach>");
        sql.append("</script>");

        SqlSource sqlSource = languageDriver.createSqlSource(configuration, sql.toString(), modelClass);
        return addUpdateMappedStatement(mapperClass, modelClass, methodName, sqlSource);
    }
}
