package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportError;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentScoreLineImportRow;
import com.yoao.plugin.hl.dto.enrollment.GetScoreLinePageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentScoreLineEntity;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentScoreLineMapper;
import com.yoao.plugin.hl.util.EnrollmentMajorNameUtils;
import com.yoao.plugin.hl.vo.enrollment.GetScoreLinePageResp;
import com.yoao.plugin.hl.vo.enrollment.GetScoreLineTrendResp;
import com.yoao.plugin.hl.vo.enrollment.ScoreLineChartResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * <p>
 * 省控分数线 Service 实现类
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Service
@Slf4j
public class EnrollmentScoreLineServiceImpl extends ServiceImpl<EnrollmentScoreLineMapper, EnrollmentScoreLineEntity> implements IEnrollmentScoreLineService {

    /**
     * 别名括注：「计算机科学与技术（含计算机应用工程）」里那一段，查询时要先剥掉才能对上用户输入
     */
    private static final Pattern ALIAS_PREFIX = Pattern.compile("[（(]\\s*含.*$");

    @Autowired
    private EnrollmentMajorAttentionRecorder attentionRecorder;

    @Autowired
    private EnrollmentExcelImportService excelImportService;

    /**
     * 省控分数线的合理上限。河南专升本总分 300，留足余量只为拦住把「专业代码」填进分数线列的串列
     */
    private static final int MAX_SCORE_LINE = 1000;

    /**
     * 分页查询省控分数线列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    @Override
    public IPage<GetScoreLinePageResp> getScoreLinePage(GetScoreLinePageReq req) {
        IPage<EnrollmentScoreLineEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = buildQueryParams(req);

        IPage<EnrollmentScoreLineEntity> result = baseMapper.getScoreLinePage(page, params);

        if (CollectionUtils.isNotEmpty(result.getRecords())) {
            return result.convert(e -> CopierCopyUtils.convertTo(e, GetScoreLinePageResp.class));
        }
        return result.convert(e -> CopierCopyUtils.convertTo(e, GetScoreLinePageResp.class));
    }

    /**
     * 查询专业的历年省控分数线（用于折线图）
     *
     * @param majorCode 专业代码
     * @return 折线图数据
     */
    @Override
    public ScoreLineChartResp getScoreLineChart(String majorCode) {
        ScoreLineChartResp resp = new ScoreLineChartResp();

        if (StringUtils.isBlank(majorCode)) {
            return resp;
        }

        // 1. 查询该专业的历年分数线
        List<EnrollmentScoreLineEntity> scoreLineList = baseMapper.getScoreLineByMajorCode(majorCode);

        if (CollectionUtils.isEmpty(scoreLineList)) {
            resp.setMajorCode(majorCode);
            return resp;
        }

        // 2. 设置专业信息
        EnrollmentScoreLineEntity first = scoreLineList.get(0);
        resp.setMajorCode(first.getMajorCode());
        resp.setMajorName(first.getMajorName());

        // 3. 构建折线图数据
        List<ScoreLineChartResp.ScoreLinePoint> chartData = scoreLineList.stream()
                .map(entity -> {
                    ScoreLineChartResp.ScoreLinePoint point = new ScoreLineChartResp.ScoreLinePoint();
                    point.setYear(entity.getYear());
                    point.setScoreLine(entity.getScoreLine());
                    return point;
                })
                .collect(Collectors.toList());

        resp.setChartData(chartData);

        return resp;
    }

    /**
     * 查询专业名称列表（用于自动补全）
     *
     * @param majorName 专业名称
     * @param baseName  是否只返回基名（剥掉「（含XXX）」括注，与趋势查询同口径）
     * @return 专业名称列表
     */
    @Override
    public List<String> getMajorNameList(String majorName, Boolean baseName) {
        return Boolean.TRUE.equals(baseName)
                ? baseMapper.getMajorBaseNameList(majorName)
                : baseMapper.getMajorNameList(majorName);
    }

    /**
     * 下载省控分数线导入模板
     *
     * @param response 响应
     * @param year     目标导入年度，用于挑底稿年度
     * @param withData true 带最新年度数据，false 给空白模板
     */
    public void writeImportTemplate(HttpServletResponse response, Integer year, Boolean withData) {
        List<EnrollmentScoreLineImportRow> rows = Boolean.TRUE.equals(withData)
                ? baseMapper.selectTemplateRows(year)
                : new ArrayList<>();
        if (CollectionUtils.isEmpty(rows)) {
            rows = new ArrayList<>();
        }
        String draft = "";
        if (Boolean.TRUE.equals(withData) && rows.get(0).getYear() != null) {
            draft = "-" + rows.get(0).getYear() + "年度底稿";
        }
        excelImportService.writeTemplate(response, "省控分数线导入模板" + draft,
                EnrollmentScoreLineImportRow.class, rows);
    }

    /**
     * 导入省控分数线（按「本科专业代码 + 年度」覆盖，可重复导入）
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
        List<EnrollmentScoreLineImportRow> rows =
                excelImportService.readRows(file, EnrollmentScoreLineImportRow.class);
        EnrollmentImportResult result = excelImportService.importRows(
                rows,
                row -> EnrollmentExcelImportService.joinKey(trim(row.getMajorCode()), year),
                "本科专业代码",
                (rowNo, row, errors) -> validateImportRow(rowNo, row, errors),
                () -> new LinkedHashSet<>(baseMapper.selectKeysByYear(year)),
                batch -> baseMapper.upsertImportBatch(toEntities(batch, year), operator),
                null,
                Boolean.TRUE.equals(skipInvalid));
        log.info("省控分数线 {} 年度导入：{}", year, result.getMessage());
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
     * 逐行校验
     *
     * @param rowNo  Excel 行号
     * @param row    数据行
     * @param errors 错误收集
     */
    private void validateImportRow(int rowNo, EnrollmentScoreLineImportRow row,
                                   List<EnrollmentImportError> errors) {
        EnrollmentExcelImportService.requireText(rowNo, row.getMajorCode(), "本科专业代码", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getMajorCode(), "本科专业代码", 20, errors);
        EnrollmentExcelImportService.requireText(rowNo, row.getMajorName(), "本科专业名称", errors);
        EnrollmentExcelImportService.requireLength(rowNo, row.getMajorName(), "本科专业名称", 100, errors);
        parseScoreLine(rowNo, row.getScoreLine(), errors);
    }

    /**
     * 解析分数线。Excel 里可能是 168、168.0、「168 」，也可能是把专业代码填进来了，
     * 统一在这里给出人能看懂的行级提示
     *
     * @param rowNo  Excel 行号
     * @param raw    原始文本
     * @param errors 错误收集，传 null 表示只要值不要报错
     * @return 分数线，解析不了时返回 null
     */
    private Integer parseScoreLine(int rowNo, String raw, List<EnrollmentImportError> errors) {
        if (StringUtils.isBlank(raw)) {
            if (errors != null) {
                errors.add(EnrollmentExcelImportService.error(rowNo, "省控分数线", "不能为空"));
            }
            return null;
        }
        String text = raw.trim().replace(" ", "").replace(",", "");
        if (text.endsWith(".0")) {
            text = text.substring(0, text.length() - 2);
        }
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            if (errors != null) {
                errors.add(EnrollmentExcelImportService.error(rowNo, "省控分数线",
                        "「" + raw + "」不是整数，请只填数字"));
            }
            return null;
        }
        if (value < 0 || value > MAX_SCORE_LINE) {
            if (errors != null) {
                errors.add(EnrollmentExcelImportService.error(rowNo, "省控分数线",
                        "「" + value + "」超出合理范围 0-" + MAX_SCORE_LINE + "，请确认没有串列"));
            }
            return null;
        }
        return value;
    }

    /**
     * 模板行 -> 实体，年度由页面参数统一注入
     *
     * @param rows 模板行
     * @param year 年度
     * @return 实体列表
     */
    private List<EnrollmentScoreLineEntity> toEntities(List<EnrollmentScoreLineImportRow> rows,
                                                       Integer year) {
        List<EnrollmentScoreLineEntity> list = new ArrayList<>(rows.size());
        for (EnrollmentScoreLineImportRow row : rows) {
            EnrollmentScoreLineEntity entity = new EnrollmentScoreLineEntity();
            entity.setMajorCode(trim(row.getMajorCode()));
            entity.setMajorName(trim(row.getMajorName()));
            entity.setScoreLine(parseScoreLine(0, row.getScoreLine(), null));
            entity.setYear(year);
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
     * 按专业名查询逐年省控线（门户页「省控最低录取分数线查询」）
     * <p>
     * 页面只给一个「报考专业」输入框、不选年度，所以：
     * 1) 先按基名精确匹配，命中不了再走基名模糊兜底（用户可能只输「计算机」）；
     * 2) 同一年只取一条分，避免源数据将来开裂时出现两根柱子；
     * 3) 同时回传 startYear/endYear，页面标题按实际覆盖年份渲染，不要写死年份区间。
     *
     * @param majorName 专业名称
     * @return 逐年趋势 + 命中名称 + 热度
     */
    @Override
    public GetScoreLineTrendResp getTrendByMajorName(String majorName) {
        GetScoreLineTrendResp resp = new GetScoreLineTrendResp();
        resp.setChartData(new ArrayList<>());
        resp.setMatchedMajorNames(new ArrayList<>());

        String baseName = toBaseName(majorName);
        if (baseName.isEmpty()) {
            resp.setHeat(0);
            return resp;
        }

        List<EnrollmentScoreLineEntity> rows = baseMapper.getScoreLineTrend(baseName);
        if (CollectionUtils.isEmpty(rows)) {
            String best = baseMapper.getScoreLineBestBaseName(baseName);
            if (StringUtils.isNotBlank(best)) {
                baseName = best;
                rows = baseMapper.getScoreLineTrend(baseName);
            }
        }

        resp.setMajorName(baseName);
        if (CollectionUtils.isEmpty(rows)) {
            resp.setHeat(majorHeat(baseName));
            return resp;
        }

        // 一个基名可能对应多个完整名（如「会计学」与「会计学（含大数据与会计）」），回传给页面做「本专业存在多个名称」提示
        resp.setMatchedMajorNames(rows.stream()
                .map(row -> EnrollmentMajorNameUtils.normalize(row.getMajorName()))
                .filter(StringUtils::isNotBlank)
                .distinct()
                .sorted()
                .collect(Collectors.toList()));

        // 按年份去重（rows 已按 year DESC），避免同一年出现两根柱子
        Map<Integer, Integer> scoreByYear = new LinkedHashMap<>();
        for (EnrollmentScoreLineEntity row : rows) {
            if (row.getYear() != null) {
                scoreByYear.putIfAbsent(row.getYear(), row.getScoreLine());
            }
        }
        List<ScoreLineChartResp.ScoreLinePoint> points = new ArrayList<>(scoreByYear.size());
        scoreByYear.forEach((year, scoreLine) -> {
            ScoreLineChartResp.ScoreLinePoint point = new ScoreLineChartResp.ScoreLinePoint();
            point.setYear(year);
            point.setScoreLine(scoreLine);
            points.add(point);
        });
        resp.setChartData(points);
        resp.setEndYear(points.get(0).getYear());
        resp.setStartYear(points.get(points.size() - 1).getYear());

        recordMajorAttentionAsync(baseName);
        resp.setHeat(majorHeat(baseName));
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
     * 把本次查询计入热度表：落地年度用本表最新年度，
     * 这样同一个专业在「专业招生计划」「院校招生计划」等页面的当年度查询会累加到同一行。
     * 异步执行不阻断查询主链路，失败只记日志。
     *
     * @param baseName 归一后的专业基名
     */
    private void recordMajorAttentionAsync(String baseName) {
        if (StringUtils.isEmpty(baseName)) {
            return;
        }
        CompletableFuture.runAsync(() -> {
            Integer year = baseMapper.getLatestYear();
            if (year == null) {
                return;
            }
            attentionRecorder.record(year, baseName);
        });
    }

    /**
     * 专业名归一为基名：剥掉「（含XXX）」别名括注，再去掉空格与零宽字符
     *
     * @param majorName 专业名称
     * @return 基名，入参为空时返回空串
     */
    private String toBaseName(String majorName) {
        if (StringUtils.isBlank(majorName)) {
            return "";
        }
        return EnrollmentMajorNameUtils.normalize(ALIAS_PREFIX.matcher(majorName).replaceAll(""));
    }

    /**
     * 构建查询参数
     *
     * @param req 查询请求
     * @return 查询参数Map
     */
    private Map<String, Object> buildQueryParams(GetScoreLinePageReq req) {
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
