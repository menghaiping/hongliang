package com.yoao.plugin.hl.vo.title;
import com.yoao.plugin.hl.dto.title.req.TitleStemAndAnalysisInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-22 17:51
 **/
@Schema(description = "查看问卷答卷数据")
@Data
public class VoteCustomerInfo {
    @Schema(description = "客户答案")
    private List<String> customerAnswer;
    @Schema(description = "题干名称")
    private TitleStemAndAnalysisInfo titleStemName;
}
