package com.yoao.plugin.hl.vo.title;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.yoao.plugin.hl.dto.title.req.TitleStemAndAnalysisInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-19 09:23
 **/
@Schema(description = "题目列表返回参数")
@Data
public class TitlePageResp implements Serializable {
    private static final long serialVersionUID = 8578443961469754983L;

    @Schema(description = "题目编码")
    private String titleCode;

    @Schema(description = "题干名称")
    private TitleStemAndAnalysisInfo titleStemInfo;

    @Schema(description = "题型")
    private String titleType;

    @Schema(description = "调用次数")
    private Long callTimes ;

    @Schema(description = "正确率")
    private Integer accuracy;

    @Schema(description = "创建时间")
    @DateTimeFormat
    private LocalDateTime gmtCreate;

    @Schema(description = "修改时间")
    @DateTimeFormat
    private LocalDateTime gmtModified;

    @Schema(description = "题目版本号")
    private String titleVersionsCode;

    @Schema(description = "填空题类型，父：117540117440718888379703")
    private String fillTitleType;

    @Schema(description = "选项信息")
    private List<TitleOptionInfo> titleOptionInfos;

    @Schema(description = "创建人编码")
    private String createBy;

    @Schema(description = "修改人编码")
    private String updateBy;

    @Schema(description = "归属分组")
    private String belongGroup;
}
