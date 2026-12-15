package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 产品库撤销关联后重新同步战术类目数据
 * </p>
 *
 * @author myk
 * @since 2021-11-01
 */

@EqualsAndHashCode(callSuper = true)
@Data
@Tag(name = "产品库撤销关联后重新同步战术类目数据")
public class ResynchronizeByProductLibraryReq extends BaseRequest {
    protected static final long serialVersionUID = 202111011115L;

    @NotNull
    @Schema(description = "产品库类型,父code: 116339500412728888260099", required = true)
    private String type;

    @NotEmpty
    @Schema(description = "需要取消关联的产品code", required = true)
    private List<String> codeList;


}
