package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportError;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentTrainingInstitutionImportRow;
import com.yoao.plugin.hl.dto.enrollment.GetTrainingBrandPageReq;
import com.yoao.plugin.hl.dto.enrollment.GetTrainingInstitutionPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentTrainingInstitutionEntity;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentTrainingInstitutionMapper;
import com.yoao.plugin.hl.vo.enrollment.GetTrainingBrandDetailResp;
import com.yoao.plugin.hl.vo.enrollment.GetTrainingBrandListResp;
import com.yoao.plugin.hl.vo.enrollment.GetTrainingInstitutionPageResp;
import com.yoao.plugin.hl.vo.enrollment.TrainingBrandRow;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * <p>
 * 培训机构 Service 实现类
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Service
@Slf4j
public class EnrollmentTrainingInstitutionServiceImpl extends ServiceImpl<EnrollmentTrainingInstitutionMapper, EnrollmentTrainingInstitutionEntity> implements IEnrollmentTrainingInstitutionService {

    /**
     * 内部自带顿号的复合科目名。源数据把多个科目用顿号串在一起，而这几个科目名自己就带顿号，
     * 直接 split 会把「教育学、心理学」拆成两个不存在的科目，所以切分前先换成占位符护住
     */
    private static final List<String> COMPOUND_COURSES = Arrays.asList(
            "教育学、心理学", "动物、植物遗传学", "生理学、病理解剖学");

    /**
     * 复合科目名的顿号占位符（U+0001，专业名里不可能出现）
     */
    private static final char COMPOUND_GUARD = '\u0001';

    /**
     * 单个校区的格式：「城市·校区名：地址」，如「郑州·河南1+1专升本旗舰校区：河南省郑州市...」
     */
    private static final Pattern CAMPUS_PATTERN =
            Pattern.compile("^(?<city>[^·：:]+)·(?<campusName>[^：:]+)[：:](?<address>.+)$");

    /**
     * 一条记录里多个校区之间的分隔符
     */
    private static final Pattern CAMPUS_SEPARATOR = Pattern.compile("[；;]");

    /**
     * 一条记录里多个地区之间的分隔符
     */
    private static final Pattern REGION_SEPARATOR = Pattern.compile("[、,，/]");

    /**
     * remark 里 logo 键的前缀。remark 形如「工商主体：xxx | 站内排序：1 | logo=https://...」，
     * 各段之间用竖线分隔
     */
    private static final String REMARK_LOGO_PREFIX = "logo=";

    @Autowired
    private EnrollmentExcelImportService excelImportService;

    /**
     * 分页查询培训机构列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    @Override
    public IPage<GetTrainingInstitutionPageResp> getTrainingInstitutionPage(GetTrainingInstitutionPageReq req) {
        Page<EnrollmentTrainingInstitutionEntity> page =
                new Page<>(req.getPageNum(), req.getPageSize());
        // select 列表里有 PG 专有的 substring(x from '正则')，关掉 count 优化（否则会用 JSqlParser 解析 SQL）
        page.setOptimizeCountSql(false);
        Map<String, Object> params = buildQueryParams(req);

        IPage<EnrollmentTrainingInstitutionEntity> result = baseMapper.getTrainingInstitutionPage(page, params);

        if (CollectionUtils.isNotEmpty(result.getRecords())) {
            return result.convert(e -> CopierCopyUtils.convertTo(e, GetTrainingInstitutionPageResp.class));
        }
        return result.convert(e -> CopierCopyUtils.convertTo(e, GetTrainingInstitutionPageResp.class));
    }

    /**
     * 查询培训机构详情
     *
     * @param id 机构ID
     * @return 机构详情
     */
    @Override
    public EnrollmentTrainingInstitutionEntity getInstitutionDetail(Long id) {
        return baseMapper.getInstitutionDetail(id);
    }

    /**
     * 查询开课地区列表（用于下拉框）
     *
     * @param openingRegion 开课地区
     * @return 开课地区列表
     */
    @Override
    public List<String> getOpeningRegionList(String openingRegion) {
        return baseMapper.getOpeningRegionList(openingRegion);
    }

    /**
     * 查询机构名称列表（用于自动补全）
     *
     * @param institutionName 机构名称
     * @return 机构名称列表
     */
    @Override
    public List<String> getInstitutionNameList(String institutionName) {
        return baseMapper.getInstitutionNameList(institutionName);
    }

    /**
     * 查询培训机构统计信息
     *
     * @param req 查询请求
     * @return 统计结果
     */
    @Override
    public Map<String, Object> getInstitutionStatistics(GetTrainingInstitutionPageReq req) {
        Map<String, Object> params = buildQueryParams(req);
        return baseMapper.getInstitutionStatistics(params);
    }

    /**
     * 新增培训机构。logo 没有独立列，会把 logoUrl 合并进 remark 的「logo=」键
     *
     * @param entity 机构实体
     * @return 是否成功
     */
    @Override
    public boolean saveInstitution(EnrollmentTrainingInstitutionEntity entity) {
        entity.setRemark(mergeLogoIntoRemark(entity.getRemark(), entity.getLogoUrl()));
        return this.save(entity);
    }

    /**
     * 修改培训机构。logo 没有独立列，会把 logoUrl 合并进 remark 的「logo=」键
     *
     * @param entity 机构实体
     * @return 是否成功
     */
    @Override
    public boolean updateInstitution(EnrollmentTrainingInstitutionEntity entity) {
        // 表单既没传 remark 也没传 logoUrl 时，remark 保持库里原值不动
        if (entity.getRemark() == null && entity.getLogoUrl() == null) {
            return this.updateById(entity);
        }

        String mergedRemark = mergeLogoIntoRemark(entity.getRemark(), entity.getLogoUrl());
        entity.setRemark(mergedRemark);
        boolean updated = this.updateById(entity);
        if (updated && mergedRemark == null) {
            // updateById 会跳过 null 字段，logo 被删且 remark 没有其它键时需要显式置空
            this.lambdaUpdate()
                    .set(EnrollmentTrainingInstitutionEntity::getRemark, null)
                    .eq(EnrollmentTrainingInstitutionEntity::getId, entity.getId())
                    .update();
        }
        return updated;
    }

    /**
     * 下载培训机构导入模板。该表不分年度，底稿就是当前全量数据
     *
     * @param response 响应
     * @param withData true 带现有数据，false 给空白模板
     */
    public void writeImportTemplate(HttpServletResponse response, Boolean withData) {
        List<EnrollmentTrainingInstitutionImportRow> rows = Boolean.TRUE.equals(withData)
                ? baseMapper.selectTemplateRows()
                : new ArrayList<>();
        if (CollectionUtils.isEmpty(rows)) {
            rows = new ArrayList<>();
        }
        excelImportService.writeTemplate(response, "培训机构导入模板",
                EnrollmentTrainingInstitutionImportRow.class, rows);
    }

    /**
     * 导入培训机构（按机构名称覆盖，可重复导入）。
     * 不碰 remark 列，避免把后台配好的 logo 洗掉
     *
     * @param file        上传的 xlsx
     * @param operator    操作人ID
     * @param skipInvalid 是否跳过校验不通过的行
     * @return 导入结果
     */
    @Transactional(rollbackFor = Exception.class)
    public EnrollmentImportResult importFromExcel(MultipartFile file, Long operator, Boolean skipInvalid) {
        List<EnrollmentTrainingInstitutionImportRow> rows =
                excelImportService.readRows(file, EnrollmentTrainingInstitutionImportRow.class);
        EnrollmentImportResult result = excelImportService.importRows(
                rows,
                row -> trim(row.getInstitutionName()),
                "机构名称",
                (rowNo, row, errors) -> validateImportRow(rowNo, row, errors),
                () -> new LinkedHashSet<>(baseMapper.selectImportKeys()),
                batch -> baseMapper.upsertImportBatch(toEntities(batch), operator),
                null,
                Boolean.TRUE.equals(skipInvalid));
        log.info("培训机构导入：{}", result.getMessage());
        return result;
    }

    /**
     * 逐行校验，长度与库里列宽对齐
     *
     * @param rowNo  Excel 行号
     * @param row    数据行
     * @param errors 错误收集
     */
    private void validateImportRow(int rowNo, EnrollmentTrainingInstitutionImportRow row,
                                   List<EnrollmentImportError> errors) {
        EnrollmentExcelImportService.requireText(rowNo, row.getInstitutionName(), "机构名称", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getInstitutionName(), "机构名称", 200, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getContactPhone(), "联系电话", 50, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getOpeningRegion(), "开课地区", 200, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getDetailedAddress(), "详细地址", 500, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getOfficialWebsite(), "官方网站", 500, errors);
    }

    /**
     * 模板行 -> 实体。remark 不参与导入，留给后台维护
     *
     * @param rows 模板行
     * @return 实体列表
     */
    private List<EnrollmentTrainingInstitutionEntity> toEntities(
            List<EnrollmentTrainingInstitutionImportRow> rows) {
        List<EnrollmentTrainingInstitutionEntity> list = new ArrayList<>(rows.size());
        for (EnrollmentTrainingInstitutionImportRow row : rows) {
            EnrollmentTrainingInstitutionEntity entity = new EnrollmentTrainingInstitutionEntity();
            entity.setInstitutionName(trim(row.getInstitutionName()));
            entity.setContactPhone(trim(row.getContactPhone()));
            entity.setOpeningRegion(trim(row.getOpeningRegion()));
            entity.setOfferedCourses(trim(row.getOfferedCourses()));
            entity.setDetailedAddress(trim(row.getDetailedAddress()));
            entity.setInstitutionIntro(trim(row.getInstitutionIntro()));
            entity.setOfficialWebsite(trim(row.getOfficialWebsite()));
            list.add(entity);
        }
        return list;
    }

    /**
     * 去首尾空白，避免看不见的差异把业务键写成两条
     *
     * @param value 原值
     * @return 去空白后的值
     */
    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    /**
     * 把表单里的 logoUrl 合并回 remark 的 logo= 键，其余「键：值」原样保留
     * <p>
     * remark 形如「工商主体：xxx | 站内排序：1 | 入驻：3年 | logo=https://...」
     *
     * @param remark  表单提交的 remark，可能为 null
     * @param logoUrl 表单提交的 logo 地址；null 表示本次不改 logo，空串表示删掉 logo
     * @return 合并后的 remark，没有内容时返回 null
     */
    private String mergeLogoIntoRemark(String remark, String logoUrl) {
        if (logoUrl == null) {
            return remark;
        }

        List<String> segments = new ArrayList<>();
        if (StringUtils.isNotBlank(remark)) {
            for (String part : remark.split("\\|")) {
                String segment = part.trim();
                if (StringUtils.isBlank(segment) || segment.startsWith(REMARK_LOGO_PREFIX)) {
                    continue;
                }
                segments.add(segment);
            }
        }
        if (StringUtils.isNotBlank(logoUrl)) {
            segments.add(REMARK_LOGO_PREFIX + logoUrl.trim());
        }
        return segments.isEmpty() ? null : String.join(" | ", segments);
    }

    /**
     * 分页查询培训机构列表页卡片（门户）
     *
     * @param req 查询请求
     * @return 分页结果
     */
    @Override
    public IPage<GetTrainingBrandListResp> getBrandPage(GetTrainingBrandPageReq req) {
        Page<TrainingBrandRow> page = new Page<>(req.getPageNum(), req.getPageSize());
        // 本查询的 select 列表里有 PG 专有的 substring(x from '正则') 与 ::int 强转，
        // 关掉 count 语句优化（否则会用 JSqlParser 解析 SQL），改由外层包一层 count
        page.setOptimizeCountSql(false);

        Map<String, Object> params = new HashMap<>();
        if (StringUtils.isNotBlank(req.getKeyword())) {
            params.put("keyword", req.getKeyword().trim());
        }
        if (StringUtils.isNotBlank(req.getRegion())) {
            params.put("region", req.getRegion().trim());
        }
        if (StringUtils.isNotBlank(req.getCourse())) {
            params.put("course", req.getCourse().trim());
        }
        if (StringUtils.isNotBlank(req.getSortBy())) {
            params.put("sortBy", req.getSortBy().trim());
        }

        IPage<TrainingBrandRow> rows = baseMapper.getBrandPage(page, params);
        return rows.convert(this::toBrandListResp);
    }

    /**
     * 查询培训机构详情页（门户）
     *
     * @param id 机构ID
     * @return 详情
     */
    @Override
    public GetTrainingBrandDetailResp getBrandDetail(Long id) {
        GetTrainingBrandDetailResp resp = new GetTrainingBrandDetailResp();
        resp.setRegions(new ArrayList<>());
        resp.setCourses(new ArrayList<>());
        resp.setCampuses(new ArrayList<>());
        resp.setPhotos(new ArrayList<>());
        resp.setHasData(false);
        if (id == null) {
            return resp;
        }

        TrainingBrandRow row = baseMapper.getBrandDetailRow(id);
        if (row == null) {
            return resp;
        }

        resp.setId(row.getId());
        resp.setInstitutionName(row.getInstitutionName());
        resp.setBusinessEntity(row.getBusinessEntity());
        resp.setLogoUrl(row.getLogoUrl());
        resp.setContactPhone(row.getContactPhone());
        resp.setOfficialWebsite(row.getOfficialWebsite());
        resp.setInstitutionIntro(row.getInstitutionIntro());
        resp.setYearsOnboard(row.getYearsOnboard());
        resp.setRegions(splitRegions(row.getOpeningRegion()));
        resp.setCourses(splitCourses(row.getOfferedCourses()));

        // 校区是机构级记录拆出来的，联系电话共用机构级电话
        List<GetTrainingBrandDetailResp.Campus> campuses = parseCampuses(row.getDetailedAddress());
        for (GetTrainingBrandDetailResp.Campus campus : campuses) {
            campus.setContactPhone(row.getContactPhone());
        }
        resp.setCampuses(campuses);

        resp.setHasData(true);
        return resp;
    }

    /**
     * 查询开设科目下拉框的原子科目名列表
     *
     * @return 科目名列表，拼音序
     */
    @Override
    public List<String> getCourseList() {
        Set<String> courses = new LinkedHashSet<>();
        for (String raw : baseMapper.getRawCourseStrList()) {
            courses.addAll(splitCourses(raw));
        }
        List<String> result = new ArrayList<>(courses);
        Collator collator = Collator.getInstance(Locale.CHINA);
        result.sort(collator::compare);
        return result;
    }

    /**
     * 列表页中间行转卡片：把三个顿号 / 分号串拆开
     *
     * @param row 中间行
     * @return 卡片
     */
    private GetTrainingBrandListResp toBrandListResp(TrainingBrandRow row) {
        GetTrainingBrandListResp resp = new GetTrainingBrandListResp();
        resp.setId(row.getId());
        resp.setInstitutionName(row.getInstitutionName());
        resp.setBusinessEntity(row.getBusinessEntity());
        resp.setLogoUrl(row.getLogoUrl());
        resp.setContactPhone(row.getContactPhone());
        resp.setYearsOnboard(row.getYearsOnboard());
        resp.setStationOrder(row.getStationOrder());
        resp.setRegions(splitRegions(row.getOpeningRegion()));
        resp.setCourses(splitCourses(row.getOfferedCourses()));
        resp.setCampusCount(parseCampuses(row.getDetailedAddress()).size());
        return resp;
    }

    /**
     * 切分开课地区。源数据是「郑州、开封、安阳」这种顿号串，单城市时就是「郑州」
     *
     * @param raw 原始串
     * @return 单个城市列表
     */
    private List<String> splitRegions(String raw) {
        Set<String> regions = new LinkedHashSet<>();
        if (StringUtils.isBlank(raw)) {
            return new ArrayList<>(regions);
        }
        for (String part : REGION_SEPARATOR.split(raw)) {
            String region = part.trim();
            if (StringUtils.isNotBlank(region)) {
                regions.add(region);
            }
        }
        return new ArrayList<>(regions);
    }

    /**
     * 切分开设科目。源数据同样用顿号串，但「教育学、心理学」这类科目名内部自带顿号，
     * 所以先把复合名换成占位符护住再切，切完还原
     *
     * @param raw 原始串
     * @return 原子科目名列表，已去重保序
     */
    private List<String> splitCourses(String raw) {
        Set<String> courses = new LinkedHashSet<>();
        if (StringUtils.isBlank(raw)) {
            return new ArrayList<>(courses);
        }

        String guarded = raw;
        for (String compound : COMPOUND_COURSES) {
            guarded = guarded.replace(compound, compound.replace('、', COMPOUND_GUARD));
        }
        for (String part : guarded.split("、")) {
            String course = part.replace(COMPOUND_GUARD, '、').trim();
            if (StringUtils.isNotBlank(course)) {
                courses.add(course);
            }
        }
        return new ArrayList<>(courses);
    }

    /**
     * 解析校区列表。源数据是「城市·校区名：地址」用分号串起来的，
     * 不符合该格式的（实测 284 个里 3 个）只当做地址处理
     *
     * @param raw 原始串
     * @return 校区列表
     */
    private List<GetTrainingBrandDetailResp.Campus> parseCampuses(String raw) {
        List<GetTrainingBrandDetailResp.Campus> campuses = new ArrayList<>();
        if (StringUtils.isBlank(raw)) {
            return campuses;
        }

        for (String part : CAMPUS_SEPARATOR.split(raw)) {
            String segment = part.trim();
            if (StringUtils.isBlank(segment)) {
                continue;
            }

            GetTrainingBrandDetailResp.Campus campus = new GetTrainingBrandDetailResp.Campus();
            Matcher matcher = CAMPUS_PATTERN.matcher(segment);
            if (matcher.matches()) {
                campus.setCity(matcher.group("city").trim());
                campus.setCampusName(matcher.group("campusName").trim());
                campus.setAddress(matcher.group("address").trim());
            } else {
                campus.setAddress(segment);
            }
            campus.setSeq(campuses.size() + 1);
            campuses.add(campus);
        }
        return campuses;
    }

    /**
     * 构建查询参数
     *
     * @param req 查询请求
     * @return 查询参数Map
     */
    private Map<String, Object> buildQueryParams(GetTrainingInstitutionPageReq req) {
        Map<String, Object> params = new HashMap<>();

        if (StringUtils.isNotBlank(req.getInstitutionName())) {
            params.put("institutionName", req.getInstitutionName());
        }
        if (StringUtils.isNotBlank(req.getOpeningRegion())) {
            params.put("openingRegion", req.getOpeningRegion());
        }
        if (StringUtils.isNotBlank(req.getOfferedCourses())) {
            params.put("offeredCourses", req.getOfferedCourses());
        }
        if (StringUtils.isNotBlank(req.getContactPhone())) {
            params.put("contactPhone", req.getContactPhone());
        }

        return params;
    }
}
