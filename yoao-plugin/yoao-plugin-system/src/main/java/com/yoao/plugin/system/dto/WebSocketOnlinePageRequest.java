package com.yoao.plugin.system.dto;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "在线会话分页查询请求")
public class WebSocketOnlinePageRequest extends PageRequest {
}
