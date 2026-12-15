package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/27 11:51
 */

 
import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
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
 * @create: 2024-12-27 11:51
 **/
@Schema(description = "见证")
@Data
public class RecommendWitnessDTO implements Serializable {
    private static final long serialVersionUID = 7825560741593071480L;
    @Schema(description = "推荐类型-字典值")
    private String recommendType;
    @Schema(description = "客户见证code")
    private String code;
    @Schema(description = "见证人名称")
    private String releaseUserName;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "创建时间")
    @DateTimeFormat
    private LocalDateTime releaseTime;
    @Schema(description = "内容")
    private String content;
    @Schema(description = "倍数")
    private BigDecimal multiple;
    @Schema(description = "排序")
    private Integer sort;
    @Schema(description = "见证文件")
    private List<RecommendWitnessFileDTO> recommendWitnessFileList;
}
