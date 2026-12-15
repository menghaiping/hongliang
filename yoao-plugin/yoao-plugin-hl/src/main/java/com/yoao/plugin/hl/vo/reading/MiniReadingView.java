package com.yoao.plugin.hl.vo.reading;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @ClassName MiniReadingView
 * @Author CYS
 * @Date 2026/7/21 13:27
 * @Description
 **/
@Data
@Schema(description = "小程序朗读音频视图")
public class MiniReadingView {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "编号", example = "code")
    private String code;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "朗读文件类型", example = "readFileType")
    private String readFileType;

    @Schema(description = "朗读文件地址", example = "readFilePath")
    private String readFilePath;

    @Schema(description = "音频文件时长(秒)")
    private Integer audioTime;

    @Schema(description = "朗读标题", example = "readTitle")
    private String readTitle;

    @Schema(description = "朗读稿件编码", example = "manuscriptCode")
    private String manuscriptCode;

    @Schema(description = "朗读稿件title", example = "manuscriptTitle")
    private String manuscriptTitle;

    @Schema(description = "朗读稿件内容", example = "manuscriptContent")
    private String manuscriptContent;

    @Schema(description = "总查看量")
    private Long totalViewNum;

    @Schema(description = "发布客户用户id")
    private Long customerUserId;

    @Schema(description = "发布客户用户code", example = "customerUserCode")
    private String customerUserCode;

    @Schema(description = "发布客户用户头像")
    private String customerUserHeadImg;

    @Schema(description = "发布客户用户名")
    private String customerUserName;

    @Schema(description = "朗读文件封面图")
    private String readFileCoverImg;

    @Schema(description = "审核状态")
    private String reviewStatus;

    @Schema(description = "审核说明")
    private String reviewReason;

}
