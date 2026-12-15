package com.yoao.plugin.hl.vo.onlineStudy;


import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <p>
 * 线上课程-课程资源
 * </p>
 *
 * @author xl
 * @since 2020-09-15
 */
@Getter
@Setter
@ToString
@Tag(name = "线上课程 -课程资源")
public class GetOnlineStudyMaterialView extends BaseVO {
    private static final long serialVersionUID = 5357513938009983220L;

    @Schema(description = "字典表，父：15973698577480011046306")
    private String materialBizType;

    @Schema(description = "文件类型字典name")
    private String materialBizTypeName;

    @Schema(description = "文件地址")
    private String filePath;

    @Schema(description = "课程编码")
    private String onlineStudyCode;

    @Schema(description = "文件类型图片、视频，父code:115990981956848888665862")
    private String fileType;

    @Schema(description = "序号")
    private Integer sortNo;
}
