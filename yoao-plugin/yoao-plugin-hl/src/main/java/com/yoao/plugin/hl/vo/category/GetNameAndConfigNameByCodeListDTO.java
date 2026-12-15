package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * GetNameAndConfigNameByCodeListDTO
 * </p>
 *
 * @author myk
 * @since 2020-12-09
 */
@Data
@Schema(description = "GetNameAndConfigNameByCodeListDTO")
public class GetNameAndConfigNameByCodeListDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "展示类目code")
    private String code;

    @Schema(description = "展示类目名称")
    private String name;

    @Schema(description = "展示类目配置名称")
    private String configName;
}
