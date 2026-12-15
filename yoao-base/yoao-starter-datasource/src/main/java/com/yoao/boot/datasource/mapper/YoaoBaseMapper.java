package com.yoao.boot.datasource.mapper;

import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.toolkit.ChainWrappers;
import org.apache.ibatis.annotations.Param;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Common Mapper base interface.
 */
public interface YoaoBaseMapper<T> extends BaseMapper<T> {

    /** Batch insert entities. */
    int insertBatch(@Param("list") Collection<T> entityList);

    /** Batch remove entities by id. */
    int removeBatchById(@Param("list") Collection<? extends Serializable> idList,
                        @Param("operator") Serializable operator);

    /** Batch remove entities by code. */
    int removeBatchByCode(@Param("list") Collection<String> codeList,
                          @Param("operator") Serializable operator);

    /** Select one entity by code column. */
    default T selectByCode(String code) {
        return selectOne(new QueryWrapper<T>().eq("code", code), false);
    }

    /** Batch logical remove entities by code. */
    int removeBatchByCodes(@Param("list") Collection<? extends Serializable> codeList,
                           @Param("operator") Serializable operator);

    /** Update an entity by its code column. */
    boolean updateByCode(@Param("entity") T entity, @Param("code") Serializable code);

    /** Batch update entities by id. */
    int updateBatchById(@Param("list") Collection<T> entityList);

    /** Insert one entity. */
    default boolean save(T entity) {
        return entity != null && insert(entity) > 0;
    }

    /** Select one entity by wrapper. */
    default T getOne(Wrapper<T> queryWrapper) {
        // 结果多于一条时返回首条（调用方通常用 orderBy 取最新），避免 TooManyResultsException
        return selectOne(queryWrapper, false);
    }

    /** Select entity list by wrapper. */
    default List<T> list(Wrapper<T> queryWrapper) {
        return selectList(queryWrapper);
    }

    /** Select one entity by code column. */
    default T getByCode(String code) {
        return selectByCode(code);
    }

    /** Batch insert entities. */
    default int insertBatchSomeColumn(Collection<T> entityList) {
        if (entityList == null || entityList.isEmpty()) {
            return 0;
        }
        return insertBatch(entityList);
    }

    /** Logical remove entities matched by the given wrapper. */
    default int remove(Wrapper<T> queryWrapper, Serializable operator) {
        UpdateWrapper<T> updateWrapper = new UpdateWrapper<T>()
                .set("deleted", 1)
                .set("update_by", operator)
                .set("update_time", LocalDateTime.now());
        if (queryWrapper instanceof AbstractWrapper) {
            AbstractWrapper<?, ?, ?> aw = (AbstractWrapper<?, ?, ?>) queryWrapper;
            String sqlSegment = aw.getSqlSegment();
            if (StringUtils.isNotBlank(sqlSegment)) {
                // 防止 queryWrapper 的 MPGENVAL 参数键与上方 set 子句已生成的键冲突，
                // 将条件片段中的参数键整体重命名为 RMV 前缀后再搬运，并同步拷贝对应参数值，
                // 否则参数会绑定错乱（如 varchar 字段被绑成 deleted/update_by 的值）。
                Map<String, Object> srcParams = aw.getParamNameValuePairs();
                Map<String, Object> dstParams = updateWrapper.getParamNameValuePairs();
                Matcher matcher = Pattern.compile("MPGENVAL\\d+").matcher(sqlSegment);
                StringBuffer sb = new StringBuffer();
                while (matcher.find()) {
                    String oldKey = matcher.group();
                    String newKey = "RMV" + oldKey;
                    if (!dstParams.containsKey(newKey)) {
                        dstParams.put(newKey, srcParams.get(oldKey));
                    }
                    matcher.appendReplacement(sb, Matcher.quoteReplacement(newKey));
                }
                matcher.appendTail(sb);
                updateWrapper.apply(sb.toString());
            }
        }
        return update(null, updateWrapper);
    }

    default LambdaUpdateChainWrapper<T> lambdaUpdate() {
        return ChainWrappers.lambdaUpdateChain(this);
    }

    default LambdaQueryChainWrapper<T> lambdaQuery() {
        return ChainWrappers.lambdaQueryChain(this);
    }

}
