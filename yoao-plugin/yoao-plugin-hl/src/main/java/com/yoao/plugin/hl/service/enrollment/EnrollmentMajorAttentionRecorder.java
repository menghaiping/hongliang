package com.yoao.plugin.hl.service.enrollment;

import com.yoao.plugin.hl.mapper.enrollment.EnrollmentMajorAttentionDailyMapper;
import com.yoao.plugin.hl.util.EnrollmentMajorNameUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;

/**
 * <p>
 * 本科专业「查询次数」的唯一读写入口
 * </p>
 * <p>
 * 门户有 5 个页面会展示「该专业已被 N 人查询过」，历史上它们各自往
 * enrollment_major_competition_heat 里写一份计数，口径还不一致（有的只去空格、有的剥括号后缀）。
 * 现在统一收敛到这里：
 * <ul>
 *   <li>写：只写 enrollment_major_attention_daily（专业行 +1、当日汇总行 +1），一次查询两行；</li>
 *   <li>读：按招生年度或跨年度聚合，与 heat 表原本 (year, major_name) 的读口径一一对应；</li>
 *   <li>键：统一走 {@link EnrollmentMajorNameUtils#toMajorKey}，同一专业在 5 个页面落到同一行。</li>
 * </ul>
 * heat 表因此不再存本科专业级计数行，只保留人工统计口径（heat_level / applicant_count / admission_ratio）
 * 与专科级、对照级计数。
 * </p>
 *
 * @author system
 * @since 2026-11-03
 */
@Service
@Slf4j
public class EnrollmentMajorAttentionRecorder {

    @Autowired
    private EnrollmentMajorAttentionDailyMapper attentionDailyMapper;

    /**
     * 记录一次本科专业查询（异步，不阻断查询主链路；失败只记日志）
     *
     * @param dataYear  招生年度，为空或非正数时不计数
     * @param majorName 专业名称（原始，内部统一归一）
     */
    public void recordAsync(Integer dataYear, String majorName) {
        String key = EnrollmentMajorNameUtils.toMajorKey(majorName);
        if (dataYear == null || dataYear <= 0 || key.isEmpty()) {
            return;
        }
        CompletableFuture.runAsync(() -> record(dataYear, key));
    }

    /**
     * 记录一次本科专业查询（同步版；入参可为原始专业名，内部统一归一）
     *
     * @param dataYear  招生年度
     * @param majorName 专业名称
     */
    public void record(Integer dataYear, String majorName) {
        String key = EnrollmentMajorNameUtils.toMajorKey(majorName);
        if (dataYear == null || dataYear <= 0 || key.isEmpty()) {
            return;
        }
        LocalDate today = LocalDate.now();
        try {
            // 专业行：当日该专业 +1
            if (attentionDailyMapper.increaseDayAttention(today, dataYear, key) == 0) {
                attentionDailyMapper.insertDayAttentionRow(today, dataYear, key);
            }
            // 汇总行：当日查询总数 +1（页头「样本容量」）
            if (attentionDailyMapper.increaseDaySample(today, dataYear) == 0) {
                attentionDailyMapper.insertDaySampleRow(today, dataYear);
            }
        } catch (Exception e) {
            log.warn("专业关注度计数失败 year={} majorName={}: {}", dataYear, key, e.getMessage());
        }
    }

    /**
     * 读：某专业在指定招生年度的累计查询次数
     *
     * @param dataYear  招生年度
     * @param majorName 专业名称（原始，内部统一归一）
     * @return 次数，无数据或参数不全时为 0
     */
    public int getAttentionByYear(Integer dataYear, String majorName) {
        String key = EnrollmentMajorNameUtils.toMajorKey(majorName);
        if (dataYear == null || key.isEmpty()) {
            return 0;
        }
        Integer count = attentionDailyMapper.getAttentionByYear(dataYear, key);
        return count == null ? 0 : count;
    }

    /**
     * 读：某专业跨招生年度的累计查询次数（页面不分年度时用）
     *
     * @param majorName 专业名称（原始，内部统一归一）
     * @return 次数，无数据或参数为空时为 0
     */
    public int getAttentionTotal(String majorName) {
        String key = EnrollmentMajorNameUtils.toMajorKey(majorName);
        if (key.isEmpty()) {
            return 0;
        }
        Integer count = attentionDailyMapper.getAttentionAllYear(key);
        return count == null ? 0 : count;
    }
}
