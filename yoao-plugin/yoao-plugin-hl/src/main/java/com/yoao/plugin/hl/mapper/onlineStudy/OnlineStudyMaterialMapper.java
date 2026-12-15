package com.yoao.plugin.hl.mapper.onlineStudy;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyMaterialEntity;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 课程图片 Mapper 接口
 * </p>
 *
 * @author myk
 * @since 2020-09-14
 */
public interface OnlineStudyMaterialMapper extends YoaoBaseMapper<OnlineStudyMaterialEntity> {

    String getMainPicByOnlineStudyCode(@Param("onlineStudyCode") String onlineStudyCode);

}
