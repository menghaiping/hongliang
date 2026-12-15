package com.yoao.boot.plugin;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "插件分页查询请求")
public class PluginPageRequest extends PageRequest {

    @Schema(description = "插件 ID")
    private String id;

    @Schema(description = "插件名称")
    private String name;
}