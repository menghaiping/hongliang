package com.yoao.plugin.hl.mapper.title;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.*;
import com.yoao.plugin.hl.entity.title.QuestionTrackingDO;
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
 * @since 2024-04-02
 */
@Mapper
public interface QuestionTrackingMapper extends YoaoBaseMapper<QuestionTrackingDO> {

    IPage<QuestionTrackingPageDTO> questionTrackingPage(@Param("page") IPage<QuestionTrackingPageDTO> page, @Param("params") Map<String, Object> params);

    IPage<QuestionTrackingPageListDTO> questionTrackingPageList(@Param("page") IPage<QuestionTrackingPageListDTO> page, @Param("params") Map<String, Object> params);

    List<ExportQuestionTrackingQuestionDimensionalityListDTO> exportQuestionTrackingQuestionDimensionalityTest(@Param("params") Map<String, Object> params);

    IPage<MyTestQuestionTrackingListDTO> myTestQuestionTrackingList(@Param("page") IPage<MyTestQuestionTrackingListDTO> page, @Param("params") Map<String, Object> params);

    List<QuestionTrackingPageDTO> questionTrackingList(@Param("params") Map<String, Object> params);

    IPage<CheckQuestionTrackingDetailUerLecturerDTO> checkQuestionTrackingDetailUerLecturer(@Param("page") IPage<CheckQuestionTrackingDetailUerLecturerDTO> page, @Param("params") Map<String, Object> params);

    List<GetQuestionTrackingTopDTO> getCustomerTrackingTop(@Param("lessonCode") String lessonCode);

    List<String> getCustomerAllQuestionByCourseCode(@Param("lessonCodes") List<String> lessonCodes, @Param("customerCode") String customerCode);
}
