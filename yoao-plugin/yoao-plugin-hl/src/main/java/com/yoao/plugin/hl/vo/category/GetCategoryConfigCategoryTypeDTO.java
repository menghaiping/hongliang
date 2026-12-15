package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 重新排序用
 * </p>
 *
 * @author myk
 * @since 2021-01-22
 */

@Data
@Schema(description = "GetCategoryProductSortNoDTO")
@NoArgsConstructor
@AllArgsConstructor
public class GetCategoryConfigCategoryTypeDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String categoryCode;

    private String categoryType;

}
