package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * <p>
 * 移动端-正在学习（专栏）请求参数
 * </p>
 *
 * @since 2026-10-14
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@Tag(name = "移动端-正在学习（专栏）请求参数")
public class GetLearningOnlineStudyColumnReq extends PageRequest {

    private static final long serialVersionUID = 1L;

    @Schema(description = "客户编码", hidden = true)
    private String customerCode;

}
