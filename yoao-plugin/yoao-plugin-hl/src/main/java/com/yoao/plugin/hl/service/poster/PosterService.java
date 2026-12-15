package com.yoao.plugin.hl.service.poster;

import com.yoao.boot.exception.BizException;
import com.yoao.boot.poster.common.PosterCommonConstant;
import com.yoao.boot.poster.utils.PosterUtil;
import com.yoao.boot.poster.vo.CreatePosterDataReq;
import com.yoao.boot.poster.vo.CreatePosterReq;
import com.yoao.boot.poster.vo.CreatePosterResp;
import com.yoao.boot.poster.vo.CreatePosterTextInfoReq;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.poster.PosterCreateRequest;
import com.yoao.plugin.hl.entity.title.SurveyVoteVersionsDO;
import com.yoao.plugin.hl.entity.title.PaperVersionsDO;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyEntity;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyMapper;
import com.yoao.plugin.hl.mapper.poster.PosterMapper;
import com.yoao.plugin.hl.mapper.title.PaperVersionsMapper;
import com.yoao.plugin.hl.mapper.title.SurveyVoteVersionsMapper;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.service.upload.UploadService;
import com.yoao.plugin.hl.vo.poster.PosterMobileUserView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName PosterService
 * @Author CYS
 * @Date 2026/7/17 19:35
 * @Description
 **/

@Service
@Slf4j
public class PosterService {

    @Autowired
    private PosterMapper posterMapper;

    @Autowired
    private SystemCacheService systemCacheService;

    @Autowired
    private UploadService uploadService;

    @Autowired
    private SurveyVoteVersionsMapper surveyVoteVersionsMapper;

    @Autowired
    private PaperVersionsMapper paperVersionsMapper;

    @Autowired
    private OnlineStudyMapper onlineStudyMapper;


    public String create(PosterCreateRequest req, Long userId) {
        if (userId == null) {
            throw new BizException("用户ID不能为空");
        }
        CreatePosterResp poster;
        switch (req.getSourceType()) {
            case CommonConstant.SHARE_POSTER_TYPE_EXAM_PAPER://试卷
                poster = getCreateReqByExamPaper(req, userId);
                break;
            case CommonConstant.SHARE_POSTER_TYPE_QUESTIONNAIRE://问卷
                poster = getCreateReqByQuestionnaire(req, userId);
                break;
            case CommonConstant.SHARE_POSTER_TYPE_COLUMN://专栏
                poster = getCreateReqByColumn(req, userId);
                break;
            default:
                throw new BizException("海报来源类型不支持");
        }

        if (!StringUtils.hasText(poster.getBase64())) {
            throw new BizException("海报生成失败：图片数据为空");
        }
        return uploadService.uploadCommonBase64(poster.getBase64(), poster.getFileName());
    }

    private CreatePosterResp getCreateReqByExamPaper(PosterCreateRequest req, Long userId) {
        String productCode = req.getProductCode();
        if (!StringUtils.hasText(productCode)) {
            throw new BizException("产品code不能为空");
        }
        //试卷：按 code 查询产品信息
        PaperVersionsDO paperVersions = paperVersionsMapper.selectByCode(productCode);
        if (paperVersions == null) {
            throw new BizException("产品不存在");
        }
        //获取海报基础信息
        PosterBaseInfo baseInfo = getPosterBaseInfo(CommonConstant.SHARE_POSTER_TYPE_EXAM_PAPER, userId);
        //公共模版：背景 + 产品信息 + 头像 + 姓名 + 二维码
        List<CreatePosterDataReq> createPosterDataReqs = buildCommonPosterData(
                baseInfo.getPosterTemplateUrl(), baseInfo.getUserView(), req.getUrl(),
                paperVersions.getPosterUrl(), paperVersions.getPaperName());
        return PosterUtil.createPoster(new CreatePosterReq(1035, 1656, createPosterDataReqs));
    }


    private CreatePosterResp getCreateReqByQuestionnaire(PosterCreateRequest req, Long userId) {
        String productCode = req.getProductCode();
        if (!StringUtils.hasText(productCode)) {
            throw new BizException("产品code不能为空");
        }
        SurveyVoteVersionsDO surveyVote = surveyVoteVersionsMapper.selectByCode(productCode);
        if (surveyVote == null) {
            throw new BizException("产品不存在");
        }
        //获取海报基础信息
        PosterBaseInfo baseInfo = getPosterBaseInfo(CommonConstant.SHARE_POSTER_TYPE_QUESTIONNAIRE, userId);
        //公共模版：背景 + 产品信息 + 头像 + 姓名 + 二维码
        List<CreatePosterDataReq> createPosterDataReqs = buildCommonPosterData(
                baseInfo.getPosterTemplateUrl(), baseInfo.getUserView(), req.getUrl(),
                surveyVote.getPosterUrl(), surveyVote.getVoteName());
        return PosterUtil.createPoster(new CreatePosterReq(1035, 1656, createPosterDataReqs));
    }

    private CreatePosterResp getCreateReqByColumn(PosterCreateRequest req, Long userId) {
        String productCode = req.getProductCode();
        if (!StringUtils.hasText(productCode)) {
            throw new BizException("产品code不能为空");
        }
        //专栏：按 code 查询产品信息
        OnlineStudyEntity onlineStudy = onlineStudyMapper.selectByCode(productCode);
        if (onlineStudy == null) {
            throw new BizException("产品不存在");
        }
        //获取海报基础信息
        PosterBaseInfo baseInfo = getPosterBaseInfo(CommonConstant.SHARE_POSTER_TYPE_COLUMN, userId);
        //公共模版：背景 + 产品信息 + 头像 + 姓名 + 二维码
        List<CreatePosterDataReq> createPosterDataReqs = buildCommonPosterData(
                baseInfo.getPosterTemplateUrl(), baseInfo.getUserView(), req.getUrl(),
                onlineStudy.getImgMain(), onlineStudy.getTitle());
        return PosterUtil.createPoster(new CreatePosterReq(1035, 1656, createPosterDataReqs));
    }

    /**
     * 构建公共海报模版：背景 + 产品图片(圆角) + 产品名字 + 头像 + 姓名 + 二维码
     * 三种来源类型共用同一套布局，仅模板 URL 与产品信息不同。
     */
    private List<CreatePosterDataReq> buildCommonPosterData(String posterTemplateUrl,
                                                            PosterMobileUserView userView,
                                                            String qrCodeUrl,
                                                            String productImageUrl,
                                                            String productName) {
        List<CreatePosterDataReq> dataReqs = new ArrayList<>();
        //背景
        dataReqs.add(new CreatePosterDataReq(
                PosterCommonConstant.POSTER_TYPE_BACKGROUND, posterTemplateUrl,
                0, 0, 1035, 1656, null));
        //产品图片（圆角）
        CreatePosterDataReq productImageReq = new CreatePosterDataReq(
                PosterCommonConstant.POSTER_TYPE_RADIUS, productImageUrl,
                60, 402, 915, 515, null);
        productImageReq.setRadius(60);
        dataReqs.add(productImageReq);
        //产品名字
        dataReqs.add(new CreatePosterDataReq(
                PosterCommonConstant.POSTER_TYPE_TEXT, productName,
                60, 978, 750, 250,
                new CreatePosterTextInfoReq(PosterUtil.PING_FANG_MEDIUM_BOLD, "#022160", 84)));
        //头像
        dataReqs.add(new CreatePosterDataReq(
                PosterCommonConstant.POSTER_TYPE_HEAD, userView.getHeadImg(),
                90, 1335, 144, 144, null));
        //姓名
        dataReqs.add(new CreatePosterDataReq(
                PosterCommonConstant.POSTER_TYPE_TEXT, userView.getName(),
                264, 1335, null, null,
                new CreatePosterTextInfoReq(PosterUtil.PING_FANG_BOLD_BOLD, "#333333", 54)));
        //二维码
        dataReqs.add(new CreatePosterDataReq(
                PosterCommonConstant.POSTER_TYPE_QRCODE, qrCodeUrl,
                702, 1293, 252, 252, null));
        return dataReqs;
    }

    /**
     * 获取海报基础信息：模板背景 URL + 用户信息（头像、姓名）
     * 所有海报类型共用，仅模板字典 code 不同。
     */
    private PosterBaseInfo getPosterBaseInfo(String templateDictCode, Long userId) {
        String posterTemplateUrl = systemCacheService.getDictValueByCode(templateDictCode);
        PosterMobileUserView userView = posterMapper.selectUserInfoForPoster(userId);
        return new PosterBaseInfo(posterTemplateUrl, userView);
    }

    /**
     * 海报基础信息：模板背景 URL + 用户信息
     */
    private static class PosterBaseInfo {
        private final String posterTemplateUrl;
        private final PosterMobileUserView userView;

        PosterBaseInfo(String posterTemplateUrl, PosterMobileUserView userView) {
            this.posterTemplateUrl = posterTemplateUrl;
            this.userView = userView;
        }

        public String getPosterTemplateUrl() {
            return posterTemplateUrl;
        }

        public PosterMobileUserView getUserView() {
            return userView;
        }
    }

}
