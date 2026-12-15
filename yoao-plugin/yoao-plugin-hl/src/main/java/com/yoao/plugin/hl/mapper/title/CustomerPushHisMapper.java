package com.yoao.plugin.hl.mapper.title;


import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.title.CustomerPushHisDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 推送作业消息给客户 Mapper 接口
 * </p>
 *
 * @author tdd
 * @since 2025-06-20
 */
@Mapper
public interface CustomerPushHisMapper extends YoaoBaseMapper<CustomerPushHisDO> {

}
