package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportError;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentSchoolAdmissionScoreImportRow;
import com.yoao.plugin.hl.dto.enrollment.GetSchoolAdmissionScorePageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentSchoolAdmissionScoreEntity;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentScoreLineEntity;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentSchoolAdmissionScoreMapper;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentScoreLineMapper;
import com.yoao.plugin.hl.util.EnrollmentMajorNameUtils;
import com.yoao.plugin.hl.vo.enrollment.GetSchoolAdmissionScorePageResp;
import com.yoao.plugin.hl.vo.enrollment.GetSchoolScoreMatrixResp;
import com.yoao.plugin.hl.vo.enrollment.SchoolScoreCellRow;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * <p>
 * 院校录取分数 Service 实现类
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Service
@Slf4j
public class EnrollmentSchoolAdmissionScoreServiceImpl extends ServiceImpl<EnrollmentSchoolAdmissionScoreMapper, EnrollmentSchoolAdmissionScoreEntity> implements IEnrollmentSchoolAdmissionScoreService {

    /**
     * 计划类型名称：与 Redis 无关的固定字典，顺序即页面展示顺序
     */
    private static final Map<String, String> PLAN_TYPE_NAMES = new LinkedHashMap<>();

    static {
        PLAN_TYPE_NAMES.put("normal", "普通计划");
        PLAN_TYPE_NAMES.put("veteran", "退役士兵");
        PLAN_TYPE_NAMES.put("poverty", "建档立卡");
    }

    /**
     * 页面只有「普通计划」「建档立卡」两个复选框，退役士兵默认不勾（参考站就是这样）
     */
    private static final List<String> DEFAULT_PLAN_TYPES = Arrays.asList("normal", "poverty");

    /**
     * 矩阵默认展示年数：参考站是 2022-2026 共 5 列
     */
    private static final int DEFAULT_YEAR_SPAN = 5;

    /**
     * 省控线别名括注：「计算机科学与技术（含计算机应用工程）」里那一段
     */
    private static final Pattern ALIAS_SUFFIX = Pattern.compile("[（(]\\s*含\\s*([^）)]*)[）)]");

    /**
     * 计划类型后缀：与 Mapper 里 admissionBaseName 同口径（退役/退伍、建档/立卡及其错字变体）
     */
    private static final Pattern PLAN_TYPE_SUFFIX = Pattern.compile("[（(][^）)]*(退役|退伍|建档|立卡)[^）)]*[）)]");

    /**
     * 学制后缀：「（3年制）」「（三年学制）」等，学制不属于专业名
     */
    private static final Pattern DURATION_SUFFIX = Pattern.compile("[（(]\\s*[0-9一二三四五六七八九十]+\\s*年(制|学制)[）)]");

    @Autowired
    private EnrollmentMajorAttentionRecorder attentionRecorder;

    @Autowired
    private EnrollmentScoreLineMapper scoreLineMapper;

    @Autowired
    private EnrollmentExcelImportService excelImportService;

    /**
     * 分页查询院校录取分数列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    @Override
    public IPage<GetSchoolAdmissionScorePageResp> getSchoolAdmissionScorePage(GetSchoolAdmissionScorePageReq req) {
        IPage<EnrollmentSchoolAdmissionScoreEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = buildQueryParams(req);

        IPage<EnrollmentSchoolAdmissionScoreEntity> result = baseMapper.getSchoolAdmissionScorePage(page, params);

        if (CollectionUtils.isNotEmpty(result.getRecords())) {
            return result.convert(e -> CopierCopyUtils.convertTo(e, GetSchoolAdmissionScorePageResp.class));
        }
        return result.convert(e -> CopierCopyUtils.convertTo(e, GetSchoolAdmissionScorePageResp.class));
    }

    /**
     * 查询专业的历年录取分数（用于折线图）
     *
     * @param majorCode 专业代码
     * @param schoolCode 院校代码
     * @return 历年录取分数列表
     */
    @Override
    public List<EnrollmentSchoolAdmissionScoreEntity> getScoreHistoryByMajorAndSchool(String majorCode, String schoolCode) {
        return baseMapper.getScoreHistoryByMajorAndSchool(majorCode, schoolCode);
    }

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @param baseName  是否只返回基名（剥掉「（建档立卡）」等计划类型后缀，与矩阵查询同口径）
     * @return 专业名称列表
     */
    @Override
    public List<String> getMajorNameList(String majorName, Boolean baseName) {
        return Boolean.TRUE.equals(baseName)
                ? baseMapper.getScoreBaseNameList(majorName)
                : baseMapper.getMajorNameList(majorName);
    }

    /**
     * 查询院校名称列表（用于自动补全）
     *
     * @param schoolName 院校名称
     * @return 院校名称列表
     */
    @Override
    public List<String> getSchoolNameList(String schoolName) {
        return baseMapper.getSchoolNameList(schoolName);
    }

    /**
     * 查询专业的录取分数统计
     *
     * @param req 查询请求
     * @return 统计结果
     */
    @Override
    public Map<String, Object> getMajorScoreStatistics(GetSchoolAdmissionScorePageReq req) {
        Map<String, Object> params = buildQueryParams(req);
        return baseMapper.getMajorScoreStatistics(params);
    }

    /**
     * 门户页「院校录取分数线查询」：一次返回整张矩阵。
     * <p>
     * 页面是「院校 × 年度」交叉表，行为「院校 × 计划类型」，列为年度，单元格三态：
     * 分数 / 未公布（🕐） / 未招生（—）。实现要点：
     * 1) 专业名先归一为基名，再用省控线里的「（含XXX）」别名扩充目标名称集合
     * （计算机科学与技术 → 也包含 计算机应用工程，与参考站底部提示一致）；
     * 2) 分数来自 enrollment_school_admission_score，同一年同校同类型取 MIN(最低分)，保证一年一格；
     * 3) 「未公布」靠招生计划表补：计划表有记录、录取表没分数 → NOT_PUBLISHED；两边都没 → NOT_ENROLLED；
     * 4) 年度区间默认以三表最大年度为锚点往回 5 年，不写死，数据补齐后自动滚动。
     *
     * @param majorName 专业名称（支持完整名/基名/不完整关键词）
     * @param startYear 起始年度，为空时按 endYear 往前推 5 年
     * @param endYear   结束年度，为空时取三表最大年度
     * @param planTypes 参与合并的计划类型，为空时默认 normal+poverty
     * @return 矩阵响应
     */
    @Override
    public GetSchoolScoreMatrixResp getSchoolScoreMatrix(String majorName, Integer startYear, Integer endYear,
                                                        List<String> planTypes) {
        GetSchoolScoreMatrixResp resp = new GetSchoolScoreMatrixResp();
        resp.setRows(new ArrayList<>());
        resp.setControlLines(new ArrayList<>());
        resp.setMatchedMajorNames(new ArrayList<>());
        resp.setEmptyYears(new ArrayList<>());

        List<String> targetPlanTypes = normalizePlanTypes(planTypes);
        resp.setPlanTypes(targetPlanTypes);
        resp.setPlanTypeOptions(buildPlanTypeOptions(targetPlanTypes));

        String keyword = toBaseName(majorName);
        if (keyword.isEmpty()) {
            resp.setHeat(0);
            return resp;
        }

        // 1. 目标专业名集合：以省控线的「（含XXX）」别名为准，省控线查不到再用录取分数表兜底
        List<EnrollmentScoreLineEntity> scoreRows = scoreLineMapper.getScoreLineTrend(keyword);
        if (CollectionUtils.isEmpty(scoreRows)) {
            String best = scoreLineMapper.getScoreLineBestBaseName(keyword);
            if (StringUtils.isNotBlank(best)) {
                keyword = best;
                scoreRows = scoreLineMapper.getScoreLineTrend(keyword);
            }
        }
        Set<String> targetNames = new LinkedHashSet<>();
        targetNames.add(keyword);
        for (EnrollmentScoreLineEntity row : scoreRows) {
            collectAliasNames(row.getMajorName(), targetNames);
        }
        if (targetNames.size() == 1 && CollectionUtils.isEmpty(scoreRows)) {
            String best = baseMapper.getScoreBaseName(keyword);
            if (StringUtils.isNotBlank(best)) {
                keyword = best;
                targetNames.add(best);
            }
        }
        resp.setMajorName(keyword);
        resp.setMatchedMajorNames(targetNames.stream().sorted().collect(Collectors.toList()));

        // 2. 年度区间：默认以三表最大年度为锚点，往前 5 年
        int anchor = endYear != null ? endYear : resolveLatestYear();
        int from = startYear != null ? startYear : anchor - DEFAULT_YEAR_SPAN + 1;
        if (from > anchor) {
            from = anchor;
        }
        List<Integer> years = new ArrayList<>();
        for (int year = from; year <= anchor; year++) {
            years.add(year);
        }
        resp.setStartYear(from);
        resp.setEndYear(anchor);
        resp.setYears(years);

        Map<String, Object> params = new HashMap<>();
        params.put("startYear", from);
        params.put("endYear", anchor);
        params.put("majorNames", new ArrayList<>(targetNames));
        params.put("planTypes", targetPlanTypes);

        List<SchoolScoreCellRow> cells = baseMapper.getSchoolScoreCells(params);
        List<SchoolScoreCellRow> presences = baseMapper.getPlanEnrollmentPresence(params);

        // 3. 拼矩阵：行键 = 院校名 + 计划类型，列键 = 年度
        Map<String, GetSchoolScoreMatrixResp.SchoolScoreRow> rowMap = new LinkedHashMap<>();
        Map<String, Map<Integer, Integer>> scoreMap = new HashMap<>();
        Map<String, Set<Integer>> presenceMap = new HashMap<>();
        Set<Integer> yearsWithAnyData = new LinkedHashSet<>();

        for (SchoolScoreCellRow cell : cells) {
            if (cell.getYear() == null) {
                continue;
            }
            String key = rowKey(cell.getSchoolName(), cell.getPlanType());
            rowMap.computeIfAbsent(key, k -> newRow(cell));
            if (cell.getMinScore() != null) {
                scoreMap.computeIfAbsent(key, k -> new HashMap<>()).put(cell.getYear(), cell.getMinScore());
            } else {
                // 录取表有行但分数为空（如 2019 年 31 行），也算「招了但未公布」
                presenceMap.computeIfAbsent(key, k -> new LinkedHashSet<>()).add(cell.getYear());
            }
            yearsWithAnyData.add(cell.getYear());
        }
        for (SchoolScoreCellRow presence : presences) {
            if (presence.getYear() == null) {
                continue;
            }
            String key = rowKey(presence.getSchoolName(), presence.getPlanType());
            rowMap.computeIfAbsent(key, k -> newRow(presence));
            presenceMap.computeIfAbsent(key, k -> new LinkedHashSet<>()).add(presence.getYear());
            yearsWithAnyData.add(presence.getYear());
        }

        List<GetSchoolScoreMatrixResp.SchoolScoreRow> rows = new ArrayList<>(rowMap.size());
        for (Map.Entry<String, GetSchoolScoreMatrixResp.SchoolScoreRow> entry : rowMap.entrySet()) {
            GetSchoolScoreMatrixResp.SchoolScoreRow row = entry.getValue();
            Map<Integer, Integer> scoreByYear = scoreMap.getOrDefault(entry.getKey(), new HashMap<>());
            Set<Integer> presenceYears = presenceMap.getOrDefault(entry.getKey(), new LinkedHashSet<>());
            List<GetSchoolScoreMatrixResp.ScoreCell> scoreCells = new ArrayList<>(years.size());
            for (Integer year : years) {
                Integer score = scoreByYear.get(year);
                if (score != null) {
                    scoreCells.add(new GetSchoolScoreMatrixResp.ScoreCell(year, score,
                            GetSchoolScoreMatrixResp.ScoreCell.STATUS_SCORE));
                } else if (presenceYears.contains(year)) {
                    scoreCells.add(new GetSchoolScoreMatrixResp.ScoreCell(year, null,
                            GetSchoolScoreMatrixResp.ScoreCell.STATUS_NOT_PUBLISHED));
                } else {
                    scoreCells.add(new GetSchoolScoreMatrixResp.ScoreCell(year, null,
                            GetSchoolScoreMatrixResp.ScoreCell.STATUS_NOT_ENROLLED));
                }
            }
            row.setScores(scoreCells);
            rows.add(row);
        }

        // 4. 排序：最右年度有分数 → 未公布 → 未招生；组内按最近一个有效分数降序
        rows.sort(buildRowComparator());
        resp.setRows(rows);

        // 5. 省控线行：与矩阵同年度区间，无数据年度标 NOT_PUBLISHED
        Map<Integer, Integer> controlLineByYear = new HashMap<>();
        for (EnrollmentScoreLineEntity row : scoreRows) {
            if (row.getYear() != null) {
                controlLineByYear.putIfAbsent(row.getYear(), row.getScoreLine());
            }
        }
        List<GetSchoolScoreMatrixResp.YearScore> controlLines = new ArrayList<>(years.size());
        for (Integer year : years) {
            Integer scoreLine = controlLineByYear.get(year);
            controlLines.add(new GetSchoolScoreMatrixResp.YearScore(year, scoreLine,
                    scoreLine != null ? GetSchoolScoreMatrixResp.ScoreCell.STATUS_SCORE
                            : GetSchoolScoreMatrixResp.ScoreCell.STATUS_NOT_PUBLISHED));
        }
        resp.setControlLines(controlLines);

        // 6. 整年无任何数据的年度，前端可标注「数据补录中」
        for (Integer year : years) {
            if (!yearsWithAnyData.contains(year)) {
                resp.getEmptyYears().add(year);
            }
        }

        // 7. 热度：先读后计，返回的是本次请求之前的人次
        resp.setHeat(majorHeat(keyword));
        recordMajorAttentionAsync(anchor, keyword);
        return resp;
    }

    /**
     * 查询专业的累计被查询人次（跨年度汇总）
     *
     * @param majorName 专业名称
     * @return 人次，无记录时为 0
     */
    @Override
    public Integer getMajorHeat(String majorName) {
        return majorHeat(toBaseName(majorName));
    }

    /**
     * 矩阵行排序：
     * 1) 最右年度（最新年）状态：有分数 → 未公布 → 未招生（参考站就是这么排的，不分公办/民办）；
     * 2) 组内按最近一个有效分数降序；
     * 3) 同分或都无分时按校名、再按计划类型（普通→退役→建档）。
     *
     * @return 比较器
     */
    private Comparator<GetSchoolScoreMatrixResp.SchoolScoreRow> buildRowComparator() {
        return (left, right) -> {
            int leftRank = latestStatusRank(left);
            int rightRank = latestStatusRank(right);
            if (leftRank != rightRank) {
                return Integer.compare(leftRank, rightRank);
            }
            Integer leftScore = latestScore(left);
            Integer rightScore = latestScore(right);
            if (leftScore != null || rightScore != null) {
                if (leftScore == null) {
                    return 1;
                }
                if (rightScore == null) {
                    return -1;
                }
                if (!leftScore.equals(rightScore)) {
                    return Integer.compare(rightScore, leftScore);
                }
            }
            int byName = StringUtils.compare(left.getSchoolName(), right.getSchoolName());
            if (byName != 0) {
                return byName;
            }
            return Integer.compare(planTypeRank(left.getPlanType()), planTypeRank(right.getPlanType()));
        };
    }

    /**
     * 最右年度单元格的状态排序号（越小越靠前）
     *
     * @param row 院校行
     * @return 排序号
     */
    private int latestStatusRank(GetSchoolScoreMatrixResp.SchoolScoreRow row) {
        List<GetSchoolScoreMatrixResp.ScoreCell> cells = row.getScores();
        if (CollectionUtils.isEmpty(cells)) {
            return 3;
        }
        String status = cells.get(cells.size() - 1).getStatus();
        if (GetSchoolScoreMatrixResp.ScoreCell.STATUS_SCORE.equals(status)) {
            return 1;
        }
        return GetSchoolScoreMatrixResp.ScoreCell.STATUS_NOT_PUBLISHED.equals(status) ? 2 : 3;
    }

    /**
     * 从右往左取第一个已公布的分数
     *
     * @param row 院校行
     * @return 分数，未公布过则为 null
     */
    private Integer latestScore(GetSchoolScoreMatrixResp.SchoolScoreRow row) {
        List<GetSchoolScoreMatrixResp.ScoreCell> cells = row.getScores();
        if (CollectionUtils.isEmpty(cells)) {
            return null;
        }
        for (int i = cells.size() - 1; i >= 0; i--) {
            if (cells.get(i).getMinScore() != null) {
                return cells.get(i).getMinScore();
            }
        }
        return null;
    }

    /**
     * 计划类型展示顺序：普通 → 退役 → 建档
     *
     * @param planType 计划类型编码
     * @return 排序号
     */
    private int planTypeRank(String planType) {
        List<String> order = new ArrayList<>(PLAN_TYPE_NAMES.keySet());
        int index = order.indexOf(planType);
        return index < 0 ? order.size() : index;
    }

    /**
     * 行键：拨开校名与计划类型，同一院校的普通/建档立卡是两行
     *
     * @param schoolName 院校名
     * @param planType   计划类型
     * @return 行键
     */
    private String rowKey(String schoolName, String planType) {
        return StringUtils.defaultString(schoolName) + '|' + StringUtils.defaultString(planType);
    }

    /**
     * 用 SQL 行初始化矩阵行
     *
     * @param cell 扁平行
     * @return 矩阵行
     */
    private GetSchoolScoreMatrixResp.SchoolScoreRow newRow(SchoolScoreCellRow cell) {
        GetSchoolScoreMatrixResp.SchoolScoreRow row = new GetSchoolScoreMatrixResp.SchoolScoreRow();
        row.setSchoolCode(cell.getSchoolCode());
        row.setSchoolName(cell.getSchoolName());
        row.setSchoolType(cell.getSchoolType());
        row.setPlanType(cell.getPlanType());
        row.setPlanTypeName(PLAN_TYPE_NAMES.getOrDefault(cell.getPlanType(), cell.getPlanType()));
        return row;
    }

    /**
     * 把省控线专业名里的别名拨进目标集合：「计算机科学与技术（含计算机应用工程）」
     * → 加入 计算机科学与技术、计算机应用工程
     *
     * @param rawName 省控线原始专业名
     * @param target  目标名称集合
     */
    private void collectAliasNames(String rawName, Set<String> target) {
        if (StringUtils.isBlank(rawName)) {
            return;
        }
        String normalized = EnrollmentMajorNameUtils.normalize(rawName);
        String base = ALIAS_SUFFIX.matcher(normalized).replaceAll("");
        if (StringUtils.isNotBlank(base)) {
            target.add(base);
        }
        Matcher matcher = ALIAS_SUFFIX.matcher(normalized);
        while (matcher.find()) {
            for (String alias : matcher.group(1).split("[、,，/]")) {
                String name = EnrollmentMajorNameUtils.normalize(alias);
                if (StringUtils.isNotBlank(name)) {
                    target.add(name);
                }
            }
        }
    }

    /**
     * 归一化计划类型：去空、去重、限定在 normal/veteran/poverty 三值内，为空时回退默认值
     *
     * @param planTypes 入参
     * @return 归一后的计划类型
     */
    private List<String> normalizePlanTypes(List<String> planTypes) {
        if (CollectionUtils.isEmpty(planTypes)) {
            return new ArrayList<>(DEFAULT_PLAN_TYPES);
        }
        List<String> result = new ArrayList<>();
        for (String planType : planTypes) {
            String code = StringUtils.trimToEmpty(planType).toLowerCase();
            if (PLAN_TYPE_NAMES.containsKey(code) && !result.contains(code)) {
                result.add(code);
            }
        }
        return result.isEmpty() ? new ArrayList<>(DEFAULT_PLAN_TYPES) : result;
    }

    /**
     * 构造计划类型勾选项，前端直接渲染复选框
     *
     * @param checked 当前勾选的计划类型
     * @return 勾选项列表
     */
    private List<GetSchoolScoreMatrixResp.PlanTypeOption> buildPlanTypeOptions(List<String> checked) {
        List<GetSchoolScoreMatrixResp.PlanTypeOption> options = new ArrayList<>(PLAN_TYPE_NAMES.size());
        PLAN_TYPE_NAMES.forEach((code, name) ->
                options.add(new GetSchoolScoreMatrixResp.PlanTypeOption(code, name, checked.contains(code))));
        return options;
    }

    /**
     * 表格最右年度锚点：录取分数/招生计划/省控线三张表的最大年度，都没数据时退回当前年
     *
     * @return 年度
     */
    private int resolveLatestYear() {
        Integer year = baseMapper.getLatestEnrollmentYear();
        return year == null || year <= 0 ? LocalDate.now().getYear() : year;
    }

    /**
     * 读热度：热度表按 (year, major_name) 存，本页不分年度，所以跨年度汇总
     *
     * @param baseName 归一后的专业基名
     * @return 人次，无数据时为 0
     */
    private Integer majorHeat(String baseName) {
        if (StringUtils.isEmpty(baseName)) {
            return 0;
        }
        // 计数已迁到日采样表（enrollment_major_attention_daily），跨年度汇总
        return attentionRecorder.getAttentionTotal(baseName);
    }

    /**
     * 把本次查询计入热度表，与「省控线查询」「专业招生计划」共用同一套 (year, major_name) 键。
     * 异步执行不阻断查询主链路，失败只记日志。
     *
     * @param year     落地年度（表格最右年度）
     * @param baseName 归一后的专业基名
     */
    private void recordMajorAttentionAsync(int year, String baseName) {
        if (StringUtils.isEmpty(baseName) || year <= 0) {
            return;
        }
        attentionRecorder.recordAsync(year, baseName);
    }

    /**
     * 专业名归一为基名：剥计划类型后缀、学制后缀、省控线别名括注，再去掉空格与零宽字符
     *
     * @param majorName 专业名称
     * @return 基名，入参为空时返回空串
     */
    private String toBaseName(String majorName) {
        if (StringUtils.isBlank(majorName)) {
            return "";
        }
        String name = PLAN_TYPE_SUFFIX.matcher(majorName).replaceAll("");
        name = DURATION_SUFFIX.matcher(name).replaceAll("");
        name = ALIAS_SUFFIX.matcher(name).replaceAll("");
        return EnrollmentMajorNameUtils.normalize(name);
    }

    /**
     * 下载院校录取分数导入模板
     *
     * @param response 响应
     * @param year     目标导入年度，用于挑底稿年度
     * @param withData true 带上一年度数据做底稿，false 给空白模板
     */
    public void writeImportTemplate(HttpServletResponse response, Integer year, Boolean withData) {
        List<EnrollmentSchoolAdmissionScoreImportRow> rows = Boolean.TRUE.equals(withData)
                ? baseMapper.selectTemplateRows(year)
                : new ArrayList<>();
        if (CollectionUtils.isEmpty(rows)) {
            rows = new ArrayList<>();
        }
        String draft = "";
        if (Boolean.TRUE.equals(withData) && rows.get(0).getYear() != null) {
            draft = "-" + rows.get(0).getYear() + "年度底稿";
        }
        excelImportService.writeTemplate(response, "院校录取分数导入模板" + draft,
                EnrollmentSchoolAdmissionScoreImportRow.class, rows);
    }

    /**
     * 导入院校录取分数（按「院校 + 专业名称 + 年度」覆盖，可重复导入）
     * <p>
     * 院校身份用 COALESCE(院校代码, 院校名称) 组键，与库里的唯一索引同口径：
     * 2017-2019 的老数据只有校名、没有代码，硬要求代码会把它们拆成另一行。
     *
     * @param file        上传的 xlsx
     * @param year        导入到哪个年度
     * @param operator    操作人ID
     * @param skipInvalid 是否跳过校验不通过的行
     * @return 导入结果
     */
    @Transactional(rollbackFor = Exception.class)
    public EnrollmentImportResult importFromExcel(MultipartFile file, Integer year, Long operator,
                                                 Boolean skipInvalid) {
        checkImportYear(year);
        List<EnrollmentSchoolAdmissionScoreImportRow> rows =
                excelImportService.readRows(file, EnrollmentSchoolAdmissionScoreImportRow.class);
        EnrollmentImportResult result = excelImportService.importRows(
                rows,
                row -> EnrollmentExcelImportService.joinKey(
                        schoolKeyOf(row.getSchoolCode(), row.getSchoolName()), trim(row.getMajorName()), year),
                "院校 + 专业名称",
                this::validateImportRow,
                () -> new LinkedHashSet<>(baseMapper.selectKeysByYear(year)),
                batch -> baseMapper.upsertImportBatch(toEntities(batch, year), operator),
                null,
                Boolean.TRUE.equals(skipInvalid));
        log.info("院校录取分数 {} 年度导入：{}", year, result.getMessage());
        return result;
    }

    /**
     * 导入目标年度必填且只接受合理区间
     *
     * @param year 年度
     */
    private void checkImportYear(Integer year) {
        if (year == null) {
            throw new BizException("请先选择导入到哪个年度");
        }
        if (year < 2000 || year > 2100) {
            throw new BizException("年度 " + year + " 不在合理范围内（2000-2100）");
        }
    }

    /**
     * 逐行校验，列长与库里的列宽对齐，超长提前报而不是让 PG 抛异常
     *
     * @param rowNo  Excel 行号
     * @param row    数据行
     * @param errors 错误收集
     */
    private void validateImportRow(int rowNo, EnrollmentSchoolAdmissionScoreImportRow row,
                                   List<EnrollmentImportError> errors) {
        EnrollmentExcelImportService.requireLength(rowNo, row.getSchoolCode(), "院校代码", 20, errors);
        EnrollmentExcelImportService.requireText(rowNo, row.getSchoolName(), "院校名称", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getSchoolName(), "院校名称", 100, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getSchoolType(), "院校类别", 20, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getMajorCode(), "专业代码", 20, errors);
        EnrollmentExcelImportService.requireText(rowNo, row.getMajorName(), "专业名称", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getMajorName(), "专业名称", 100, errors);
        EnrollmentExcelImportService.requireIntRange(rowNo, row.getMinScore(), "录取最低分", 0, 1000, errors);
        EnrollmentExcelImportService.requireIntRange(rowNo, row.getMaxScore(), "录取最高分", 0, 1000, errors);
        EnrollmentExcelImportService.requireIntRange(rowNo, row.getAvgScore(), "录取平均分", 0, 1000, errors);
        EnrollmentExcelImportService.requireIntRange(rowNo, row.getPlanCount(), "招生计划人数", 0, 1000000, errors);
        EnrollmentExcelImportService.requireIntRange(rowNo, row.getAdmissionCount(), "实际录取人数", 0, 1000000, errors);
    }

    /**
     * 模板行 -> 实体，年度由页面参数统一注入
     *
     * @param rows 模板行
     * @param year 年度
     * @return 实体列表
     */
    private List<EnrollmentSchoolAdmissionScoreEntity> toEntities(List<EnrollmentSchoolAdmissionScoreImportRow> rows,
                                                                 Integer year) {
        List<EnrollmentSchoolAdmissionScoreEntity> list = new ArrayList<>(rows.size());
        for (EnrollmentSchoolAdmissionScoreImportRow row : rows) {
            EnrollmentSchoolAdmissionScoreEntity entity = new EnrollmentSchoolAdmissionScoreEntity();
            String code = trim(row.getSchoolCode());
            // 空字符串要落成 NULL，否则 COALESCE 会拿到 ''，库里的唯一索引和底稿取数都会错位
            entity.setSchoolCode(StringUtils.isBlank(code) ? null : code);
            entity.setSchoolName(trim(row.getSchoolName()));
            entity.setSchoolType(trim(row.getSchoolType()));
            entity.setMajorCode(trim(row.getMajorCode()));
            entity.setMajorName(trim(row.getMajorName()));
            entity.setMinScore(row.getMinScore());
            entity.setMaxScore(row.getMaxScore());
            entity.setAvgScore(row.getAvgScore());
            entity.setPlanCount(row.getPlanCount());
            entity.setAdmissionCount(row.getAdmissionCount());
            entity.setRemark(row.getRemark());
            entity.setYear(year);
            list.add(entity);
        }
        return list;
    }

    /**
     * 业务键里的院校身份：与库里的 COALESCE(school_code, school_name) 同口径
     *
     * @param schoolCode 院校代码
     * @param schoolName 院校名称
     * @return 院校代码优先，没有代码时用院校名称
     */
    private String schoolKeyOf(String schoolCode, String schoolName) {
        String code = trim(schoolCode);
        return StringUtils.isNotBlank(code) ? code : trim(schoolName);
    }

    /**
     * 去首尾空白
     *
     * @param value 原值
     * @return 去空白后的值
     */
    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    /**
     * 构建查询参数
     *
     * @param req 查询请求
     * @return 查询参数Map
     */
    private Map<String, Object> buildQueryParams(GetSchoolAdmissionScorePageReq req) {
        Map<String, Object> params = new HashMap<>();

        if (req.getYear() != null) {
            params.put("year", req.getYear());
        }
        if (StringUtils.isNotBlank(req.getMajorName())) {
            params.put("majorName", req.getMajorName());
        }
        if (StringUtils.isNotBlank(req.getSchoolName())) {
            params.put("schoolName", req.getSchoolName());
        }
        if (StringUtils.isNotBlank(req.getSchoolType())) {
            params.put("schoolType", req.getSchoolType());
        }

        return params;
    }
}
