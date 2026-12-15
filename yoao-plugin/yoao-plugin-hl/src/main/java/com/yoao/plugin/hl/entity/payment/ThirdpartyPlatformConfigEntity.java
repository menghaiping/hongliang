package com.yoao.plugin.hl.entity.payment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 *
 * </p>
 *
 * @author cc
 * @since 2023-03-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_thirdparty_platform_config")
@Tag(name = "ThirdpartyPlatformConfigEntity对象", description = "")
public class ThirdpartyPlatformConfigEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "小店编码")
    @TableField(value = "code")
    private String code;

    @Schema(description = "名称")
    @TableField(value = "name")
    private String name;

    @Schema(description = "appid")
    @TableField(value = "app_id")
    private String appId;

    @Schema(description = "secret")
    @TableField(value = "app_secret")
    private String appSecret;

    @Schema(description = "wxAppId")
    @TableField(value = "wx_app_id")
    private String wxAppId;

    @Schema(description = "wxAppPath")
    @TableField(value = "wx_app_path")
    private String wxAppPath;

    @Schema(description = "token")
    @TableField(value = "token")
    private String token;

    @Schema(description = "encodingAesKey")
    @TableField(value = "encoding_aes_key")
    private String encodingAesKey;

    @Schema(description = "跳转appid")
    @TableField(value = "link_app_id")
    private String linkAppId;


}
