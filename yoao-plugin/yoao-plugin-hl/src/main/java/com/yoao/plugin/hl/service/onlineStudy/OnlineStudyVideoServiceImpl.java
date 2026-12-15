package com.yoao.plugin.hl.service.onlineStudy;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.onlineStudy.AddOnlineStudyCommonPartReq;
import com.yoao.plugin.hl.dto.onlineStudy.AddOnlineStudyVideoReq;
import com.yoao.plugin.hl.dto.onlineStudy.UpdateOnlineStudyVideoReq;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyEntity;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyVideoEntity;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyColumnDtlMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyVideoMapper;
import com.yoao.plugin.hl.vo.onlineStudy.GetOnlineStudyDetailForEditView;
import com.yoao.plugin.hl.vo.onlineStudy.GetOnlineStudyVideoForEditView;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;

import static com.yoao.boot.common.CopierCopyUtils.convertTo;

/**
 * <p>
 * 线上课程--音视频
 * </p>
 *
 * @author xl
 * @since 2020-09-11
 */
@Slf4j
@Service
public class OnlineStudyVideoServiceImpl {
    @Autowired
    private OnlineStudyVideoMapper onlineStudyVideoMapper;
    @Autowired
    private OnlineStudyMapper onlineStudyMapper;
    @Autowired
    @Lazy
    private OnlineStudyServiceImpl onlineStudyService;
    @Autowired
    @Lazy
    private OnlineStudyColumnServiceImpl onlineStudyColumnService;
    @Autowired
    @Lazy
    private OnlineStudyArticleServiceImpl onlineStudyArticleService;
    @Autowired
    private OnlineStudyColumnDtlMapper onlineStudyColumnDtlMapper;

    /**
     * 新增线上课程--音视频
     *
     * @param req
     * @param userId
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public OnlineStudyEntity addStudyOnlineVideo(AddOnlineStudyVideoReq req, Long userId, String jobNumber) {
        OnlineStudyEntity onlineStudyEntity = convertTo(req, OnlineStudyEntity.class);

        onlineStudyService.saveOnlineStudy(req.getAutoOnlineTimeLong(), onlineStudyEntity, userId, CommonConstant.DICT_ONLINE_STUDY_TYPE_VIDEO,
                req.getOnlineStudyMaterials());

        AddOnlineStudyCommonPartReq commonPartReq = convertTo(req, AddOnlineStudyCommonPartReq.class);
        onlineStudyService.saveCommonPart(onlineStudyEntity.getCode(), onlineStudyEntity.getUnitPrice(), commonPartReq, userId, null);

        //保存课程资源
        OnlineStudyVideoEntity studyVideoEntity = convertTo(req, OnlineStudyVideoEntity.class);
        studyVideoEntity.setCode(CodeGenerator.ONLINE_STUDY_VIDEO_DO_CODE.getCode());
        studyVideoEntity.setOnlineStudyCode(onlineStudyEntity.getCode());
        studyVideoEntity.setTrailerMedia(req.getTrailerMedia());
        studyVideoEntity.setPositiveMedia(req.getPositiveMedia());
        studyVideoEntity.setCreateBy(userId);


        onlineStudyVideoMapper.insert(studyVideoEntity);

        return onlineStudyEntity;
    }


    /**
     * 获取音视频修改页
     *
     * @param code
     * @return
     */
    public GetOnlineStudyVideoForEditView getOnlineStudyVideoEditResp(String code) {
        GetOnlineStudyDetailForEditView resp = onlineStudyService.getOnlineStudyDetail(code);
        //课程资源
        GetOnlineStudyVideoForEditView videoEditResp = GetOnlineStudyVideoForEditView.builder()
                .onlineStudyResp(resp)
                .build();
        OnlineStudyVideoEntity studyVideoEntity = getOnlineStudyVideo(resp.getCode());
        if (studyVideoEntity != null) {
            videoEditResp.setFreeTime(studyVideoEntity.getFreeTime());
            videoEditResp.setMediaTime(studyVideoEntity.getMediaTime());
            videoEditResp.setMediaType(studyVideoEntity.getMediaType());
            videoEditResp.setDefaultPlay(studyVideoEntity.getDefaultPlay());
            videoEditResp.setMediaResourceType(studyVideoEntity.getMediaResourceType());
            videoEditResp.setTrailerMedia(studyVideoEntity.getTrailerMedia());
            videoEditResp.setPositiveMedia(studyVideoEntity.getPositiveMedia());
            videoEditResp.setMaterialCode(studyVideoEntity.getMaterialCode());
        }
        return videoEditResp;
    }

    /**
     * 修改音视频单课
     *
     * @param req
     * @param userId
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStudyOnlineVideo(UpdateOnlineStudyVideoReq req, Long userId, String jobNumber) {
        OnlineStudyEntity onlineStudyEntity =
                convertTo(req, OnlineStudyEntity.class);

        OnlineStudyEntity item = onlineStudyMapper.selectByCode(req.getCode());

        if (ObjectUtils.isEmpty(item)) {
            throw new BizException("[{0}]，该项数据不存在，请刷新后重试", "code:" + req.getCode());
        }


        String onlineStudyCode = req.getCode();
        OnlineStudyVideoEntity onlineStudyVideoEntity = onlineStudyVideoMapper.lambdaQuery()
                .select(OnlineStudyVideoEntity::getPositiveMedia).eq(OnlineStudyVideoEntity::getOnlineStudyCode, onlineStudyCode).one();

        onlineStudyEntity.setAutoOnlineTime(DateUtil.timestampToLocalDateTime(req.getAutoOnlineTimeLong()));
        onlineStudyEntity.setUpdateBy(userId);
        if (req.getOnlineSetType().equals(CommonConstant.DICT_ONLINE_SET_TYPE_SETTING_NOW)) {
            onlineStudyEntity.setOnlineTime(LocalDateTime.now());
            //设置第一次上架时间
            onlineStudyEntity.setFirstOnlineTime(item.getFirstOnlineTime() == null ? LocalDateTime.now() : item.getFirstOnlineTime());
        }
        //修改课程主图
        onlineStudyEntity.setImgMain(onlineStudyService.saveMainPicPath(req.getOnlineStudyMaterials()));

        onlineStudyMapper.updateByCode(onlineStudyEntity, onlineStudyCode);
        // 写入操作记录（编辑）
        onlineStudyService.saveOperatingRecord("编辑", item.getStatus(), item.getStatus(), onlineStudyCode, userId);

        onlineStudyService.delCommonPart(onlineStudyCode, userId);

        AddOnlineStudyCommonPartReq commonPartReq = convertTo(req, AddOnlineStudyCommonPartReq.class);
        onlineStudyService.saveCommonPart(onlineStudyCode, req.getUnitPrice(), commonPartReq, userId, item.getCategoryCode());

        //重新保存课程资源
        delStudyVideo(onlineStudyCode, userId);
        OnlineStudyVideoEntity studyVideoEntity = convertTo(req, OnlineStudyVideoEntity.class);
        studyVideoEntity.setCode(CodeGenerator.ONLINE_STUDY_VIDEO_DO_CODE.getCode());
        studyVideoEntity.setOnlineStudyCode(onlineStudyCode);
        studyVideoEntity.setTrailerMedia(req.getTrailerMedia());
        studyVideoEntity.setPositiveMedia(req.getPositiveMedia());
        studyVideoEntity.setCreateBy(userId);
        onlineStudyVideoMapper.insert(studyVideoEntity);


    }

    /**
     * 删除课程资源
     *
     * @param onlineStudyCode
     * @param userId
     */
    public void delStudyVideo(String onlineStudyCode, Long userId) {
        LambdaUpdateWrapper<OnlineStudyVideoEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OnlineStudyVideoEntity::getOnlineStudyCode, onlineStudyCode);
        onlineStudyVideoMapper.delete(updateWrapper);
    }

    /**
     * 获取线上课程音视频
     *
     * @param onlineStudyCode
     * @return
     */
    public OnlineStudyVideoEntity getOnlineStudyVideo(String onlineStudyCode) {
        LambdaQueryWrapper<OnlineStudyVideoEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OnlineStudyVideoEntity::getOnlineStudyCode, onlineStudyCode);
        return onlineStudyVideoMapper.selectOne(queryWrapper);
    }


}
