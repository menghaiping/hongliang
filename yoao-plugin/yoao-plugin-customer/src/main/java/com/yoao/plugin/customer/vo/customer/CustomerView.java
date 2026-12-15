package com.yoao.plugin.customer.vo.customer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "客户视图")
public class CustomerView {

    @Schema(description = "客户ID", example = "1")
    private Long id;

    @Schema(description = "客户编码", example = "S0000001")
    private String code;

    @Schema(description = "头像", example = "https://img.alicdn.com/tfs/TB1.X5qhkSWBuoni1zjXXXfKVXa-200-200.png")
    private String headImg;

    @Schema(description = "姓名", example = "张三")
    private String name;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "来源类型", example = "423423")
    private String sourceType;

    @Schema(description = "来源类型名称", example = "后台录入")
    private String sourceTypeName;

    @Schema(description = "校区编号", example = "ORG001")
    private String campusCode;

    @Schema(description = "校区名称", example = "武汉校区")
    private String campusName;

    @Schema(description = "昵称", example = "小明")
    private String nickname;


}
