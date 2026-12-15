package com.yoao.plugin.hl.vo.lecturer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;


@Data
@Schema(description = "教师风采-返回体")
public class LecturerStyleResp implements Serializable {
    private static final long serialVersionUID = -4321323156524487525L;

    @Schema(description = "讲师code")
    private String code;

    @Schema(description = "头像")
    private String headImg;


}
