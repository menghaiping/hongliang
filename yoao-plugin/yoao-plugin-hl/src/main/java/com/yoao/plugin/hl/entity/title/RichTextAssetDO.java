package com.yoao.plugin.hl.entity.title;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 富文本图片资源。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_rich_text_asset")
public class RichTextAssetDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "图片内容hash")
    @TableField(value = "file_hash")
    private String fileHash;

    @Schema(description = "对象存储key")
    @TableField(value = "object_key")
    private String objectKey;

    @Schema(description = "图片访问地址")
    @TableField(value = "url")
    private String url;

    @Schema(description = "图片类型")
    @TableField(value = "mime_type")
    private String mimeType;

    @Schema(description = "状态：TEMP临时，NORMAL正式")
    @TableField(value = "status")
    private String status;

    @Schema(description = "当前引用次数")
    @TableField(value = "ref_count")
    private Integer refCount;

    @Schema(description = "文件大小")
    @TableField(value = "file_size")
    private Long fileSize;

    @Schema(description = "最近引用时间")
    @TableField(value = "last_ref_time")
    private LocalDateTime lastRefTime;
}
