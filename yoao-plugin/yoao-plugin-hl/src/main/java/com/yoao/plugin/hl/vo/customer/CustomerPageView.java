package com.yoao.plugin.hl.vo.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
@Schema(description = "学员列表视图")
public class CustomerPageView {

    @Schema(description = "学员ID")
    private Long id;

    @Schema(description = "学员编码")
    private String code;

    @Schema(description = "头像")
    private String headImg;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "手机号")
    private String phone;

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

    @Schema(description = "创建方式")
    private String sourceType;

    @Schema(description = "创建方式名称")
    private String sourceTypeName;

    @Schema(description = "创建终端")
    private String sourceTerminal;

    @Schema(description = "创建终端名称")
    private String sourceTerminalName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "归属人员名称", example = "belongEmployeeName")
    private String belongEmployeeName;

    @Schema(description = "归属人员手机号", example = "belongEmployeePhone")
    private String belongEmployeePhone;

    @Schema(description = "归属信息")
    private List<CustomerBelongView> belongList;
}
