package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 *
 *
 * @Author chengchao
 * @Date 10:34 2021/9/9
 * @Param
 * @return
 **/
@Getter
@Setter
@ToString
@Tag(name ="获取线上课程选择页")
public class GetNotBindColumnOnlineStudyReq extends PageRequest {
    private static final long serialVersionUID = 7504444130934175033L;

    @Schema(description = "课程编号-筛选条件")
    private String onlineStudyCode;

    @Schema(description = "课程名称-筛选条件")
    private String title;

    @Schema(name = "线上课程类型，父：116000632470668888732883")
    private String studyType;

}
