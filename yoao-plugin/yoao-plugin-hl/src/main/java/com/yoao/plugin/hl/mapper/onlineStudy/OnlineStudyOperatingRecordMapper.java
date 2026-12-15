package com.yoao.plugin.hl.mapper.onlineStudy;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyOperatingRecordEntity;
import com.yoao.plugin.hl.vo.onlineStudy.SysUserInfoView;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 线上课程操作记录 Mapper 接口
 * </p>
 *
 * @author tdd
 */
public interface OnlineStudyOperatingRecordMapper extends YoaoBaseMapper<OnlineStudyOperatingRecordEntity> {

    List<SysUserInfoView> selectUsernameAndCodeById(@Param("operators") List<Long> operators);
}
