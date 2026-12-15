package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/23 16:59
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-12-23 16:59
 **/
@Schema(description = "更新归属人编码 请求参数")
@Data
public class UpdateBelongEmployeeCodeReq extends BaseRequest {
    private static final long serialVersionUID = 5744895621613490075L;
    private String code;

    @Schema(description = "用户ID")
    private Long customerUserId;

    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "商户编号")
    private String merchantCode;

    @Schema(description = "归属业务类型编号销售、服务、共学")
    private String businessBelongCode;

    @Schema(description = "归属人员编码")
    private String belongEmployeeCode;

    @Schema(description = "归属人员名称")
    private String belongEmployeeName;

    @Schema(description = "字典锁定类型未锁定、临时锁定、永久锁定")
    private String belongLockStatus;

    @Schema(description = "锁定开始时间")
    private LocalDateTime lockStartTime;

    @Schema(description = "锁定结束时间")
    private LocalDateTime lockEndTime;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "最后操作人")
    private Long updateBy;

    @Schema(description = "大类")
    private String firstClassifyCode;

    @Schema(description = "中类")
    private String secondClassifyCode;

    @Schema(description = "小类")
    private String threeClassifyCode;

    @Schema(description = "锁定过期操作类型")
    private String lockExpireOperateType;

    @Schema(description = "锁定过期来源编码")
    private String lockExpireSourceCode;

    private int isDelete;

    private String remarks;
}
