package com.yoao.plugin.hl.mapper.title;


import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.title.CustomerBelongDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 客户归属 Mapper 接口
 * </p>
 *
 * @author tdd
 * @since 2024-12-24
 */
@Mapper
public interface CustomerBelongMapper extends YoaoBaseMapper<CustomerBelongDO> {

}
