package com.yoao.plugin.hl.vo.onlineStudy;


import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 线上课程详情--组合配置-图文课程
 *
 * @author xl
 * @date 2020/10/22 11:06
 */
@Getter
@Setter
@ToString
@Schema(description = "线上课程详情--组合配置-图文课程")
public class GetOnlineStudyCombArticleDetailView extends BaseVO {

    private static final long serialVersionUID = -5929286794909940442L;

    @Schema(description = "课程编号")
    private String code;

    @Schema(description = "课程名称")
    private String title;

    @Schema(description = "课程价格（/100）")
    private Integer unitPrice;

    @Schema(description = "课程类型，单音视频、图文、专栏")
    private String studyType;

    @Schema(description = "状态")
    private String status;
}
