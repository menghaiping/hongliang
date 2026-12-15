package com.yoao.plugin.hl.dto.customer;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "学员列表分页查询请求")
public class CustomerPageRequest extends PageRequest {

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "客户code")
    private String customerCode;

    @Schema(description = "所属校区")
    private String belongCampus;

    @Schema(description = "是否在读，父字典：")
    private String studyPeriod;

    @Schema(description = "归属人")
    private String belongEmployeeCode;

    @Schema(description = "创建方式,父字典：17841144551010001513179")
    private String sourceType;

    @Schema(description = "创建时间开始时间戳")
    private Long createTimeStartTimeStamp;

    @Schema(description = "创建时间结束时间戳")
    private Long createTimeEndTimeStamp;

    @Schema(description = "页面来源，1、我的粉丝")
    private Integer pageSource;
}
