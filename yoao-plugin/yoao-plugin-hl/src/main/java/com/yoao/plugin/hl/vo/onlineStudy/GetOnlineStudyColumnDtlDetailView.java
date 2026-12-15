package com.yoao.plugin.hl.vo.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 *
 * </p >
 *
 * @author zjl
 * @since 2021/08/06 15:41
 */
@Data
@Schema(description = "专栏列表DTO")
public class GetOnlineStudyColumnDtlDetailView implements Serializable {
    private static final long serialVersionUID = 102630189207449443L;

    @Schema(description = "线上课程编号")
    private String onlineStudyCode;

    @Schema(description = "课程名称")
    private String title;

    @Schema(description = "课程类型")
    private String studyType;

    @Schema(description = "课程价格")
    private Integer unitPrice;

}
