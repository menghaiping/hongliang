package com.yoao.plugin.hl.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 获取关联数据
 * </p>
 *
 * @author myk
 * @since 2021-01-21
 */

@Data
@Schema(description = "GetEntityDataByCodeDTO")
@NoArgsConstructor
@AllArgsConstructor
public class GetEntityDataByCodeDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;

    private String type;

}
