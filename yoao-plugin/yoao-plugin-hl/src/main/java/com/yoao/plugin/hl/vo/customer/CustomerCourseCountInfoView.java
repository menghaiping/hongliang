package com.yoao.plugin.hl.vo.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "客户详情视图")
public class CustomerCourseCountInfoView {

    @Schema(description = "所属校区")
    private String belongCampus;

    @Schema(description = "总课时数")
    private Long totalClassNum;

    @Schema(description = "剩余课时数")
    private Long remainingClassNum;

    @Schema(description = "是否在读")
    private String isStudying;

    @Schema(description = "是否在读名称")
    private String isStudyingName;

    @Schema(description = "在读阶段")
    private String studyPeriod;

}
