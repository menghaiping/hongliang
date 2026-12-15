package com.yoao.plugin.hl.vo.onlineStudy;


import com.yoao.boot.entity.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * 线上课程详情--组合配置
 *
 * @author xl
 * @date 2020/10/22 10:53
 */
@Getter
@Setter
@ToString
@Schema(description = "线上课程详情--组合配置")
public class GetOnlineStudyCombDetailView extends BaseVO {

    private static final long serialVersionUID = 6019096351677260097L;

    @Schema(description = "是否支持单独购买，父：1596682955895228010358")
    private String isSingleBuy;

    @Schema(description = "是否支持单独购买")
    private String isSingleBuyName;

    @Schema(description = "字典免费章节类型，随机、前几章  父code:116034379427248888453777")
    private String freeType;

    @Schema(description = "免费章节数")
    private Integer freeValue;

    @Schema(description = "音视频课程列表")
    private List<GetOnlineStudyCombArticleDetailView> combVideoList;

    @Schema(description = "图文课程列表")
    private List<GetOnlineStudyCombArticleDetailView> combArticleList;
}
