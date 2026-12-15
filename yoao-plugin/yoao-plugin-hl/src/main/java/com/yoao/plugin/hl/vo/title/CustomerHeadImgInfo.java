package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/15 16:30
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-10-15 16:30
 **/
@Data
public class CustomerHeadImgInfo {
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "头像")
    private String headImg;
}
