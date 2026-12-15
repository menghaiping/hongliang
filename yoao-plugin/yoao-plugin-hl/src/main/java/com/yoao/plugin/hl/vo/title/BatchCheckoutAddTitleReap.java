package com.yoao.plugin.hl.vo.title;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-25 16:53
 **/
@Schema(description = "批量检验新增题目返回参数")
@Data
public class BatchCheckoutAddTitleReap implements Serializable {
    private static final long serialVersionUID = 1549036282635923464L;
    @Schema(description = "错误提示")
    private List<String> errorInfo;
}
