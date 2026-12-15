package com.yoao.plugin.hl.vo.enrollment;

import lombok.Data;

/**
 * <p>
 * 退役士兵考查的中间行（Mapper 直出，Service 再组装成 {@link GetVeteranExamBoardResp}）
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
@Data
public class VeteranExamRow {

    private String schoolCode;

    private String schoolName;

    /**
     * 院校类别（公办/民办）
     */
    private String schoolType;

    /**
     * 专业名称，可能带「(师范)」这类后缀
     */
    private String majorName;

    /**
     * 考查类别，部分行被错填成专业名，需要 Service 归一
     */
    private String examinationCategory;

    private String examinationCategoryCode;

    private Integer planCount;

    /**
     * 备注，「牵头高校：XXX」就藏在这里
     */
    private String remark;
}
