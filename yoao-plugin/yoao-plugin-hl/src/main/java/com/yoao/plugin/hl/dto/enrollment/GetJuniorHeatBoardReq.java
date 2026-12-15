package com.yoao.plugin.hl.dto.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 专科专业竞争热度看板查询请求（门户页面：一个专科专业 + 时间窗）
 * </p>
 * <p>
 * 对应参考站「河南专升本专业竞争热度查询」：输入专科专业名、选最近 1 周 / 1 月 / 3 月，
 * 下方两张图（对照专业关注热度、对照专业招生计划）由同一次请求返回。
 * </p>
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@Schema(description = "专科专业竞争热度看板查询请求")
public class GetJuniorHeatBoardReq {

    @Schema(description = "专科专业名称，如「计算机应用技术」；精确匹配对照表里的专科专业名")
    private String juniorName;

    @Schema(description = "热度时间窗：week（最近1周，默认）/ month（最近1月）/ quarter（最近3月）")
    private String range;

    @Schema(description = "招生计划年度，不传取计划表最新年度（当前为 2026）")
    private Integer planYear;
}
