package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportError;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentSchoolMajorImportRow;
import com.yoao.plugin.hl.dto.enrollment.GetEnrollmentSchoolMajorPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentSchoolMajorEntity;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentSchoolMajorMapper;
import com.yoao.plugin.hl.util.EnrollmentMajorNameUtils;
import com.yoao.plugin.hl.vo.enrollment.EnrollmentSchoolMajorSummaryVO;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolMajorPageResp;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolMajorStatResp;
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
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 院校招生专业 Service 实现类
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Service
@Slf4j
public class EnrollmentSchoolMajorServiceImpl extends ServiceImpl<EnrollmentSchoolMajorMapper, EnrollmentSchoolMajorEntity> implements IEnrollmentSchoolMajorService {

    @Autowired
    private EnrollmentMajorAttentionRecorder attentionRecorder;

    @Autowired
    private EnrollmentExcelImportService excelImportService;

    /**
     * 院校类别的合法取值，与 enrollment_dict 的 school_type 字典一致；
     * 模板里已用下拉限制，这里再校一次，防止用户粘贴进来
     */
    private static final Set<String> SCHOOL_TYPE_ALLOWED =
            new LinkedHashSet<>(Arrays.asList("公办", "民办"));

    /**
     * 分页查询院校招生计划
     *
     * @param req 查询请求
     * @return 分页结果
     */
    @Override
    public IPage<GetEnrollmentSchoolMajorPageResp> getSchoolMajorPage(GetEnrollmentSchoolMajorPageReq req) {
        IPage<EnrollmentSchoolMajorEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = buildQueryParams(req);
        
        IPage<EnrollmentSchoolMajorEntity> result = baseMapper.getSchoolMajorPage(page, params);
        
        if (CollectionUtils.isNotEmpty(result.getRecords())) {
            return result.convert(e -> CopierCopyUtils.convertTo(e, GetEnrollmentSchoolMajorPageResp.class));
        }
        return result.convert(e -> CopierCopyUtils.convertTo(e, GetEnrollmentSchoolMajorPageResp.class));
    }

    /**
     * 查询招生计划汇总统计
     *
     * @param req 查询请求
     * @return 汇总统计结果
     */
    @Override
    public EnrollmentSchoolMajorSummaryVO getSchoolMajorSummary(GetEnrollmentSchoolMajorPageReq req) {
        Map<String, Object> params = buildQueryParams(req);
        return baseMapper.getSchoolMajorSummary(params);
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
     * 门户「招生院校与专业查询」页列表
     * <p>
     * 与后台的 getSchoolMajorPage 区别在于：本页必须钉在单一招生年度上。
     * 不传 year 时默认取库内最新年度，否则同一院校会按 2023-2027 各出一行。
     *
     * @param req 查询请求
     * @return 列表分页结果
     */
    @Override
    public IPage<GetEnrollmentSchoolMajorPageResp> getPortalPage(GetEnrollmentSchoolMajorPageReq req) {
        Map<String, Object> params = buildQueryParams(req);
        Integer year = resolveYear(params);
        IPage<GetEnrollmentSchoolMajorPageResp> page = new Page<>(req.getPageNum(), req.getPageSize());
        IPage<GetEnrollmentSchoolMajorPageResp> result = baseMapper.getPortalPage(page, params);

        // 只有「按本科专业名称查院校」这个入口计热度，且仅当查询词就是一个完整专业名
        if (StringUtils.isNotBlank(req.getMajorName())) {
            recordMajorAttentionAsync(year, req.getMajorName(), result.getRecords());
        }
        return result;
    }

    /**
     * 门户页统计：院校合计数量（公办 X 所，民办 Y 所，共 Z 所）+ 专业数 + 热度
     *
     * @param req 查询请求
     * @return 统计结果
     */
    @Override
    public GetEnrollmentSchoolMajorStatResp getPortalStat(GetEnrollmentSchoolMajorPageReq req) {
        Map<String, Object> params = buildQueryParams(req);
        Integer year = resolveYear(params);

        GetEnrollmentSchoolMajorStatResp stat = baseMapper.getPortalStat(params);
        if (stat == null) {
            stat = new GetEnrollmentSchoolMajorStatResp();
        }
        stat.setYear(year);
        stat.setAttentionCount(majorAttention(year, req.getMajorName()));
        return stat;
    }

    /**
     * 门户页可选招生年度
     *
     * @return 年度列表（倒序）
     */
    @Override
    public List<Integer> getPortalYearList() {
        return baseMapper.getPortalYearList();
    }

    /**
     * 门户页院校名自动补全
     *
     * @param schoolName 院校名称（模糊）
     * @param year       招生年度，为空取最新年度
     * @return 院校名称列表
     */
    @Override
    public List<String> getPortalSchoolNameList(String schoolName, Integer year) {
        return baseMapper.getPortalSchoolNameList(schoolName, resolveYear(year));
    }

    /**
     * 门户页专业名自动补全
     *
     * @param majorName 专业名称（模糊）
     * @param year      招生年度，为空取最新年度
     * @return 专业名称列表
     */
    @Override
    public List<String> getPortalMajorNameList(String majorName, Integer year) {
        return baseMapper.getPortalMajorNameList(majorName, resolveYear(year));
    }

    /**
     * 未传 year 时钉到库内最新年度，并把解析结果回填到查询条件里
     *
     * @param params 查询参数
     * @return 实际取数年度
     */
    private Integer resolveYear(Map<String, Object> params) {
        Object raw = params.get("year");
        Integer year = resolveYear(raw instanceof Integer ? (Integer) raw : null);
        if (year != null) {
            params.put("year", year);
        }
        return year;
    }

    /**
     * 未传 year 时钉到库内最新年度
     *
     * @param year 请求传入的年度
     * @return 实际取数年度，表为空时返回 null
     */
    private Integer resolveYear(Integer year) {
        return year != null ? year : baseMapper.getLatestYear();
    }

    /**
     * 读专业热度；只有查询词与专业名归一后完全相等才有意义，模糊前缀不报数
     *
     * @param year      招生年度
     * @param majorName 用户输入的专业名称
     * @return 累计人次，无数据时为 0
     */
    private Integer majorAttention(Integer year, String majorName) {
        // 计数已迁到日采样表（enrollment_major_attention_daily），按招生年度聚合
        return attentionRecorder.getAttentionByYear(year, majorName);
    }

    /**
     * 把本次查询命中的本科专业计入热度表的 attention_count。
     * 只给「查询词 = 专业名」的精确命中计数，避免一次模糊查询给十几个专业各 +1；
     * 异步执行不阻断查询主链路，失败只记日志。
     *
     * @param year      招生年度
     * @param keyword   用户输入的专业名称
     * @param records   本次查询结果
     */
    private void recordMajorAttentionAsync(Integer year, String keyword, List<GetEnrollmentSchoolMajorPageResp> records) {
        String key = EnrollmentMajorNameUtils.toMajorKey(keyword);
        if (year == null || key.isEmpty() || CollectionUtils.isEmpty(records)) {
            return;
        }
        boolean exactHit = records.stream()
                .anyMatch(r -> key.equals(EnrollmentMajorNameUtils.toMajorKey(r.getMajorName())));
        if (!exactHit) {
            return;
        }
        attentionRecorder.recordAsync(year, key);
    }

    /**
     * 下载院校招生专业（招生计划）导入模板
     *
     * @param response 响应
     * @param year     目标导入年度，用于挑底稿年度
     * @param withData true 带上一年度数据做底稿，false 给空白模板
     */
    public void writeImportTemplate(HttpServletResponse response, Integer year, Boolean withData) {
        List<EnrollmentSchoolMajorImportRow> rows = Boolean.TRUE.equals(withData)
                ? baseMapper.selectTemplateRows(year)
                : new ArrayList<>();
        if (CollectionUtils.isEmpty(rows)) {
            rows = new ArrayList<>();
        }
        String draft = "";
        if (Boolean.TRUE.equals(withData) && rows.get(0).getYear() != null) {
            draft = "-" + rows.get(0).getYear() + "年度底稿";
        }
        excelImportService.writeTemplate(response, "院校招生专业导入模板" + draft,
                EnrollmentSchoolMajorImportRow.class, rows);
    }

    /**
     * 导入院校招生专业（按「院校代码 + 专业代码 + 年度」覆盖，可重复导入）
     * <p>
     * 只导本表独有的属性：学制、是否师范类／艺术类、学费、住宿费、办学地点、备注。
     * 招生计划数不在模板里 —— 它的权威表是 enrollment_major_plan（年度×院校×考试类别×
     * 计划类型，来自官方招生计划 PDF），本表的计划数四列只是 ETL 派生回填的只读副本；
     * 允许从 Excel 写入就会出现两个口径互相覆盖。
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
        List<EnrollmentSchoolMajorImportRow> rows =
                excelImportService.readRows(file, EnrollmentSchoolMajorImportRow.class);
        EnrollmentImportResult result = excelImportService.importRows(
                rows,
                row -> EnrollmentExcelImportService.joinKey(trim(row.getSchoolCode()), trim(row.getMajorCode()), year),
                "院校代码 + 专业代码",
                this::validateImportRow,
                () -> new LinkedHashSet<>(baseMapper.selectKeysByYear(year)),
                batch -> baseMapper.upsertImportBatch(toEntities(batch, year), operator),
                null,
                Boolean.TRUE.equals(skipInvalid));
        log.info("院校招生专业 {} 年度导入：{}", year, result.getMessage());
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
    private void validateImportRow(int rowNo, EnrollmentSchoolMajorImportRow row,
                                   List<EnrollmentImportError> errors) {
        EnrollmentExcelImportService.requireText(rowNo, row.getSchoolCode(), "院校代码", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getSchoolCode(), "院校代码", 20, errors);
        EnrollmentExcelImportService.requireText(rowNo, row.getSchoolName(), "院校名称", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getSchoolName(), "院校名称", 100, errors);
        EnrollmentExcelImportService.requireInSet(rowNo, row.getSchoolType(), "院校类别",
                SCHOOL_TYPE_ALLOWED, errors);
        EnrollmentExcelImportService.requireText(rowNo, row.getMajorCode(), "专业代码", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getMajorCode(), "专业代码", 20, errors);
        EnrollmentExcelImportService.requireText(rowNo, row.getMajorName(), "专业名称", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getMajorName(), "专业名称", 100, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getDurationYears(), "学制", 20, errors);
        EnrollmentExcelImportService.requireIntRange(rowNo, row.getIsNormal(), "是否师范类", 0, 1, errors);
        EnrollmentExcelImportService.requireIntRange(rowNo, row.getIsArt(), "是否艺术类", 0, 1, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getTuitionFee(), "学费", 50, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getAccommodationFee(), "住宿费", 50, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getStudyLocation(), "办学地点", 200, errors);
    }

    /**
     * 模板行 -> 实体，年度由页面参数统一注入
     *
     * @param rows 模板行
     * @param year 年度
     * @return 实体列表
     */
    private List<EnrollmentSchoolMajorEntity> toEntities(List<EnrollmentSchoolMajorImportRow> rows, Integer year) {
        List<EnrollmentSchoolMajorEntity> list = new ArrayList<>(rows.size());
        for (EnrollmentSchoolMajorImportRow row : rows) {
            EnrollmentSchoolMajorEntity entity = new EnrollmentSchoolMajorEntity();
            entity.setSchoolCode(trim(row.getSchoolCode()));
            entity.setSchoolName(trim(row.getSchoolName()));
            entity.setSchoolType(trim(row.getSchoolType()));
            entity.setMajorCode(trim(row.getMajorCode()));
            entity.setMajorName(trim(row.getMajorName()));
            entity.setDurationYears(trim(row.getDurationYears()));
            entity.setIsNormal(row.getIsNormal());
            entity.setIsArt(row.getIsArt());
            entity.setTuitionFee(trim(row.getTuitionFee()));
            entity.setAccommodationFee(trim(row.getAccommodationFee()));
            entity.setStudyLocation(trim(row.getStudyLocation()));
            entity.setRemark(row.getRemark());
            entity.setYear(year);
            list.add(entity);
        }
        return list;
    }

    /**
     * 去首尾空白，避免「 10078 」这类看不见的差异把业务键写成两条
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
    private Map<String, Object> buildQueryParams(GetEnrollmentSchoolMajorPageReq req) {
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
        if (req.getIncludeNormal() != null) {
            params.put("includeNormal", req.getIncludeNormal());
        }
        if (req.getIncludeVeteran() != null) {
            params.put("includeVeteran", req.getIncludeVeteran());
        }
        if (req.getIncludePoverty() != null) {
            params.put("includePoverty", req.getIncludePoverty());
        }
        
        return params;
    }
}
