package com.yoao.plugin.hl.dto.lecturer;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;


@Data
@Schema(description = "冻结/解冻讲师-请求体")
public class FreezeLecturerReq extends BaseRequest {

    private static final long serialVersionUID = -3318559650943572972L;

    @Schema(description = "讲师编码集合", required = true)
    @NotEmpty(message = "讲师编码集合不能为空")
    private List<String> codeList;

    @Schema(description = "操作类型：父code：yes_no", required = true)
    @NotBlank(message = "操作类型不能为空")
    private String operationType;

}
