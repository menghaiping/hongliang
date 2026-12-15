package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/26 9:58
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
 * @create: 2024-12-26 09:58
 **/
@Schema(description = "推荐商品返回参数")
@Data
public class RecommendProduct {
    @Schema(description = "推荐类型-字典值")
    private String recommendType;

    @Schema(description = "推荐类型名称")
    private String recommendTypeName;

    @Schema(description = "商品code")
    private String code;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "主图地址")
    private String mainImg;

    @Schema(description = "销量=总销量+初始化销量")
    private Integer soldNum;

    @Schema(description = "是否购买，父code：1596682955895228010358")
    private String isBuyNum;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "关联方式")
    private String way;
}
