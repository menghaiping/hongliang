package com.yoao.boot.datasource.mapper.methods;

import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlSource;

/**
 * Batch logical remove entities by id list.
 */
public class RemoveBatchById extends AbstractMethod {

    public RemoveBatchById(String methodName) {
        super(methodName);
    }

    @Override
    public MappedStatement injectMappedStatement(Class<?> mapperClass, Class<?> modelClass, TableInfo tableInfo) {
        String keyColumn = tableInfo.getKeyColumn();

        StringBuilder sql = new StringBuilder();
        sql.append("<script>");
        sql.append("UPDATE ").append(tableInfo.getTableName());
        sql.append(" SET deleted = 1, update_by = #{operator}, update_time = now()");
        sql.append(" WHERE ").append(keyColumn).append(" IN ");
        sql.append("<foreach collection=\"list\" item=\"id\" open=\"(\" separator=\",\" close=\")\">");
        sql.append("#{id}");
        sql.append("</foreach>");
        sql.append("</script>");

        SqlSource sqlSource = languageDriver.createSqlSource(configuration, sql.toString(), modelClass);
        return addUpdateMappedStatement(mapperClass, modelClass, methodName, sqlSource);
    }
}
