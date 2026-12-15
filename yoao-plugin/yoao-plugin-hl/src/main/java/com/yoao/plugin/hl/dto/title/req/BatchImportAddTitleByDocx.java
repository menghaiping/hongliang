package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/24 14:23
 */

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-09-24 14:23
 **/
@Schema(description = "批量导入新增题目(文档) 请求参数")
@Data
public class BatchImportAddTitleByDocx extends BaseRequest {
    private static final long serialVersionUID = 1395765077513729936L;
    @Schema(description = "内容")
    private String content;
}
