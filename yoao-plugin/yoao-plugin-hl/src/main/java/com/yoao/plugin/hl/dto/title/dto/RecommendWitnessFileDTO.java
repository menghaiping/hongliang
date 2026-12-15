package com.yoao.plugin.hl.dto.title.dto;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/27 11:23
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-12-27 11:23
 **/
@Schema(description = "见证文件")
@Data
public class RecommendWitnessFileDTO {
    @Schema(description = "课程编号")
    private String offlineCourseCode;

    @Schema(description = "见证编号")
    private String offlineCourseWitnessCode;

    @Schema(description = "见证文件地址")
    private String witnessFilePath;

    @Schema(description = "字典见证文件类型，视频、图片")
    private String witnessFileType;

    @Schema(description = "视频封面图")
    private String videoCoverImg;

    @Schema(description = "文件上传方式")
    private String witnessFileUploadType;

    @Schema(description = "视频封面图上传方式")
    private String videoCoverImgUploadType;
}
