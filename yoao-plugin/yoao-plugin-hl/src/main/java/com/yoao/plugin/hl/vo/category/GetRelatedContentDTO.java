package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * GetRelatedContentDTO
 * </p>
 *
 * @author myk
 * @since 2020-12-10
 */
@Data
@Schema(description = "GetRelatedContentDTO")
public class GetRelatedContentDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String code;

    private String name;

}
