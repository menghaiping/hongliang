package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportError;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentJuniorMajorMappingImportRow;
import com.yoao.plugin.hl.dto.enrollment.GetJuniorMajorMappingPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentJuniorMajorMappingEntity;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentMajorCompetitionHeatEntity;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentJuniorMajorMappingMapper;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentMajorCompetitionHeatMapper;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentScoreLineMapper;
import com.yoao.plugin.hl.vo.enrollment.GetJuniorMajorFilterResp;
import com.yoao.plugin.hl.vo.enrollment.JuniorMajorMappingResp;
import com.yoao.plugin.hl.vo.enrollment.SchoolMajorRow;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * <p>
 * 专业对照与科目 Service 实现类
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Service
@Slf4j
public class EnrollmentJuniorMajorMappingServiceImpl extends ServiceImpl<EnrollmentJuniorMajorMappingMapper, EnrollmentJuniorMajorMappingEntity> implements IEnrollmentJuniorMajorMappingService {

    public static final class ScoreLineStatus {
        private ScoreLineStatus() {
        }

        /** 有省控线 */
        public static final String SCORE = "SCORE";
        /** 该年度未招生，前端显示「-」 */
        public static final String NOT_ENROLLED = "NOT_ENROLLED";
    }

    public static final class SchoolType {
        private SchoolType() {
        }

        public static final String PUBLIC = "public";
        public static final String PRIVATE = "private";
        public static final String UNKNOWN = "unknown";
    }

    public static final class SchoolChange {
        private SchoolChange() {
        }

        public static final String NEW = "NEW";
        public static final String KEPT = "KEPT";
    }

    @Autowired
    private EnrollmentScoreLineMapper enrollmentScoreLineMapper;

    @Autowired
    private EnrollmentMajorCompetitionHeatMapper competitionHeatMapper;

    @Autowired
    private EnrollmentExcelImportService excelImportService;

    /**
     * 分页查询专科专业可报考的本科专业列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    @Override
    public IPage<EnrollmentJuniorMajorMappingEntity> getJuniorMajorMappingPage(GetJuniorMajorMappingPageReq req) {
        IPage<EnrollmentJuniorMajorMappingEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = buildQueryParams(req);
        IPage<EnrollmentJuniorMajorMappingEntity> result = baseMapper.getJuniorMajorMappingPage(page, params);
        // 只有按专科专业查（小程序/前台查对照表的姿势）才计热度；
        // 后台无条件翻页/按本科名搜不能进计数，否则全表扫描会把所有专科的计数刷爆
        if (StringUtils.isNotBlank(req.getJuniorName())) {
            recordAttentionAsync(result.getRecords());
        }
        return result;
    }

    /**
     * 查询专科专业名称列表（用于自动补全）
     *
     * @param juniorName 专科专业名称
     * @return 专科专业名称列表
     */
    @Override
    public List<String> getJuniorNameList(String juniorName) {
        return baseMapper.getJuniorNameList(juniorName);
    }

    /**
     * 查询本科专业名称列表（用于自动补全）
     *
     * @param majorName 本科专业名称
     * @return 本科专业名称列表
     */
    @Override
    public List<String> getMajorNameList(String majorName) {
        return baseMapper.getMajorNameList(majorName);
    }

    /**
     * 查询专科专业候选（代码+名称）
     */
    @Override
    public List<Map<String, Object>> getJuniorOptions(String keyword, Integer year) {
        return baseMapper.getJuniorOptions(keyword, year);
    }

    /**
     * 查询本科专业候选（代码+名称）
     */
    @Override
    public List<Map<String, Object>> getMajorOptions(String keyword, Integer year) {
        return baseMapper.getMajorOptions(keyword, year);
    }

    /**
     * 按唯一键 (year, juniorCode, majorCode) 查重，提前拦截避免撞库上唯一索引报 500
     */
    @Override
    public EnrollmentJuniorMajorMappingEntity findDuplicate(Integer year, String juniorCode, String majorCode, Long excludeId) {
        LambdaQueryWrapper<EnrollmentJuniorMajorMappingEntity> wrapper = new LambdaQueryWrapper<EnrollmentJuniorMajorMappingEntity>()
                .eq(EnrollmentJuniorMajorMappingEntity::getYear, year)
                .eq(EnrollmentJuniorMajorMappingEntity::getJuniorCode, juniorCode)
                .eq(EnrollmentJuniorMajorMappingEntity::getMajorCode, majorCode)
                .ne(excludeId != null, EnrollmentJuniorMajorMappingEntity::getId, excludeId)
                .last("LIMIT 1");
        return getOne(wrapper, false);
    }

    /**
     * 查询专科专业可报考的本科专业详情（包含考试科目和省控分数线）
     *
     * @param juniorName 专科专业名称
     * @return 专业对照详情
     */
    @Override
    public JuniorMajorMappingResp getJuniorMajorMappingDetail(String juniorName) {
        JuniorMajorMappingResp resp = new JuniorMajorMappingResp();
        resp.setJuniorName(juniorName);

        // 1. 查询该专科专业可报考的本科专业列表
        Map<String, Object> params = new HashMap<>();
        params.put("juniorName", juniorName);
        List<EnrollmentJuniorMajorMappingEntity> mappingList = baseMapper.getJuniorMajorMappingPage(new Page<>(1, 200), params).getRecords();

        if (CollectionUtils.isEmpty(mappingList)) {
            return resp;
        }

        // 同一专科专业可能同时挂新旧两个国标码（如 510201/610201），对照行会翻倍，按 majorCode 去重
        Map<String, EnrollmentJuniorMajorMappingEntity> distinctMajors = new LinkedHashMap<>();
        for (EnrollmentJuniorMajorMappingEntity mapping : mappingList) {
            if (StringUtils.isNotBlank(mapping.getMajorCode())) {
                distinctMajors.putIfAbsent(mapping.getMajorCode(), mapping);
            }
        }
        mappingList = new ArrayList<>(distinctMajors.values());

        // 查到了对照表就是一次「该专科专业的对照表被查看」，异步计数
        recordAttentionAsync(mappingList);

        // 2. 构建本科专业信息列表
        List<JuniorMajorMappingResp.MajorInfo> majorInfoList = mappingList.stream()
                .map(mapping -> {
                    JuniorMajorMappingResp.MajorInfo majorInfo = new JuniorMajorMappingResp.MajorInfo();
                    majorInfo.setMajorCode(mapping.getMajorCode());
                    majorInfo.setEnrollMajorCode(mapping.getEnrollMajorCode());
                    majorInfo.setMajorName(mapping.getMajorName());
                    majorInfo.setExamSubjectCode(mapping.getExamSubjectCode());
                    majorInfo.setExamSubject(mapping.getExamSubject());
                    majorInfo.setExamSubjectDisplay(mapping.getExamSubjectDisplay());
                    return majorInfo;
                })
                .collect(Collectors.toList());

        resp.setMajorList(majorInfoList);

        // 专科级热度（「该专业的对照表已经被 N 人次查询过」）：热度行粒度是 (year, junior_code) 且 major_code 为空；
        // 用 selectList 取首行而不是 getOne，并发首查理论上可能插出多行（见 mapper XML 注释）
        EnrollmentJuniorMajorMappingEntity first = mappingList.get(0);
        resp.setJuniorCode(first.getJuniorCode());
        if (first.getYear() != null && StringUtils.isNotBlank(first.getJuniorCode())) {
            List<EnrollmentMajorCompetitionHeatEntity> heatRows = competitionHeatMapper.selectList(
                    new LambdaQueryWrapper<EnrollmentMajorCompetitionHeatEntity>()
                            .eq(EnrollmentMajorCompetitionHeatEntity::getYear, first.getYear())
                            .eq(EnrollmentMajorCompetitionHeatEntity::getJuniorCode, first.getJuniorCode())
                            .and(w -> w.isNull(EnrollmentMajorCompetitionHeatEntity::getMajorCode)
                                    .or().eq(EnrollmentMajorCompetitionHeatEntity::getMajorCode, "")));
            resp.setAttentionCount(heatRows.isEmpty() ? 0 : heatRows.get(0).getAttentionCount());
        } else {
            resp.setAttentionCount(0);
        }

        // 3. 查询第一个本科专业的历年省控分数线（用于折线图）
        // 传国标码即可：EnrollmentScoreLineMapper 内部会把它翻成招考代号（本表存的是 D3 这类短代号）
        if (CollectionUtils.isNotEmpty(mappingList)) {
            String majorCode = mappingList.get(0).getMajorCode();
            List<Map<String, Object>> scoreLineChart = enrollmentScoreLineMapper.getScoreLineChart(
                    Map.of("majorCode", majorCode)
            );
            resp.setScoreLineChart(scoreLineChart);
        }

        return resp;
    }

    /**
     * 查询专业的历年省控分数线（用于折线图）
     *
     * @param majorCode 专业代码
     * @return 历年分数线列表
     */
    @Override
    public List<Map<String, Object>> getScoreLineChart(String majorCode) {
        return enrollmentScoreLineMapper.getScoreLineChart(Map.of("majorCode", majorCode));
    }

    /**
     * 专科专业→可报考本科专业筛选：一次请求拼齐整页数据
     */
    @Override
    public GetJuniorMajorFilterResp getJuniorMajorFilterList(String juniorName, Integer year, Integer scoreLineYear,
                                                             String examSubject, String schoolType) {
        GetJuniorMajorFilterResp resp = new GetJuniorMajorFilterResp();
        resp.setJuniorName(juniorName);
        resp.setJuniorCodes(new ArrayList<>());
        resp.setMajors(new ArrayList<>());
        resp.setTotal(0);
        if (StringUtils.isBlank(juniorName)) {
            return resp;
        }

        // 1. 年度：显式传入 > 对照表最大年度；该专科专业在目标年度没有对照数据时降级到它自己的最近年度
        Integer targetYear = year != null ? year : baseMapper.getLatestMappingYear(null);
        List<EnrollmentJuniorMajorMappingEntity> mappingList = targetYear == null
                ? Collections.emptyList() : baseMapper.getFilterMajorList(juniorName, targetYear);
        if (CollectionUtils.isEmpty(mappingList)) {
            Integer fallbackYear = baseMapper.getLatestMappingYear(juniorName);
            if (fallbackYear != null && !fallbackYear.equals(targetYear)) {
                targetYear = fallbackYear;
                mappingList = baseMapper.getFilterMajorList(juniorName, targetYear);
            }
        }
        if (targetYear == null || CollectionUtils.isEmpty(mappingList)) {
            return resp;
        }
        resp.setYear(targetYear);

        // 2. 同一个专科专业可能同时存在新旧两个国标码（如 510201/610201），两个码下各有一份对照行，
        //    按 major_code 合并，否则页面会把每个专业显示两遍
        Map<String, EnrollmentJuniorMajorMappingEntity> majorMap = new LinkedHashMap<>();
        Set<String> juniorCodes = new LinkedHashSet<>();
        for (EnrollmentJuniorMajorMappingEntity mapping : mappingList) {
            if (StringUtils.isBlank(mapping.getMajorCode())) {
                continue;
            }
            majorMap.putIfAbsent(mapping.getMajorCode(), mapping);
            if (StringUtils.isNotBlank(mapping.getJuniorCode())) {
                juniorCodes.add(mapping.getJuniorCode());
            }
        }
        if (majorMap.isEmpty()) {
            return resp;
        }
        resp.setJuniorCodes(new ArrayList<>(juniorCodes));
        // 同名专科专业挂新旧两个国标码时（510201/610201），对外默认取现行目录的码（码值更小）
        resp.setJuniorCode(juniorCodes.isEmpty() ? null : Collections.min(juniorCodes));

        // 3. 省控线：页面「⌞ 分数」列取的是上一年度，没有记录则显示「-」
        int scoreYear = scoreLineYear != null ? scoreLineYear : targetYear - 1;
        resp.setScoreLineYear(scoreYear);
        Map<String, Integer> scoreLineMap = loadScoreLineMap(majorMap.values(), scoreYear);

        // 4. 招生院校：报考年度取明细与公办/民办计数，上一年度只取计数用于同比
        List<SchoolMajorRow> schoolRows = baseMapper.getSchoolMajorRows(new ArrayList<>(majorMap.keySet()),
                Arrays.asList(targetYear, targetYear - 1));
        Map<String, List<SchoolMajorRow>> currentSchoolMap = new HashMap<>();
        Map<String, Set<String>> prevSchoolKeys = new HashMap<>();
        Map<String, int[]> prevCountMap = new HashMap<>();
        for (SchoolMajorRow row : schoolRows) {
            if (targetYear.equals(row.getYear())) {
                currentSchoolMap.computeIfAbsent(row.getMajorCode(), k -> new ArrayList<>()).add(row);
            } else {
                prevSchoolKeys.computeIfAbsent(row.getMajorCode(), k -> new HashSet<>()).add(schoolKey(row));
                int[] counts = prevCountMap.computeIfAbsent(row.getMajorCode(), k -> new int[2]);
                if (SchoolType.PUBLIC.equals(row.getSchoolType())) {
                    counts[0]++;
                } else if (SchoolType.PRIVATE.equals(row.getSchoolType())) {
                    counts[1]++;
                }
            }
        }

        // 5. 逐专业组装 + 筛选
        List<GetJuniorMajorFilterResp.MajorFilterItem> items = new ArrayList<>();
        for (EnrollmentJuniorMajorMappingEntity mapping : majorMap.values()) {
            GetJuniorMajorFilterResp.MajorFilterItem item = toFilterItem(mapping);
            Integer score = mapping.getEnrollMajorCode() == null
                    ? null : scoreLineMap.get(mapping.getEnrollMajorCode());
            item.setScoreLine(score);
            item.setScoreLineStatus(score != null ? ScoreLineStatus.SCORE : ScoreLineStatus.NOT_ENROLLED);

            List<GetJuniorMajorFilterResp.SchoolItem> schoolItems = buildSchoolItems(
                    currentSchoolMap.getOrDefault(mapping.getMajorCode(), Collections.emptyList()),
                    prevSchoolKeys.getOrDefault(mapping.getMajorCode(), Collections.emptySet()));
            int publicCount = 0;
            int privateCount = 0;
            int unknownCount = 0;
            for (GetJuniorMajorFilterResp.SchoolItem schoolItem : schoolItems) {
                if (SchoolType.PUBLIC.equals(schoolItem.getSchoolType())) {
                    publicCount++;
                } else if (SchoolType.PRIVATE.equals(schoolItem.getSchoolType())) {
                    privateCount++;
                } else {
                    unknownCount++;
                }
            }
            int[] prevCounts = prevCountMap.getOrDefault(mapping.getMajorCode(), new int[2]);
            item.setPublicSchoolCount(publicCount);
            item.setPrivateSchoolCount(privateCount);
            item.setUnknownSchoolCount(unknownCount);
            item.setTotalSchoolCount(schoolItems.size());
            item.setPrevPublicSchoolCount(prevCounts[0]);
            item.setPrevPrivateSchoolCount(prevCounts[1]);
            item.setPublicChange(publicCount - prevCounts[0]);
            item.setPrivateChange(privateCount - prevCounts[1]);
            item.setChangeText(buildChangeText(scoreYear, prevCounts[0], prevCounts[1], publicCount, privateCount));

            if (!matchExamSubject(item, examSubject) || !matchSchoolType(schoolType, publicCount, privateCount, unknownCount)) {
                continue;
            }
            item.setSchools(schoolItems);
            items.add(item);
        }

        // 6. 排序：省控线降序（未招生的排最后）→ 同分按国标码升序，与参考站逐行一致
        items.sort(Comparator
                .comparingInt((GetJuniorMajorFilterResp.MajorFilterItem item) -> item.getScoreLine() == null ? 1 : 0)
                .thenComparingInt(item -> item.getScoreLine() == null ? 0 : -item.getScoreLine())
                .thenComparing(item -> StringUtils.defaultString(item.getMajorCode())));

        resp.setMajors(items);
        resp.setTotal(items.size());
        return resp;
    }

    /**
     * 把对照表行转成展示项（不包含院校与省控线，由调用方回填）
     */
    private GetJuniorMajorFilterResp.MajorFilterItem toFilterItem(EnrollmentJuniorMajorMappingEntity mapping) {
        GetJuniorMajorFilterResp.MajorFilterItem item = new GetJuniorMajorFilterResp.MajorFilterItem();
        item.setEnrollMajorCode(mapping.getEnrollMajorCode());
        item.setMajorCode(mapping.getMajorCode());
        item.setMajorName(mapping.getMajorName());
        item.setExamSubjectCode(mapping.getExamSubjectCode());
        item.setExamSubject(mapping.getExamSubject());
        item.setExamSubjectDisplay(mapping.getExamSubjectDisplay());
        item.setSchools(new ArrayList<>());
        return item;
    }

    /**
     * 按招考代号装载省控线（enrollment_score_line.major_code 存的是 A8/48 这套代号）
     */
    private Map<String, Integer> loadScoreLineMap(Collection<EnrollmentJuniorMajorMappingEntity> mappings, int scoreYear) {
        List<String> enrollCodes = mappings.stream()
                .map(EnrollmentJuniorMajorMappingEntity::getEnrollMajorCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, Integer> scoreLineMap = new HashMap<>();
        if (CollectionUtils.isEmpty(enrollCodes)) {
            return scoreLineMap;
        }
        for (Map<String, Object> row : baseMapper.getScoreLineByEnrollCodes(enrollCodes, scoreYear)) {
            Object code = row.get("code");
            Object score = row.get("score");
            if (code != null && score instanceof Number) {
                scoreLineMap.put(String.valueOf(code), ((Number) score).intValue());
            }
        }
        return scoreLineMap;
    }

    /**
     * 组装报考年度的院校明细，并标出是延续招生还是新增
     */
    private List<GetJuniorMajorFilterResp.SchoolItem> buildSchoolItems(List<SchoolMajorRow> rows, Set<String> prevKeys) {
        List<GetJuniorMajorFilterResp.SchoolItem> items = new ArrayList<>();
        for (SchoolMajorRow row : rows) {
            GetJuniorMajorFilterResp.SchoolItem item = new GetJuniorMajorFilterResp.SchoolItem();
            item.setSchoolCode(row.getSchoolCode());
            item.setSchoolName(row.getSchoolName());
            item.setSchoolType(row.getSchoolType());
            item.setSchoolTypeName(schoolTypeName(row.getSchoolType()));
            item.setCity(StringUtils.trimToNull(row.getCity()));
            item.setChangeType(prevKeys.contains(schoolKey(row)) ? SchoolChange.KEPT : SchoolChange.NEW);
            items.add(item);
        }
        // 公办 → 民办 → 待定，与页面展开后的展示顺序一致
        items.sort(Comparator.comparingInt(item -> schoolTypeRank(item.getSchoolType())));
        return items;
    }

    /**
     * 同比文案：「与2026年相比，公办学校数量不变，民办学校数量增加3所。」
     */
    private String buildChangeText(int prevYear, int prevPublic, int prevPrivate, int publicCount, int privateCount) {
        if (prevPublic + prevPrivate == 0) {
            return "与" + prevYear + "年相比，" + prevYear + "年该专业未招生，本年新增" + (publicCount + privateCount) + "所院校招生。";
        }
        return "与" + prevYear + "年相比，公办学校数量" + changeWord(publicCount - prevPublic)
                + "，民办学校数量" + changeWord(privateCount - prevPrivate) + "。";
    }

    private String changeWord(int delta) {
        if (delta == 0) {
            return "不变";
        }
        return delta > 0 ? "增加" + delta + "所" : "减少" + (-delta) + "所";
    }

    private boolean matchExamSubject(GetJuniorMajorFilterResp.MajorFilterItem item, String examSubject) {
        if (StringUtils.isBlank(examSubject)) {
            return true;
        }
        return StringUtils.contains(item.getExamSubject(), examSubject);
    }

    private boolean matchSchoolType(String schoolType, int publicCount, int privateCount, int unknownCount) {
        if (StringUtils.isBlank(schoolType)) {
            return true;
        }
        String type = schoolType.trim().toLowerCase();
        if (SchoolType.PUBLIC.equals(type)) {
            return publicCount > 0;
        }
        if (SchoolType.PRIVATE.equals(type)) {
            return privateCount > 0;
        }
        if (SchoolType.UNKNOWN.equals(type)) {
            return unknownCount > 0;
        }
        return true;
    }

    private String schoolTypeName(String schoolType) {
        if (SchoolType.PUBLIC.equals(schoolType)) {
            return "公办";
        }
        if (SchoolType.PRIVATE.equals(schoolType)) {
            return "民办";
        }
        return "待定";
    }

    private int schoolTypeRank(String schoolType) {
        if (SchoolType.PUBLIC.equals(schoolType)) {
            return 1;
        }
        if (SchoolType.PRIVATE.equals(schoolType)) {
            return 2;
        }
        return 3;
    }

    /**
     * 院校去重键：优先院校代码（校名可能被截断或跨年更名），没有代码才用校名
     */
    private String schoolKey(SchoolMajorRow row) {
        return StringUtils.isNotBlank(row.getSchoolCode()) ? row.getSchoolCode() : StringUtils.defaultString(row.getSchoolName());
    }

    /**
     * 把本次查询命中的专科专业（按 year + junior_code 去重）计入竞争热度表的 attention_count。
     * 异步执行不阻断查询主链路；单条失败只记日志，不影响其他行。
     */
    private void recordAttentionAsync(List<EnrollmentJuniorMajorMappingEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        // 同一次查询会返回同一专科的几十行本科专业，按 (year, juniorCode) 折叠后才各计 1 次
        Map<String, EnrollmentJuniorMajorMappingEntity> distinct = records.stream()
                .filter(r -> r.getYear() != null && StringUtils.isNotBlank(r.getJuniorCode()))
                .collect(Collectors.toMap(
                        r -> r.getYear() + "|" + r.getJuniorCode(),
                        r -> r,
                        (a, b) -> a,
                        LinkedHashMap::new));
        if (distinct.isEmpty()) {
            return;
        }
        CompletableFuture.runAsync(() -> distinct.values().forEach(r -> {
            try {
                int updated = competitionHeatMapper.increaseJuniorAttention(r.getYear(), r.getJuniorCode());
                if (updated == 0) {
                    competitionHeatMapper.insertJuniorAttentionRow(r.getYear(), r.getJuniorCode(), r.getJuniorName());
                }
            } catch (Exception e) {
                log.warn("专业对照热度计数失败 year={} juniorCode={}: {}", r.getYear(), r.getJuniorCode(), e.getMessage());
            }
        }));
    }

    /**
     * 下载专业对照导入模板
     *
     * @param response 响应
     * @param year     目标导入年度，用于挑底稿年度
     * @param withData true 带上一年度数据做底稿，false 给空白模板
     */
    public void writeImportTemplate(HttpServletResponse response, Integer year, Boolean withData) {
        List<EnrollmentJuniorMajorMappingImportRow> rows = Boolean.TRUE.equals(withData)
                ? baseMapper.selectTemplateRows(year)
                : new ArrayList<>();
        if (CollectionUtils.isEmpty(rows)) {
            rows = new ArrayList<>();
        }
        String draft = "";
        if (Boolean.TRUE.equals(withData) && rows.get(0).getYear() != null) {
            draft = "-" + rows.get(0).getYear() + "年度底稿";
        }
        excelImportService.writeTemplate(response, "专业对照导入模板" + draft,
                EnrollmentJuniorMajorMappingImportRow.class, rows);
    }

    /**
     * 导入专业对照（按「年度 + 专科专业代码 + 本科专业代码」覆盖，可重复导入）
     * <p>
     * 对照表一年一份（2026 年 5600 行），年度更新时用「下载上年度底稿」改完导回最省事：
     * 业务键不变的行就是纯新增，变了的行按覆盖处理。模板里不带年度列，年度由页面选，
     * 避免用户把 2027 的数据填进 2026 的行。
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
        List<EnrollmentJuniorMajorMappingImportRow> rows =
                excelImportService.readRows(file, EnrollmentJuniorMajorMappingImportRow.class);
        EnrollmentImportResult result = excelImportService.importRows(
                rows,
                row -> EnrollmentExcelImportService.joinKey(year, trim(row.getJuniorCode()), trim(row.getMajorCode())),
                "专科专业代码 + 本科专业代码",
                this::validateImportRow,
                () -> new LinkedHashSet<>(baseMapper.selectKeysByYear(year)),
                batch -> baseMapper.upsertImportBatch(toEntities(batch, year), operator),
                null,
                Boolean.TRUE.equals(skipInvalid));
        log.info("专业对照 {} 年度导入：{}", year, result.getMessage());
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
    private void validateImportRow(int rowNo, EnrollmentJuniorMajorMappingImportRow row,
                                   List<EnrollmentImportError> errors) {
        EnrollmentExcelImportService.requireText(rowNo, row.getJuniorCode(), "专科专业代码", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getJuniorCode(), "专科专业代码", 20, errors);
        EnrollmentExcelImportService.requireText(rowNo, row.getJuniorName(), "专科专业名称", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getJuniorName(), "专科专业名称", 100, errors);
        EnrollmentExcelImportService.requireText(rowNo, row.getMajorCode(), "本科专业代码", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getMajorCode(), "本科专业代码", 20, errors);
        EnrollmentExcelImportService.requireText(rowNo, row.getMajorName(), "本科专业名称", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getMajorName(), "本科专业名称", 100, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getEnrollMajorCode(), "招考专业代号", 8, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getExamSubjectCode(), "专业基础课代码", 8, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getExamSubject(), "考试科目", 100, errors);
    }

    /**
     * 模板行 -> 实体，年度由页面参数统一注入
     *
     * @param rows 模板行
     * @param year 年度
     * @return 实体列表
     */
    private List<EnrollmentJuniorMajorMappingEntity> toEntities(List<EnrollmentJuniorMajorMappingImportRow> rows,
                                                              Integer year) {
        List<EnrollmentJuniorMajorMappingEntity> list = new ArrayList<>(rows.size());
        for (EnrollmentJuniorMajorMappingImportRow row : rows) {
            EnrollmentJuniorMajorMappingEntity entity = new EnrollmentJuniorMajorMappingEntity();
            entity.setJuniorCode(trim(row.getJuniorCode()));
            entity.setJuniorName(trim(row.getJuniorName()));
            entity.setMajorCode(trim(row.getMajorCode()));
            entity.setMajorName(trim(row.getMajorName()));
            entity.setEnrollMajorCode(trim(row.getEnrollMajorCode()));
            entity.setExamSubjectCode(trim(row.getExamSubjectCode()));
            entity.setExamSubject(trim(row.getExamSubject()));
            entity.setYear(year);
            list.add(entity);
        }
        return list;
    }

    /**
     * 去首尾空白，避免「 510201 」这类看不见的差异把业务键写成两条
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
    private Map<String, Object> buildQueryParams(GetJuniorMajorMappingPageReq req) {
        Map<String, Object> params = new HashMap<>();

        if (req.getYear() != null) {
            params.put("year", req.getYear());
        }
        if (StringUtils.isNotBlank(req.getJuniorName())) {
            params.put("juniorName", req.getJuniorName());
        }
        if (StringUtils.isNotBlank(req.getMajorName())) {
            params.put("majorName", req.getMajorName());
        }
        if (StringUtils.isNotBlank(req.getExamSubject())) {
            params.put("examSubject", req.getExamSubject());
        }

        return params;
    }
}
