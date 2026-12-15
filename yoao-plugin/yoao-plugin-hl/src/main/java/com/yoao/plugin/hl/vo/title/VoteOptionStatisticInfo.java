package com.yoao.plugin.hl.vo.title;

import com.yoao.plugin.hl.dto.title.req.MaterialInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-01 09:26
 **/
@Schema(description = "问卷问题统计返回参数")
@Data
public class VoteOptionStatisticInfo {
    @Schema(description = "选项")
    private String option;
    @Schema(description = "选项素材")
    private List<MaterialInfo> optionMaterial;
    @Schema(description = "投票数")
    private Integer voteNum;
    @Schema(description = "投票率")
    private Integer votePercentage;
}
