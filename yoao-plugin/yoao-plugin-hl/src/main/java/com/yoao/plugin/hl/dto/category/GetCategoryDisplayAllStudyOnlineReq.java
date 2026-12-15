package com.yoao.plugin.hl.dto.category;
/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/3/17 11:02
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-03-17 11:02
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "展示类目关联列表请求")
public class GetCategoryDisplayAllStudyOnlineReq extends BaseRequest {
    private static final long serialVersionUID = -6843850153940994575L;
    @Schema(description = "展示类目配置code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayConfigCode;

    @Schema(description = "展示类目code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryDisplayCode;
}