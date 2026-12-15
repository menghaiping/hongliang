package com.yoao.plugin.hl.dto.category;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * <p>
 * 展示类目重新设置列表
 * </p>
 *
 * @author myk
 * @since 2021-04-02
 */

@EqualsAndHashCode(callSuper = true)
@Tag(name = "展示类目重新设置列表")
@Data
public class SetUpSynchronizationReq extends BaseRequest {


    /**
     * 此场景在删除 配置/产品/类目  使用
     * 删除的是 谁关联了我   基础类目 可以使用,
     * 展示类目 我关联了谁   需要自己删除.
     */
    @Schema(description = "是否需要删除")
    private Boolean isDelete = Boolean.FALSE;

    /**
     * 1. 类目节点
     * 2. 当删除 展示/基础 类目配置时,需要查询出当前配置下所有的 类目节点
     */
    @Schema(description = "关联的数据")
    private List<String> entityList;


    /**
     * 1. 删除产品的时候使用,  删除t_category_display_entity 表关联数据和t_category_display_product表关联数据
     */
    @Schema(description = "关联的数据")
    private List<String> entityCodeList;


    /**
     * 1. 用来区分 商品删除的是什么类型，目前只有删除的时候会做这个操作
     * 1=积分商品, 2=分销, 3=会员, 4=严选， null=普通
     */
    @Schema(description = "类型")
    private Integer type;


    public SetUpSynchronizationReq(List<String> entityList, Long userId) {
        this.setUserId(userId);
        this.entityList = entityList;
    }


    public SetUpSynchronizationReq(List<String> entityList, Boolean isDelete, Long userId) {
        this.setUserId(userId);
        this.isDelete = isDelete;
        this.entityList = entityList;
    }

    public SetUpSynchronizationReq(Long userId, List<String> entityCodeList) {
        this.setUserId(userId);
        this.entityCodeList = entityCodeList;
    }

    public SetUpSynchronizationReq() {
    }

    public SetUpSynchronizationReq(Boolean isDelete, List<String> entityList, List<String> entityCodeList, Long userId) {
        this.setUserId(userId);
        this.isDelete = isDelete;
        this.entityList = entityList;
        this.entityCodeList = entityCodeList;
    }

    public SetUpSynchronizationReq(List<String> entityList, Long userId, Integer type) {
        this.type = type;
        this.setUserId(userId);
        this.entityList = entityList;
    }

    public SetUpSynchronizationReq(List<String> entityList, Boolean isDelete, Long userId, Integer type) {
        this.type = type;
        this.setUserId(userId);
        this.isDelete = isDelete;
        this.entityList = entityList;
    }

    public SetUpSynchronizationReq(Long userId, List<String> entityCodeList, Integer type) {
        this.type = type;
        this.setUserId(userId);
        this.entityCodeList = entityCodeList;
    }

    public SetUpSynchronizationReq(Boolean isDelete, List<String> entityList, List<String> entityCodeList, Long userId, Integer type) {
        this.type = type;
        this.setUserId(userId);
        this.isDelete = isDelete;
        this.entityList = entityList;
        this.entityCodeList = entityCodeList;
    }


}
