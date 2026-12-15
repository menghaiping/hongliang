package com.yoao.plugin.hl.vo.title;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Schema(description = "添加关联信息 返回参数")
@Data
public class QuestionBankShareResp implements Serializable {

    private static final long serialVersionUID = 4859788888359976724L;
    @Schema(description = "标题")
    private String title;

    @Schema(description = "作业名称")
    private String paperName;

    @Schema(description = "课期名称")
    private String lessonName;

    @Schema(description = "封面图")
    private String img;

    @Schema(description = "讲师姓名")
    private String lecturerName;

    @Schema(description = "主讲老师头像")
    private String mainLecturerHead;

}
