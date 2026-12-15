package com.yoao.plugin.hl.dto.enrollment;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 培训机构列表页查询请求
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "培训机构列表页查询请求")
public class GetTrainingBrandPageReq extends PageRequest {

    @Schema(description = "关键词，匹配机构名与工商主体")
    private String keyword;

    @Schema(description = "开课地区，传单个城市（如「郑州」），精确匹配该机构的地区之一")
    private String region;

    @Schema(description = "开设科目，传单个原子科目名（如「高等数学」）")
    private String course;

    @Schema(description = "排序：default（站内排序，默认）/ name（名称）/ years（收录年数倒序）")
    private String sortBy;
}
