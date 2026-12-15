package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/19 14:50
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-11-19 14:50
 **/
@Schema(description = "排行榜题头返回参数")
@Data
public class RankingTabResp implements Serializable {
    private static final long serialVersionUID = -7946377144953812192L;
    @Schema(description = "是否完成")
    private String isWorking;
}
