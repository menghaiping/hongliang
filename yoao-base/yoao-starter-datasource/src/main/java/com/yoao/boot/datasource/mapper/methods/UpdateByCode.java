package com.yoao.boot.datasource.mapper.methods;

import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlSource;

/**
 * Update an entity by its code column.
 */
public class UpdateByCode extends AbstractMethod {

    public UpdateByCode(String methodName) {
        super(methodName);
    }

    @Override
    public MappedStatement injectMappedStatement(Class<?> mapperClass, Class<?> modelClass, TableInfo tableInfo) {
        String sqlSet = tableInfo.getAllSqlSet(false, "entity.");
        StringBuilder sql = new StringBuilder();
        sql.append("<script>UPDATE ").append(tableInfo.getTableName());
        sql.append(" <set>").append(sqlSet).append("</set>");
        sql.append(" WHERE code = #{code}");
        sql.append(tableInfo.getLogicDeleteSql(true, true));
        sql.append("</script>");

        SqlSource sqlSource = languageDriver.createSqlSource(configuration, sql.toString(), modelClass);
        return addUpdateMappedStatement(mapperClass, modelClass, methodName, sqlSource);
    }
}
