package com.yoao.plugin.system.dto;

import com.yoao.boot.common.PageRequest;
import com.yoao.boot.validation.FlagValue;
import com.yoao.boot.validation.IdValue;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "User page request")
public class UserPageRequest extends PageRequest {

    @IdValue
    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "code", example = "admin")
    private String code;

    @Schema(description = "Account", example = "admin")
    private String account;

    @Schema(description = "Username", example = "admin")
    private String username;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "用户类型")
    private String userType;

    @IdValue
    @Schema(description = "Organization ID", example = "1")
    private Long orgId;

    @IdValue
    @Schema(description = "身份/角色ID", example = "1")
    private Long roleId;

    @Schema(description = "是否包含下级组织", example = "false")
    private Boolean includeChildren;

    @FlagValue
    @Schema(description = "Status", example = "1")
    private Integer status;

    @Schema(description = "创建时间开始时间戳")
    private Long createTimeStartTimeStamp;

    @Schema(description = "创建时间结束时间戳")
    private Long createTimeEndTimeStamp;

    @Schema(hidden = true)
    private LocalDateTime createTimeStart;

    @Schema(hidden = true)
    private LocalDateTime createTimeEnd;

    @Schema(description = "是否按组织查", example = "false")
    private Boolean isLimitOrg;

    @Schema(description = "组织机构ID集合", example = "1")
    private List<Long> orgIdList;

    @Schema(description = "组织机构编码", example = "org_001")
    private String orgCode;
}
