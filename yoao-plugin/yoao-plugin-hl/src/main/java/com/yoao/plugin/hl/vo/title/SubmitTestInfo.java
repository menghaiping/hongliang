package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/10/15 16:18
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-10-15 16:18
 **/
@Schema(description = "提交信息返回参数")
@Data
public class SubmitTestInfo {
    @Schema(description = "1已提交  2未提交")
    private String submitType;

    @Schema(description = "人数")
    private Integer num;

    @Schema(description = "占比")
    private Integer proportion;

    @Schema(description = "头像")
    private List<CustomerHeadImgInfo> customerHeadImgInfos;
}
