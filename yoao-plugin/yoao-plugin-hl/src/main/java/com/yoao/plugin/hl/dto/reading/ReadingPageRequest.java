package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "能量朗读音频表分页请求")
public class ReadingPageRequest extends PageRequest {

    @Schema(description = "朗读标题")
    private String readTitle;

    @Schema(description = "是否显示")
    private String isShow;

    @Schema(description = "发布客户用户code")
    private String customerUserCode;

    @Schema(description = "发布客户用户名字")
    private String customerUserName;

    @Schema(description = "创建时间开始")
    private Long createTimeStartTimeStamp;

    @Schema(description = "创建时间结束")
    private Long createTimeEndTimeStamp;

    @Schema(description = "创建时间开始", hidden = true)
    private LocalDateTime createTimeStart;

    @Schema(description = "创建时间结束", hidden = true)
    private LocalDateTime createTimeEnd;

    @Schema(description = "审核状态 父code：17881542960310001469758")
    private String reviewStatus;

}
