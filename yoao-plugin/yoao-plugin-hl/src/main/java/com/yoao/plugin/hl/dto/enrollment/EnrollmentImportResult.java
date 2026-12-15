package com.yoao.plugin.hl.dto.enrollment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 数据中心 Excel 导入结果
 * </p>
 * upsert 语义下「新增」与「更新」都算成功，前端按 inserted / updated 分别提示即可。
 *
 * @author system
 * @since 2026-11-03
 */
@Data
@Schema(description = "Excel 导入结果")
public class EnrollmentImportResult {

    @Schema(description = "Excel 里的有效数据行数")
    private Integer total;

    @Schema(description = "新增行数")
    private Integer inserted;

    @Schema(description = "更新行数")
    private Integer updated;

    @Schema(description = "失败行数")
    private Integer failed;

    @Schema(description = "是否已写入数据库")
    private Boolean committed;

    @Schema(description = "给用户看的一句话结论")
    private String message;

    @Schema(description = "错误明细，committed=true 时为空")
    private List<EnrollmentImportError> errors = new ArrayList<>();

    /**
     * 构造一个「一条都没写入」的结果
     *
     * @param total   数据行数
     * @param message 结论
     * @param errors  错误明细
     * @return 导入结果
     */
    public static EnrollmentImportResult rejected(Integer total, String message,
                                                  List<EnrollmentImportError> errors) {
        EnrollmentImportResult result = new EnrollmentImportResult();
        result.setTotal(total);
        result.setInserted(0);
        result.setUpdated(0);
        result.setFailed(errors == null ? 0 : errors.size());
        result.setCommitted(false);
        result.setMessage(message);
        result.setErrors(errors == null ? new ArrayList<>() : errors);
        return result;
    }
}
