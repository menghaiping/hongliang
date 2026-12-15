package com.yoao.plugin.hl.vo.lecturer;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Author: yqp
 * @Date: 2020/8/11 16:37
 */
@Data
@Schema(description = "讲师头部信息-返回体")
public class GetHeadLecturerResp implements Serializable {
    private static final long serialVersionUID = -4321323156524487525L;

    @Schema(description = "讲师ID")
    private Long id;
    @Schema(description = "讲师code")
    private String code;
    @Schema(description = "讲师姓名")
    private String name;
    @Schema(description = "头像")
    private String headImg;
    @Schema(description = "字典-讲师状态")
    private String status;
    @Schema(description = "字典-讲师状态")
    private String statusName;
    @Schema(description = "入驻时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime createTime;


}
