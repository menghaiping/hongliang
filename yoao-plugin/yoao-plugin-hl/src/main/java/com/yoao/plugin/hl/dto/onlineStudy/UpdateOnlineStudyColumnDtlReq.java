package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * <p>
 * 积分产品条件查询线上课程code
 * </p>
 *
 * @author myk
 * @since 2021-05-17
 */

@EqualsAndHashCode(callSuper = true)
@Schema(description = "线上课程更新子集消息参数")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOnlineStudyColumnDtlReq extends BaseRequest {

    @Schema(description = "子集信息集合")
    private List<AddOnlineStudyColumnDtlReq> onlineStudyColumnDtls;
    @Schema(description = "线上课程code")
    private String code;
    @Schema(description = "课程名称")
    private String name;
    @Schema(description = "原价")
    private Integer unitPrice;
    @Schema(description = "变更前数量")
    private Integer changeBeforeSize;
    @Schema(description = "主图")
    private String imgMain;
    @Schema(description = "上架状态")
    private String onlineSetType;
}
