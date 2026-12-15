package com.yoao.plugin.hl.vo.title;/**
 * @Description: $
 * @Param $
 * @return $
 * @Author: tdd
 * @Date: 2024/9/11 16:59
 */

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * @program:
 *
 * @description:
 *
 * @author: Mr.tdd
 *
 * @create: 2024-09-11 16:59
 **/
@Schema(description = "课中作业详情 返回参数")
@Data
public class TestOfflineLessonDtlResp implements Serializable {
    private static final long serialVersionUID = -3424462966910131898L;

    @Schema(description = "课期编码")
    private String offlineLessonCode;

    @Schema(description = "课期名称")
    private String lessonName;

    @Schema(description = "课程编码")
    private String offlineCourseCode;

    @Schema(description = "开课日期")
    @DateTimeFormat
    private LocalDateTime lessonStartDate;

    @Schema(description = "结课日期")
    @DateTimeFormat
    private LocalDateTime lessonEndDate;

    @Schema(description = "开课地所在国家")
    private String countryCode;

    @Schema(description = "开课地所在省(直辖市)")
    private String provinceCode;

    @Schema(description = "开课地所在市")
    private String cityCode;

    @Schema(description = "开课地所在(区县)")
    private String districtCode;

    @Schema(description = "开课地详细地址")
    private String address;

    @Schema(description = "开课地具体详细地址")
    private String addressDtl;

    @Schema(description = "已签到客户编码")
    private List<String> customerCodes;

    @Schema(description = "桌长")
    private String tableLeader;

    @Schema(description = "组号")
    private String groupNumber;

    @Schema(description = "人数")
    private Integer peopleNum;

    @Schema(description = "1.桌长 2.助教 3班长团组织身份 4课期讲师")
    private Integer type;

    @Schema(description = "课程封面图")
    private String imgMain;

    @Schema(description = "课期上课状态")
    private String subStatus;

    @Schema(description = "课期上课状态名称")
    private String subStatusName;

    @Schema(description = "关联试卷、问卷信息")
    private List<RelevancePaperOrVoteInfo> relevancePaperOrVoteInfos;

    @Schema(description = "type = 3  班长团是否可以点评")
    private Boolean isComment;
}
