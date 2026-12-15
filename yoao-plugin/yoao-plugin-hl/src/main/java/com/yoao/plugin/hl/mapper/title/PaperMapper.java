package com.yoao.plugin.hl.mapper.title;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.*;
import com.yoao.plugin.hl.entity.title.PaperDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author tdd
 * @since 2023-12-19
 */
@Mapper
public interface PaperMapper extends YoaoBaseMapper<PaperDO> {

    IPage<RelevancePaperPageDTO> relevancePaperPage(@Param("page") IPage<RelevancePaperPageDTO> page, @Param("params") Map<String, Object> params);

    IPage<PaperPageDTO> paperPage(@Param("page") IPage<PaperPageDTO> page, @Param("params") Map<String, Object> params);

    List<AddTestPaperListDTO> addTestPaperList(@Param("params") Map<String, Object> params);

    List<RelevancePaperOrVoteInfoDTO> getRelevancePaperInfo(@Param("params") Map<String, Object> params);

    List<GetCustomerTestUserLecturerDTO> getCustomerTestUserLecturer(@Param("courseCode") String courseCode);

    List<ExcellentTestListDTO> excellentTestList(@Param("params") Map<String, Object> params);

    List<PaperOrVoteNameDTO> getPaperOrVoteName(@Param("versionsCodes") List<String> versionsCodes);

    IPage<GetCustomerNoDoTestPageDTO> getCustomerNoDoTestPage(@Param("page") IPage<GetCustomerNoDoTestPageDTO> page, @Param("params") Map<String, Object> params);

    List<PushLaterTestDTO> pushLaterTestV2(@Param("params") Map<String, Object> params);

    String getPaperCustomerCode(@Param("versionsCode") String versionsCode);

    IPage<UaPaperOrVoteListDTO> uaPaperList(@Param("page") IPage<UaPaperOrVoteListDTO> page, @Param("params") Map<String, Object> params);

    /**
     * 测评top：归属分组（学科）列表，仅返回存在已发布试卷的分组
     *
     * @param parentCode    归属分组父级编码
     * @return 归属分组列表
     */
    List<UaEvaluationTopDTO> uaEvaluationTopList(@Param("parentCode") String parentCode);
}
