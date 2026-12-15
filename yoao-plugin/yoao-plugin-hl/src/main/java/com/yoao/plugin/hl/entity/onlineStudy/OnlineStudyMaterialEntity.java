package com.yoao.plugin.hl.entity.onlineStudy;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 课程图片
 * </p>
 *
 * @author myk
 * @since 2020-09-14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("t_online_study_material")
@Tag(name = "OnlineStudyMaterialDO对象", description = "课程图片")
public class OnlineStudyMaterialEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "字典表-课程图片资源类型")
    @TableField(value = "material_biz_type")
    private String materialBizType;

    @Schema(description = "文件地址")
    @TableField(value = "file_path")
    private String filePath;

    @Schema(description = "课程编码")
    @TableField(value = "online_study_code")
    private String onlineStudyCode;

    @Schema(description = "文件类型图片、视频")
    @TableField(value = "file_type")
    private String fileType;

    @Schema(description = "序号")
    @TableField(value = "sort_no")
    private Integer sortNo;

}
