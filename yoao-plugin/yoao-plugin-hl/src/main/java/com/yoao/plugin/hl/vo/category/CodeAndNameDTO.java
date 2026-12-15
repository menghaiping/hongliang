package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * code和name
 * </p>
 *
 * @author myk
 * @since 2021-05-10
 */

@Schema(description = "code和name")
@Data
public class CodeAndNameDTO implements Serializable {

    protected static final long serialVersionUID = -8494107207564782641L;
    @Schema(description = "code")
    private String code;

    @Schema(description = "name")
    private String name;

    @Schema(description = "pathName")
    private String pathName;
}
