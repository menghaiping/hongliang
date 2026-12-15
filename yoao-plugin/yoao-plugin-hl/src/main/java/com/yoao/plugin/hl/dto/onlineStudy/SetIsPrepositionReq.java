package com.yoao.plugin.hl.dto.onlineStudy;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/10/20 10:57
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-10-20 10:57
 **/
@Tag(name = "设置是否前置")
@Data
public class SetIsPrepositionReq extends BaseRequest {
    @Schema(description = "是否前置,父：1596682955895228010358")
    private String isPreposition;
    @Schema(description = "专栏编码")
    private String columnCode;
    @Schema(description = "置顶顺序")
    private Integer prepositionSort;
}
