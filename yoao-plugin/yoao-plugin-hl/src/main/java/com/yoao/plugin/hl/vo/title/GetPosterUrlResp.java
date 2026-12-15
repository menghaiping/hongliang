package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2025/4/7 10:23
 */
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2025-04-07 10:23
 **/
@Schema(description = "获取海报配图返回参数")
@Data
public class GetPosterUrlResp implements Serializable {
    private static final long serialVersionUID = -346113577569509421L;
    @Schema(description = "海报配图")
    private String posterUrl;
}
