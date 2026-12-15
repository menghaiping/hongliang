package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportError;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentSchoolImportRow;
import com.yoao.plugin.hl.dto.enrollment.GetEnrollmentSchoolPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentMajorPlanEntity;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentSchoolAdmissionScoreEntity;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentSchoolEntity;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentSchoolMajorEntity;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentVeteranExaminationEntity;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentMajorPlanMapper;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentSchoolAdmissionScoreMapper;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentSchoolMajorMapper;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentSchoolMapper;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentVeteranExaminationMapper;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolPageResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 招生院校 Service 实现类
 * </p>
 *
 * @author system
 * @since 2026-11-01
 */
@Service
@Slf4j
public class EnrollmentSchoolServiceImpl extends ServiceImpl<EnrollmentSchoolMapper, EnrollmentSchoolEntity> implements IEnrollmentSchoolService {

    /**
     * 院校类别在下面四张业务表里是冗余列，字典改完要一起刷下去（见 {@link #syncTypeToBizTables}）
     */
    @Autowired
    private EnrollmentSchoolMajorMapper schoolMajorMapper;
    @Autowired
    private EnrollmentMajorPlanMapper majorPlanMapper;
    @Autowired
    private EnrollmentVeteranExaminationMapper veteranExaminationMapper;
    @Autowired
    private EnrollmentSchoolAdmissionScoreMapper admissionScoreMapper;

    @Autowired
    private EnrollmentExcelImportService excelImportService;

    /**
     * 院校类别的合法取值，与 enrollment_dict 的 school_type 字典一致；
     * 模板里已用下拉限制，这里再校一次，防止用户粘贴进来
     */
    private static final Set<String> SCHOOL_TYPE_ALLOWED =
            new LinkedHashSet<>(Arrays.asList("公办", "民办"));

    /**
     * 分页查询招生院校列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    @Override
    public IPage<GetEnrollmentSchoolPageResp> getSchoolPage(GetEnrollmentSchoolPageReq req) {
        IPage<EnrollmentSchoolEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = buildQueryParams(req);

        IPage<EnrollmentSchoolEntity> result = baseMapper.getSchoolPage(page, params);

        return result.convert(e -> CopierCopyUtils.convertTo(e, GetEnrollmentSchoolPageResp.class));
    }

    /**
     * 查询招生院校详情
     *
     * @param id 记录ID
     * @return 院校详情
     */
    @Override
    public EnrollmentSchoolEntity getSchoolDetail(Long id) {
        return baseMapper.getSchoolDetail(id);
    }

    /**
     * 新增院校年度快照
     *
     * @param entity 院校信息
     * @return 是否成功
     */
    @Override
    public Boolean addSchool(EnrollmentSchoolEntity entity) {
        checkParam(entity);
        checkCodeYearUnique(entity, null);
        return this.save(entity);
    }

    /**
     * 修改院校信息
     *
     * @param entity 院校信息；entity.syncAllYears 为 true 时一并刷该院校其他年度快照
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateSchool(EnrollmentSchoolEntity entity) {
        if (entity.getId() == null) {
            throw new BizException("记录ID不能为空");
        }
        checkParam(entity);
        checkCodeYearUnique(entity, entity.getId());
        // 必须在 updateById 之前取：同步是按 school_code 找兄弟行的，
        // 而用户若同时改了代码，按新代码会一行也找不到，静默只改当前行最容易误导。
        // 校验放在写库之前，不依赖事务回滚
        EnrollmentSchoolEntity before = this.getById(entity.getId());
        boolean syncAll = Boolean.TRUE.equals(entity.getSyncAllYears());
        if (syncAll && before != null
                && !StringUtils.equals(before.getSchoolCode(), entity.getSchoolCode())) {
            throw new BizException("同步到全部年度时不能同时修改院校代码，请分两步：先同步属性，再单独改代码");
        }
        boolean updated = this.updateById(entity);
        if (syncAll) {
            syncToOtherYears(entity);
        }
        // 只有真的改了类别才刷业务表；新增不刷，避免一个填错的新字典行把上千行业务数据带走
        if (StringUtils.isNotBlank(entity.getSchoolType())
                && (before == null || !StringUtils.equals(before.getSchoolType(), entity.getSchoolType()))) {
            syncTypeToBizTables(entity.getSchoolCode(), entity.getSchoolType(), entity.getUpdateBy());
        }
        return updated;
    }

    /**
     * 下载招生院校导入模板
     *
     * @param response 响应
     * @param year     目标导入年度，用于挑底稿年度
     * @param withData true 带最新年度数据（年度更新用），false 给空白模板（补录单条用）
     */
    public void writeImportTemplate(HttpServletResponse response, Integer year, Boolean withData) {
        List<EnrollmentSchoolImportRow> rows = Boolean.TRUE.equals(withData)
                ? baseMapper.selectTemplateRows(year)
                : new ArrayList<>();
        if (CollectionUtils.isEmpty(rows)) {
            rows = new ArrayList<>();
        }
        String draft = "";
        if (Boolean.TRUE.equals(withData) && rows.get(0).getYear() != null) {
            draft = "-" + rows.get(0).getYear() + "年度底稿";
        }
        excelImportService.writeTemplate(response, "招生院校导入模板" + draft,
                EnrollmentSchoolImportRow.class, rows);
    }

    /**
     * 导入招生院校（按「院校代码 + 年度」覆盖，可重复导入）
     *
     * @param file        上传的 xlsx
     * @param year        导入到哪个年度（模板里不带年度列，避免填错一年整批写歪）
     * @param operator    操作人ID
     * @param skipInvalid 是否跳过校验不通过的行
     * @return 导入结果
     */
    @Transactional(rollbackFor = Exception.class)
    public EnrollmentImportResult importFromExcel(MultipartFile file, Integer year, Long operator,
                                                  Boolean skipInvalid) {
        checkImportYear(year);
        List<EnrollmentSchoolImportRow> rows =
                excelImportService.readRows(file, EnrollmentSchoolImportRow.class);
        EnrollmentImportResult result = excelImportService.importRows(
                rows,
                row -> EnrollmentExcelImportService.joinKey(trim(row.getSchoolCode()), year),
                "院校代码",
                (rowNo, row, errors) -> validateImportRow(rowNo, row, errors),
                () -> new LinkedHashSet<>(baseMapper.selectKeysByYear(year)),
                batch -> baseMapper.upsertImportBatch(toEntities(batch, year), operator),
                batch -> syncTypesAfterImport(batch, operator),
                Boolean.TRUE.equals(skipInvalid));
        log.info("招生院校 {} 年度导入：{}", year, result.getMessage());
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
     * 逐行校验，列长度都与库里的列宽对齐，超长提前报而不是让 PG 抛异常
     *
     * @param rowNo  Excel 行号
     * @param row    数据行
     * @param errors 错误收集
     */
    private void validateImportRow(int rowNo, EnrollmentSchoolImportRow row,
                                   List<EnrollmentImportError> errors) {
        EnrollmentExcelImportService.requireText(rowNo, row.getSchoolCode(), "院校代码", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getSchoolCode(), "院校代码", 20, errors);
        EnrollmentExcelImportService.requireText(rowNo, row.getSchoolName(), "院校名称", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getSchoolName(), "院校名称", 100, errors);
        EnrollmentExcelImportService.requireInSet(rowNo, row.getSchoolType(), "院校类别",
                SCHOOL_TYPE_ALLOWED, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getLocation(), "所在地", 100, errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getWebsite(), "招生网站", 500, errors);
    }

    /**
     * 模板行 -> 实体，年度由页面参数统一注入
     *
     * @param rows 模板行
     * @param year 年度
     * @return 实体列表
     */
    private List<EnrollmentSchoolEntity> toEntities(List<EnrollmentSchoolImportRow> rows, Integer year) {
        List<EnrollmentSchoolEntity> list = new ArrayList<>(rows.size());
        for (EnrollmentSchoolImportRow row : rows) {
            EnrollmentSchoolEntity entity = new EnrollmentSchoolEntity();
            entity.setSchoolCode(trim(row.getSchoolCode()));
            entity.setSchoolName(trim(row.getSchoolName()));
            entity.setSchoolType(trim(row.getSchoolType()));
            entity.setLocation(trim(row.getLocation()));
            entity.setWebsite(trim(row.getWebsite()));
            entity.setYear(year);
            list.add(entity);
        }
        return list;
    }

    /**
     * 导入后把院校类别刷到引用该院校代码的业务表。
     * 这四张表的 school_type 是冗余列，采集端只在 INSERT 分支写，
     * 字典改了不刷下去，前台就只能一直看到旧类别。
     *
     * @param rows     本次导入成功的行
     * @param operator 操作人ID
     */
    private void syncTypesAfterImport(List<EnrollmentSchoolImportRow> rows, Long operator) {
        for (EnrollmentSchoolImportRow row : rows) {
            String code = trim(row.getSchoolCode());
            String type = trim(row.getSchoolType());
            if (StringUtils.isNotBlank(code) && StringUtils.isNotBlank(type)) {
                syncTypeToBizTables(code, type, operator);
            }
        }
    }

    /**
     * 去首尾空白，避免「  郑州大学 」这类看不见的差异把业务键写成两条
     *
     * @param value 原值
     * @return 去空白后的值
     */
    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    /**
     * 把院校名称/类别/所在地/网址刷给同一院校代码的其他年度快照。
     * <p>
     * enrollment_school 是一校一年一份快照，而这几个字段是院校固有属性：
     * 错就会错一片（实测河南科技大学、新乡医学院在每个年度都被错标成「民办」），
     * 逐年度手改既累又容易改漏。
     * <p>
     * 只传播这四个字段：year 与 school_code 是 (院校代码, 年度) 唯一键的成分，
     * 跟着同步会直接把其他年度撞成重复行。
     *
     * @param entity 已经保存过的当前行
     */
    private void syncToOtherYears(EnrollmentSchoolEntity entity) {
        LambdaUpdateWrapper<EnrollmentSchoolEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(EnrollmentSchoolEntity::getSchoolCode, entity.getSchoolCode())
                .ne(EnrollmentSchoolEntity::getId, entity.getId())
                .set(EnrollmentSchoolEntity::getSchoolName, entity.getSchoolName())
                .set(EnrollmentSchoolEntity::getSchoolType, entity.getSchoolType())
                .set(EnrollmentSchoolEntity::getLocation, entity.getLocation())
                .set(EnrollmentSchoolEntity::getWebsite, entity.getWebsite())
                .set(EnrollmentSchoolEntity::getUpdateBy, entity.getUpdateBy())
                // wrapper 式 update 不走 @TableField(fill = INSERT_UPDATE) 的自动填充，必须手工给
                .set(EnrollmentSchoolEntity::getUpdateTime, LocalDateTime.now());
        int affected = baseMapper.update(null, wrapper);
        log.info("院校 {} 的属性已同步到其余 {} 个年度快照", entity.getSchoolCode(), affected);
    }

    /**
     * 把院校类别刷到引用该院校代码的业务表。
     * <p>
     * 必须刷：采集端只在 INSERT 分支写 school_type（etl_enrollment_v2 的 schoolmajor 阶段），
     * 而 UPSERT 又用 COALESCE 优先保留旧值（plan 阶段）／新值只会是同一个错字典（soldier 阶段），
     * 所以字典改了之后重跑 ETL 也不会自己纠正。实测这一层积了 666 行与字典不符的类别，
     * 全是一个方向（字典公办、业务表民办），前台「院校与专业」页看到的就是这批。
     * <p>
     * ne(schoolType) 单独用会漏掉 school_type 为 NULL 的行（SQL 里 NULL &lt;&gt; '公办' 不为真），
     * 所以补一个 isNull 分支。只刷类别不刷所在地：study_location 是专业级的、由招生计划
     * 逐专业写入，拿院校所在地盖过去会把校区信息抹掉。
     *
     * @param schoolCode 院校代码
     * @param schoolType 新类别
     * @param operator   操作人
     */
    private void syncTypeToBizTables(String schoolCode, String schoolType, Long operator) {
        LocalDateTime now = LocalDateTime.now();

        LambdaUpdateWrapper<EnrollmentSchoolMajorEntity> sm = new LambdaUpdateWrapper<>();
        sm.eq(EnrollmentSchoolMajorEntity::getSchoolCode, schoolCode)
                .and(w -> w.ne(EnrollmentSchoolMajorEntity::getSchoolType, schoolType)
                        .or().isNull(EnrollmentSchoolMajorEntity::getSchoolType))
                .set(EnrollmentSchoolMajorEntity::getSchoolType, schoolType)
                .set(EnrollmentSchoolMajorEntity::getUpdateBy, operator)
                .set(EnrollmentSchoolMajorEntity::getUpdateTime, now);
        int smRows = schoolMajorMapper.update(null, sm);

        LambdaUpdateWrapper<EnrollmentMajorPlanEntity> mp = new LambdaUpdateWrapper<>();
        mp.eq(EnrollmentMajorPlanEntity::getSchoolCode, schoolCode)
                .and(w -> w.ne(EnrollmentMajorPlanEntity::getSchoolType, schoolType)
                        .or().isNull(EnrollmentMajorPlanEntity::getSchoolType))
                .set(EnrollmentMajorPlanEntity::getSchoolType, schoolType)
                .set(EnrollmentMajorPlanEntity::getUpdateBy, operator)
                .set(EnrollmentMajorPlanEntity::getUpdateTime, now);
        int mpRows = majorPlanMapper.update(null, mp);

        LambdaUpdateWrapper<EnrollmentVeteranExaminationEntity> ve = new LambdaUpdateWrapper<>();
        ve.eq(EnrollmentVeteranExaminationEntity::getSchoolCode, schoolCode)
                .and(w -> w.ne(EnrollmentVeteranExaminationEntity::getSchoolType, schoolType)
                        .or().isNull(EnrollmentVeteranExaminationEntity::getSchoolType))
                .set(EnrollmentVeteranExaminationEntity::getSchoolType, schoolType)
                .set(EnrollmentVeteranExaminationEntity::getUpdateBy, operator)
                .set(EnrollmentVeteranExaminationEntity::getUpdateTime, now);
        int veRows = veteranExaminationMapper.update(null, ve);

        LambdaUpdateWrapper<EnrollmentSchoolAdmissionScoreEntity> sas = new LambdaUpdateWrapper<>();
        sas.eq(EnrollmentSchoolAdmissionScoreEntity::getSchoolCode, schoolCode)
                .and(w -> w.ne(EnrollmentSchoolAdmissionScoreEntity::getSchoolType, schoolType)
                        .or().isNull(EnrollmentSchoolAdmissionScoreEntity::getSchoolType))
                .set(EnrollmentSchoolAdmissionScoreEntity::getSchoolType, schoolType)
                .set(EnrollmentSchoolAdmissionScoreEntity::getUpdateBy, operator)
                .set(EnrollmentSchoolAdmissionScoreEntity::getUpdateTime, now);
        int sasRows = admissionScoreMapper.update(null, sas);

        log.info("院校 {} 类别改为 {}，同步业务表：院校专业 {} 行、招生计划 {} 行、退役士兵 {} 行、录取分数 {} 行",
                schoolCode, schoolType, smRows, mpRows, veRows, sasRows);
    }

    /**
     * 院校代码、院校名称是库里的非空列，前端漏填时给明确提示，别抛数据库异常
     *
     * @param entity 院校信息
     */
    private void checkParam(EnrollmentSchoolEntity entity) {
        if (StringUtils.isBlank(entity.getSchoolCode())) {
            throw new BizException("院校代码不能为空");
        }
        if (StringUtils.isBlank(entity.getSchoolName())) {
            throw new BizException("院校名称不能为空");
        }
    }

    /**
     * 同一 (院校代码, 年度) 只留一条，避免列表里出现重复行
     *
     * @param entity    待保存的院校信息
     * @param excludeId 修改时排除自身
     */
    private void checkCodeYearUnique(EnrollmentSchoolEntity entity, Long excludeId) {
        LambdaQueryWrapper<EnrollmentSchoolEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EnrollmentSchoolEntity::getSchoolCode, entity.getSchoolCode());
        if (entity.getYear() == null) {
            wrapper.isNull(EnrollmentSchoolEntity::getYear);
        } else {
            wrapper.eq(EnrollmentSchoolEntity::getYear, entity.getYear());
        }
        if (excludeId != null) {
            wrapper.ne(EnrollmentSchoolEntity::getId, excludeId);
        }
        List<EnrollmentSchoolEntity> exists = baseMapper.selectList(wrapper);
        if (CollectionUtils.isNotEmpty(exists)) {
            throw new BizException("该院校在 " + entity.getYear() + " 年度已存在，请直接编辑那条");
        }
    }

    /**
     * 构建查询参数
     *
     * @param req 查询请求
     * @return 查询参数Map
     */
    private Map<String, Object> buildQueryParams(GetEnrollmentSchoolPageReq req) {
        Map<String, Object> params = new HashMap<>();

        if (StringUtils.isNotBlank(req.getSchoolName())) {
            params.put("schoolName", req.getSchoolName());
        }
        if (StringUtils.isNotBlank(req.getSchoolCode())) {
            params.put("schoolCode", req.getSchoolCode());
        }
        if (StringUtils.isNotBlank(req.getSchoolType())) {
            params.put("schoolType", req.getSchoolType());
        }
        if (StringUtils.isNotBlank(req.getLocation())) {
            params.put("location", req.getLocation());
        }
        if (req.getYear() != null) {
            params.put("year", req.getYear());
        }

        return params;
    }
}
