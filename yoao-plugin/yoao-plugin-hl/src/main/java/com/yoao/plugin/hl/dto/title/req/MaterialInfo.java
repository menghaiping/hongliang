package com.yoao.plugin.hl.dto.title.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-03-18 13:27
 **/
@Schema(description = "选项信息请求参数")
@Data
public class MaterialInfo {
    @Schema(description = "素材类型 父：115990981956848888665862")
    private String materialType;

    @Schema(description = "素材地址")
    private String materialPath;

    @Schema(description = "排序")
    private Long materialSort;

    @Schema(description = "视频封面图")
    private String videoCoverImg;

    @Schema(description = "封面图类型 父：116353172288348888662458")
    private String coverType;

    @Schema(description = "视频上传方式,父字典：116779855192598888931630")
    private String fileUploadType;

    @Schema(description = "音视频时长(秒)")
    private Long mediaTime;

    @Schema(description = "素材名称")
    private String materialName;
}
