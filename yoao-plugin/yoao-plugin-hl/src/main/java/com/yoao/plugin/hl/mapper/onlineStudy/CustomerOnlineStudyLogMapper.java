package com.yoao.plugin.hl.mapper.onlineStudy;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.onlineStudy.CustomerOnlineStudyLogEntity;
import com.yoao.plugin.hl.vo.onlineStudy.GetCustomerOnlineStudyLogPageDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * <p>
 * 客户线上学习操作日志 Mapper 接口
 * </p>
 *
 * @since 2026-10-12
 */
@Mapper
public interface CustomerOnlineStudyLogMapper extends YoaoBaseMapper<CustomerOnlineStudyLogEntity> {

    /**
     * 手动操作线上课程权限列表（分页）
     *
     * @param page   分页参数
     * @param params 查询条件
     * @return 分页结果
     */
    IPage<GetCustomerOnlineStudyLogPageDTO> getManualOperationPage(@Param("page") IPage<GetCustomerOnlineStudyLogPageDTO> page,
                                                                    @Param("params") Map<String, Object> params);
}
