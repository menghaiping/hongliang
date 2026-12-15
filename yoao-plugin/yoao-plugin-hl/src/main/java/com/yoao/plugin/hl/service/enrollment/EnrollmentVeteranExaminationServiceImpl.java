package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportError;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentVeteranExaminationImportRow;
import com.yoao.plugin.hl.dto.enrollment.GetVeteranExaminationPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentVeteranExaminationEntity;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentVeteranExaminationMapper;
import com.yoao.plugin.hl.util.EnrollmentMajorNameUtils;
import com.yoao.plugin.hl.vo.enrollment.GetVeteranExamBoardResp;
import com.yoao.plugin.hl.vo.enrollment.GetVeteranExaminationPageResp;
import com.yoao.plugin.hl.vo.enrollment.VeteranExamRow;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * <p>
 * 退役士兵考查 Service 实现类
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Service
@Slf4j
public class EnrollmentVeteranExaminationServiceImpl extends ServiceImpl<EnrollmentVeteranExaminationMapper, EnrollmentVeteranExaminationEntity> implements IEnrollmentVeteranExaminationService {

    @Autowired
    private EnrollmentExcelImportService excelImportService;

    /**
     * 院校类别的合法取值，与 enrollment_dict 的 school_type 字典一致；
     * 模板里已用下拉限制，这里再校一次，防止用户粘贴进来
     */
    private static final Set<String> SCHOOL_TYPE_ALLOWED =
            new LinkedHashSet<>(Arrays.asList("公办", "民办"));

    /**
     * 备注里的「牵头高校：XXX」，结尾可能直接接到字符串末尾，也可能后面跟分号/句号
     */
    private static final Pattern LEADING_SCHOOL_PATTERN =
            Pattern.compile("牵头高校[：:]\\s*([^；;。\\s]+)");

    /**
     * 专业名后缀（(师范)、（学制三年））：归一基名时要去掉
     */
    private static final Pattern MAJOR_NAME_SUFFIX_PATTERN = Pattern.compile("[（(].*$");

    /**
     * 分页查询退役士兵考查列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    @Override
    public IPage<GetVeteranExaminationPageResp> getVeteranExaminationPage(GetVeteranExaminationPageReq req) {
        IPage<EnrollmentVeteranExaminationEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = buildQueryParams(req);

        IPage<EnrollmentVeteranExaminationEntity> result = baseMapper.getVeteranExaminationPage(page, params);

        if (CollectionUtils.isNotEmpty(result.getRecords())) {
            return result.convert(e -> CopierCopyUtils.convertTo(e, GetVeteranExaminationPageResp.class));
        }
        return result.convert(e -> CopierCopyUtils.convertTo(e, GetVeteranExaminationPageResp.class));
    }

    /**
     * 查询考查类别列表（用于筛选）
     *
     * @param year 年份
     * @return 考查类别列表
     */
    @Override
    public List<String> getExaminationCategoryList(Integer year) {
        return baseMapper.getExaminationCategoryList(year);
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
     * 查询退役士兵考查统计
     *
     * @param req 查询请求
     * @return 统计结果
     */
    @Override
    public Map<String, Object> getVeteranExaminationStatistics(GetVeteranExaminationPageReq req) {
        Map<String, Object> params = buildQueryParams(req);
        return baseMapper.getVeteranExaminationStatistics(params);
    }

    /**
     * 查询联合考查页数据（门户页面整页）
     *
     * @param majorName 专业名称（页面输入框）
     * @param year      年度（可选，默认该专业最新有数据的年度）
     * @return 联合考查页数据
     */
    @Override
    public GetVeteranExamBoardResp getVeteranExamBoard(String majorName, Integer year) {
        GetVeteranExamBoardResp resp = new GetVeteranExamBoardResp();
        String baseName = normalizeBaseMajorName(majorName);
        if (StringUtils.isBlank(baseName)) {
            return resp;
        }

        // 1. 年度：显式传入优先，其次该专业最新有数据的年度
        List<Integer> years = baseMapper.getVeteranYearsByMajor(baseName);
        resp.setYears(years);
        Integer targetYear = year;
        if (targetYear == null || !years.contains(targetYear)) {
            targetYear = years.isEmpty() ? null : years.get(0);
        }
        if (targetYear == null) {
            return resp;
        }
        resp.setYear(targetYear);
        resp.setMajorName(baseName);

        // 2. 该专业（基名）的全部考查行
        List<VeteranExamRow> rows = baseMapper.getVeteranExamRows(baseName, targetYear);
        if (CollectionUtils.isEmpty(rows)) {
            return resp;
        }
        resp.setHasData(true);

        // 命中的原始专业名（带(师范)这类后缀的也要告知前端）
        List<String> matchedNames = rows.stream()
                .map(VeteranExamRow::getMajorName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        resp.setMatchedMajorNames(matchedNames);

        // 3. 考查类别：先按出现次数定类别码，再在同类下取最频繁且不是专业名的类别名
        String categoryCode = resolveCategoryCode(rows);
        resp.setExaminationCategoryCode(categoryCode);
        resp.setExaminationCategory(resolveCategoryName(rows, categoryCode, matchedNames));

        // 4. 牵头高校：备注里「牵头高校：XXX」出现最多的那个
        String leadingSchoolName = resolveLeadingSchool(rows);

        // 5. 配合高校：校名去重 + 剔除牵头校 + 拼音序编号
        List<GetVeteranExamBoardResp.PartnerSchool> partners = buildPartnerSchools(rows, leadingSchoolName);
        resp.setPartnerSchools(partners);
        resp.setPartnerSchoolCount(partners.size());

        int totalPlan = 0;
        for (VeteranExamRow row : rows) {
            if (row.getPlanCount() != null) {
                totalPlan += row.getPlanCount();
            }
        }
        resp.setTotalPlanCount(totalPlan);

        // 6. 牵头高校（备注里只有校名，代码与性质回院校字典补）
        if (StringUtils.isNotBlank(leadingSchoolName)) {
            GetVeteranExamBoardResp.LeadingSchool leading = new GetVeteranExamBoardResp.LeadingSchool();
            leading.setSchoolName(leadingSchoolName);
            VeteranExamRow dict = baseMapper.getVeteranSchoolDict(leadingSchoolName);
            if (dict != null) {
                leading.setSchoolCode(dict.getSchoolCode());
                leading.setSchoolType(dict.getSchoolType());
            }
            resp.setLeadingSchool(leading);
            resp.setLeadingSchoolCount(1);
        } else {
            resp.setLeadingSchoolCount(0);
        }

        // 7. 考查方案链接（documents 是数据中心的表，缺失或不可访问时不能把整页接口带崩）
        resp.setExamPlanUrl(loadExamPlanUrl(targetYear));
        return resp;
    }

    /**
     * 查考查方案文档链接，查不到或表不可用都返回 null
     *
     * @param year 年度
     * @return 文档链接
     */
    private String loadExamPlanUrl(Integer year) {
        try {
            return baseMapper.getExamPlanUrl(year);
        } catch (Exception e) {
            log.warn("查询考查方案文档链接失败，year={}", year, e);
            return null;
        }
    }

    /**
     * 专业名归一：去空格/零宽字符后再去掉「(师范)」「（学制三年）」这类括号后缀
     *
     * @param majorName 原始专业名
     * @return 专业基名
     */
    private String normalizeBaseMajorName(String majorName) {
        String normalized = EnrollmentMajorNameUtils.normalize(majorName);
        if (StringUtils.isBlank(normalized)) {
            return "";
        }
        return MAJOR_NAME_SUFFIX_PATTERN.matcher(normalized).replaceAll("").trim();
    }

    /**
     * 取出现次数最多的考查类别码
     *
     * @param rows 考查行
     * @return 类别码
     */
    private String resolveCategoryCode(List<VeteranExamRow> rows) {
        Map<String, Long> counter = rows.stream()
                .map(VeteranExamRow::getExaminationCategoryCode)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.groupingBy(code -> code, Collectors.counting()));
        return counter.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    /**
     * 取规范考查类别名：同类别码下出现最频繁、且不等于任何专业名的那个。
     * 源表里部分行的 category 被错填成了专业名（如「计算机应用工程」「计算机科学与技术(师范)」），
     * 直接拿第一行会把页面上的「考查类别」显示成专业名。
     *
     * @param rows        考查行
     * @param categoryCode 类别码
     * @param majorNames  命中的专业名
     * @return 考查类别名
     */
    private String resolveCategoryName(List<VeteranExamRow> rows, String categoryCode, List<String> majorNames) {
        Set<String> nameSet = new LinkedHashSet<>(majorNames);
        Map<String, Long> counter = rows.stream()
                .filter(row -> categoryCode == null || categoryCode.equals(row.getExaminationCategoryCode()))
                .map(VeteranExamRow::getExaminationCategory)
                .filter(StringUtils::isNotBlank)
                .filter(category -> !nameSet.contains(category))
                .collect(Collectors.groupingBy(category -> category, Collectors.counting()));
        return counter.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    /**
     * 从备注里抽牵头高校，取出现次数最多的那个
     *
     * @param rows 考查行
     * @return 牵头高校名称
     */
    private String resolveLeadingSchool(List<VeteranExamRow> rows) {
        Map<String, Long> counter = rows.stream()
                .map(row -> extractLeadingSchool(row.getRemark()))
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.groupingBy(name -> name, Collectors.counting()));
        return counter.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    /**
     * 从备注文本抽「牵头高校：XXX」
     *
     * @param remark 备注
     * @return 牵头高校名称
     */
    private String extractLeadingSchool(String remark) {
        if (StringUtils.isBlank(remark)) {
            return null;
        }
        Matcher matcher = LEADING_SCHOOL_PATTERN.matcher(remark);
        return matcher.find() ? StringUtils.trimToNull(matcher.group(1)) : null;
    }

    /**
     * 组装配合高校：校名去重、剔除牵头校、按拼音序编号
     *
     * @param rows              考查行
     * @param leadingSchoolName 牵头高校名称
     * @return 配合高校列表
     */
    private List<GetVeteranExamBoardResp.PartnerSchool> buildPartnerSchools(List<VeteranExamRow> rows,
                                                                            String leadingSchoolName) {
        Map<String, VeteranExamRow> distinct = new LinkedHashMap<>();
        for (VeteranExamRow row : rows) {
            if (StringUtils.isBlank(row.getSchoolName())) {
                continue;
            }
            if (StringUtils.equals(leadingSchoolName, row.getSchoolName())) {
                continue;
            }
            distinct.putIfAbsent(row.getSchoolName(), row);
        }

        // 库的 collation 是 en_US.utf8，直接 ORDER BY 得到的是字节序，与页面上的拼音序对不上，所以在这里排
        Collator collator = Collator.getInstance(Locale.CHINA);
        List<String> schoolNames = new ArrayList<>(distinct.keySet());
        schoolNames.sort(collator::compare);

        List<GetVeteranExamBoardResp.PartnerSchool> partners = new ArrayList<>(schoolNames.size());
        int seq = 1;
        for (String schoolName : schoolNames) {
            VeteranExamRow row = distinct.get(schoolName);
            GetVeteranExamBoardResp.PartnerSchool partner = new GetVeteranExamBoardResp.PartnerSchool();
            partner.setSeq(seq++);
            partner.setSchoolCode(row.getSchoolCode());
            partner.setSchoolName(schoolName);
            partner.setSchoolType(row.getSchoolType());
            partners.add(partner);
        }
        return partners;
    }

    /**
     * 下载退役士兵考查导入模板
     *
     * @param response 响应
     * @param year     目标导入年度，用于挑底稿年度
     * @param withData true 带上一年度数据做底稿，false 给空白模板
     */
    public void writeImportTemplate(HttpServletResponse response, Integer year, Boolean withData) {
        List<EnrollmentVeteranExaminationImportRow> rows = Boolean.TRUE.equals(withData)
                ? baseMapper.selectTemplateRows(year)
                : new ArrayList<>();
        if (CollectionUtils.isEmpty(rows)) {
            rows = new ArrayList<>();
        }
        String draft = "";
        if (Boolean.TRUE.equals(withData) && rows.get(0).getYear() != null) {
            draft = "-" + rows.get(0).getYear() + "年度底稿";
        }
        excelImportService.writeTemplate(response, "退役士兵考查导入模板" + draft,
                EnrollmentVeteranExaminationImportRow.class, rows);
    }

    /**
     * 导入退役士兵考查（按「年度 + 院校代码 + 专业名称 + 考查类别代码」覆盖，可重复导入）
     * <p>
     * 备注里存着「牵头高校：XXX」这类联合考查信息，导入会整行覆盖 remark：
     * 用底稿改再导回没问题；拿官方新表整批导入时，若新表备注列空着，旧备注会被清空。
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
        List<EnrollmentVeteranExaminationImportRow> rows =
                excelImportService.readRows(file, EnrollmentVeteranExaminationImportRow.class);
        EnrollmentImportResult result = excelImportService.importRows(
                rows,
                row -> EnrollmentExcelImportService.joinKey(year, trim(row.getSchoolCode()),
                        trim(row.getMajorName()), trim(row.getExaminationCategoryCode())),
                "院校代码 + 专业名称 + 考查类别代码",
                this::validateImportRow,
                () -> new LinkedHashSet<>(baseMapper.selectKeysByYear(year)),
                batch -> baseMapper.upsertImportBatch(toEntities(batch, year), operator),
                null,
                Boolean.TRUE.equals(skipInvalid));
        log.info("退役士兵考查 {} 年度导入：{}", year, result.getMessage());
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
    private void validateImportRow(int rowNo, EnrollmentVeteranExaminationImportRow row,
                                   List<EnrollmentImportError> errors) {
        EnrollmentExcelImportService.requireText(rowNo, row.getSchoolCode(), "院校代码", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getSchoolCode(), "院校代码", 20, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getSchoolName(), "院校名称", 100, errors);
        EnrollmentExcelImportService.requireInSet(rowNo, row.getSchoolType(), "院校类别",
                SCHOOL_TYPE_ALLOWED, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getMajorCode(), "专业代码", 20, errors);
        EnrollmentExcelImportService.requireText(rowNo, row.getMajorName(), "专业名称", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getMajorName(), "专业名称", 100, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getExaminationCategory(), "考查类别", 100, errors);
        EnrollmentExcelImportService.requireText(rowNo, row.getExaminationCategoryCode(), "考查类别代码", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getExaminationCategoryCode(), "考查类别代码", 20, errors);
        EnrollmentExcelImportService.requireIntRange(rowNo, row.getPlanCount(), "招生计划人数", 0, 1000000, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getDurationYears(), "学制", 20, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getTuitionFee(), "学费", 50, errors);
    }

    /**
     * 模板行 -> 实体，年度由页面参数统一注入
     *
     * @param rows 模板行
     * @param year 年度
     * @return 实体列表
     */
    private List<EnrollmentVeteranExaminationEntity> toEntities(List<EnrollmentVeteranExaminationImportRow> rows,
                                                               Integer year) {
        List<EnrollmentVeteranExaminationEntity> list = new ArrayList<>(rows.size());
        for (EnrollmentVeteranExaminationImportRow row : rows) {
            EnrollmentVeteranExaminationEntity entity = new EnrollmentVeteranExaminationEntity();
            entity.setSchoolCode(trim(row.getSchoolCode()));
            entity.setSchoolName(trim(row.getSchoolName()));
            entity.setSchoolType(trim(row.getSchoolType()));
            entity.setMajorCode(trim(row.getMajorCode()));
            entity.setMajorName(trim(row.getMajorName()));
            entity.setExaminationCategory(trim(row.getExaminationCategory()));
            entity.setExaminationCategoryCode(trim(row.getExaminationCategoryCode()));
            entity.setPlanCount(row.getPlanCount());
            entity.setDurationYears(trim(row.getDurationYears()));
            entity.setTuitionFee(trim(row.getTuitionFee()));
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
    private Map<String, Object> buildQueryParams(GetVeteranExaminationPageReq req) {
        Map<String, Object> params = new HashMap<>();

        if (req.getYear() != null) {
            params.put("year", req.getYear());
        }
        if (StringUtils.isNotBlank(req.getSchoolName())) {
            params.put("schoolName", req.getSchoolName());
        }
        if (StringUtils.isNotBlank(req.getMajorName())) {
            params.put("majorName", req.getMajorName());
        }
        if (StringUtils.isNotBlank(req.getExaminationCategory())) {
            params.put("examinationCategory", req.getExaminationCategory());
        }
        if (StringUtils.isNotBlank(req.getSchoolType())) {
            params.put("schoolType", req.getSchoolType());
        }

        return params;
    }
}
