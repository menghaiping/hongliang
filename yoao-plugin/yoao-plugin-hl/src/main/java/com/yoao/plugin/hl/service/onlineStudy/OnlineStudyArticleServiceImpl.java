package com.yoao.plugin.hl.service.onlineStudy;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.onlineStudy.AddOnlineStudyArticleReq;
import com.yoao.plugin.hl.dto.onlineStudy.AddOnlineStudyCommonPartReq;
import com.yoao.plugin.hl.dto.onlineStudy.UpdateOnlineStudyArticleReq;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyArticleEntity;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyEntity;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyArticleMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyMaterialMapper;
import com.yoao.plugin.hl.vo.onlineStudy.GetOnlineStudyArticleForEditView;
import com.yoao.plugin.hl.vo.onlineStudy.GetOnlineStudyDetailForEditView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;


/**
 * 功能描述
 *
 * @author xl
 * @date 2020/9/15 14:31
 */
@Service
public class OnlineStudyArticleServiceImpl {
    @Autowired
    private OnlineStudyMapper onlineStudyManager;
    @Autowired
    @Lazy
    private OnlineStudyServiceImpl onlineStudyService;
    @Autowired
    private OnlineStudyArticleMapper onlineStudyArticleManager;
    @Autowired
    private OnlineStudyMaterialMapper onlineStudyMaterialManager;
    /*@Autowired
    private CustomerOnlineStudyServiceImpl customerOnlineStudyService;
    @Autowired
    private HlsServiceImpl hlsService;*/
    @Autowired
    @Lazy
    private OnlineStudyColumnServiceImpl onlineStudyColumnService;

    /**
     * 新增线上课程--图文单课
     *
     * @param req
     * @param userId
     * @returngmt_create
     */
    @Transactional(rollbackFor = Exception.class)
    public OnlineStudyEntity addStudyOnlineArticle(AddOnlineStudyArticleReq req, Long userId, String jobNumber) {
        OnlineStudyEntity onlineStudyEntity = CopierCopyUtils.convertTo(req, OnlineStudyEntity.class);

        onlineStudyService.saveOnlineStudy(req.getAutoOnlineTimeLong(), onlineStudyEntity, userId,
                CommonConstant.DICT_ONLINE_STUDY_TYPE_ARTICLE,
                req.getOnlineStudyMaterials());

        AddOnlineStudyCommonPartReq commonPartReq = CopierCopyUtils.convertTo(req, AddOnlineStudyCommonPartReq.class);
        onlineStudyService.saveCommonPart(onlineStudyEntity.getCode(), req.getUnitPrice(), commonPartReq, userId, null);


        //保存图文信息
        OnlineStudyArticleEntity onlineStudyArticleEntity = new OnlineStudyArticleEntity();
        onlineStudyArticleEntity.setCode(CodeGenerator.STUDY_ONLINE_ARTICLE_DO_CODE.getCode());
        onlineStudyArticleEntity.setFreeContent(req.getFreeContent());
        onlineStudyArticleEntity.setPaidContent(req.getPaidContent());
        onlineStudyArticleEntity.setOnlineStudyCode(onlineStudyEntity.getCode());
        onlineStudyArticleEntity.setShowAuthType(req.getShowAuthType());
        onlineStudyArticleEntity.setCreateBy(userId);
        onlineStudyArticleEntity.setUpdateBy(userId);
        onlineStudyArticleManager.insert(onlineStudyArticleEntity);
        return onlineStudyEntity;
    }

    /**
     * 获取图文单课修改页
     *
     * @param code
     * @return
     */
    public GetOnlineStudyArticleForEditView getOnlineStudyArticleForEdit(String code) {

        GetOnlineStudyDetailForEditView resp = onlineStudyService.getOnlineStudyDetail(code);

        GetOnlineStudyArticleForEditView articleEditResp = GetOnlineStudyArticleForEditView.builder()
                .onlineStudyResp(resp)
                .build();

        OnlineStudyArticleEntity onlineStudyArticleEntity = getOnlineStudyArticle(resp.getCode());
        if (onlineStudyArticleEntity != null) {
            articleEditResp.setFreeContent(onlineStudyArticleEntity.getFreeContent())
                    .setPaidContent(onlineStudyArticleEntity.getPaidContent())
                    .setShowAuthType(onlineStudyArticleEntity.getShowAuthType());
        }
        return articleEditResp;
    }

    /**
     * 修改线上课程--图文单课
     *
     * @param req
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStudyOnlineArticle(UpdateOnlineStudyArticleReq req, String jobNumber) {
        OnlineStudyEntity item = onlineStudyManager.selectByCode(req.getCode());
        if (ObjectUtils.isEmpty(item)) {
            return;
        }
        OnlineStudyEntity onlineStudyEntity = CopierCopyUtils.convertTo(req, OnlineStudyEntity.class);
        String code = req.getCode();
        if (null == code || onlineStudyEntity == null) {
            throw new BizException("[{0}]，该项数据不存在，请刷新后重试", "id:" + req.getCode());
        }

        onlineStudyEntity.setAutoOnlineTime(DateUtil.timestampToLocalDateTime(req.getAutoOnlineTimeLong()));
        onlineStudyEntity.setUpdateBy(req.getUserId());
        //修改课程主图
        onlineStudyEntity.setImgMain(onlineStudyService.saveMainPicPath(req.getOnlineStudyMaterials()));
        if (req.getOnlineSetType().equals(CommonConstant.DICT_ONLINE_SET_TYPE_SETTING_NOW)) {
            onlineStudyEntity.setOnlineTime(LocalDateTime.now());
            onlineStudyEntity.setFirstOnlineTime(item.getFirstOnlineTime() == null ? LocalDateTime.now() : item.getFirstOnlineTime());
        }

        onlineStudyManager.updateByCode(onlineStudyEntity, code);
        // 写入操作记录（编辑）
        onlineStudyService.saveOperatingRecord("编辑", item.getStatus(), item.getStatus(), code, req.getUserId());


        //重新保存图文信息
        this.delStudyArticle(code, req.getUserId());
        OnlineStudyArticleEntity onlineStudyArticleEntity = new OnlineStudyArticleEntity();
        onlineStudyArticleEntity.setCode(CodeGenerator.STUDY_ONLINE_ARTICLE_DO_CODE.getCode());
        onlineStudyArticleEntity.setFreeContent(req.getFreeContent());
        onlineStudyArticleEntity.setPaidContent(req.getPaidContent());
        onlineStudyArticleEntity.setShowAuthType(req.getShowAuthType());
        onlineStudyArticleEntity.setOnlineStudyCode(code);
        onlineStudyArticleEntity.setCreateBy(req.getUserId());
        onlineStudyArticleEntity.setUpdateBy(req.getUserId());
        onlineStudyArticleManager.insert(onlineStudyArticleEntity);


        onlineStudyService.delCommonPart(code, req.getUserId());
        AddOnlineStudyCommonPartReq commonPartReq = CopierCopyUtils.convertTo(req, AddOnlineStudyCommonPartReq.class);
        onlineStudyService.saveCommonPart(code, req.getUnitPrice(), commonPartReq, req.getUserId(), item.getCategoryCode());
    }


    /**
     * 删除图文表
     *
     * @param onlineStudyCode
     * @param userId
     */
    public void delStudyArticle(String onlineStudyCode, Long userId) {
        LambdaQueryWrapper<OnlineStudyArticleEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(OnlineStudyArticleEntity::getOnlineStudyCode, onlineStudyCode);
        onlineStudyArticleManager.delete(lambdaQueryWrapper);
    }

    /**
     * 获取图文表信息
     *
     * @param onlineStudyCode
     * @return
     */
    public OnlineStudyArticleEntity getOnlineStudyArticle(String onlineStudyCode) {
        LambdaQueryWrapper<OnlineStudyArticleEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OnlineStudyArticleEntity::getOnlineStudyCode, onlineStudyCode);
        return onlineStudyArticleManager.selectOne(queryWrapper);
    }


    /**
     * 获取图文课程详情
     *
     * @param onlineStudyCode
     * @return {@link String}
     * @author xl
     * @date 2020/12/21 14:10
     */
    public OnlineStudyArticleEntity getOnlineStudyDetails(String onlineStudyCode) {
        StringBuilder details = new StringBuilder();
        return onlineStudyArticleManager.lambdaQuery()
                .select(OnlineStudyArticleEntity::getFreeContent, OnlineStudyArticleEntity::getPaidContent,
                        OnlineStudyArticleEntity::getShowAuthType)
                .eq(OnlineStudyArticleEntity::getOnlineStudyCode, onlineStudyCode)
                .one();
    }


}
