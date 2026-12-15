package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/25 18:00
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-04-25 18:00
 **/
@Schema(description = "获取客户答案数据返回参数")
@Data
public class GetCustomerAnswerPaperBaseInfo {
    @Schema(description = "题目模版")
    private String titleTemplateUrl;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "公司名称")
    private String companyName;
    @Schema(description = "公司规模")
    private String companySize;
    @Schema(description = "公司所属行业名称")
    private String industryName;
    @Schema(description = "组号")
    private String groupNo;
    @Schema(description = "题目信息")
    private List<CustomerTitleInfo> titleInfoList;
}
