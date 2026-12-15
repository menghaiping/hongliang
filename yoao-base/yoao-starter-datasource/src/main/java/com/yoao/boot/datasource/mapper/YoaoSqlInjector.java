package com.yoao.boot.datasource.mapper;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.extension.injector.methods.InsertBatchSomeColumn;
import com.yoao.boot.datasource.mapper.methods.RemoveBatchByCode;
import com.yoao.boot.datasource.mapper.methods.RemoveBatchById;
import com.yoao.boot.datasource.mapper.methods.UpdateBatchById;
import com.yoao.boot.datasource.mapper.methods.UpdateByCode;
import java.util.ArrayList;
import java.util.List;
import org.apache.ibatis.session.Configuration;

/**
 * Mapper method injector.
 */
public class YoaoSqlInjector extends DefaultSqlInjector {

    @Override
    public List<AbstractMethod> getMethodList(Configuration configuration, Class<?> mapperClass, TableInfo tableInfo) {
        List<AbstractMethod> methodList = new ArrayList<AbstractMethod>(super.getMethodList(configuration, mapperClass, tableInfo));
        methodList.add(new InsertBatchSomeColumn("insertBatch", this::canInsertBatch));
        methodList.add(new RemoveBatchById("removeBatchById"));
        methodList.add(new RemoveBatchByCode("removeBatchByCode"));
        methodList.add(new RemoveBatchByCode("removeBatchByCodes"));
        methodList.add(new UpdateByCode("updateByCode"));
        methodList.add(new UpdateBatchById("updateBatchById"));
        return methodList;
    }

    private boolean canInsertBatch(TableFieldInfo fieldInfo) {
        return fieldInfo.getFieldFill() != FieldFill.UPDATE;
    }
}