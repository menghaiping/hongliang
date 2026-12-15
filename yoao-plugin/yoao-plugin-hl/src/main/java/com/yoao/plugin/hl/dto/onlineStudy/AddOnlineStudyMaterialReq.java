package com.yoao.plugin.hl.dto.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;


/**
 * @author cc
 * @description: 新建线上课程
 * @date 2026/9/16 14:02
 */
@Getter
@Setter
@ToString
@Tag(name = "线上课程图文详情")
public class AddOnlineStudyMaterialReq implements Serializable {
    private static final long serialVersionUID = 1833648195122267695L;

    @Schema(description = "文件类型， 父：15973698577480011046306", required = true)
    private String materialBizType;

    @Schema(description = "文件地址", required = true)
    private String filePath;

    @Schema(description = "文件类型，父：115990982201608888708462")
    private String fileType;

    @Schema(description = "序号")
    private Integer sortNo;

}
