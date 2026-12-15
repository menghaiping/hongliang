package com.yoao.plugin.hl.vo.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 招生院校与专业查询 - 门户页统计
 * </p>
 * <p>
 * 对应参考站页面上的两处聚合展示：标题里的「YYYY年」（year）、
 * 列表尾部的「院校合计数量：公办 X 所，民办 Y 所，共 Z 所」，
 * 以及查询框下方的「该专业已经被 N 人次查询过」（attentionCount）。
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
@Schema(description = "招生院校与专业查询-门户页统计")
public class GetEnrollmentSchoolMajorStatResp {

    @Schema(description = "实际取数的招生年度；请求未传 year 时返回库内最新年度，前端标题直接用它的值")
    private Integer year;

    @Schema(description = "公办院校数（所）")
    private Integer publicSchoolCount;

    @Schema(description = "民办院校数（所）")
    private Integer privateSchoolCount;

    @Schema(description = "办学性质缺失的院校数（所），计入 totalSchoolCount 但不计入公办/民办")
    private Integer unknownSchoolCount;

    @Schema(description = "院校合计数量（所），= 公办 + 民办 + 未知")
    private Integer totalSchoolCount;

    @Schema(description = "招生专业数（个），按专业名称去重")
    private Integer majorCount;

    @Schema(description = "该查询的累计被查询人次（按年度分别计数，无时间窗）")
    private Integer attentionCount;
}
