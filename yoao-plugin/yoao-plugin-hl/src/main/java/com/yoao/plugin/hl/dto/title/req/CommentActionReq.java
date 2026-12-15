package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/12/26 10:22
 */

import com.yoao.boot.common.BaseRequest;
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
 * @create: 2024-12-26 10:22
 **/
@Schema(description = "点评请求参数")
@Data
public class CommentActionReq extends BaseRequest {
    private static final long serialVersionUID = 3821533219681485223L;
    @Schema(description = "点评人员编码", hidden = true)
    private String customerCode;
    @Schema(description = "客户回答试卷编码")
    private String paperCustomerCode;
    @Schema(description = "点评信息")
    private List<CommentPaperTitleInfo> commentPaperTitleInfoList;
}
