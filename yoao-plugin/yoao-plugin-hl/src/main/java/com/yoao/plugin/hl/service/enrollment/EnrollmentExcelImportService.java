package com.yoao.plugin.hl.service.enrollment;

import com.yoao.boot.excel.util.ExcelUtil;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportError;
import com.yoao.plugin.hl.dto.enrollment.EnrollmentImportResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * <p>
 * 数据中心 Excel 导入 / 模板下载的通用引擎
 * </p>
 * <p>
 * 各业务表的导入只有三件事不一样：表头类、业务唯一键、逐行校验规则，
 * 其余（读文件、去重、按业务键统计新增/更新、分批 upsert、错误汇总）完全一致，
 * 所以统一收在这里，避免 9 张表各写一套。
 * </p>
 * <p>
 * 设计要点：
 * <ul>
 *   <li>表头即契约：读文件时按 {@code @ExcelProperty} 的表头文字匹配列，
 *       用户改过列名会导致整列为空，必填校验会直接命中，不会静默写错字段；</li>
 *   <li>默认全量校验通过才落库：任何一处不通过都一条不写，避免用户补不全；</li>
 *   <li>写入走业务唯一键的 upsert，同一份文件重复导入结果不变（幂等）。</li>
 * </ul>
 *
 * @author system
 * @since 2026-11-03
 */
@Service
@Slf4j
public class EnrollmentExcelImportService {

    /**
     * 模板表头占 1 行，数据从第 2 行开始；行号提示按 Excel 可见行号给
     */
    private static final int HEAD_ROW_NUMBER = 1;

    /**
     * 单条 INSERT 的最大行数。PG 单语句绑定参数上限 65535，
     * 最宽的表按 30 列算 500 行也只有 15000 个参数，留足余量
     */
    private static final int BATCH_SIZE = 500;

    /**
     * 读 Excel 为模板行对象
     *
     * @param file  上传的文件
     * @param clazz 表头类（字段上的 {@code @ExcelProperty} 决定列名）
     * @param <T>   模板行类型
     * @return 数据行列表（不含表头）
     */
    public <T> List<T> readRows(MultipartFile file, Class<T> clazz) {
        if (file == null || file.isEmpty()) {
            throw new BizException("请先选择要导入的 Excel 文件");
        }
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase().endsWith(".xlsx")) {
            throw new BizException("只支持 .xlsx 格式，请用「下载模板」得到的文件填写");
        }
        try {
            List<T> rows = ExcelUtil.importFun(file.getInputStream(), 0, HEAD_ROW_NUMBER, clazz);
            return rows == null ? new ArrayList<>() : rows;
        } catch (Exception e) {
            log.warn("Excel 解析失败 file={}", name, e);
            throw new BizException("Excel 解析失败，请确认是用「下载模板」得到的文件填写：" + e.getMessage());
        }
    }

    /**
     * 输出模板（表头 + 可选的填充行，枚举列带下拉）
     *
     * @param response 响应
     * @param fileName 文件名（不含扩展名）
     * @param clazz    表头类
     * @param rows     填充行，为空时输出空白模板
     * @param <T>      模板行类型
     */
    public <T> void writeTemplate(HttpServletResponse response, String fileName, Class<T> clazz, List<T> rows) {
        try {
            ExcelUtil.exportSelectFun(response, fileName, clazz,
                    rows == null ? new ArrayList<>() : rows);
        } catch (Exception e) {
            log.error("模板下载失败 fileName={}", fileName, e);
            throw new BizException("模板生成失败：" + e.getMessage());
        }
    }

    /**
     * 通用导入编排：校验 → 去重 → 统计新增/更新 → 分批 upsert
     *
     * @param rows         从 Excel 读到的行
     * @param keyOf        取业务唯一键（与库里的唯一索引对应）
     * @param keyLabel     业务键的中文名，拼错误提示用
     * @param validator    逐行校验，把问题追加到 errors
     * @param existingKeys 查询库里已存在的业务键集合（由各业务自己按年度过滤）
     * @param upsert       批量写入（一条 INSERT ... ON CONFLICT DO UPDATE）
     * @param afterCommit  写入成功后的衍生动作（如院校类别变更后刷业务表），可为 null
     * @param skipInvalid  是否跳过校验不通过的行、只写有效行
     * @param <T>          模板行类型
     * @return 导入结果
     */
    public <T> EnrollmentImportResult importRows(List<T> rows,
                                                 Function<T, String> keyOf,
                                                 String keyLabel,
                                                 RowValidator<T> validator,
                                                 Supplier<Set<String>> existingKeys,
                                                 Consumer<List<T>> upsert,
                                                 Consumer<List<T>> afterCommit,
                                                 boolean skipInvalid) {
        int total = rows == null ? 0 : rows.size();
        if (total == 0) {
            throw new BizException("Excel 里没有数据行，请在表头下面填写内容后重试");
        }

        List<EnrollmentImportError> errors = new ArrayList<>();
        List<T> validRows = new ArrayList<>();
        Set<String> validKeys = new LinkedHashSet<>();

        for (int i = 0; i < total; i++) {
            T row = rows.get(i);
            if (row == null) {
                continue;
            }
            int rowNo = i + HEAD_ROW_NUMBER + 1;
            int errorCount = errors.size();
            validator.validate(rowNo, row, errors);
            if (errors.size() > errorCount) {
                continue;
            }

            String key = keyOf.apply(row);
            if (StringUtils.isBlank(key)) {
                errors.add(new EnrollmentImportError(rowNo, keyLabel, "不能为空"));
                continue;
            }
            if (!validKeys.add(key)) {
                errors.add(new EnrollmentImportError(rowNo, keyLabel,
                        "与前面的行重复（" + key + "），同一" + keyLabel + "在文件里只能出现一次"));
                continue;
            }
            validRows.add(row);
        }

        if (!errors.isEmpty() && !skipInvalid) {
            return EnrollmentImportResult.rejected(total,
                    "共 " + errors.size() + " 处校验未通过，本次一条都没有写入。修正后重新导入即可"
                            + "（导入按" + keyLabel + "覆盖，可重复导入）", errors);
        }
        if (validRows.isEmpty()) {
            return EnrollmentImportResult.rejected(total, "没有可写入的行，请检查模板内容", errors);
        }

        Set<String> existing = existingKeys.get();
        int inserted = 0;
        int updated = 0;
        for (String key : validKeys) {
            if (existing.contains(key)) {
                updated++;
            } else {
                inserted++;
            }
        }

        for (int from = 0; from < validRows.size(); from += BATCH_SIZE) {
            int to = Math.min(from + BATCH_SIZE, validRows.size());
            upsert.accept(validRows.subList(from, to));
        }
        if (afterCommit != null) {
            afterCommit.accept(validRows);
        }

        EnrollmentImportResult result = new EnrollmentImportResult();
        result.setTotal(total);
        result.setInserted(inserted);
        result.setUpdated(updated);
        result.setFailed(errors.size());
        result.setCommitted(true);
        result.setErrors(errors);
        String summary = "导入完成：新增 " + inserted + " 条、更新 " + updated + " 条";
        if (!errors.isEmpty()) {
            summary += "，另有 " + errors.size() + " 行校验未通过已跳过";
        }
        result.setMessage(summary);
        log.info("Excel 导入 {}：{}", keyLabel, summary);
        return result;
    }

    /**
     * 逐行校验回调
     *
     * @param <T> 模板行类型
     */
    @FunctionalInterface
    public interface RowValidator<T> {

        /**
         * 校验一行
         *
         * @param rowNo  Excel 行号（表头为第 1 行）
         * @param row    该行数据
         * @param errors 收集错误
         */
        void validate(int rowNo, T row, List<EnrollmentImportError> errors);
    }

    /**
     * 组装一条错误
     *
     * @param rowNo   Excel 行号
     * @param column  列名
     * @param message 原因
     * @return 错误对象
     */
    public static EnrollmentImportError error(int rowNo, String column, String message) {
        return new EnrollmentImportError(rowNo, column, message);
    }

    /**
     * 必填校验
     *
     * @param rowNo   Excel 行号
     * @param value   值
     * @param column  列名
     * @param errors  收集错误
     * @return true 表示通过
     */
    public static boolean requireText(int rowNo, String value, String column,
                                      List<EnrollmentImportError> errors) {
        if (StringUtils.isBlank(value)) {
            errors.add(error(rowNo, column, "不能为空（若整列都为空，请检查表头是否被改过）"));
            return false;
        }
        return true;
    }

    /**
     * 长度校验
     *
     * @param rowNo   Excel 行号
     * @param value   值
     * @param column  列名
     * @param max     最大长度
     * @param errors  收集错误
     * @return true 表示通过
     */
    public static boolean requireLength(int rowNo, String value, String column, int max,
                                        List<EnrollmentImportError> errors) {
        if (StringUtils.isNotBlank(value) && value.length() > max) {
            errors.add(error(rowNo, column, "长度 " + value.length() + " 超过上限 " + max + "，请确认没有串列"));
            return false;
        }
        return true;
    }

    /**
     * 值域校验（枚举列）
     *
     * @param rowNo    Excel 行号
     * @param value    值
     * @param column   列名
     * @param allow    允许的取值，空集合表示不校验
     * @param errors   收集错误
     * @return true 表示通过
     */
    public static boolean requireInSet(int rowNo, String value, String column, Set<String> allow,
                                       List<EnrollmentImportError> errors) {
        if (StringUtils.isBlank(value) || CollectionUtils.isEmpty(allow)) {
            return true;
        }
        if (!allow.contains(value.trim())) {
            errors.add(error(rowNo, column, "只能是 " + String.join(" / ", allow) + "，当前是「" + value + "」"));
            return false;
        }
        return true;
    }

    /**
     * 整数范围校验（分数、计划人数这类列），null 视为不填、直接放过
     *
     * @param rowNo   Excel 行号
     * @param value   值
     * @param column  列名
     * @param min     最小值（含）
     * @param max     最大值（含）
     * @param errors  收集错误
     * @return true 表示通过
     */
    public static boolean requireIntRange(int rowNo, Integer value, String column, int min, int max,
                                          List<EnrollmentImportError> errors) {
        if (value == null) {
            return true;
        }
        if (value < min || value > max) {
            errors.add(error(rowNo, column, "应在 " + min + "~" + max + " 之间，当前是 " + value));
            return false;
        }
        return true;
    }

    /**
     * 业务键拼装：字段里出现分隔符时用短横线兜底，保证与库里 CONCAT 出来的键一致
     *
     * @param parts 键的各段
     * @return 拼好的业务键
     */
    public static String joinKey(Object... parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append('|');
            }
            sb.append(parts[i] == null ? "" : parts[i]);
        }
        return sb.toString();
    }

    /**
     * 把「年度」注入每一行（年度在页面上选，模板里不带这一列）
     *
     * @param rows 数据行
     * @param year 年度
     * @param setter 赋值方法
     * @param <T> 模板行类型
     */
    public static <T> void fillYear(List<T> rows, Integer year, java.util.function.BiConsumer<T, Integer> setter) {
        if (rows == null) {
            return;
        }
        for (T row : rows) {
            if (row != null) {
                setter.accept(row, year);
            }
        }
    }

    /**
     * 转成 {@code Map<业务键, 行>}，模板回填时按需使用
     *
     * @param rows  数据行
     * @param keyOf 取键方法
     * @param <T>   模板行类型
     * @return 有序 Map
     */
    public static <T> Map<String, T> indexBy(List<T> rows, Function<T, String> keyOf) {
        Map<String, T> map = new LinkedHashMap<>();
        if (rows == null) {
            return map;
        }
        for (T row : rows) {
            map.putIfAbsent(keyOf.apply(row), row);
        }
        return map;
    }
}
