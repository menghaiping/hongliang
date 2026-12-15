package com.yoao.plugin.hl.dto.lecturer;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 查询讲师列表-请求体
 * </p>
 *
 * @author yqp
 * @since 2020-08-10
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "查询讲师列表-请求体")
public class GetLecturerPageReq extends PageRequest {

    @Schema(description = "讲师姓名")
    private String lecturerName;

    @Schema(description = "讲师编码")
    private String lecturerCode;

    @Schema(description = "讲师状态，父code：17919686948330001933593")
    private String status;
}
