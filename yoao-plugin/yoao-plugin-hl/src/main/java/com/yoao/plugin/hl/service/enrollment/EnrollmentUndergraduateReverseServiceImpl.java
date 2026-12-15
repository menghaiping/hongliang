package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yoao.plugin.hl.dto.enrollment.GetUndergraduateReverseQueryReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentJuniorMajorMappingEntity;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentUndergraduateReverseMapper;
import com.yoao.plugin.hl.util.EnrollmentMajorNameUtils;
import com.yoao.plugin.hl.vo.enrollment.GetUndergraduateReverseBoardResp;
import com.yoao.plugin.hl.vo.enrollment.GetUndergraduateReverseQueryResp;
import com.yoao.plugin.hl.vo.enrollment.ScoreLineChartResp;
import com.yoao.plugin.hl.vo.enrollment.UndergraduateReverseRow;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.Collator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * <p>
 * 本科反向查询 Service 实现类
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Service
@Slf4j
public class EnrollmentUndergraduateReverseServiceImpl extends ServiceImpl<EnrollmentUndergraduateReverseMapper, EnrollmentJuniorMajorMappingEntity> implements IEnrollmentUndergraduateReverseService {

    /**
     * 本科专业名括号后缀：「计算机应用工程（本科层次职业教育专业）」里那一段，归一基名时要剥掉
     */
    private static final Pattern MAJOR_SUFFIX = Pattern.compile("[（(].*$");

    /**
     * 河南专升本统考 = 公共英语 150 + 专业基础课 150，「公共英语」不在官方对照表里，拼在接口层
     */
    private static final String EXAM_SUBJECT_PREFIX = "公共英语，";

    /**
     * 专业基础课的分隔符：源数据里多科目用半角/全角空格拼（如「教育学 心理学」），
     * 而页面一律用顿号，这里统一成顿号
     */
    private static final Pattern SUBJECT_SEPARATOR = Pattern.compile("[ \\t\u3000]+");

    /**
     * 源数据本身已带顿号时（如「大学语文、 专业英语」），上面那次替换会堆出「、、」，这里收敛掉
     */
    private static final Pattern SUBJECT_DUP_SEPARATOR = Pattern.compile("、{2,}");

    @Autowired
    private EnrollmentMajorAttentionRecorder attentionRecorder;

    /**
     * 分页查询本科反向查询列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    @Override
    public IPage<EnrollmentJuniorMajorMappingEntity> getUndergraduateReversePage(GetUndergraduateReverseQueryReq req) {
        IPage<EnrollmentJuniorMajorMappingEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = buildQueryParams(req);
        return baseMapper.getUndergraduateReversePage(page, params);
    }

    /**
     * 查询本科专业可接收的专科专业列表
     *
     * @param majorCode 本科专业代码
     * @param year      年份
     * @return 查询结果
     */
    @Override
    public GetUndergraduateReverseQueryResp getJuniorMajorListByMajorCode(String majorCode, Integer year) {
        GetUndergraduateReverseQueryResp resp = new GetUndergraduateReverseQueryResp();

        if (StringUtils.isBlank(majorCode) || year == null) {
            return resp;
        }

        // 1. 查询该本科专业的第一条记录获取专业名称
        Map<String, Object> params = new HashMap<>();
        params.put("majorCode", majorCode);
        params.put("year", year);
        IPage<EnrollmentJuniorMajorMappingEntity> page = baseMapper.getUndergraduateReversePage(new Page<>(1, 1), params);

        if (page.getRecords().isEmpty()) {
            return resp;
        }

        EnrollmentJuniorMajorMappingEntity first = page.getRecords().get(0);
        resp.setMajorCode(first.getMajorCode());
        resp.setMajorName(first.getMajorName());
        resp.setYear(first.getYear());

        // 2. 查询可接收的专科专业列表
        List<GetUndergraduateReverseQueryResp.JuniorMajorInfo> juniorMajorList = baseMapper.getJuniorMajorListByMajorCode(majorCode, year);
        resp.setJuniorMajorList(juniorMajorList);

        return resp;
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
     * 查询本科专业统计信息
     *
     * @param req 查询请求
     * @return 统计结果
     */
    @Override
    public Map<String, Object> getUndergraduateStatistics(GetUndergraduateReverseQueryReq req) {
        Map<String, Object> params = buildQueryParams(req);
        return baseMapper.getUndergraduateStatistics(params);
    }

    /**
     * 按本科专业名 + 年度一次返回整页数据（门户页「本科反向查询」）
     * <p>
     * 1) 先按基名精确匹配，命中不了再走关键词模糊兜底（用户可能只输「计算机」）；
     * 2) 专科专业按名称去重后合并国标码，再按拼音序编号——“软件技术”这类专业同时挂了新旧三个码，
     *    不去重就会在页面上出现三次；
     * 3) 省控线按招考代号取全年度，不受页面年度限制（页面年度 2027 的省控线还没出）；
     * 4) 热度与其它门户页同口径：异步自增 + 跨年度汇总读回。
     *
     * @param majorName 本科专业名称
     * @param year      年度，为空时取对照表最新年度
     * @return 整页数据
     */
    @Override
    public GetUndergraduateReverseBoardResp getReverseBoard(String majorName, Integer year) {
        GetUndergraduateReverseBoardResp resp = new GetUndergraduateReverseBoardResp();
        resp.setJuniorMajors(new ArrayList<>());
        resp.setMatchedMajorNames(new ArrayList<>());
        resp.setScoreLines(new ArrayList<>());
        resp.setJuniorCount(0);
        resp.setHasData(false);
        resp.setHeat(0);

        List<Integer> years = baseMapper.getReverseYears();
        resp.setYears(years == null ? new ArrayList<>() : years);
        if (CollectionUtils.isEmpty(years)) {
            return resp;
        }

        // 页面年度：显式传入且该年度有对照数据才用，否则退到最新年度
        Integer targetYear = year != null && years.contains(year) ? year : years.get(0);
        resp.setYear(targetYear);

        String baseName = toBaseName(majorName);
        if (baseName.isEmpty()) {
            return resp;
        }

        List<UndergraduateReverseRow> rows = baseMapper.getReverseRows(baseName, targetYear);
        if (CollectionUtils.isEmpty(rows)) {
            String best = baseMapper.getReverseBestMajorName(baseName, targetYear);
            if (StringUtils.isNotBlank(best)) {
                baseName = best;
                rows = baseMapper.getReverseRows(baseName, targetYear);
            }
        }

        resp.setMajorName(baseName);
        if (CollectionUtils.isEmpty(rows)) {
            recordMajorAttentionAsync(baseName, years.get(0));
            resp.setHeat(majorHeat(baseName));
            return resp;
        }

        // 代号码与科目：整体一致，个别行可能缺字段，取第一条非空值
        String enrollMajorCode = firstNonBlank(rows, UndergraduateReverseRow::getEnrollMajorCode);
        String examSubject = normalizeExamSubject(firstNonBlank(rows, UndergraduateReverseRow::getExamSubject));
        resp.setEnrollMajorCode(enrollMajorCode);
        resp.setExamSubjectCode(firstNonBlank(rows, UndergraduateReverseRow::getExamSubjectCode));
        resp.setExamSubject(examSubject);
        resp.setExamSubjectDisplay(StringUtils.isBlank(examSubject) ? null : EXAM_SUBJECT_PREFIX + examSubject);

        // 「本专业存在多个名称」：省控线是按招考代号聚合的，所以这里也按代号取同年度全部名称
        resp.setMatchedMajorNames(buildRelatedMajorNames(enrollMajorCode, targetYear));

        List<GetUndergraduateReverseBoardResp.JuniorMajor> juniors = buildJuniorMajors(rows, examSubject);
        resp.setJuniorMajors(juniors);
        resp.setJuniorCount(juniors.size());

        List<ScoreLineChartResp.ScoreLinePoint> points = StringUtils.isBlank(enrollMajorCode)
                ? null : baseMapper.getScoreLineByEnrollCode(enrollMajorCode);
        if (CollectionUtils.isNotEmpty(points)) {
            resp.setScoreLines(points);
            resp.setScoreLineStartYear(points.get(0).getYear());
            resp.setScoreLineEndYear(points.get(points.size() - 1).getYear());
        }

        resp.setHasData(true);
        recordMajorAttentionAsync(baseName, years.get(0));
        resp.setHeat(majorHeat(baseName));
        return resp;
    }

    /**
     * 构建「本专业存在多个名称」的提示名称集合
     *
     * @param enrollMajorCode 招考代号
     * @param year            年度
     * @return 扁名后去重并按拼音序排好的名称集合，代号为空时返回空集合
     */
    private List<String> buildRelatedMajorNames(String enrollMajorCode, Integer year) {
        List<String> names = new ArrayList<>();
        if (StringUtils.isBlank(enrollMajorCode)) {
            return names;
        }
        List<String> related = baseMapper.getRelatedMajorNames(enrollMajorCode, year);
        if (CollectionUtils.isEmpty(related)) {
            return names;
        }
        Collator collator = Collator.getInstance(Locale.CHINA);
        for (String raw : related) {
            String name = EnrollmentMajorNameUtils.normalize(raw);
            if (StringUtils.isNotBlank(name) && !names.contains(name)) {
                names.add(name);
            }
        }
        names.sort(collator::compare);
        return names;
    }

    /**
     * 把对照行折叠成页面上的专科专业砖块
     * <p>
     * 库的 collation 是 en_US.utf8，ORDER BY 给的是字节序（「智能制造装备技术」会排到
     * 「智能医疗装备技术」前面），与页面拼音序对不上，所以排序和编号都在这里做。
     *
     * @param rows        对照行
     * @param examSubject 专业基础课名称
     * @return 按拼音序编号好的专科专业列表
     */
    private List<GetUndergraduateReverseBoardResp.JuniorMajor> buildJuniorMajors(
            List<UndergraduateReverseRow> rows, String examSubject) {
        Map<String, Set<String>> codesByName = new LinkedHashMap<>();
        for (UndergraduateReverseRow row : rows) {
            String name = EnrollmentMajorNameUtils.normalize(row.getJuniorName());
            if (StringUtils.isBlank(name)) {
                continue;
            }
            Set<String> codes = codesByName.computeIfAbsent(name, key -> new LinkedHashSet<>());
            if (StringUtils.isNotBlank(row.getJuniorCode())) {
                codes.add(row.getJuniorCode().trim());
            }
        }

        Collator collator = Collator.getInstance(Locale.CHINA);
        List<String> names = new ArrayList<>(codesByName.keySet());
        names.sort(collator::compare);

        String display = StringUtils.isBlank(examSubject) ? null : EXAM_SUBJECT_PREFIX + examSubject;
        List<GetUndergraduateReverseBoardResp.JuniorMajor> result = new ArrayList<>(names.size());
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i);
            GetUndergraduateReverseBoardResp.JuniorMajor item = new GetUndergraduateReverseBoardResp.JuniorMajor();
            item.setSeq(i + 1);
            item.setJuniorName(name);
            item.setJuniorCodes(new ArrayList<>(codesByName.get(name)));
            item.setExamSubject(display);
            result.add(item);
        }
        return result;
    }

    /**
     * 取第一个非空字段值
     *
     * @param rows   对照行
     * @param getter 字段取值器
     * @return 第一个非空值，全为空时返回 null
     */
    private String firstNonBlank(List<UndergraduateReverseRow> rows, Function<UndergraduateReverseRow, String> getter) {
        for (UndergraduateReverseRow row : rows) {
            String value = getter.apply(row);
            if (StringUtils.isNotBlank(value)) {
                return value.trim();
            }
        }
        return null;
    }

    /**
     * 专业基础课名归一：源数据里多科目用空格拼（「教育学 心理学」），统一成顿号；
     * 已经带顿号的（「大学语文、 专业英语」）去重分隔符。
     *
     * @param examSubject 原始科目名
     * @return 归一后的科目名，入参为空时返回 null
     */
    private String normalizeExamSubject(String examSubject) {
        if (StringUtils.isBlank(examSubject)) {
            return null;
        }
        String normalized = SUBJECT_SEPARATOR.matcher(examSubject.trim()).replaceAll("、");
        return SUBJECT_DUP_SEPARATOR.matcher(normalized).replaceAll("、");
    }

    /**
     * 本科专业名归一为基名：剥掉括号后缀，再去掉空格与零宽字符
     *
     * @param majorName 专业名称
     * @return 基名，入参为空时返回空串
     */
    private String toBaseName(String majorName) {
        if (StringUtils.isBlank(majorName)) {
            return "";
        }
        return EnrollmentMajorNameUtils.normalize(MAJOR_SUFFIX.matcher(majorName).replaceAll(""));
    }

    /**
     * 读热度：热度表按 (year, major_name) 存，而本页面不分年度，所以跨年度汇总
     *
     * @param baseName 归一后的专业基名
     * @return 人次，无数据时为 0
     */
    private Integer majorHeat(String baseName) {
        if (StringUtils.isEmpty(baseName)) {
            return 0;
        }
        // 计数已迁到日采样表（enrollment_major_attention_daily），本页不分年度故跨年汇总
        return attentionRecorder.getAttentionTotal(baseName);
    }

    /**
     * 把本次查询计入热度表：落地年度用对照表最新年度，
     * 这样与「专业招生计划」「院校招生计划」等页面的同年度查询会累加到同一行。
     * 异步执行不阻断查询主链路，失败只记日志。
     *
     * @param baseName 归一后的专业基名
     * @param year     落地年度
     */
    private void recordMajorAttentionAsync(String baseName, Integer year) {
        if (StringUtils.isEmpty(baseName) || year == null) {
            return;
        }
        attentionRecorder.recordAsync(year, baseName);
    }

    /**
     * 构建查询参数
     *
     * @param req 查询请求
     * @return 查询参数Map
     */
    private Map<String, Object> buildQueryParams(GetUndergraduateReverseQueryReq req) {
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
        if (StringUtils.isNotBlank(req.getJuniorName())) {
            params.put("juniorName", req.getJuniorName());
        }
        if (StringUtils.isNotBlank(req.getExamSubject())) {
            params.put("examSubject", req.getExamSubject());
        }

        return params;
    }
}
