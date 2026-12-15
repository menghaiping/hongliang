package com.yoao.plugin.hl.dto.title.req;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/11/13 10:50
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
 * @create: 2024-11-13 10:50
 **/
@Schema(description = "查看客户已答试卷、问卷 请求参数")
@Data
public class CheckCustomerAnsweredReq extends BaseRequest {
    private static final long serialVersionUID = -225664076152364776L;
    @Schema(description = "试卷版本")
    private List<String> versionsCodes;
    @Schema(description = "答题入口编码")
    private String entranceCode;
    @Schema(description = "答题入口来源")
    private String entranceSource;
    @Schema(description = "客户编码")
    private String customerCode;
}
