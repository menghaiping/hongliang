package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/20 13:51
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
 * @create: 2024-09-20 13:51
 **/
@Schema(description = "问题跟踪列表导出(客户维度) 请求参数")
@Data
public class ExportQuestionTrackingCustomerDimensionality implements Serializable {
    private static final long serialVersionUID = 5362293632189535017L;
    @ExcelProperty(value = "问题跟踪编码")
    @Schema(description = "问题跟踪编码")
    private String questionTrackingCode;

    @ExcelProperty(value = "问题数量")
    @Schema(description = "问题数量")
    private Integer questionNum;

    @ExcelProperty(value = "已解决数量")
    @Schema(description = "解决数量")
    private Integer solveQuestionNum;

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

    @ExcelProperty(value = "完善信息")
    @Schema(description = "完善信息")
    private String remark;

    @ExcelProperty(value = "分享人")
    @Schema(description = "分享人")
    private String shareName;

    @ExcelProperty(value = "状态")
    @Schema(description = "状态")
    private String status;

    @ExcelProperty(value = "提交时间")
    @Schema(description = "提交时间")
    private String submitTime;

    @ExcelProperty(value = "最近修改时间")
    @Schema(description = "修改时间")
    private String gmtModified;
}
