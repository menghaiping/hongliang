package com.yoao.plugin.hl.vo.title;

import com.yoao.plugin.hl.dto.title.req.MaterialInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-25 08:45
 **/
@Schema(description = "提交投票结果返回参数")
@Data
public class VoteOptionInfo {
    @Schema(description = "选项")
    private String option;
    @Schema(description = "投票数")
    private Integer voteNum;
    @Schema(description = "投票率")
    private Integer votePercentage;
    @Schema(description = "客户头像")
    private List<String> customerHeadImg;
    @Schema(description = "选项素材")
    private List<MaterialInfo> optionMaterial;
    @Schema(description = "选项排序")
    private Integer optionSort;
    @Schema(description = "选项code")
    private String optionCode;
    @Schema(description = "关联题目编码")
    private String relevanceTitleCode;
    @Schema(description = "是否直接结束")
    private String isEnd;
}
