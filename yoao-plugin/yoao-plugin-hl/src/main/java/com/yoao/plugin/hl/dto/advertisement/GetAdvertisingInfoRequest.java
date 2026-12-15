package com.yoao.plugin.hl.dto.advertisement;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * @author admin
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "查询广告页抬头入参")
public class GetAdvertisingInfoRequest extends PageRequest {

    @Schema(description = "广告标题")
    private String name;

    @Schema(description = "广告位置")
    private String location;

    @Schema(description = "状态")
    private String status;
}
