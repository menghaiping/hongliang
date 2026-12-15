package com.yoao.plugin.customer.dto.customer;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户分页查询请求")
public class CustomerPageRequest extends PageRequest {

    @Schema(description = "姓名", example = "张三")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "性别字典值", example = "male")
    private String gender;

    @Schema(description = "学历字典值", example = "bachelor")
    private String education;

    @Schema(description = "所属校区")
    private String belongCampus;

    @Schema(description = "是否有手机号过滤", example = "true")
    private Boolean hasPhone;

    @Schema(description = "是否有订阅过滤", example = "true")
    private Boolean hasSubscription;

    @Schema(description = "我的粉丝", example = "true")
    private Boolean notHasPhone;
}
