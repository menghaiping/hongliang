package com.yoao.plugin.hl.mapper.onlineStudy;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyEntity;
import com.yoao.plugin.hl.vo.category.GetCategoryDisplayAssociationListNoAuthDTO;
import com.yoao.plugin.hl.vo.onlineStudy.*;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 线上学习 Mapper 接口
 * </p>
 *
 * @author xl
 * @since 2020-09-11
 */
public interface OnlineStudyMapper extends YoaoBaseMapper<OnlineStudyEntity> {

    Page<GetOnlineStudyOnlinePageView> getOnlineStudyPage(@Param("page") Page<GetOnlineStudyOnlinePageView> page, @Param("params") Map<String, Object> params);

    List<GetStudyOrderProductDetailView> getOrderProductDetailList(@Param("onlineStudyCodes") List<String> onlineStudyCodes);

    IPage<GetOnlineStudySelectView> getOnlineStudySelectPage(@Param("page") IPage<GetOnlineStudySelectView> page, @Param("params") Map<String, Object> params);

    List<GetCategoryDisplayAssociationListNoAuthDTO> getCategoryDisplayAssociationListNoAuth(@Param("onlineStudyCodeList") List<String> onlineStudyCodeList);

    List<GetOnlineStudyCategoryAssociationPageDTO> getCategoryAssociationCourseList(List<String> list);


    IPage<GetNotBindColumnOnlineStudyPageDTO> getNotBindColumnOnlineStudyPage(@Param("page") IPage<GetNotBindColumnOnlineStudyPageDTO> page, @Param("params") Map<String, Object> params);
}
