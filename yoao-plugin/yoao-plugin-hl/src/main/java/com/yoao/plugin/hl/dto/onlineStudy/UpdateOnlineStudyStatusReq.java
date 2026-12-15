package com.yoao.plugin.hl.dto.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * <p>
 * 线上课程状态更改
 * </p>
 *
 * @author xl
 * @since 2020-09-14
 */
@Getter
@Setter
@ToString
@Tag(name = "线上课程状态更改")
public class UpdateOnlineStudyStatusReq implements Serializable {

    private static final long serialVersionUID = 2L;

    private Long id;

    @Schema(description = "字典状态草稿、上架、下架 父code:15973724500420011167510")
    private String status;

    @Schema(description = "最后操作人", hidden = true)
    private Long updateBy;

}
