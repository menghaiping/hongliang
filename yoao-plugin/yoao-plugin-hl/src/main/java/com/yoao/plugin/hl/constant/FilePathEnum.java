package com.yoao.plugin.hl.constant;

/**
 * 文件上传目录定义（对象存储 key 前缀）。
 * <p>
 * 与 zhenghe-bmp 的 FilePathEnum 保持一致，上传时 key = path + yyyyMMdd + "/" + 雪花ID + 后缀。
 *
 * @author tdd
 */
public enum FilePathEnum {

    /**
     * 公用富文本地址
     */
    RICH_TEXT("public/rich/", "rich"),

    /**
     * 公用图片地址
     */
    PIC("public/pic/", "pic"),

    /**
     * 公用二维码地址
     */
    QRCODE("public/qrcode/", "qrcode"),

    /**
     * 会员卡二维码
     */
    CARD_QRCODE("card/qrcode/", "card_qrcode"),

    /**
     * 讲师&讲师机构
     */
    LECTURER("lecturer/", "lecturer"),

    /**
     * 客户头像
     */
    CONSUMER_HEAD("consumer/head/", "consumer_head"),

    /**
     * 线上课程附件
     */
    STUDY_ATTACHMENT("study/attachment/", "study_attachment"),

    /**
     * 线上课程音视频
     */
    STUDY_VIDEO("study/video/", "study_video"),

    /**
     * 线下课程
     */
    COURSE("course/", "course"),

    /**
     * 合同
     */
    CONTRACT("contract/", "contract"),

    /**
     * 钱包
     */
    WALLET("wallet/", "wallet"),

    /**
     * 商户
     */
    MERCHANT("merchant/", "merchant"),

    /**
     * 供应商
     */
    VENDOR("vendor/", "vendor"),

    /**
     * 发现-能量朗读
     */
    SNS_ENERGY("sns/energy/", "sns_energy"),

    /**
     * 动态
     */
    DYNAMIC("dynamic/", "dynamic"),

    /**
     * PC端头像，五行系统，商户系统等
     */
    PC_HEAD("pc/head/", "pc_head"),

    /**
     * 人脸
     */
    FACE("public/face/", "face");

    private final String path;

    private final String code;

    FilePathEnum(String path, String code) {
        this.path = path;
        this.code = code;
    }

    public String getPath() {
        return path;
    }

    public String getCode() {
        return code;
    }

    public static String getPathByCode(String code) {
        if (code == null) {
            return null;
        }
        for (FilePathEnum item : FilePathEnum.values()) {
            if (code.equals(item.code)) {
                return item.path;
            }
        }
        return null;
    }
}
