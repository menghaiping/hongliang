package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/11 16:07
 */

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-11-11 16:07
 **/
@Schema(description = "学员课程作业请求参数")
@Data
public class CustomerTestReq extends PageRequest {
    private static final long serialVersionUID = -7165473880801717112L;
    @Schema(description = "客户编码", hidden = true)
    private String customerCode;
    @Schema(description = "客户名字")
    private String customerName;
    @Schema(description = "类型,父code：117351918752918888568722")
    private String type;
    @Schema(description = "课期code")
    private String lessonCode;
}
