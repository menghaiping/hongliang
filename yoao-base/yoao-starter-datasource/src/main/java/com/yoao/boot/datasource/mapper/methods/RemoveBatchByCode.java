package com.yoao.boot.datasource.mapper.methods;

import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlSource;

/**
 * Batch logical remove entities by code list.
 */
public class RemoveBatchByCode extends AbstractMethod {

    public RemoveBatchByCode(String methodName) {
        super(methodName);
    }

    @Override
    public MappedStatement injectMappedStatement(Class<?> mapperClass, Class<?> modelClass, TableInfo tableInfo) {
        StringBuilder sql = new StringBuilder();
        sql.append("<script>");
        sql.append("UPDATE ").append(tableInfo.getTableName());
        sql.append(" SET deleted = 1, update_by = #{operator}, update_time = now()");
        sql.append(" WHERE code IN ");
        sql.append("<foreach collection=\"list\" item=\"code\" open=\"(\" separator=\",\" close=\")\">");
        sql.append("#{code}");
        sql.append("</foreach>");
        sql.append("</script>");

        SqlSource sqlSource = languageDriver.createSqlSource(configuration, sql.toString(), modelClass);
        return addUpdateMappedStatement(mapperClass, modelClass, methodName, sqlSource);
    }
}
