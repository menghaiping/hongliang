package com.yoao.plugin.hl.vo.lecturer;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 讲师分页查询响应
 * </p>
 *
 * @author yqp
 * @since 2021-07-13
 */
@Data
@Schema(description = "讲师分页查询响应")
public class GetLecturerPageResp {

    @Schema(description = "讲师ID")
    private Long id;

    @Schema(description = "讲师编码")
    private String code;

    @Schema(description = "讲师姓名")
    private String name;

    @Schema(description = "联系人姓名")
    private String contactName;

    @Schema(description = "申请时间-入驻时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "字典表状态待生效、生效")
    private String status;

    @Schema(description = "字典表状态名字")
    private String statusName;


}
