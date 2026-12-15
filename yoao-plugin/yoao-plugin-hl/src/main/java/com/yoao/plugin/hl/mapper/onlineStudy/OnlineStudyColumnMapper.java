package com.yoao.plugin.hl.mapper.onlineStudy;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.vo.onlineStudy.GetCustomerOnlineStudyColumnTabDTO;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyColumnEntity;
import com.yoao.plugin.hl.vo.onlineStudy.GetCustomerOnlineStudyColumnDetailDTO;
import com.yoao.plugin.hl.vo.onlineStudy.GetCustomerOnlineStudyColumnInfoDTO;
import com.yoao.plugin.hl.vo.onlineStudy.GetCustomerOnlineStudyColumnPageDTO;
import com.yoao.plugin.hl.vo.onlineStudy.GetLearningOnlineStudyColumnDTO;
import com.yoao.plugin.hl.vo.onlineStudy.GetMyCollectOnlineStudyColumnPageDTO;
import com.yoao.plugin.hl.vo.onlineStudy.GetMyOnlineStudyColumnPageDTO;
import com.yoao.plugin.hl.vo.onlineStudy.GetOnlineStudyCombArticleDetailView;
import com.yoao.plugin.hl.vo.onlineStudy.GetOnlineStudyPlayInfoDTO;
import com.yoao.plugin.hl.vo.onlineStudy.GetStudyOnlineSelectPageView;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 线上学习专栏 Mapper 接口
 * </p>
 *
 * @author myk
 * @since 2020-09-14
 */
public interface OnlineStudyColumnMapper extends YoaoBaseMapper<OnlineStudyColumnEntity> {


    //OnlineStudyColumnEntity getOnlineStudyColumnComdetail(@Param("onlineStudyCode") String onlineStudyCode);

    List<GetOnlineStudyCombArticleDetailView> getOnlineStudyColumnComStudyList(@Param("onlineStudyCode") String onlineStudyCode, @Param("studyType") String studyType);

    List<GetStudyOnlineSelectPageView> getOnlineStudyColumnSelect(@Param("onlineStudyCode") String onlineStudyCode);

    List<OnlineStudyColumnEntity> getOnlineStudyColumnDtls(@Param("onlineStudyCode") List<String> onlineStudyCode);

    IPage<GetCustomerOnlineStudyColumnPageDTO> getCustomerOnlineStudyColumnPage(@Param("page") IPage<GetCustomerOnlineStudyColumnPageDTO> page,
                                                                                @Param("params") Map<String, Object> params);

    IPage<GetMyOnlineStudyColumnPageDTO> getMyOnlineStudyColumnPage(@Param("page") IPage<GetMyOnlineStudyColumnPageDTO> page,
                                                                    @Param("params") Map<String, Object> params);

    IPage<GetMyCollectOnlineStudyColumnPageDTO> getMyCollectOnlineStudyColumnPage(@Param("page") IPage<GetMyCollectOnlineStudyColumnPageDTO> page,
                                                                                  @Param("params") Map<String, Object> params);

    Long getCustomerOnlineStudyTotalDuration(@Param("params") Map<String, Object> params);

    List<GetCustomerOnlineStudyColumnTabDTO> getCustomerOnlineStudyColumnTabs(@Param("onLineStatus") String onLineStatus);

    IPage<GetLearningOnlineStudyColumnDTO> getLearningOnlineStudyColumnList(@Param("page") IPage<GetLearningOnlineStudyColumnDTO> page, @Param("params") Map<String, Object> params);

    GetCustomerOnlineStudyColumnInfoDTO getCustomerOnlineStudyColumnDetail(@Param("params") Map<String, Object> params);

    List<GetCustomerOnlineStudyColumnDetailDTO> getCustomerOnlineStudyColumnChapterList(@Param("params") Map<String, Object> params);

    GetOnlineStudyPlayInfoDTO getOnlineStudyPlayInfo(@Param("params") Map<String, Object> params);

}
