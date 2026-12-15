package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @ClassName AddRelateCategoryDisplayReq
 * @Author CYS
 * @Date 2025/7/8 16:30
 * @Description
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@Tag(name = "绑定类目")
public class AddRelateCategoryDisplayReq extends BaseRequest {
    private static final long serialVersionUID = 1394719082576682941L;

    @Schema(description = "关联的类目code", required = true)
    private String categoryDisplayCode;

    @Schema(description = "关联的类型,父code:1202012081414008888841600", required = true)
    private String entityType;


    @Schema(description = "有冲突的code")
    private List<String> codeList;


    @Schema(description = "关联的code")
    private List<AddRelateCategoryDisplayInfo> list;
}
