package com.yoao.plugin.hl.dto.title.req;

import com.google.common.collect.Maps;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.cglib.beans.BeanMap;

import java.util.List;
import java.util.Map;

/**
 * @author cc
 * @description: 客户作业推送请求参数
 * @date 2025/6/20 17:41
 */
@Schema(description = "客户作业推送请求参数")
@Data
public class SendCustomerPaperMsgReq {
    @Schema(description = "题目内容")
    private String questionName;

    @Schema(description = "职位客户code")
    private String positionCustomerCode;

    @Schema(description = "职位客户名称", required = false, hidden = true)
    private String positionCustomerName;

    @Schema(description = "职位名称")
    private String positionName;

    @Schema(description = "作业名称")
    private String paperName;

    @Schema(description = "客户经理名称-不需要传", hidden = true, required = false)
    private String serviceName;

    @Schema(description = "客户手机号-不需要传", hidden = true, required = false)
    private String customerMobile;

    @Schema(description = "客户名称-不需要传", hidden = true, required = false)
    private String customerName;

    @Schema(description = "关联内容名称")
    private String liveOrCourseName;

    @Schema(description = "推送客户code")
    private List<String> customerCodeList;

    //@Schema(description = "推送模版")
    //private MessageTemplateEnum messageTemplateEnum;

    @SuppressWarnings("unchecked")
    public Map<String, Object> toBeanMap() {
        Map<String, Object> map = Maps.newHashMap();
        BeanMap.create(this).forEach((k, v) -> {
            map.put(k.toString(), v);
        });
        return map;
    }

    public Map<String, Object> toBeanMapNotNull() {
        Map<String, Object> map = Maps.newHashMap();
        BeanMap.create(this).forEach((k, v) -> {
            if (v != null)
                map.put(k.toString(), v);
        });
        return map;
    }
}
