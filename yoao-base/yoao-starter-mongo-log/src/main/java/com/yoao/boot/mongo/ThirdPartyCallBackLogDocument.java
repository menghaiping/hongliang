package com.yoao.boot.mongo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;

/**
 * @author cc
 * @description: 第三方消息记录日志
 * @date 2026/1/13 13:33
 */
@Data
//@Document("third_party_call_back_log")
@Schema(name = "第三方消息记录日志", description = "第三方消息记录日志(mongo)")
public class ThirdPartyCallBackLogDocument {
    @Id
    private String id;
    @Schema(description = "签名")
    private String signature;
    @Schema(description = "时间戳")
    private String timestamp;
    @Schema(description = "随机数")
    private String nonce;
    @Schema(description = "随机字符串")
    private String echostr;
    @Schema(description = "用户openid")
    private String openid;
    @Schema(description = "加密方式")
    private String encType;
    @Schema(description = "消息签名")
    private String msgSignature;
    @Schema(description = "请求内容")
    private String requestBody;
    @Schema(description = "请求方式")
    private String requestMethod;
    @Schema(description = "删除标记；0是未删除，1是删除")
    private Integer isDelete;
    @Schema(description = "创建人")
    private Long createBy;
    @Schema(description = "最后操作人")
    private Long updateBy;
    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;
    @Schema(description = "修改时间")
    private LocalDateTime gmtModified;
    @Schema(description = "解密内容")
    private String encryptBody;

}
