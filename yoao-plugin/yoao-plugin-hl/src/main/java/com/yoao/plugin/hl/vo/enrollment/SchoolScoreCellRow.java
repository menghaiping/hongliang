package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 院校录取分数矩阵的扁平中间行（SQL 直出，Service 负责 pivot）
 * </p>
 * <p>
 * 录取分数查询与招生计划存在性查询共用本结构：
 * 前者 minScore 有值，后者 minScore 恒为 null，只用来证明「该年该院校该计划类型招过生」。
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
@Schema(description = "院校录取分数扁平中间行")
public class SchoolScoreCellRow {

    @Schema(description = "院校代码")
    private String schoolCode;

    @Schema(description = "院校名称（已按院校字典补全）")
    private String schoolName;

    @Schema(description = "院校类别（公办/民办，已按院校字典补空值）")
    private String schoolType;

    @Schema(description = "计划类型：normal/veteran/poverty")
    private String planType;

    @Schema(description = "年份")
    private Integer year;

    @Schema(description = "录取最低分")
    private Integer minScore;
}
