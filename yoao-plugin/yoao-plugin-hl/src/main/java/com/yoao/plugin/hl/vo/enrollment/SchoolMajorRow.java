package com.yoao.plugin.hl.vo.enrollment;

import lombok.Data;

/**
 * <p>
 * 招生院校扁平行（专业对照筛选页的中间结果）：
 * 一行 = 某年度某专业下的一所招生院校，院校性质与城市已在 SQL 内做过字典回退
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
public class SchoolMajorRow {

    /** 本科专业国标码 */
    private String majorCode;

    /** 年度（报考年度或上一年度，用于同比） */
    private Integer year;

    /** 院校代码 */
    private String schoolCode;

    /** 院校名称 */
    private String schoolName;

    /** 院校性质：public / private / unknown */
    private String schoolType;

    /** 院校所在地 */
    private String city;
}
