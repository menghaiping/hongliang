package com.yoao.plugin.hl.dto.onlineStudy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * <p>
 * 修改线上课程--专栏
 * </p>
 *
 * @author xl
 * @since 2020-09-11
 */
@Getter
@Setter
@ToString
@Schema(description = "线上课程详情--专栏修改")
public class UpdateOnlineStudyColumnReq extends UpdateOnlineStudyReq {

    private static final long serialVersionUID = -6921314757010550964L;

    @Schema(description = "介绍视频")
    private String introMedia;

    @Schema(description = "介绍视频时长(秒)")
    private Long introMediaTime;

    @Schema(description = "字典免费章节类型，随机、前几章，父：116034379427248888453777")
    private String freeType;

    @Schema(description = "字典专栏类型  父：1202103301636078888097170")
    private String columnType;

    @Schema(description = "免费章节数")
    private Integer freeValue;

    @Schema(description = "关联线上课程")
    private List<AddOnlineStudyColumnDtlReq> onlineStudyColumnDtls;

}
