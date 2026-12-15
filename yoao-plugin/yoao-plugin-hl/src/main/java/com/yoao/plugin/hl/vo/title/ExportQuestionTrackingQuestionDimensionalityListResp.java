package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/23 8:51
 */

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-09-23 08:51
 **/
@Schema(description = "问题跟踪列表导出(问题维度) 请求参数")
@Data
public class ExportQuestionTrackingQuestionDimensionalityListResp implements Serializable {
    private static final long serialVersionUID = 6779173260135710571L;
    @ExcelProperty(value = "子问题编码")
    @Schema(description = "子问题编码: 问题跟踪编码 + 子问题排序")
    private String subQuestionCode;

    @ExcelProperty(value = "子问题")
    @Schema(description = "子问题")
    private String questionName;

    @ExcelProperty(value = "子问题状态")
    @Schema(description = "子问题状态")
    private String statusName;

    @ExcelProperty(value = "子问题解决时间")
    @Schema(description = "标记时间")
    private String flagTime;

    @ExcelProperty(value = "子问题标记人")
    @Schema(description = "标记人code")
    private String flagCustomerName;

    @ExcelProperty(value = "子问题备注")
    @Schema(description = "备注")
    private String remark;

    @ExcelProperty(value = "问题跟踪编码")
    @Schema(description = "问题跟踪编码")
    private String questionTrackingCode;

    @ExcelProperty(value = "姓名")
    @Schema(description = "姓名")
    private String name;

//    @MobileEncrypt
    @ExcelProperty(value = "手机号")
    @Schema(description = "手机号")
    private String mobile;

    @ExcelProperty(value = "销售人员")
    @Schema(description = "销售人员")
    private String salesPersonnel;

    @ExcelProperty(value = "销售经理")
    @Schema(description = "销售经理")
    private String salesManager;

    @ExcelProperty(value = "客服经理")
    @Schema(description = "客服经理")
    private String serviceManager;

    @ExcelProperty(value = "关联课期")
    @Schema(description = "关联课期")
    private String relevanceOfflineLessonName;

    @ExcelProperty(value = "关联直播")
    @Schema(description = "关联直播")
    private String relevanceLiveSceneName;
}
