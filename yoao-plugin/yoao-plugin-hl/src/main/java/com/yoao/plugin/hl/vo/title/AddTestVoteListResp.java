package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/11 10:26
 */

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-09-11 10:26
 **/
@Schema(description = "添加作业列表——问卷 返回参数")
@Data
public class AddTestVoteListResp implements Serializable {
    private static final long serialVersionUID = 6406986884818785906L;
    @Schema(description = "问卷编码")
    private String voteCode;

    @Schema(description = "问卷版本编码")
    private String voteVersionsCode;

    @Schema(description = "问卷名称")
    private String voteName;

    @Schema(description = "题目数")
    private Integer titleNum;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime gmtCreate;

}
