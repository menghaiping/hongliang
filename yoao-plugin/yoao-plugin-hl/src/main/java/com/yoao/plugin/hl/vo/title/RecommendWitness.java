package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/25 16:22
 */

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-12-25 16:22
 **/
@Schema(description = "推荐见证")
@Data
public class RecommendWitness {
    @Schema(description = "见证编码")
    private String code;
    @Schema(description = "推荐类型-字典值")
    private String recommendType;
    @Schema(description = "推荐类型名称")
    private String recommendTypeName;
    @Schema(description = "见证人头像")
    private String releaseUserHeader;
    @Schema(description = "见证人名称")
    private String releaseUserName;
    @Schema(description = "客户最高课程等级名称")
    private String customerCourseLevelName;
    @Schema(description = "创建时间")
    @DateTimeFormat
    private LocalDateTime gmtCreate;
    @Schema(description = "内容")
    private String content;
    @Schema(description = "倍数")
    private BigDecimal multiple;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "课程角标")
    private String icon;
    @Schema(description = "客户见证图片")
    private List<String> imgList;
    @Schema(description = "视频")
    private String video;
    @Schema(description = "视频封面")
    private String videoCoverImg;

    @Schema(description = "关联方式")
    private String way;
}
