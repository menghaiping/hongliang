package com.yoao.plugin.hl.dto.advertisement;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
/**
 * @author admin
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "修改广告页抬头入参")
public class UpdateAdvertisingInfoRequest extends BaseRequest {

    @NotNull
    @Schema(description = "广告页抬头id")
    private Long id;

    @NotBlank(message = "广告位置不能为空")
    @Schema(description = "编码")
    private String code;

    @Schema(description = "广告位置")
    private String location;

    @Schema(description = "状态")
    private String status;

    @NotNull(message = "上架时间不能为空")
    @Schema(description = "上架时间")
    private Long startTimeLong;

    @NotNull(message = "下架时间不能为空")
    @Schema(description = "下架时间")
    private Long endTimeLong;

    @Schema(description = "上架时间", hidden = true)
    private LocalDateTime startTime;

    @Schema(description = "下架时间", hidden = true)
    private LocalDateTime endTime;

    @Schema(description = "广告明细")
    private List<UpdateAdvertisingDtlRequest> advertisingDtlList;
}
