package com.yoao.plugin.hl.dto.onlineStudy;

import com.yoao.boot.common.BaseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * <p>
 * 线上课程批量状态更改
 * </p>
 *
 * @author xl
 * @since 2020-09-14
 */
@Getter
@Setter
@ToString
@Tag(name = "线上课程批量状态更改")
public class UpdateOnlineStudyStatusListReq extends BaseRequest {

    private static final long serialVersionUID = 2L;

    @Schema(description = "批量修改状态")
    private List<UpdateOnlineStudyStatusReq> updateStatusList;

    public UpdateOnlineStudyStatusListReq(List<UpdateOnlineStudyStatusReq> updateStatusList) {
        this.updateStatusList = updateStatusList;
    }

    public UpdateOnlineStudyStatusListReq() {
    }
}
