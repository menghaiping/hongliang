package com.yoao.plugin.hl.service.onlineStudy;

import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.onlineStudy.SaveCustomerOnlineStudyRecordReq;
import com.yoao.plugin.hl.entity.onlineStudy.CustomerOnlineStudyLearnEntity;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyVideoEntity;
import com.yoao.plugin.hl.mapper.onlineStudy.CustomerOnlineStudyLearnMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyVideoMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 客户线上学习记录
 * </p>
 *
 * @since 2026-10-13
 */
@Slf4j
@Service
public class CustomerOnlineStudyLearnService {

    @Autowired
    private CustomerOnlineStudyLearnMapper customerOnlineStudyLearnMapper;
    @Autowired
    private OnlineStudyVideoMapper onlineStudyVideoMapper;

    /**
     * 保存客户学习记录：往 t_customer_online_study_learn 插数据，有则修改，没有则新增
     *
     * @param req 学习类型、在线学习编号、父编号、学习时长等（客户编号/客户用户ID 由 token 注入）
     * @return true
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveCustomerOnlineStudyRecord(SaveCustomerOnlineStudyRecordReq req) {
        LocalDateTime now = LocalDateTime.now();
        //专栏：按 客户编码 + 父编号（专栏编号）判断是否存在，存在则查看次数累加 + 更新学到第几集
        if (CommonConstant.DICT_ONLINE_STUDY_TYPE_COLUMN.equals(req.getOnlineStudyType())) {
            return this.saveColumnLearnRecord(req, now);
        }
        //音视频单课：学习时长达到音视频时长视为完成一次，完成次数累加
        if (CommonConstant.DICT_ONLINE_STUDY_TYPE_VIDEO.equals(req.getOnlineStudyType())) {
            //音视频时长
            Long mediaTime = this.getVideoMediaTime(req.getOnlineStudyCode());
            //学习时长 >= 音视频时长，视为完成
            boolean completed = Objects.nonNull(mediaTime) && Objects.nonNull(req.getLearnDurationTime())
                    && req.getLearnDurationTime() >= mediaTime;
            if (Objects.isNull(mediaTime)) {
                log.warn("未查到音视频时长，不累计完成次数，在线学习编号：{}", req.getOnlineStudyCode());
            }
            return this.saveSingleLearnRecord(req, now, completed);
        }
        return Boolean.FALSE;
    }

    /**
     * 保存专栏学习记录：同一客户 + 同一专栏只保留一条
     *
     * @param req 含 parentStudyCode（专栏编号）
     * @param now 当前时间
     * @return true
     */
    private Boolean saveColumnLearnRecord(SaveCustomerOnlineStudyRecordReq req, LocalDateTime now) {
        //父编号（专栏编号），未传时用在线学习编号兜底
        CustomerOnlineStudyLearnEntity learn = this.getLearn(req.getCustomerCode(), req.getParentStudyCode(),req.getOnlineStudyType(), Boolean.TRUE);
        if (Objects.nonNull(learn)) {
            //存在：查看次数累加 + 更新学到第几集
            int checkNum = Objects.isNull(learn.getCheckNum()) ? 0 : learn.getCheckNum();
            customerOnlineStudyLearnMapper.lambdaUpdate()
                    .eq(CustomerOnlineStudyLearnEntity::getId, learn.getId())
                    .set(CustomerOnlineStudyLearnEntity::getCheckNum, checkNum + 1)
                    .set(Objects.nonNull(req.getOnlineStudySeq()), CustomerOnlineStudyLearnEntity::getOnlineStudySeq, req.getOnlineStudySeq())
                    .set(CustomerOnlineStudyLearnEntity::getUpdateBy, req.getCustomerUserId())
                    .set(CustomerOnlineStudyLearnEntity::getUpdateTime, now)
                    .update();
            log.info("修改客户专栏学习记录，客户：{}，专栏：{}，查看次数：{}，学到第几集：{}",
                    req.getCustomerCode(), req.getParentStudyCode(), checkNum + 1, req.getOnlineStudySeq());
            return Boolean.TRUE;
        }
        CustomerOnlineStudyLearnEntity entity = this.buildLearnEntity(req, now);
        customerOnlineStudyLearnMapper.insert(entity);

        log.info("新增客户专栏学习记录，客户：{}，专栏：{}，记录编码：{}", req.getCustomerCode(), req.getParentStudyCode(), entity.getCode());
        return Boolean.TRUE;
    }

    /**
     * 保存单课（音视频/图文）学习记录：同一客户 + 同一在线学习编号只保留一条
     *
     * @param req       学习参数
     * @param now       当前时间
     * @param completed 本次上报是否达到完成条件（音视频学习时长 >= 音视频时长）
     * @return true
     */
    private Boolean saveSingleLearnRecord(SaveCustomerOnlineStudyRecordReq req, LocalDateTime now, boolean completed) {
        CustomerOnlineStudyLearnEntity learn = this.getLearn(req.getCustomerCode(), req.getOnlineStudyCode(), req.getOnlineStudyType(), Boolean.FALSE);
        if (Objects.nonNull(learn)) {
            //存在：查看次数累加，学习时长/学到第几集取最新，满足完成条件则完成次数 +1
            int checkNum = Objects.isNull(learn.getCheckNum()) ? 0 : learn.getCheckNum();
            int completeCnt = Objects.isNull(learn.getLearnCompleteCnt()) ? 0 : learn.getLearnCompleteCnt();
            customerOnlineStudyLearnMapper.lambdaUpdate()
                    .eq(CustomerOnlineStudyLearnEntity::getId, learn.getId())
                    .set(CustomerOnlineStudyLearnEntity::getCheckNum, checkNum + 1)
                    .set(Objects.nonNull(req.getLearnDurationTime()), CustomerOnlineStudyLearnEntity::getLearnDurationTime, req.getLearnDurationTime())
                    .set(Objects.nonNull(req.getParentStudyCode()), CustomerOnlineStudyLearnEntity::getParentStudyCode, req.getParentStudyCode())
                    .set(Objects.nonNull(req.getOnlineStudySeq()), CustomerOnlineStudyLearnEntity::getOnlineStudySeq, req.getOnlineStudySeq())
                    .set(completed, CustomerOnlineStudyLearnEntity::getLearnCompleteCnt, completeCnt + 1)
                    .set(CustomerOnlineStudyLearnEntity::getUpdateBy, req.getCustomerUserId())
                    .set(CustomerOnlineStudyLearnEntity::getUpdateTime, now)
                    .update();
            log.info("修改客户学习记录，客户：{}，在线学习：{}，查看次数：{}，完成次数：{}",
                    req.getCustomerCode(), req.getOnlineStudyCode(), checkNum + 1, completed ? completeCnt + 1 : completeCnt);
            return Boolean.TRUE;
        }
        CustomerOnlineStudyLearnEntity entity = this.buildLearnEntity(req, now);
        //本次上报已达标则完成次数记 1，否则记 0
        entity.setLearnCompleteCnt(completed ? 1 : 0);
        customerOnlineStudyLearnMapper.insert(entity);
        //修改专栏最后学习的课程编码
        customerOnlineStudyLearnMapper.lambdaUpdate()
                .eq(CustomerOnlineStudyLearnEntity::getCustomerCode, req.getCustomerCode())
                .eq(CustomerOnlineStudyLearnEntity::getParentStudyCode, req.getParentStudyCode())
                .eq(CustomerOnlineStudyLearnEntity::getOnlineStudyType, CommonConstant.DICT_ONLINE_STUDY_TYPE_COLUMN)
                .set(CustomerOnlineStudyLearnEntity::getOnlineStudySeq, req.getOnlineStudyCode())
                .update();

        log.info("新增客户学习记录，客户：{}，在线学习：{}，记录编码：{}", req.getCustomerCode(), req.getOnlineStudyCode(), entity.getCode());
        return Boolean.TRUE;
    }

    /**
     * 查询已有学习记录
     *
     * @param customerCode 客户编号
     * @param studyCode    专栏编号（matchParent=true）或在线学习编号（matchParent=false）
     * @param matchParent  true-按父编号匹配（专栏记录），false-按在线学习编号匹配（音视频/图文记录）
     * @return 已有记录，无则 null
     */
    private CustomerOnlineStudyLearnEntity getLearn(String customerCode, String studyCode,String onlineStudyType, boolean matchParent) {
        return customerOnlineStudyLearnMapper.lambdaQuery()
                .eq(CustomerOnlineStudyLearnEntity::getCustomerCode, customerCode)
                .eq(CustomerOnlineStudyLearnEntity::getOnlineStudyType, onlineStudyType)
                .eq(matchParent ? CustomerOnlineStudyLearnEntity::getParentStudyCode : CustomerOnlineStudyLearnEntity::getOnlineStudyCode, studyCode)
                .one();
    }

    /**
     * 取音视频时长（t_online_study_video.media_time）
     *
     * @param onlineStudyCode 在线学习编号
     * @return 音视频时长，未配置资源时返回 null
     */
    private Long getVideoMediaTime(String onlineStudyCode) {
        //注意：按 online_study_code（在线学习编号）取，不是按音视频自身 code 取
        OnlineStudyVideoEntity video = onlineStudyVideoMapper.lambdaQuery()
                .eq(OnlineStudyVideoEntity::getOnlineStudyCode, onlineStudyCode)
                .one();
        return Objects.isNull(video) ? null : video.getMediaTime();
    }

    /**
     * 组装新增记录（客户编号、客户用户ID 来自 token）
     *
     * @param req 学习参数
     * @param now 当前时间
     * @return 待插入实体
     */
    private CustomerOnlineStudyLearnEntity buildLearnEntity(SaveCustomerOnlineStudyRecordReq req, LocalDateTime now) {
        CustomerOnlineStudyLearnEntity entity = CopierCopyUtils.convertTo(req, CustomerOnlineStudyLearnEntity.class);
        entity.setCode(CodeGenerator.CUSTOMER_ONLINE_STUDY_LEARN_CODE.getCode());
        entity.setLearnCompleteCnt(0);
        entity.setCheckNum(1);
        entity.setCreateBy(req.getCustomerUserId());
        entity.setUpdateBy(req.getCustomerUserId());
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        return entity;
    }
}
