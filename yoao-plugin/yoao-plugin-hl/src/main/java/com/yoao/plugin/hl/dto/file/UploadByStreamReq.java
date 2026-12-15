package com.yoao.plugin.hl.dto.file;

import com.yoao.boot.common.BaseRequest;
import com.yoao.plugin.hl.constant.FilePathEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文件流上传请求参数。
 *
 * @author tdd
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "文件流上传请求参数")
public class UploadByStreamReq extends BaseRequest {

    private static final long serialVersionUID = 1L;

    @Schema(description = "匹配文件目录CODE，RICH_TEXT(公用富文本),PIC(公用图片),QRCODE(公用二维码),CARD_QRCODE(会员卡二维码),"
            + "LECTURER(讲师&讲师机构),CONSUMER_HEAD(客户头像),STUDY_ATTACHMENT(线上课程附件),STUDY_VIDEO(线上课程音视频),"
            + "COURSE(线下课程),CONTRACT(合同),WALLET(钱包),MERCHANT(商户),VENDOR(供应商),SNS_ENERGY(发现-能量朗读),"
            + "DYNAMIC(动态),PC_HEAD(PC端头像),FACE(人脸)", requiredMode = Schema.RequiredMode.REQUIRED, example = "PIC")
    private FilePathEnum fileCode;

    @Schema(description = "是否需要logo（当前逻辑已不再根据此字段加水印，仅保留兼容）")
    private String isAddLogo;
}
