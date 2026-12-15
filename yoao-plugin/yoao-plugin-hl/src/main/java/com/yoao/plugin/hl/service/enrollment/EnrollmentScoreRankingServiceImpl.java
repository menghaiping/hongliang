package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportError;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentScoreRankingImportRow;
import com.yoao.plugin.hl.dto.enrollment.GetScoreRankingPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentScoreRankingEntity;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentScoreRankingMapper;
import com.yoao.plugin.hl.util.EnrollmentMajorNameUtils;
import com.yoao.plugin.hl.vo.enrollment.GetRankingBoardResp;
import com.yoao.plugin.hl.vo.enrollment.RankingBoardRow;
import com.yoao.plugin.hl.vo.enrollment.ScoreRankingResultResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 一分一段排名 Service 实现类
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Service
@Slf4j
public class EnrollmentScoreRankingServiceImpl extends ServiceImpl<EnrollmentScoreRankingMapper, EnrollmentScoreRankingEntity> implements IEnrollmentScoreRankingService {

    @Autowired
    private EnrollmentExcelImportService excelImportService;

    public static final class SchoolType {
        private SchoolType() {
        }

        public static final String PUBLIC = "public";
        public static final String PRIVATE = "private";
        public static final String UNKNOWN = "unknown";
    }

    public static final class PlanScope {
        private PlanScope() {
        }

        /** 公办计划内 */
        public static final String PUBLIC = "public";
        /** 民办计划内 */
        public static final String PRIVATE = "private";
        /** 计划外（过了计划总数） */
        public static final String OUT_OF_PLAN = "out_of_plan";
        /** 无计划数据，页面不渲染计划范围列 */
        public static final String UNKNOWN = "unknown";
    }

    public static final class PlanType {
        private PlanType() {
        }

        public static final String NORMAL = "normal";
        public static final String POVERTY = "poverty";
        public static final String VETERAN = "veteran";
    }

    /**
     * 分页查询一分一段排名列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    @Override
    public IPage<EnrollmentScoreRankingEntity> getScoreRankingPage(GetScoreRankingPageReq req) {
        IPage<EnrollmentScoreRankingEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = buildQueryParams(req);
        return baseMapper.getScoreRankingPage(page, params);
    }

    /**
     * 查询考生分数排名及可报考院校
     *
     * @param majorCode 专业代码
     * @param year      年份
     * @param score     考生分数
     * @return 排名结果
     */
    @Override
    public ScoreRankingResultResp getScoreRankingResult(String majorCode, Integer year, Integer score) {
        ScoreRankingResultResp resp = new ScoreRankingResultResp();
        resp.setScore(score);

        if (StringUtils.isBlank(majorCode) || year == null || score == null) {
            return resp;
        }

        // 1. 查询该分数的排名信息
        EnrollmentScoreRankingEntity ranking = baseMapper.getRankingByScore(majorCode, year, score);

        if (ranking != null) {
            resp.setProvinceRank(ranking.getProvinceRank());
            resp.setCumulativeCount(ranking.getCumulativeCount());
            resp.setSegmentCount(ranking.getSegmentCount());
        } else {
            // 表里不一定有「正好这个分数」那一行（该分数没人考上），直接空着看起来就像没数据。
            // 取比它高的最近一档：那档的累计人数就是排在前面的人数，名次再 +1，本段人数 0
            EnrollmentScoreRankingEntity higher = baseMapper.getNearestHigherRanking(majorCode, year, score);
            if (higher != null) {
                Integer ahead = higher.getCumulativeCount();
                resp.setCumulativeCount(ahead);
                resp.setSegmentCount(0);
                resp.setProvinceRank(ahead == null ? higher.getProvinceRank() : ahead + 1);
            }
        }

        // 2. 查询可报考的院校列表（录取分数低于考生分数的院校）
        List<ScoreRankingResultResp.SchoolAdmissionInfo> schoolList = baseMapper.getAvailableSchools(majorCode, year, score);
        resp.setSchoolList(schoolList);

        return resp;
    }

    /**
     * 查询专业的一分一段统计表
     *
     * @param majorCode 专业代码
     * @param year      年份
     * @return 一分一段统计表
     */
    @Override
    public List<EnrollmentScoreRankingEntity> getScoreRankingTable(String majorCode, Integer year) {
        return baseMapper.getScoreRankingTable(majorCode, year);
    }

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @return 专业名称列表
     */
    @Override
    public List<String> getMajorNameList(String majorName) {
        return baseMapper.getMajorNameList(majorName);
    }

    /**
     * 查询一分一段排名表（门户页面整页数据）
     *
     * @param majorName 专业名称（页面输入框）
     * @param majorCode 招考类别码（可选，传入则优先）
     * @param year      年度（可选，默认该专业最新有分段数据的年度）
     * @return 一分一段排名表
     */
    @Override
    public GetRankingBoardResp getRankingBoard(String majorName, String majorCode, Integer year) {
        GetRankingBoardResp resp = new GetRankingBoardResp();
        String inputName = EnrollmentMajorNameUtils.normalize(majorName);

        // 1. 定位招考类别码：显式传入优先，否则按专业名反查；指定年度查不到就放开年度取最新那一年
        String resolvedCode = StringUtils.trimToNull(majorCode);
        if (resolvedCode == null && StringUtils.isNotBlank(inputName)) {
            resolvedCode = baseMapper.getRankingMajorCode(inputName, year);
            if (resolvedCode == null && year != null) {
                resolvedCode = baseMapper.getRankingMajorCode(inputName, null);
            }
        }
        if (StringUtils.isBlank(resolvedCode)) {
            return resp;
        }
        resp.setMajorCode(resolvedCode);

        // 2. 年度：显式传入优先，其次该专业有分段数据的最新年度
        List<Integer> years = baseMapper.getRankingYears(resolvedCode, null);
        resp.setYears(years);
        Integer targetYear = year;
        if (targetYear == null || !years.contains(targetYear)) {
            targetYear = years.isEmpty() ? null : years.get(0);
        }
        if (targetYear == null) {
            return resp;
        }
        resp.setYear(targetYear);

        // 3. 分数段（按招考类别码取，同一码下多个专业名的分段一并纳入）
        List<RankingBoardRow.SegmentRow> segments = baseMapper.getRankingSegments(resolvedCode, targetYear);
        if (CollectionUtils.isEmpty(segments)) {
            return resp;
        }

        // 4. 同一招考类别码下的全部专业名，对应页面「*本专业存在多个名称，显示结果已经包含：…」
        List<String> relatedNames = baseMapper.getRelatedMajorNames(resolvedCode, targetYear);
        if (CollectionUtils.isEmpty(relatedNames)) {
            relatedNames = Collections.singletonList(segments.get(0).getMajorName());
        }
        resp.setMatchedMajorNames(relatedNames);
        resp.setMajorName(StringUtils.isNotBlank(inputName) ? inputName : relatedNames.get(0));

        // 5. 计划数 → 公办 / 民办 / 计划外的分数分界
        int planPublic = 0;
        int planPrivate = 0;
        int planUnknown = 0;
        for (RankingBoardRow.PlanSummaryRow summary : baseMapper.getPlanSummary(relatedNames, targetYear)) {
            int plan = nvl(summary.getNormalPlan()) + nvl(summary.getPovertyPlan());
            String schoolType = mapSchoolType(summary.getSchoolType());
            if (SchoolType.PUBLIC.equals(schoolType)) {
                planPublic += plan;
            } else if (SchoolType.PRIVATE.equals(schoolType)) {
                planPrivate += plan;
            } else {
                planUnknown += plan;
            }
        }
        int planTotal = planPublic + planPrivate + planUnknown;
        resp.setPlanPublic(planPublic);
        resp.setPlanPrivate(planPrivate);
        resp.setPlanUnknown(planUnknown);
        resp.setPlanTotal(planTotal);
        resp.setPlanYear(targetYear);
        resp.setHasPlan(planTotal > 0);

        // 6. 院校录取分数：先取分段当年，整年未入库（如 2026 尚未发布）则回退上一年并告知前端实际年度
        int admissionYear = targetYear;
        List<RankingBoardRow.AdmissionScoreRow> admissionRows =
                baseMapper.getAdmissionScores(relatedNames, resolvedCode, admissionYear);
        if (CollectionUtils.isEmpty(admissionRows)) {
            admissionYear = targetYear - 1;
            admissionRows = baseMapper.getAdmissionScores(relatedNames, resolvedCode, admissionYear);
        }
        resp.setAdmissionYear(admissionYear);
        resp.setHasAdmissionScore(CollectionUtils.isNotEmpty(admissionRows));

        // 7. 组装分数段 + 计划边界行 + 「超此分可上」院校
        resp.setRows(buildRankingRows(segments, planPublic, planTotal, admissionRows));

        resp.setMaxScore(segments.get(0).getScore());
        RankingBoardRow.SegmentRow last = segments.get(segments.size() - 1);
        resp.setMinScore(last.getScore());
        resp.setTotalCandidates(last.getCumulativeCount());
        return resp;
    }

    /**
     * 组装分数段行：标计划范围 + 挂「超此分可上」院校 + 补计划数边界行
     *
     * @param segments      按分数降序的真实分段
     * @param planPublic    公办计划数
     * @param planTotal     计划合计
     * @param admissionRows 院校录取分数
     * @return 分数段行
     */
    private List<GetRankingBoardResp.ScoreRow> buildRankingRows(List<RankingBoardRow.SegmentRow> segments,
                                                                int planPublic, int planTotal,
                                                                List<RankingBoardRow.AdmissionScoreRow> admissionRows) {
        List<GetRankingBoardResp.ScoreRow> rows = new ArrayList<>(segments.size() + 2);
        for (RankingBoardRow.SegmentRow segment : segments) {
            GetRankingBoardResp.ScoreRow row = new GetRankingBoardResp.ScoreRow();
            row.setScore(segment.getScore());
            row.setSegmentCount(segment.getSegmentCount());
            row.setCumulativeCount(segment.getCumulativeCount());
            row.setBoundary(false);
            row.setSchools(new ArrayList<>());
            fillPlanScope(row, planPublic, planTotal);
            rows.add(row);
        }

        attachAdmissionSchools(rows, admissionRows);

        // 真实分段的人数是一档一档跳的，公办（或计划内）最后一个人所在的分数档，累计人数会直接越过计划数，
        // 页面上就看不到「刚好卡在计划数」的那一行，这里补一档：累计人数 = 计划数本值
        appendBoundaryRow(rows, planPublic, PlanScope.PUBLIC);
        appendBoundaryRow(rows, planTotal, PlanScope.PRIVATE);
        return rows;
    }

    /**
     * 按累计人数判定该分数段属于公办 / 民办 / 计划外
     *
     * @param row        分数段行
     * @param planPublic 公办计划数
     * @param planTotal  计划合计
     */
    private void fillPlanScope(GetRankingBoardResp.ScoreRow row, int planPublic, int planTotal) {
        int cumulative = nvl(row.getCumulativeCount());
        String scope;
        if (planTotal <= 0) {
            scope = PlanScope.UNKNOWN;
        } else if (cumulative <= planPublic) {
            scope = PlanScope.PUBLIC;
        } else if (cumulative <= planTotal) {
            scope = PlanScope.PRIVATE;
        } else {
            scope = PlanScope.OUT_OF_PLAN;
        }
        row.setPlanScope(scope);
        row.setPlanScopeName(planScopeName(scope));
    }

    /**
     * 插入计划数边界行（累计人数填计划数，分数沿用「累计人数刚超过计划数」的那一档）
     *
     * @param rows      分数段行
     * @param planValue 计划数
     * @param scope     该边界对应的计划范围
     */
    private void appendBoundaryRow(List<GetRankingBoardResp.ScoreRow> rows, int planValue, String scope) {
        if (planValue <= 0 || rows.isEmpty()) {
            return;
        }
        for (GetRankingBoardResp.ScoreRow row : rows) {
            if (row.getCumulativeCount() != null && row.getCumulativeCount() == planValue) {
                return;
            }
        }
        int insertAt = rows.size();
        for (int i = 0; i < rows.size(); i++) {
            if (nvl(rows.get(i).getCumulativeCount()) > planValue) {
                insertAt = i;
                break;
            }
        }
        Integer score = insertAt < rows.size()
                ? rows.get(insertAt).getScore()
                : rows.get(rows.size() - 1).getScore();

        GetRankingBoardResp.ScoreRow boundary = new GetRankingBoardResp.ScoreRow();
        boundary.setScore(score);
        boundary.setCumulativeCount(planValue);
        boundary.setSegmentCount(null);
        boundary.setBoundary(true);
        boundary.setPlanScope(scope);
        boundary.setPlanScopeName(planScopeName(scope));
        boundary.setSchools(new ArrayList<>());
        rows.add(insertAt, boundary);
    }

    /**
     * 把每所院校挂到它最低录取分对应的那一档（分数段表只收录出现过的分数，没有对应档就顺延到下一档）
     *
     * @param rows          分数段行
     * @param admissionRows 院校录取分数
     */
    private void attachAdmissionSchools(List<GetRankingBoardResp.ScoreRow> rows,
                                        List<RankingBoardRow.AdmissionScoreRow> admissionRows) {
        if (CollectionUtils.isEmpty(admissionRows)) {
            return;
        }
        Map<Integer, List<GetRankingBoardResp.AdmissionSchool>> byMinScore = new LinkedHashMap<>();
        for (RankingBoardRow.AdmissionScoreRow scoreRow : admissionRows) {
            String planType = resolvePlanType(scoreRow.getMajorName());
            // 退役士兵是免试计划，不占一分一段位次，混进来会把「超此分可上」拉到最低分那一档
            if (PlanType.VETERAN.equals(planType)) {
                continue;
            }
            GetRankingBoardResp.AdmissionSchool school = new GetRankingBoardResp.AdmissionSchool();
            school.setSchoolName(scoreRow.getSchoolName());
            school.setSchoolType(scoreRow.getSchoolType());
            school.setPlanType(planType);
            school.setPlanTypeName(planTypeName(planType));
            school.setMinScore(scoreRow.getMinScore());
            school.setMaxScore(scoreRow.getMaxScore());
            byMinScore.computeIfAbsent(scoreRow.getMinScore(), key -> new ArrayList<>()).add(school);
        }
        for (Map.Entry<Integer, List<GetRankingBoardResp.AdmissionSchool>> entry : byMinScore.entrySet()) {
            GetRankingBoardResp.ScoreRow target = findRowByScore(rows, entry.getKey());
            if (target != null) {
                target.getSchools().addAll(entry.getValue());
            }
        }
    }

    /**
     * 取分数不高于给定分数的第一档（该院校在这个位次区间内可被录取）
     *
     * @param rows  分数段行
     * @param score 院校最低录取分
     * @return 命中的分数段行
     */
    private GetRankingBoardResp.ScoreRow findRowByScore(List<GetRankingBoardResp.ScoreRow> rows, int score) {
        for (GetRankingBoardResp.ScoreRow row : rows) {
            if (row.getScore() != null && row.getScore() <= score) {
                return row;
            }
        }
        return rows.isEmpty() ? null : rows.get(rows.size() - 1);
    }

    /**
     * 院校性质归一到 public / private / unknown
     *
     * @param rawSchoolType 原始院校性质（公办 / 民办 ...）
     * @return 归一后的院校性质
     */
    private String mapSchoolType(String rawSchoolType) {
        if (StringUtils.isBlank(rawSchoolType)) {
            return SchoolType.UNKNOWN;
        }
        if (rawSchoolType.contains("公办")) {
            return SchoolType.PUBLIC;
        }
        if (rawSchoolType.contains("民办")) {
            return SchoolType.PRIVATE;
        }
        return SchoolType.UNKNOWN;
    }

    /**
     * 从专业名后缀识别计划类型（录取分数表用后缀区分建档立卡 / 退役士兵）
     *
     * @param majorName 专业名称
     * @return 计划类型
     */
    private String resolvePlanType(String majorName) {
        if (StringUtils.isBlank(majorName)) {
            return PlanType.NORMAL;
        }
        if (majorName.contains("建档立卡")) {
            return PlanType.POVERTY;
        }
        if (majorName.contains("退役士兵")) {
            return PlanType.VETERAN;
        }
        return PlanType.NORMAL;
    }

    /**
     * 计划类型展示名
     *
     * @param planType 计划类型
     * @return 展示名
     */
    private String planTypeName(String planType) {
        if (PlanType.POVERTY.equals(planType)) {
            return "建档立卡";
        }
        if (PlanType.VETERAN.equals(planType)) {
            return "退役士兵";
        }
        return "普通";
    }

    /**
     * 计划范围展示名
     *
     * @param scope 计划范围
     * @return 展示名
     */
    private String planScopeName(String scope) {
        if (PlanScope.PUBLIC.equals(scope)) {
            return "公办";
        }
        if (PlanScope.PRIVATE.equals(scope)) {
            return "民办";
        }
        if (PlanScope.OUT_OF_PLAN.equals(scope)) {
            return "计划外";
        }
        return "待定";
    }

    /**
     * null 转 0
     *
     * @param value 原值
     * @return 非空值
     */
    private int nvl(Integer value) {
        return value == null ? 0 : value;
    }

    /**
     * 下载一分一段导入模板
     *
     * @param response 响应
     * @param year     目标导入年度，用于挑底稿年度
     * @param withData true 带上一年度数据做底稿，false 给空白模板
     */
    public void writeImportTemplate(HttpServletResponse response, Integer year, Boolean withData) {
        List<EnrollmentScoreRankingImportRow> rows = Boolean.TRUE.equals(withData)
                ? baseMapper.selectTemplateRows(year)
                : new ArrayList<>();
        if (CollectionUtils.isEmpty(rows)) {
            rows = new ArrayList<>();
        }
        String draft = "";
        if (Boolean.TRUE.equals(withData) && rows.get(0).getYear() != null) {
            draft = "-" + rows.get(0).getYear() + "年度底稿";
        }
        excelImportService.writeTemplate(response, "一分一段导入模板" + draft,
                EnrollmentScoreRankingImportRow.class, rows);
    }

    /**
     * 导入一分一段（按「本科专业代码 + 年度 + 分数」覆盖，可重复导入）
     * <p>
     * 分数是业务键的一部分，必须非空；一年上万行也走分批写，单批 500 行由通用引擎控制。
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
        List<EnrollmentScoreRankingImportRow> rows =
                excelImportService.readRows(file, EnrollmentScoreRankingImportRow.class);
        EnrollmentImportResult result = excelImportService.importRows(
                rows,
                row -> EnrollmentExcelImportService.joinKey(trim(row.getMajorCode()), year, row.getScore()),
                "本科专业代码 + 分数",
                this::validateImportRow,
                () -> new LinkedHashSet<>(baseMapper.selectKeysByYear(year)),
                batch -> baseMapper.upsertImportBatch(toEntities(batch, year), operator),
                null,
                Boolean.TRUE.equals(skipInvalid));
        log.info("一分一段 {} 年度导入：{}", year, result.getMessage());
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
    private void validateImportRow(int rowNo, EnrollmentScoreRankingImportRow row,
                                   List<EnrollmentImportError> errors) {
        EnrollmentExcelImportService.requireText(rowNo, row.getMajorCode(), "本科专业代码", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getMajorCode(), "本科专业代码", 20, errors);
        EnrollmentExcelImportService.requireText(rowNo, row.getMajorName(), "本科专业名称", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getMajorName(), "本科专业名称", 100, errors);
        // 分数是业务键的一部分，空了会拼成「代码|年度|」，必须逐行拦下来
        if (row.getScore() == null) {
            errors.add(EnrollmentExcelImportService.error(rowNo, "分数", "不能为空（作为业务键的一部分）"));
        } else {
            EnrollmentExcelImportService.requireIntRange(rowNo, row.getScore(), "分数", 0, 1000, errors);
        }
        EnrollmentExcelImportService.requireIntRange(rowNo, row.getSegmentCount(), "本分数段人数", 0, 1000000, errors);
        EnrollmentExcelImportService.requireIntRange(rowNo, row.getCumulativeCount(), "累计人数", 0, 10000000, errors);
        EnrollmentExcelImportService.requireIntRange(rowNo, row.getProvinceRank(), "全省排名", 0, 10000000, errors);
    }

    /**
     * 模板行 -> 实体，年度由页面参数统一注入
     *
     * @param rows 模板行
     * @param year 年度
     * @return 实体列表
     */
    private List<EnrollmentScoreRankingEntity> toEntities(List<EnrollmentScoreRankingImportRow> rows, Integer year) {
        List<EnrollmentScoreRankingEntity> list = new ArrayList<>(rows.size());
        for (EnrollmentScoreRankingImportRow row : rows) {
            EnrollmentScoreRankingEntity entity = new EnrollmentScoreRankingEntity();
            entity.setMajorCode(trim(row.getMajorCode()));
            entity.setMajorName(trim(row.getMajorName()));
            entity.setScore(row.getScore());
            entity.setSegmentCount(row.getSegmentCount());
            entity.setCumulativeCount(row.getCumulativeCount());
            entity.setProvinceRank(row.getProvinceRank());
            entity.setRemark(row.getRemark());
            entity.setYear(year);
            list.add(entity);
        }
        return list;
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
    private Map<String, Object> buildQueryParams(GetScoreRankingPageReq req) {
        Map<String, Object> params = new HashMap<>();

        if (req.getYear() != null) {
            params.put("year", req.getYear());
        }
        if (StringUtils.isNotBlank(req.getMajorName())) {
            params.put("majorName", req.getMajorName());
        }
        if (StringUtils.isNotBlank(req.getMajorCode())) {
            params.put("majorCode", req.getMajorCode());
        }

        return params;
    }
}
