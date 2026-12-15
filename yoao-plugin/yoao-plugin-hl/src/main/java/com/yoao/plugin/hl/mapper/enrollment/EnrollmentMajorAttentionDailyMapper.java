package com.yoao.plugin.hl.mapper.enrollment;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentMajorAttentionDailyEntity;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

/**
 * <p>
 * 专业关注热度日采样 Mapper 接口
 * </p>
 * <p>
 * 表无 (stat_date, data_year, major_name) 唯一约束（与 heat 表同样的历史原因：
 * 目标库只给主键建唯一索引），因此计数一律用「先 UPDATE、影响 0 行再 INSERT」两步写法。
 * </p>
 *
 * @author system
 * @since 2026-11-03
 */
public interface EnrollmentMajorAttentionDailyMapper extends YoaoBaseMapper<EnrollmentMajorAttentionDailyEntity> {

    /**
     * 当日该专业的查询次数 +1
     *
     * @param statDate  采样日期
     * @param dataYear  招生年度
     * @param majorName 归一后的本科专业名称
     * @return 被更新的行数（0 表示该行还不存在，调用方接着走 {@link #insertDayAttentionRow}）
     */
    int increaseDayAttention(@Param("statDate") LocalDate statDate,
                            @Param("dataYear") Integer dataYear,
                            @Param("majorName") String majorName);

    /**
     * 初始化一条专业行（attention_count 从 1 开始）
     *
     * @param statDate  采样日期
     * @param dataYear  招生年度
     * @param majorName 归一后的本科专业名称
     * @return 插入行数
     */
    int insertDayAttentionRow(@Param("statDate") LocalDate statDate,
                             @Param("dataYear") Integer dataYear,
                             @Param("majorName") String majorName);

    /**
     * 当日查询总次数 +1（汇总行）
     *
     * @param statDate 采样日期
     * @param dataYear 招生年度
     * @return 被更新的行数（0 表示当天还没有汇总行，调用方接着走 {@link #insertDaySampleRow}）
     */
    int increaseDaySample(@Param("statDate") LocalDate statDate,
                         @Param("dataYear") Integer dataYear);

    /**
     * 初始化当天汇总行（sample_total 从 1 开始）
     *
     * @param statDate 采样日期
     * @param dataYear 招生年度
     * @return 插入行数
     */
    int insertDaySampleRow(@Param("statDate") LocalDate statDate,
                          @Param("dataYear") Integer dataYear);

    /**
     * 查询某专业在指定招生年度的累计查询次数（原 heat 表本科专业级 attention_count 的口径）
     *
     * @param dataYear  招生年度
     * @param majorName 归一后的本科专业名称
     * @return 次数，无记录时为 0
     */
    Integer getAttentionByYear(@Param("dataYear") Integer dataYear,
                              @Param("majorName") String majorName);

    /**
     * 查询某专业跨招生年度的累计查询次数（门户页「该专业已被 N 人次查询过」用）
     *
     * @param majorName 归一后的本科专业名称
     * @return 次数，无记录时为 0
     */
    Integer getAttentionAllYear(@Param("majorName") String majorName);
}
