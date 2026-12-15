package com.yoao.plugin.hl.service.title;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.common.CodeGenerator;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.boot.excel.util.FileUtil;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.exception.ErrorCodeEnum;
import com.yoao.boot.utils.DateUtil;
import com.yoao.boot.utils.RandomUtil;
import com.yoao.boot.utils.WebUtils;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.constant.TitleConstant;
import com.yoao.plugin.hl.dto.title.dto.CustomerSurveyVoteDtlDTO;
import com.yoao.plugin.hl.dto.title.dto.CustomerVoteStatsPageDTO;
import com.yoao.plugin.hl.dto.title.dto.OptionScoreInfoDTO;
import com.yoao.plugin.hl.dto.title.dto.SurveyVotePageDTO;
import com.yoao.plugin.hl.dto.title.dto.UaPaperOrVoteListDTO;
import com.yoao.plugin.hl.dto.title.req.*;
import com.yoao.plugin.hl.entity.title.*;
import com.yoao.plugin.hl.config.TitleProperties;
import com.yoao.plugin.hl.mapper.title.*;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.vo.title.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;

import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author tdd
 * @data 2026/5/14 10:12
 */
@Service
@Slf4j
public class SurveyVoteService {

    @Autowired
    private SurveyVoteMapper surveyVoteMapper;
    @Autowired
    private SurveyVoteVersionsMapper surveyVoteVersionsMapper;
    @Autowired
    private VoteService voteService;
    @Autowired
    private SurveyVotePageMapper surveyVotePageMapper;
    @Autowired
    private SurveyVoteMatrixMapper surveyVoteMatrixMapper;
    @Autowired
    private SurveyVoteDtlMapper surveyVoteDtlMapper;
    @Autowired
    private SurveyVoteDtlOptionMapper surveyVoteDtlOptionMapper;
    @Autowired
    private VoteIdentityMapper voteIdentityMapper;
    @Autowired
    private TitleBannerMapper titleBannerMapper;
    @Autowired
    private TitleMapper titleMapper;
    @Autowired
    private TitleProperties properties;
    @Autowired
    private SystemCacheService systemCacheService;
    @Autowired
    private TitleOptionMapper titleOptionMapper;
    @Autowired
    private SurveyVoteCustomerMapper surveyVoteCustomerMapper;
    @Autowired
    private SurveyVoteCustomerAnswerMapper surveyVoteCustomerAnswerMapper;
    @Autowired
    @Lazy
    private PaperService paperService;
    @Autowired
    private PaperCustomerMapper paperCustomerMapper;
    @Autowired
    private TitleVersionsMapper titleVersionsMapper;
    @Autowired
    private SurveyVoteCustomerTitleMapper surveyVoteCustomerTitleMapper;
    @Autowired
    @Qualifier("taskExecutor")
    private Executor taskExecutor;
    public Boolean createSurveyVote(CreateSurveyVoteReq req, Long userId) {
        SurveyVoteDO surveyVoteDO = CopierCopyUtils.convertTo(req, SurveyVoteDO.class);
        surveyVoteDO.setCreateBy(userId);
        surveyVoteDO.setUpdateBy(userId);
        surveyVoteDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_CODE.getShortCode());

        SurveyVoteVersionsDO surveyVoteVersionsDO = CopierCopyUtils.convertTo(req, SurveyVoteVersionsDO.class);
        surveyVoteVersionsDO.setCreateBy(userId);
        surveyVoteVersionsDO.setUpdateBy(userId);
        surveyVoteVersionsDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_VERSIONS_CODE.getCode());
        surveyVoteVersionsDO.setSurveyVoteCode(surveyVoteDO.getCode());

        surveyVoteDO.setSurveyVoteVersionsCode(surveyVoteVersionsDO.getCode());

        //身份
        voteService.addVoteIdentity(req.getVoteIdentityCodes(), surveyVoteDO.getCode(), surveyVoteVersionsDO.getCode(), userId);
        //问题
        actionSurveyVoteQuestion(req.getSurveyVotePageReqs(), surveyVoteDO.getCode(), surveyVoteVersionsDO.getCode(), userId);
        surveyVoteMapper.save(surveyVoteDO);
        surveyVoteVersionsMapper.save(surveyVoteVersionsDO);
        return true;

    }

    private void actionSurveyVoteQuestion(List<SurveyVotePageInfoReq> surveyVotePageReqs, String surveyVoteCode, String surveyVoteVersionsCode, Long userId) {
        List<SurveyVotePageDO> surveyVotePageDOS = new ArrayList<>();
        List<SurveyVoteMatrixDO> surveyVoteMatrixDOS = new ArrayList<>();
        List<SurveyVoteDtlDO> surveyVoteDtlDOS = new ArrayList<>();
        List<SurveyVoteDtlOptionDO> surveyVoteDtlOptionDOS = new ArrayList<>();

        if (CollectionUtils.isEmpty(surveyVotePageReqs)) {
            return;
        }

        for (SurveyVotePageInfoReq pageReq : surveyVotePageReqs) {

            String belongPageCode = null;

            if (pageReq.getPageSort() != null) {//页码
                SurveyVotePageDO surveyVotePageDO = CopierCopyUtils.convertTo(pageReq, SurveyVotePageDO.class);
                belongPageCode = CodeGenerator.TITLE_BANK_SURVEY_VOTE_PAGE_CODE.getCode();
                surveyVotePageDO.setCode(belongPageCode);
                surveyVotePageDO.setSurveyVoteCode(surveyVoteCode);
                surveyVotePageDO.setSurveyVoteVersionsCode(surveyVoteVersionsCode);
                surveyVotePageDO.setCreateBy(userId);
                surveyVotePageDOS.add(surveyVotePageDO);
            }
            if (CollectionUtils.isNotEmpty(pageReq.getSurveyVoteSubTitleReqs())){//子题目
                for (SurveyVoteSubTitleReq surveyVoteSubTitleReq : pageReq.getSurveyVoteSubTitleReqs()) {
                    if (!ObjectUtils.isEmpty(surveyVoteSubTitleReq.getSurveyVoteSubQuestionReq())){//无矩阵(直接处理子问题)
                        List<SurveyVoteSubQuestionReq> surveyVoteSubQuestionReqList = new ArrayList<>();
                        surveyVoteSubQuestionReqList.add(surveyVoteSubTitleReq.getSurveyVoteSubQuestionReq());
                        if (CollectionUtils.isNotEmpty(surveyVoteSubQuestionReqList)) {//子问题
                            actionSurveyVoteSubQuestion(surveyVoteSubQuestionReqList,
                                    surveyVoteCode, surveyVoteVersionsCode,belongPageCode, null,surveyVoteDtlDOS,
                                    surveyVoteDtlOptionDOS,userId);
                        }

                    }
                    if (!ObjectUtils.isEmpty(surveyVoteSubTitleReq.getSurveyVoteMatrixReq())&&
                            surveyVoteSubTitleReq.getSurveyVoteMatrixReq().getMatrixSort() != null) {//矩阵
                            //矩阵信息
                            String belongMatrixCode = actionSurveyVoteMatrix(surveyVoteSubTitleReq.getSurveyVoteMatrixReq(), surveyVoteCode, surveyVoteVersionsCode, surveyVoteMatrixDOS, userId,belongPageCode);
                            if (CollectionUtils.isNotEmpty(surveyVoteSubTitleReq.getSurveyVoteMatrixReq().getSurveyVoteSubQuestionReqList())) {//子问题
                                actionSurveyVoteSubQuestion(surveyVoteSubTitleReq.getSurveyVoteMatrixReq().getSurveyVoteSubQuestionReqList(),
                                        surveyVoteCode, surveyVoteVersionsCode,belongPageCode, belongMatrixCode,surveyVoteDtlDOS,
                                        surveyVoteDtlOptionDOS,userId);
                            }
                    }
                }
            }
        }

        if (CollectionUtils.isNotEmpty(surveyVotePageDOS)) {
            surveyVotePageMapper.insertBatchSomeColumn(surveyVotePageDOS);
        }
        if (CollectionUtils.isNotEmpty(surveyVoteMatrixDOS)) {
            surveyVoteMatrixMapper.insertBatchSomeColumn(surveyVoteMatrixDOS);
        }
        if (CollectionUtils.isNotEmpty(surveyVoteDtlDOS)) {
            surveyVoteDtlMapper.insertBatchSomeColumn(surveyVoteDtlDOS);
        }
        if (CollectionUtils.isNotEmpty(surveyVoteDtlOptionDOS)) {
            surveyVoteDtlOptionMapper.insertBatchSomeColumn(surveyVoteDtlOptionDOS);
        }
    }

    /**
     *矩阵信息
     */
    private String actionSurveyVoteMatrix(SurveyVoteMatrixReq matrixReq,
                                          String surveyVoteCode,
                                          String surveyVoteVersionsCode,
                                          List<SurveyVoteMatrixDO> surveyVoteMatrixDOS,
                                          Long userId, String belongPageCode) {
            SurveyVoteMatrixDO surveyVoteMatrixDO = CopierCopyUtils.convertTo(matrixReq, SurveyVoteMatrixDO.class);
            String belongMatrixCode = CodeGenerator.TITLE_BANK_SURVEY_VOTE_MATRIX_CODE.getCode();
            surveyVoteMatrixDO.setCode(belongMatrixCode);
            surveyVoteMatrixDO.setSurveyVoteCode(surveyVoteCode);
            surveyVoteMatrixDO.setSurveyVoteVersionsCode(surveyVoteVersionsCode);
            surveyVoteMatrixDO.setCreateBy(userId);
            surveyVoteMatrixDO.setBelongPageCode(belongPageCode);
            surveyVoteMatrixDOS.add(surveyVoteMatrixDO);
        return belongMatrixCode;
    }

    private void actionSurveyVoteSubQuestion(List<SurveyVoteSubQuestionReq> surveyVoteSubQuestionReqList,
                                             String surveyVoteCode, String surveyVoteVersionsCode,
                                             String belongPageCode, String belongMatrixCode,
                                             List<SurveyVoteDtlDO> surveyVoteDtlDOS,
                                             List<SurveyVoteDtlOptionDO> surveyVoteDtlOptionDOS,
                                             Long userId) {
        for (SurveyVoteSubQuestionReq subQuestionReq : surveyVoteSubQuestionReqList) {
            if (subQuestionReq != null && subQuestionReq.getTitleCode() != null) {
                SurveyVoteDtlDO surveyVoteDtlDO = CopierCopyUtils.convertTo(subQuestionReq, SurveyVoteDtlDO.class);
                String newTitleCode = CodeGenerator.TITLE_BANK_SURVEY_VOTE_DTL_CODE.getCode();
                surveyVoteDtlDO.setCode(newTitleCode);
                if(subQuestionReq.getTitleFullMark()!=null){
                    surveyVoteDtlDO.setTitleFullMark(subQuestionReq.getTitleFullMark()*100);
                }
                surveyVoteDtlDO.setSurveyVoteCode(surveyVoteCode);
                surveyVoteDtlDO.setSurveyVoteVersionsCode(surveyVoteVersionsCode);
                surveyVoteDtlDO.setCreateBy(userId);

                if (belongMatrixCode != null) {
                    surveyVoteDtlDO.setBelongMatrixCode(belongMatrixCode);
                }
                if (belongPageCode != null) {
                    surveyVoteDtlDO.setBelongPageCode(belongPageCode);
                }
                surveyVoteDtlDOS.add(surveyVoteDtlDO);

                if (CollectionUtils.isNotEmpty(subQuestionReq.getSurveyVoteOptionReqList())) {//选项
                    for (SurveyVoteOptionReq optionReq : subQuestionReq.getSurveyVoteOptionReqList()) {
                        if (optionReq != null) {
                            SurveyVoteDtlOptionDO surveyVoteDtlOptionDO = CopierCopyUtils.convertTo(optionReq, SurveyVoteDtlOptionDO.class);
                            surveyVoteDtlOptionDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_DTL_OPTION_CODE.getCode());
                            if (optionReq.getScore() != null) {
                                surveyVoteDtlOptionDO.setScore(optionReq.getScore()*100);
                            }
                            surveyVoteDtlOptionDO.setTitleOptionCode(optionReq.getOptionCode());
                            surveyVoteDtlOptionDO.setSurveyVoteCode(surveyVoteCode);
                            surveyVoteDtlOptionDO.setSurveyVoteVersionsCode(surveyVoteVersionsCode);
                            surveyVoteDtlOptionDO.setTitleCode(subQuestionReq.getTitleCode());
                            surveyVoteDtlOptionDO.setTitleVersionsCode(subQuestionReq.getTitleVersionsCode());
                            surveyVoteDtlOptionDO.setCreateBy(userId);
                            surveyVoteDtlOptionDOS.add(surveyVoteDtlOptionDO);
                        }
                    }
                }
            }
        }
    }


    private void actionMaterialInfo(MaterialInfo materialInfo, Long userId, String titleCode,
                                    String titleVersionsCode, String contentType, String relevanceCode) {
        if (materialInfo != null){
            TitleBannerDO titleBannerDO = CopierCopyUtils.convertTo(materialInfo, TitleBannerDO.class);
            titleBannerDO.setCode(CodeGenerator.TITLE_BANK_BANNER_CODE.getCode());
            titleBannerDO.setCreateTime(LocalDateTime.now());
            titleBannerDO.setCreateBy(userId);
            titleBannerDO.setTitleCode(titleCode);
            titleBannerDO.setTitleVersionsCode(titleVersionsCode);
            titleBannerDO.setContentType(contentType);
            titleBannerDO.setRelevanceCode(relevanceCode);
        }
    }

    public Boolean updateSurveyVote(UpdateSurveyVoteReq req, Long userId) {
        SurveyVoteDO surveyVoteDO = surveyVoteMapper.getByCode(req.getSurveyVoteCode());
        if (surveyVoteDO == null){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该调研问卷不存在");
        }
        //新增版本
        SurveyVoteVersionsDO surveyVoteVersionsDO = CopierCopyUtils.convertTo(req, SurveyVoteVersionsDO.class);
        surveyVoteVersionsDO.setCreateBy(userId);
        surveyVoteVersionsDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_VERSIONS_CODE.getCode());
        surveyVoteVersionsDO.setSurveyVoteCode(req.getSurveyVoteCode());

        //身份
        voteService.addVoteIdentity(req.getVoteIdentityCodes(), req.getSurveyVoteCode(), surveyVoteVersionsDO.getCode(), userId);
        //问题
        actionSurveyVoteQuestion(req.getSurveyVotePageReqs(), req.getSurveyVoteCode(), surveyVoteVersionsDO.getCode(), userId);
        surveyVoteVersionsMapper.save(surveyVoteVersionsDO);
        //校验课中作业是否有关联的次试卷，如果关联了更新最新的试卷、问卷版本
        paperService.checkTestRelevance(surveyVoteDO.getSurveyVoteVersionsCode(),surveyVoteVersionsDO.getCode());
        //修改调研问卷
        SurveyVoteDO updateSurveyVoteDO = CopierCopyUtils.convertTo(req, SurveyVoteDO.class);
        updateSurveyVoteDO.setSurveyVoteVersionsCode(surveyVoteVersionsDO.getCode());
        updateSurveyVoteDO.setUpdateBy(userId);
        return surveyVoteMapper.updateByCode(updateSurveyVoteDO, req.getSurveyVoteCode());
    }

    public IPage<SurveyVotePageResp> surveyVotePage(SurveyVotePageReq req) {
        //时间戳转换
        req.setGmtModifiedBegin(DateUtil.timestampToLocalDateTime(req.getGmtModifiedBeginLong()));
        req.setGmtModifiedEnd(DateUtil.timestampToLocalDateTime(req.getGmtModifiedEndLong()));
        req.setGmtCreateBegin(DateUtil.timestampToLocalDateTime(req.getGmtCreateBeginLong()));
        req.setGmtCreateEnd(DateUtil.timestampToLocalDateTime(req.getGmtCreateEndLong()));
        IPage<SurveyVotePageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(SurveyVotePageResp.class, "sv.create_time");
        if (StringUtils.isNotBlank(req.getStatus())) {
            List<String> statusList = Arrays.asList(req.getStatus().split(GlobalConstant.Symbol.COMMA));
            if (CollectionUtils.isNotEmpty(statusList)){
                params.put("statusList",statusList);
            }
        }
        page = surveyVoteMapper.surveyVotePage(page, params);
        if (CollectionUtils.isEmpty(page.getRecords())){
            return new Page<>();
        }
        //获取创建人信息
        List<Long> createByList = page.getRecords().stream().map(SurveyVotePageDTO::getCreateBy).collect(Collectors.toList());
        Map<Long, ListUsernamesResp> userMap = systemCacheService.listUsernamesByIds(createByList);
        return page.convert(e->{
            SurveyVotePageResp resp = CopierCopyUtils.convertTo(e, SurveyVotePageResp.class);
            if (MapUtils.isNotEmpty(userMap)&& userMap.containsKey(e.getCreateBy())){
                ListUsernamesResp usernamesResp = userMap.get(e.getCreateBy());
                if (usernamesResp != null) {
                    String name = usernamesResp.getUsername();
                    String refCode = usernamesResp.getCode();
                    String createByStr = (name != null ? name : "") + (refCode != null ? "(" + refCode + ")" : "");
                    resp.setCreateBy(createByStr);
                }
            }
            return resp;
        });
    }

    public IPage<UaPaperOrVoteListResp> uaSurveyVoteList(UaPaperOrVoteListReq req) {
        IPage<UaPaperOrVoteListDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(UaPaperOrVoteListResp.class, "sv.update_time");
        page = surveyVoteMapper.uaSurveyVoteList(page, params);
        return page.convert(o -> CopierCopyUtils.convertTo(o, UaPaperOrVoteListResp.class));
    }

    public Boolean updateSurveyVoteStatus(UpdateSurveyVoteStatusReq req, Long userId) {
        SurveyVoteDO surveyVoteDO = surveyVoteMapper.lambdaQuery().eq(SurveyVoteDO::getCode, req.getSurveyVoteCode()).one();
        if (ObjectUtils.isEmpty(surveyVoteDO)){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "调研问卷不存在");
        }
        surveyVoteMapper.lambdaUpdate()
                .eq(SurveyVoteDO::getCode, req.getSurveyVoteCode())
                .set(SurveyVoteDO::getStatus, req.getStatus())
                .set(SurveyVoteDO::getUpdateBy, userId)
                .update();
        surveyVoteVersionsMapper.lambdaUpdate()
                .eq(SurveyVoteVersionsDO::getCode, surveyVoteDO.getSurveyVoteVersionsCode())
                .set(SurveyVoteVersionsDO::getStatus, req.getStatus())
                .set(SurveyVoteVersionsDO::getUpdateBy, userId)
                .update();
        return true;
    }

    public Boolean deleteSurveyVote(CodeRequest req, Long userId) {
        return surveyVoteMapper.lambdaUpdate()
                .eq(SurveyVoteDO::getCode, req.getCode())
                .set(SurveyVoteDO::getDeleted, 1)
                .set(SurveyVoteDO::getUpdateBy, userId)
                .update();
    }

    public Boolean copySurveyVote(CodeRequest req, Long userId) {
        SurveyVoteDO surveyVoteDO = surveyVoteMapper.getByCode(req.getCode());
        if (ObjectUtils.isEmpty(surveyVoteDO)){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "调研问卷不存在");
        }

        // 复制调研问卷主表
        SurveyVoteDO addSurveyVoteDO = CopierCopyUtils.convertTo(surveyVoteDO, SurveyVoteDO.class);
        // 复制会带出原记录 id，置空让数据库用序列生成新主键，避免主键冲突
        addSurveyVoteDO.setId(null);
        addSurveyVoteDO.setCreateTime(null);
        addSurveyVoteDO.setUpdateTime(null);
        addSurveyVoteDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_CODE.getShortCode());
        addSurveyVoteDO.setVoteName(addSurveyVoteDO.getVoteName() + "的副本");
        addSurveyVoteDO.setCreateBy(userId);
        addSurveyVoteDO.setStatus(TitleConstant.TARGET_STATUS_NO_RELEASE);

        // 复制版本
        SurveyVoteVersionsDO surveyVoteVersionsDO = CopierCopyUtils.convertTo(surveyVoteDO, SurveyVoteVersionsDO.class);
        // 同上：清掉原 id，避免 t_survey_vote_versions 主键冲突
        surveyVoteVersionsDO.setId(null);
        surveyVoteVersionsDO.setCreateTime(null);
        surveyVoteVersionsDO.setUpdateTime(null);
        surveyVoteVersionsDO.setSurveyVoteCode(addSurveyVoteDO.getCode());
        surveyVoteVersionsDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_VERSIONS_CODE.getCode());
        surveyVoteVersionsDO.setCreateBy(userId);
        surveyVoteVersionsDO.setStatus(TitleConstant.TARGET_STATUS_NO_RELEASE);
        surveyVoteVersionsMapper.save(surveyVoteVersionsDO);

        addSurveyVoteDO.setSurveyVoteVersionsCode(surveyVoteVersionsDO.getCode());
        surveyVoteMapper.save(addSurveyVoteDO);

        String newSurveyVoteCode = addSurveyVoteDO.getCode();
        String newVersionsCode = surveyVoteVersionsDO.getCode();
        String oldSurveyVoteCode = surveyVoteDO.getCode();
        String oldVersionsCode = surveyVoteDO.getSurveyVoteVersionsCode();

        // 异步复制关联数据
        CompletableFuture.runAsync(() -> {
            // 复制身份
            copyVoteIdentity(userId, oldSurveyVoteCode, oldVersionsCode, newSurveyVoteCode, newVersionsCode);
            // 复制问题数据
            copySurveyVoteQuestion(userId, oldSurveyVoteCode, oldVersionsCode, newSurveyVoteCode, newVersionsCode);
        });
        return Boolean.TRUE;
    }

    private void copyMaterialInfo(Long userId, String oldVersionsCode, String newSurveyVoteCode, String newVersionsCode) {
        List<TitleBannerDO> bannerDOS = titleBannerMapper.lambdaQuery()
                .eq(TitleBannerDO::getTitleVersionsCode, oldVersionsCode)
                .eq(TitleBannerDO::getContentType, TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_SURVEY_VOTE)
                .list();

        if (CollectionUtils.isNotEmpty(bannerDOS)) {
            List<TitleBannerDO> newBannerDOS = bannerDOS.stream().map(e -> {
                TitleBannerDO bannerDO = CopierCopyUtils.convertTo(e, TitleBannerDO.class);
                bannerDO.setCode(CodeGenerator.TITLE_BANK_BANNER_CODE.getCode());
                bannerDO.setTitleCode(newSurveyVoteCode);
                bannerDO.setTitleVersionsCode(newVersionsCode);
                bannerDO.setRelevanceCode(newVersionsCode);
                bannerDO.setCreateTime(LocalDateTime.now());
                bannerDO.setCreateBy(userId);
                return bannerDO;
            }).collect(Collectors.toList());
            titleBannerMapper.insertBatchSomeColumn(newBannerDOS);
        }
    }

    private void copyVoteIdentity(Long userId, String oldSurveyVoteCode, String oldVersionsCode,
                                  String newSurveyVoteCode, String newVersionsCode) {
        List<VoteIdentityDO> voteIdentityDOS = voteIdentityMapper.lambdaQuery()
                .eq(VoteIdentityDO::getVoteCode, oldSurveyVoteCode)
                .eq(VoteIdentityDO::getVoteVersionsCode, oldVersionsCode)
                .list();

        if (CollectionUtils.isNotEmpty(voteIdentityDOS)) {
            List<VoteIdentityDO> newVoteIdentityDOS = voteIdentityDOS.stream().map(e -> {
                VoteIdentityDO voteIdentityDO = CopierCopyUtils.convertTo(e, VoteIdentityDO.class);
                voteIdentityDO.setCode(CodeGenerator.TITLE_BANK_VOTE_IDENTITY_CODE.getCode());
                voteIdentityDO.setVoteCode(newSurveyVoteCode);
                voteIdentityDO.setVoteVersionsCode(newVersionsCode);
                voteIdentityDO.setCreateTime(LocalDateTime.now());
                voteIdentityDO.setCreateBy(userId);
                return voteIdentityDO;
            }).collect(Collectors.toList());
            voteIdentityMapper.insertBatchSomeColumn(newVoteIdentityDOS);
        }
    }

    private void copySurveyVoteQuestion(Long userId, String oldSurveyVoteCode, String oldVersionsCode,
                                        String newSurveyVoteCode, String newVersionsCode) {
        // 复制页码
        List<SurveyVotePageDO> pageDOS = surveyVotePageMapper.lambdaQuery()
                .eq(SurveyVotePageDO::getSurveyVoteCode, oldSurveyVoteCode)
                .eq(SurveyVotePageDO::getSurveyVoteVersionsCode, oldVersionsCode)
                .list();

        //替换页码code、矩阵code
        Map<String, String> pageMap = new HashMap<>();
        Map<String, String> matrixMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(pageDOS)) {
            List<SurveyVotePageDO> newPageDOS = pageDOS.stream().map(e -> {
                SurveyVotePageDO pageDO = CopierCopyUtils.convertTo(e, SurveyVotePageDO.class);
                pageDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_PAGE_CODE.getCode());
                pageDO.setSurveyVoteCode(newSurveyVoteCode);
                pageDO.setSurveyVoteVersionsCode(newVersionsCode);
                pageDO.setCreateBy(userId);
                pageMap.put(e.getCode(), pageDO.getCode());
                return pageDO;
            }).collect(Collectors.toList());
            surveyVotePageMapper.insertBatchSomeColumn(newPageDOS);
        }

        // 复制矩阵
        List<SurveyVoteMatrixDO> matrixDOS = surveyVoteMatrixMapper.lambdaQuery()
                .eq(SurveyVoteMatrixDO::getSurveyVoteCode, oldSurveyVoteCode)
                .eq(SurveyVoteMatrixDO::getSurveyVoteVersionsCode, oldVersionsCode)
                .list();

        if (CollectionUtils.isNotEmpty(matrixDOS)) {
            List<SurveyVoteMatrixDO> newMatrixDOS = matrixDOS.stream().map(e -> {
                SurveyVoteMatrixDO matrixDO = CopierCopyUtils.convertTo(e, SurveyVoteMatrixDO.class);
                matrixDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_MATRIX_CODE.getCode());
                matrixDO.setSurveyVoteCode(newSurveyVoteCode);
                matrixDO.setSurveyVoteVersionsCode(newVersionsCode);
                matrixDO.setCreateBy(userId);
                if (MapUtils.isNotEmpty(pageMap)&&pageMap.containsKey(e.getBelongPageCode())){
                    matrixDO.setBelongPageCode(pageMap.get(e.getBelongPageCode()));
                }
                matrixMap.put(e.getCode(), matrixDO.getCode());
                return matrixDO;
            }).collect(Collectors.toList());
            surveyVoteMatrixMapper.insertBatchSomeColumn(newMatrixDOS);
        }

        // 复制子问题
        List<SurveyVoteDtlDO> dtlDOS = surveyVoteDtlMapper.lambdaQuery()
                .eq(SurveyVoteDtlDO::getSurveyVoteCode, oldSurveyVoteCode)
                .eq(SurveyVoteDtlDO::getSurveyVoteVersionsCode, oldVersionsCode)
                .list();

        if (CollectionUtils.isNotEmpty(dtlDOS)) {
            List<SurveyVoteDtlDO> newDtlDOS = dtlDOS.stream().map(e -> {
                SurveyVoteDtlDO dtlDO = CopierCopyUtils.convertTo(e, SurveyVoteDtlDO.class);
                dtlDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_DTL_CODE.getCode());
                dtlDO.setSurveyVoteCode(newSurveyVoteCode);
                dtlDO.setSurveyVoteVersionsCode(newVersionsCode);
                dtlDO.setCreateBy(userId);
                if (MapUtils.isNotEmpty(pageMap)&&pageMap.containsKey(e.getBelongPageCode())){
                    dtlDO.setBelongPageCode(pageMap.get(e.getBelongPageCode()));
                }
                if (MapUtils.isNotEmpty(matrixMap)&&matrixMap.containsKey(e.getBelongMatrixCode())){
                    dtlDO.setBelongMatrixCode(matrixMap.get(e.getBelongMatrixCode()));
                }
                return dtlDO;
            }).collect(Collectors.toList());
            surveyVoteDtlMapper.insertBatchSomeColumn(newDtlDOS);
        }

        // 复制选项
        List<SurveyVoteDtlOptionDO> optionDOS = surveyVoteDtlOptionMapper.lambdaQuery()
                .eq(SurveyVoteDtlOptionDO::getSurveyVoteCode, oldSurveyVoteCode)
                .eq(SurveyVoteDtlOptionDO::getSurveyVoteVersionsCode, oldVersionsCode)
                .list();

        if (CollectionUtils.isNotEmpty(optionDOS)) {
            List<SurveyVoteDtlOptionDO> newOptionDOS = optionDOS.stream().map(e -> {
                SurveyVoteDtlOptionDO optionDO = CopierCopyUtils.convertTo(e, SurveyVoteDtlOptionDO.class);
                optionDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_DTL_OPTION_CODE.getCode());
                optionDO.setSurveyVoteCode(newSurveyVoteCode);
                optionDO.setSurveyVoteVersionsCode(newVersionsCode);
                optionDO.setCreateBy(userId);
                return optionDO;
            }).collect(Collectors.toList());
            surveyVoteDtlOptionMapper.insertBatchSomeColumn(newOptionDOS);
        }
    }
    public BatchImportSurveyVoteResp batchImportSurveyVote(List<BatchImportSurveyVoteReq> data) {
        BatchImportSurveyVoteResp resp = new BatchImportSurveyVoteResp();

        if (CollectionUtils.isEmpty(data)) {
            resp.setTotalNum(0);
            resp.setErrorNum(0);
            resp.setImportInfoList(Collections.emptyList());
            return resp;
        }
        AtomicInteger rowNum = new AtomicInteger(2);

        // 使用 for 循环保持原始顺序，避免 Stream 可能导致的顺序变化
        List<ImportSurveyVoteInfoResp> importInfoList = new ArrayList<>(data.size());

        //获取题目题型
        Map<String, String> titleTypeMap = getTitleType(data);
        //已将添加的题目
        List<String> alreadyAddedTitleCodes = new ArrayList<>();
        for (BatchImportSurveyVoteReq item : data) {
            int currentRow = rowNum.getAndIncrement();
            ImportSurveyVoteInfoResp infoResp = CopierCopyUtils.convertTo(item, ImportSurveyVoteInfoResp.class);
            //转换类型
            infoResp.setLineOptionsNum(StringUtils.isNotBlank(item.getLineOptionsNum()) ? Integer.valueOf(item.getLineOptionsNum()) : null);
            infoResp.setTitleOptionNum(StringUtils.isNotBlank(item.getTitleOptionNum()) ? Integer.valueOf(item.getTitleOptionNum()) : null);
            infoResp.setPageNum(StringUtils.isNotBlank(item.getPageNum()) ? Integer.valueOf(item.getPageNum()) : null);
            infoResp.setRowNum(currentRow);
            infoResp.setIsSetPrompt(StringUtils.isNotBlank(item.getPrompt()) ? CommonConstant.YES : CommonConstant.NO);

            //校验投票题类型和至多选选项数是否合规,不合规进行调整
            if ("单选".equals(item.getCalculateType()) ||
                    "正计分单选".equals(item.getCalculateType()) ||
                    "负计分单选".equals(item.getCalculateType())) {
                infoResp.setTitleOptionNum(1);
            }
            // 校验必填字段
            if (StringUtils.isBlank(item.getTitleCode())) {
                log.info("题目编码不能为空,行号:{}",currentRow);
                continue;
            }
            if (StringUtils.isBlank(item.getTitleTypeName())) {
                log.info("题型不能为空,行号:{}",currentRow);
                continue;
            }
            if (StringUtils.isBlank(item.getPageNum())) {
                log.info("所属页码不能为空,行号:{}",currentRow);
                continue;
            }
            if (StringUtils.isBlank(item.getRequiredAnswerName())) {
                log.info("是否必答不能为空,行号:{}",currentRow);
                continue;
            }
            // 校验题型是否合法
            if (StringUtils.isNotBlank(item.getTitleTypeName())&&(MapUtils.isEmpty(titleTypeMap)||
                    !systemCacheService.getDictNameByCode(titleTypeMap.get(item.getTitleCode())).equals(item.getTitleTypeName()))){
                continue;
            }
            // 校验题目编码是否重复
            if (alreadyAddedTitleCodes.contains(item.getTitleCode())) {
                continue;
            }
            //整理返回参数
            actionResponse(infoResp, item);
            //讲题目添加到数组中，防止出现重复题目的现象
            alreadyAddedTitleCodes.add(item.getTitleCode());

            // 按原始顺序添加到列表
            importInfoList.add(infoResp);
        }
        resp.setTotalNum(data.size());
        resp.setImportInfoList(importInfoList);
        return resp;
    }

    private void actionResponse(ImportSurveyVoteInfoResp infoResp, BatchImportSurveyVoteReq item) {
        // 处理空值并去除首尾空格，防止 Excel 导入数据不匹配
        String titleTypeName = Optional.ofNullable(item.getTitleTypeName()).map(String::trim).orElse("");
        if (StringUtils.isBlank(titleTypeName)) {
            return;
        }
        switch (titleTypeName) {//题型
            case "投票题": infoResp.setTitleType(TitleConstant.TITLE_TYPE_VOTE); break;
            case "问题": infoResp.setTitleType(TitleConstant.TITLE_TYPE_QUESTION); break;
        }

        String requiredAnswerName = Optional.ofNullable(item.getRequiredAnswerName()).map(String::trim).orElse("");
        switch (requiredAnswerName) {//是否必答
            case "是": infoResp.setRequiredAnswer(CommonConstant.YES); break;
            case "否": infoResp.setRequiredAnswer(CommonConstant.NO); break;
        }

        String calculateType = Optional.ofNullable(item.getCalculateType()).map(String::trim).orElse("");
        switch (calculateType) {//投票题类型
            case "单选": infoResp.setCalculateType(TitleConstant.ACCOUNT_TYPE_SINGLE); break;
            case "多选": infoResp.setCalculateType(TitleConstant.ACCOUNT_TYPE_MULTIPLE); break;
            case "正计分单选": infoResp.setCalculateType(TitleConstant.ACCOUNT_TYPE_RIGHT_SINGLE); break;
            case "负计分单选": infoResp.setCalculateType(TitleConstant.ACCOUNT_TYPE_WRONG_SINGLE); break;
            case "正计分多选": infoResp.setCalculateType(TitleConstant.ACCOUNT_TYPE_RIGHT_MULTIPLE); break;
            case "负计分多选": infoResp.setCalculateType(TitleConstant.ACCOUNT_TYPE_WRONG_MULTIPLE); break;
        }

        String lineText = Optional.ofNullable(item.getLineText()).map(String::trim).orElse("");
        switch (lineText) {//问题答题区
            case "单行文本": infoResp.setLineText(TitleConstant.TEXT_LINE_TYPE_SINGLE); break;
            case "多行文本": infoResp.setLineText(TitleConstant.TEXT_LINE_TYPE_MULTIPLE); break;
        }
        //答题方式
        List<AnswerWay> answerWays = new ArrayList<>();
        if (StringUtils.isNotBlank(item.getImageAnswer())) {
            answerWays.add(buildAnswerWay(TitleConstant.ANSWER_WAY_IMAGE));
        }
        if (StringUtils.isNotBlank(item.getVoiceAnswer())) {
            answerWays.add(buildAnswerWay(TitleConstant.ANSWER_WAY_VOICE));
        }
        if (StringUtils.isNotBlank(item.getAttachmentAnswer())) {
            answerWays.add(buildAnswerWay(TitleConstant.ANSWER_WAY_ATTACHMENT));
        }
        if (StringUtils.isNotBlank(item.getAiAnswer())) {
            answerWays.add(buildAnswerWay(TitleConstant.ANSWER_WAY_AI));
        }
        if (CollectionUtils.isNotEmpty(answerWays)) {
            infoResp.setAnswerWay(answerWays.stream().map(AnswerWay::getCode).collect(Collectors.joining(",")));
        }
    }
    private AnswerWay buildAnswerWay(String code) {
        AnswerWay answerWay = new AnswerWay();
        answerWay.setCode(code);
        answerWay.setName(systemCacheService.getDictNameByCode(code));
        return answerWay;
    }
    private Map<String, String> getTitleType(List<BatchImportSurveyVoteReq> data) {
        if (CollectionUtils.isEmpty(data)){
            return Collections.emptyMap();
        }
        List<String> titleCodes = data.stream()
                .map(BatchImportSurveyVoteReq::getTitleCode)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(titleCodes)){
            return Collections.emptyMap();
        }
        return titleMapper.lambdaQuery()
                .select(TitleDO::getCode, TitleDO::getTitleType)
                .in(TitleDO::getCode, titleCodes)
                .list()
                .stream()
                .collect(Collectors.toMap(TitleDO::getCode, TitleDO::getTitleType));
    }


    public void downloadTemplateExchangeFillUrl(BaseRequest req, HttpServletResponse response) {
        try (InputStream inputStream = new URL(properties.getDownloadTemplateBatchAddTitleUrl()).openStream()) {
            response.setContentType("application/vnd.ms-excel;charset=UTF-8");
            response.setCharacterEncoding(GlobalConstant.Sys.UTF8);
            String fileName = URLEncoder.encode("下载批量批量添加问题模板地址".concat(".xlsx"), GlobalConstant.Sys.UTF8);
            response.setHeader("Content-disposition", "attachment;filename=" + fileName);
            FileUtil.write(inputStream, response.getOutputStream());
        } catch (IOException e) {
            log.error("下载批量批量添加问题模板地址失败：{}" ,e.getMessage());
        }
    }

    /**
     * 开始答卷 - 获取问卷题目信息
     */
    public BeginSurveyVoteResp beginSurveyVote(BeginSurveyVoteReq req, Long userId) {
        log.info("开始答卷 - 入参：{}", req);
        //获取该调研问卷最新版本信息（后端修改防止前端修改过多）
        SurveyVoteDO surveyVoteDO = surveyVoteMapper.beginSurveyVote(req.getSurveyVoteVersionCode());
        if (surveyVoteDO == null) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "调研问卷不存在");
        }
        // 构建返回响应
        BeginSurveyVoteResp resp = CopierCopyUtils.convertTo(surveyVoteDO, BeginSurveyVoteResp.class);

        //校验是否已答卷逻辑
        checkCustomerIsCanAnswerSurveyVote(req, surveyVoteDO,resp,userId);

        // 校验客户身份
        Boolean identity = voteService.checkCustomerIdentity(req.getCustomerCode(), surveyVoteDO.getSurveyVoteVersionsCode());
        resp.setIsHaveIdentity(identity ? CommonConstant.YES : CommonConstant.NO);

        // 获取页码信息（包含矩阵、子问题、选项的完整层级结构）
        resp.setSurveyVotePageInfoRespList(getSurveyVotePageInfo(surveyVoteDO.getCode(), surveyVoteDO.getSurveyVoteVersionsCode(),null));

        return resp;
    }

    private void checkCustomerIsCanAnswerSurveyVote(BeginSurveyVoteReq req, SurveyVoteDO surveyVoteDO, BeginSurveyVoteResp resp, Long userId) {
        if (CommonConstant.YES.equals(req.getIsReAnswer())) {
            resp.setSurveyVoteCustomerCode(saveCustomerSurveyVoteDate(req, surveyVoteDO, userId));
            return;
        }
        //根据版本编码获取问卷信息
        resp.setIsHaveUnAnswered(CommonConstant.NO);
        resp.setIsAnswered(CommonConstant.NO);
        resp.setSurveyVoteVersionsCode(surveyVoteDO.getSurveyVoteVersionsCode());//取问卷最新版本编码
        LambdaQueryWrapper<SurveyVoteCustomerDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SurveyVoteCustomerDO::getCustomerCode, req.getCustomerCode());
        queryWrapper.eq(SurveyVoteCustomerDO::getSurveyVoteCode, surveyVoteDO.getCode());
        if (req.getEntranceSource()!=null&&!TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO.equals(req.getEntranceSource())){
            queryWrapper.eq(SurveyVoteCustomerDO::getEntranceSource, req.getEntranceSource());
            queryWrapper.eq(SurveyVoteCustomerDO::getEntranceCode, req.getEntranceCode());
        }else {
            //不关联
            queryWrapper.eq(SurveyVoteCustomerDO::getEntranceSource,TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO);
        }
        queryWrapper.orderByDesc(SurveyVoteCustomerDO::getCreateTime);
        SurveyVoteCustomerDO surveyVoteCustomerDO = surveyVoteCustomerMapper.getOne(queryWrapper);
        //如果提交了那么就是已答完，如果未提交就是有未答的
        if (!ObjectUtils.isEmpty(surveyVoteCustomerDO) && req.getSurveyVoteVersionCode().equals(surveyVoteCustomerDO.getSurveyVoteVersionsCode())) {
            if (CommonConstant.YES.equals(surveyVoteCustomerDO.getIsSubmit())){
                resp.setIsAnswered(CommonConstant.YES);
                //创建客户调研问卷编码
                resp.setSurveyVoteCustomerCode(surveyVoteCustomerDO.getCode());
                //resp.setSurveyVoteCustomerCode(saveCustomerSurveyVoteDate(req, surveyVoteDO));
            }else {
                if (CommonConstant.NO.equals(surveyVoteCustomerDO.getIsSubmit())){
                    resp.setIsHaveUnAnswered(CommonConstant.YES);
                    //修改数据
                    updateData(surveyVoteCustomerDO.getCode(),req,userId);
                }
                //客户调研问卷编码取现有数据的值
                resp.setSurveyVoteCustomerCode(surveyVoteCustomerDO.getCode());
            }
        }else {//创建客户调研问卷编码
            resp.setSurveyVoteCustomerCode(saveCustomerSurveyVoteDate(req, surveyVoteDO, userId));
        }
    }

    private void updateData(String code, BeginSurveyVoteReq req, Long userId) {
        SurveyVoteCustomerDO updateVoteCustomerDO = CopierCopyUtils.convertTo(req, SurveyVoteCustomerDO.class);
        updateVoteCustomerDO.setUpdateBy(userId);
        updateVoteCustomerDO.setUpdateTime(LocalDateTime.now());
        updateVoteCustomerDO.setEntranceSource(StringUtils.isBlank(req.getEntranceSource())?TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO:req.getEntranceSource());
        //分享人编码：入参不再传，根据分享人id反查
        String shareCustomerCode = getShareCustomerCodeByUserId(req.getShareCustomerUserId());
        if (StringUtils.isNotBlank(shareCustomerCode)) {
            updateVoteCustomerDO.setShareCustomerCode(shareCustomerCode);
        }
        surveyVoteCustomerMapper.updateByCode(updateVoteCustomerDO,code);
    }

    /**
     * 根据分享人id查询分享人客户编码
     */
    private String getShareCustomerCodeByUserId(Long shareCustomerUserId) {
        if (shareCustomerUserId == null) {
            return null;
        }
        List<String> shareCustomerCodes = titleMapper.getCustomerCodeByIdList(Collections.singletonList(shareCustomerUserId));
        return CollectionUtils.isNotEmpty(shareCustomerCodes) ? shareCustomerCodes.get(0) : null;
    }

    /**
     * 获取调研问卷页码信息（层级结构：页码 -> 子标题(子问题列表或矩阵列表) -> 选项）
     */
    private List<SurveyVotePageInfoResp> getSurveyVotePageInfo(String surveyVoteCode, String surveyVoteVersionsCode,String surveyVoteCustomerCode) {
        // 查询所有子问题
        List<SurveyVoteDtlDO> dtlDOS = surveyVoteDtlMapper.lambdaQuery()
                .eq(SurveyVoteDtlDO::getSurveyVoteCode, surveyVoteCode)
                .eq(SurveyVoteDtlDO::getSurveyVoteVersionsCode, surveyVoteVersionsCode)
                .list();

        // 收集题目版本号（去重）
        Set<String> titleVersionsCodes = dtlDOS.stream().map(SurveyVoteDtlDO::getTitleVersionsCode).filter(StringUtils::isNotBlank).collect(Collectors.toSet());

        // 查询并构建页码映射
        Map<String, SurveyVotePageDO> pageDOMap = buildPageDOMap(surveyVoteCode, surveyVoteVersionsCode);

        // 查询并构建矩阵映射
        Map<String, List<SurveyVoteMatrixDO>> matrixDOMap = buildMatrixDOMap(surveyVoteCode, surveyVoteVersionsCode);

        // 查询并构建选项映射（按题目编码分组）
        Map<String, SurveyVoteDtlOptionDO> titleToOptionMap = buildOptionMap(surveyVoteCode, surveyVoteVersionsCode);

        //获取客户子问题信息
        Map<String,SurveyVoteCustomerTitleDO> customerTitleMap = getSurveyVoteCustomerTitleRespList(surveyVoteCustomerCode);

        //客户答案
        Map<String,List<SurveyVoteCustomerAnswerDO>> customerAnswerMap = getSurveyVoteCustomerAnswerRespList(surveyVoteCustomerCode);

        //获取素材
        Map<String, List<TitleBannerDO>> materialInfoMap = getCustomerMaterialInfo(titleVersionsCodes,surveyVoteCustomerCode);

        //题目基础信息
        List<TitleInfoReq> titleInfoReqs = dtlDOS.stream().map(e -> new TitleInfoReq(e.getTitleVersionsCode())).collect(Collectors.toList());
        Map<String, GetTitleInfoResp> titleInfoMap = paperService.getTitleInfo(titleInfoReqs);


        // 按页码分组子问题
        Map<String, List<SurveyVoteDtlDO>> pageToDtlMap = dtlDOS.stream()
                .filter(dtl -> StringUtils.isNotBlank(dtl.getBelongPageCode()))
                .collect(Collectors.groupingBy(SurveyVoteDtlDO::getBelongPageCode));

        // 构建返回结果（按页码排序）
        return pageDOMap.values().stream()
                .sorted(Comparator.comparing(SurveyVotePageDO::getPageSort,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(page -> buildPageInfoResp(
                        page,
                        pageToDtlMap,
                        matrixDOMap,
                        titleToOptionMap,
                        customerAnswerMap,
                        customerTitleMap,
                        materialInfoMap,
                        titleInfoMap
                ))
                .collect(Collectors.toList());
    }

    private Map<String, List<TitleBannerDO>> getCustomerMaterialInfo(Set<String> titleVersionsCodes, String surveyVoteCustomerCode) {
        if (CollectionUtils.isEmpty(titleVersionsCodes)){
            return Collections.emptyMap();
        }
        List<TitleBannerDO> titleBannerDOS = titleBannerMapper.lambdaQuery()
                .eq(TitleBannerDO::getContentType, TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_SURVEY_VOTE_CUSTOMER)
                .eq(TitleBannerDO::getRelevanceCode, surveyVoteCustomerCode)
                .in(TitleBannerDO::getTitleVersionsCode, titleVersionsCodes)
                .list();
        if (CollectionUtils.isEmpty(titleBannerDOS)){
            return Collections.emptyMap();
        }
        return titleBannerDOS.stream().collect(Collectors.groupingBy(TitleBannerDO::getTitleVersionsCode));
    }

    private Map<String, SurveyVoteCustomerTitleDO> getSurveyVoteCustomerTitleRespList(String surveyVoteCustomerCode) {
        List<SurveyVoteCustomerTitleDO> list = surveyVoteCustomerTitleMapper.lambdaQuery().eq(SurveyVoteCustomerTitleDO::getSurveyVoteCustomerCode, surveyVoteCustomerCode).list();
        if (CollectionUtils.isEmpty(list)){
            return Collections.emptyMap();
        }
        return list.stream().collect(Collectors.toMap(SurveyVoteCustomerTitleDO::getTitleVersionsCode, v -> v, (v1, v2) -> v1));
    }

    private Map<String, TitleVersionsDO> buildTitleVersionsMap(Set<String> titleVersionsCodes) {
        if (CollectionUtils.isEmpty(titleVersionsCodes)) {
            return Collections.emptyMap();
        }
        List<TitleVersionsDO> list = titleVersionsMapper.lambdaQuery()
                .in(TitleVersionsDO::getCode, titleVersionsCodes)
                .list();
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyMap();
        }
        return list.stream().collect(Collectors.toMap(TitleVersionsDO::getCode, v -> v, (v1, v2) -> v1));
    }

    /**
     * 构建页码信息响应对象
     */
    private SurveyVotePageInfoResp buildPageInfoResp(
            SurveyVotePageDO surveyVotePageDO,
            Map<String, List<SurveyVoteDtlDO>> pageToDtlMap,
            Map<String, List<SurveyVoteMatrixDO>> matrixDOMap,
            Map<String, SurveyVoteDtlOptionDO> titleToOptionMap,
            Map<String,List<SurveyVoteCustomerAnswerDO>> customerAnswerMap,
            Map<String,SurveyVoteCustomerTitleDO> customerTitleMap,
            Map<String, List<TitleBannerDO>> materialInfoMap,
            Map<String, GetTitleInfoResp> titleInfoMap
   ) {

        SurveyVotePageInfoResp pageInfoResp = CopierCopyUtils.convertTo(surveyVotePageDO, SurveyVotePageInfoResp.class);

        //当前页所有题目
        List<SurveyVoteDtlDO> pageDtlList = pageToDtlMap.getOrDefault(surveyVotePageDO.getCode(), Collections.emptyList());
        //获取当前所有矩阵基本信息
        List<SurveyVoteMatrixDO> matrixDOList = matrixDOMap.getOrDefault(surveyVotePageDO.getCode(), Collections.emptyList());

        List<SurveyVoteSubTitleResp> surveyVoteSubTitleRespList = new ArrayList<>();
        // 无矩阵子问题
        surveyVoteSubTitleRespList.addAll(
                buildNoMatrixSubQuestionResp(pageDtlList, titleToOptionMap,
                        customerAnswerMap, customerTitleMap,
                        materialInfoMap, titleInfoMap));

        // 矩阵子问题
        surveyVoteSubTitleRespList.addAll(buildMatrixResp(matrixDOList, pageDtlList,
                titleToOptionMap, customerAnswerMap, customerTitleMap, materialInfoMap, titleInfoMap));

        //排序
        surveyVoteSubTitleRespList.sort(Comparator.comparing(this::getSubTitleSort, Comparator.nullsLast(Comparator.naturalOrder())));

        pageInfoResp.setSurveyVoteSubTitleRespList(surveyVoteSubTitleRespList);
        return pageInfoResp;
    }

    private List<SurveyVoteSubTitleResp> buildMatrixResp(List<SurveyVoteMatrixDO> matrixDOList,
                                                   List<SurveyVoteDtlDO> pageDtlList,
                                                   Map<String, SurveyVoteDtlOptionDO> titleToOptionMap,
                                                   Map<String, List<SurveyVoteCustomerAnswerDO>> customerAnswerMap,
                                                   Map<String, SurveyVoteCustomerTitleDO> customerTitleMap,
                                                   Map<String, List<TitleBannerDO>> materialInfoMap,
                                                   Map<String, GetTitleInfoResp> titleInfoMap) {
        if (CollectionUtils.isEmpty(matrixDOList)){
            return Collections.emptyList();
        }
        Map<String, List<SurveyVoteDtlDO>> matrixToDtlMap= new HashMap<>();
        if (CollectionUtils.isNotEmpty(pageDtlList)){
            matrixToDtlMap = pageDtlList.stream().filter(f -> StringUtils.isNotBlank(f.getBelongMatrixCode()))
                    .collect(Collectors.groupingBy(SurveyVoteDtlDO::getBelongMatrixCode));
        }
        Map<String, List<SurveyVoteDtlDO>> finalMatrixToDtlMap = matrixToDtlMap;

        return matrixDOList.stream().map(matrix -> buildMatrixTitleResp(matrix, finalMatrixToDtlMap, titleToOptionMap, customerAnswerMap, customerTitleMap, materialInfoMap, titleInfoMap))
                .collect(Collectors.toList());
    }


    private Integer getSubTitleSort(SurveyVoteSubTitleResp subTitleResp) {
        if (subTitleResp == null) {
            return null;
        }
        if (subTitleResp.getSurveyVoteSubQuestionResp() != null) {
            return subTitleResp.getSurveyVoteSubQuestionResp().getTitleSort();
        }
        if (subTitleResp.getSurveyVoteMatrixResp() != null) {
            return subTitleResp.getSurveyVoteMatrixResp().getMatrixSort();
        }
        return null;
    }

    /**
     * 构建矩阵响应对象
     */
    private SurveyVoteSubTitleResp buildMatrixTitleResp(
            SurveyVoteMatrixDO matrixDO,
            Map<String, List<SurveyVoteDtlDO>> matrixToDtlMap,
            Map<String, SurveyVoteDtlOptionDO> titleToOptionMap,
            Map<String,List<SurveyVoteCustomerAnswerDO>> customerAnswerMap,
            Map<String,SurveyVoteCustomerTitleDO> customerTitleMap,
            Map<String, List<TitleBannerDO>> materialInfoMap,
            Map<String, GetTitleInfoResp> titleInfoMap) {
        SurveyVoteSubTitleResp resp = new SurveyVoteSubTitleResp();
        // 设置矩阵基本信息
        SurveyVoteMatrixResp matrixResp = CopierCopyUtils.convertTo(matrixDO,SurveyVoteMatrixResp.class);

        // 获取当前矩阵下的所有子问题
        List<SurveyVoteDtlDO> matrixDtlList = matrixToDtlMap.getOrDefault(matrixDO.getCode(), Collections.emptyList());

        // 构建子问题列表（按题目排序）
        matrixResp.setSurveyVoteSubQuestionRespList(buildSubQuestionRespList(matrixDtlList, titleToOptionMap,customerAnswerMap,customerTitleMap,materialInfoMap,titleInfoMap)
                .stream()
                .sorted(Comparator.comparing(SurveyVoteSubQuestionResp::getTitleSort,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList()));
        resp.setSurveyVoteMatrixResp(matrixResp);
        return resp;
    }

    /**
     * 构建子问题响应对象（无矩阵子问题）
     */
    private List<SurveyVoteSubTitleResp> buildNoMatrixSubQuestionResp(
            List<SurveyVoteDtlDO> pageDtlList,
            Map<String, SurveyVoteDtlOptionDO> titleToOptionMap,
            Map<String,List<SurveyVoteCustomerAnswerDO>> customerAnswerMap,
            Map<String,SurveyVoteCustomerTitleDO> customerTitleMap,
            Map<String, List<TitleBannerDO>> materialInfoMap,
            Map<String, GetTitleInfoResp> titleInfoMap
   ) {

        if (CollectionUtils.isEmpty(pageDtlList)) {
            return Collections.emptyList();
        }
        List<SurveyVoteDtlDO> dtlList = pageDtlList.stream().filter(f -> f.getBelongMatrixCode() == null).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(dtlList)){
            return Collections.emptyList();
        }
        return dtlList.stream()
                .sorted(Comparator.comparing(SurveyVoteDtlDO::getTitleSort,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(dtl -> {
                    SurveyVoteSubTitleResp resp = new SurveyVoteSubTitleResp();
                    SurveyVoteSubQuestionResp subQuestionResp = CopierCopyUtils.convertTo(dtl, SurveyVoteSubQuestionResp.class);

                    //ai信息相关
                    if (MapUtils.isNotEmpty(customerTitleMap) && customerTitleMap.containsKey(dtl.getTitleVersionsCode())) {
                        SurveyVoteCustomerTitleDO customerTitleDO = customerTitleMap.get(dtl.getTitleVersionsCode());
                        if (customerTitleDO != null) {
                            subQuestionResp.setIsUserAi(customerTitleDO.getIsUserAi());
                            subQuestionResp.setAiGeneratedContent(customerTitleDO.getAiGeneratedContent());
                        }
                    }
                    //素材相关
                    if (MapUtils.isNotEmpty(materialInfoMap) && materialInfoMap.containsKey(dtl.getTitleVersionsCode())) {
                        subQuestionResp.setMaterialInfo(CopierCopyUtils.convertTo(materialInfoMap.get(dtl.getTitleVersionsCode()), MaterialInfo.class));
                    }
                    //题目基本信息
                    if (MapUtils.isNotEmpty(titleInfoMap) && titleInfoMap.containsKey(dtl.getTitleCode())) {
                        GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(dtl.getTitleCode());
                        if (ObjectUtils.isNotEmpty(getTitleInfoResp)) {
                            //题干
                            subQuestionResp.setTitleStemInfo(getTitleInfoResp.getTitleStemInfo());
                            //题型
                            subQuestionResp.setTitleType(getTitleInfoResp.getTitleType());
                            //解析
                            subQuestionResp.setAnalysisInfo(getTitleInfoResp.getAnalysisInfo());
                            //核心关键词
                            subQuestionResp.setKernelKeyword(getTitleInfoResp.getKernelKeyword());
                            //处理客户答案和选项，方便处理选项列表
                            Map<String, SurveyVoteCustomerAnswerDO> answerDOMap = actionCustomerAnswerOption(dtl.getTitleVersionsCode(), customerAnswerMap,subQuestionResp);
                            // 设置选项列表
                            if (CollectionUtils.isNotEmpty(getTitleInfoResp.getOptions())) {
                                //判断是否需要显示选项分值
                                Boolean isShowOptionScore = getIsShowOptionScore(dtl.getCalculateType());
                                List<SurveyVoteOptionResp> optionRespList = getTitleInfoResp.getOptions().stream()
                                        .map(o -> buildOptionResp(o,titleToOptionMap, answerDOMap,isShowOptionScore))
                                        .sorted(Comparator.comparingInt(opt -> opt.getOptionSort() != null ? opt.getOptionSort() : Integer.MAX_VALUE))
                                        .collect(Collectors.toList());
                                subQuestionResp.setSurveyVoteOptionRespList(optionRespList);
                            }
                        }
                    }
                    resp.setSurveyVoteSubQuestionResp(subQuestionResp);
                    return resp;
                })
                .collect(Collectors.toList());
    }

    private Boolean getIsShowOptionScore(String calculateType) {
        List<String> calculateTypes = Arrays.asList(
                TitleConstant.ACCOUNT_TYPE_RIGHT_SINGLE,
                TitleConstant.ACCOUNT_TYPE_RIGHT_MULTIPLE,
                TitleConstant.ACCOUNT_TYPE_WRONG_SINGLE,
                TitleConstant.ACCOUNT_TYPE_WRONG_MULTIPLE
        );
        return calculateTypes.contains(calculateType);
    }

    private Map<String, SurveyVoteCustomerAnswerDO> actionCustomerAnswerOption(String titleVersionsCode, Map<String, List<SurveyVoteCustomerAnswerDO>> customerAnswerMap, SurveyVoteSubQuestionResp subQuestionResp) {
        if (MapUtils.isNotEmpty(customerAnswerMap) && customerAnswerMap.containsKey(titleVersionsCode)){
            List<SurveyVoteCustomerAnswerDO> customerAnswerDOList = customerAnswerMap.get(titleVersionsCode);
            if (CollectionUtils.isNotEmpty(customerAnswerDOList)){
                subQuestionResp.setCustomerAnswerContent(customerAnswerDOList.stream().map(SurveyVoteCustomerAnswerDO::getCustomerAnswer).collect(Collectors.joining(",")));
                return customerAnswerDOList.stream().collect(Collectors.toMap(SurveyVoteCustomerAnswerDO::getCustomerAnswer, v -> v, (o1, o2) -> o1));
            }
        }
        return Collections.emptyMap();
    }

    /**
     * 构建子问题响应对象（有矩阵子问题）
     */
    private List<SurveyVoteSubQuestionResp> buildSubQuestionRespList(
            List<SurveyVoteDtlDO> dtlList,
            Map<String, SurveyVoteDtlOptionDO> titleToOptionMap,
            Map<String,List<SurveyVoteCustomerAnswerDO>> customerAnswerMap,
            Map<String,SurveyVoteCustomerTitleDO> customerTitleMap,
            Map<String, List<TitleBannerDO>> materialInfoMap,
            Map<String, GetTitleInfoResp> titleInfoMap) {

        if (CollectionUtils.isEmpty(dtlList)) {
            return Collections.emptyList();
        }

        return dtlList.stream()
                .sorted(Comparator.comparing(SurveyVoteDtlDO::getTitleSort,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(dtl -> {
                    SurveyVoteSubQuestionResp subQuestionResp = CopierCopyUtils.convertTo(dtl, SurveyVoteSubQuestionResp.class);
                    //ai信息相关
                    if (MapUtils.isNotEmpty(customerTitleMap)&&customerTitleMap.containsKey(dtl.getTitleVersionsCode())){
                        SurveyVoteCustomerTitleDO customerTitleDO = customerTitleMap.get(dtl.getTitleVersionsCode());
                        if (customerTitleDO!=null){
                            subQuestionResp.setIsUserAi(customerTitleDO.getIsUserAi());
                            subQuestionResp.setAiGeneratedContent(customerTitleDO.getAiGeneratedContent());
                        }
                    }
                    //素材相关
                    if (MapUtils.isNotEmpty(materialInfoMap)&&materialInfoMap.containsKey(dtl.getTitleVersionsCode())){
                        subQuestionResp.setMaterialInfo(CopierCopyUtils.convertTo(materialInfoMap.get(dtl.getTitleVersionsCode()),MaterialInfo.class));
                    }
                    //题目基本信息
                    if (MapUtils.isNotEmpty(titleInfoMap) && titleInfoMap.containsKey(dtl.getTitleCode())) {
                        GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(dtl.getTitleCode());
                        if (ObjectUtils.isNotEmpty(getTitleInfoResp)) {
                            //题干
                            subQuestionResp.setTitleStemInfo(getTitleInfoResp.getTitleStemInfo());
                            //题型
                            subQuestionResp.setTitleType(getTitleInfoResp.getTitleType());
                            //解析
                            subQuestionResp.setAnalysisInfo(getTitleInfoResp.getAnalysisInfo());
                            //核心关键词
                            subQuestionResp.setKernelKeyword(getTitleInfoResp.getKernelKeyword());
                            //处理客户答案和选项，方便处理选项列表
                            Map<String, SurveyVoteCustomerAnswerDO> answerDOMap = actionCustomerAnswerOption(dtl.getTitleVersionsCode(), customerAnswerMap,subQuestionResp);
                            //判断是否需要显示选项分值
                            Boolean isShowOptionScore = getIsShowOptionScore(dtl.getCalculateType());
                            // 设置选项列表
                            if (CollectionUtils.isNotEmpty(getTitleInfoResp.getOptions())) {
                                List<SurveyVoteOptionResp> optionRespList = getTitleInfoResp.getOptions().stream()
                                        .map(o -> buildOptionResp(o, titleToOptionMap, answerDOMap,isShowOptionScore))
                                        .sorted(Comparator.comparingInt(opt -> opt.getOptionSort() != null ? opt.getOptionSort() : Integer.MAX_VALUE))
                                        .collect(Collectors.toList());

                                subQuestionResp.setSurveyVoteOptionRespList(optionRespList);
                            }
                        }
                    }
                    return subQuestionResp;
                })
                .collect(Collectors.toList());
    }
    /**
     * 构建页码映射
     */
    private Map<String, SurveyVotePageDO> buildPageDOMap(String surveyVoteCode, String surveyVoteVersionsCode) {
        return surveyVotePageMapper.lambdaQuery()
                .eq(SurveyVotePageDO::getSurveyVoteCode, surveyVoteCode)
                .eq(SurveyVotePageDO::getSurveyVoteVersionsCode, surveyVoteVersionsCode)
                .orderByAsc(SurveyVotePageDO::getPageSort)
                .list()
                .stream()
                .collect(Collectors.toMap(SurveyVotePageDO::getCode, v->v, (v1, v2) -> v1));
    }

    /**
     * 构建矩阵映射
     */
    private Map<String, List<SurveyVoteMatrixDO>> buildMatrixDOMap(String surveyVoteCode, String surveyVoteVersionsCode) {
        return surveyVoteMatrixMapper.lambdaQuery()
                .eq(SurveyVoteMatrixDO::getSurveyVoteCode, surveyVoteCode)
                .eq(SurveyVoteMatrixDO::getSurveyVoteVersionsCode, surveyVoteVersionsCode)
                .orderByAsc(SurveyVoteMatrixDO::getMatrixSort)
                .list()
                .stream()
                .collect(Collectors.groupingBy(SurveyVoteMatrixDO::getBelongPageCode));
    }

    /**
     * 构建选项映射
     */
    private Map<String, SurveyVoteDtlOptionDO> buildOptionMap(String surveyVoteCode, String surveyVoteVersionsCode) {
        return surveyVoteDtlOptionMapper.lambdaQuery()
                .eq(SurveyVoteDtlOptionDO::getSurveyVoteCode, surveyVoteCode)
                .eq(SurveyVoteDtlOptionDO::getSurveyVoteVersionsCode, surveyVoteVersionsCode)
                .list()
                .stream()
                .filter(option -> StringUtils.isNotBlank(option.getTitleOptionCode()))
                .collect(Collectors.toMap(SurveyVoteDtlOptionDO::getTitleOptionCode,v->v,(k1, k2) -> k1));
    }

    /**
     * 构建选项排序映射
     */
    private Map<String, List<TitleOptionDO>> buildOptionSortMap(Set<String> titleVersionsCodes) {
        if (CollectionUtils.isEmpty(titleVersionsCodes)) {
            return Collections.emptyMap();
        }
        return titleOptionMapper.lambdaQuery()
                .in(TitleOptionDO::getTitleVersionsCode, titleVersionsCodes)
                .list()
                .stream()
                .collect(Collectors.groupingBy(TitleOptionDO::getTitleVersionsCode));
    }

    /**
     * 构建选项响应对象
     */
    private SurveyVoteOptionResp buildOptionResp(OptionsInfo titleOption,
                                                 Map<String, SurveyVoteDtlOptionDO> titleToOptionMap,
                                                 Map<String,SurveyVoteCustomerAnswerDO> customerAnswerMap,
                                                 Boolean isShowOptionScore){
        SurveyVoteOptionResp optionResp = new SurveyVoteOptionResp();

        // 设置选项基本信息
        optionResp.setOptionCode(titleOption.getOptionCode());
        optionResp.setOptionName(titleOption.getName());
        optionResp.setOptionSort(titleOption.getOptionSort());
        optionResp.setMaterials(titleOption.getMaterials());

        // 从详情选项中获取额外信息
        SurveyVoteDtlOptionDO dtlOption = titleToOptionMap.get(titleOption.getOptionCode());

        if (dtlOption != null) {
            optionResp.setScore(isShowOptionScore ? dtlOption.getScore() : null);
            optionResp.setIsFill(dtlOption.getIsFill());
        }
        // 客户答案
        if (MapUtils.isNotEmpty(customerAnswerMap)&&customerAnswerMap.containsKey(titleOption.getOptionCode())){
            SurveyVoteCustomerAnswerDO answerDO = customerAnswerMap.get(titleOption.getOptionCode());
            if (answerDO!=null){
                optionResp.setIsChecked(CommonConstant.YES);
                if (answerDO.getFillContent()!=null){
                    optionResp.setFillContent(answerDO.getFillContent());
                }
            }
        }
        return optionResp;
    }
    /**
     * 保存客户答卷数据
     */
    private String saveCustomerSurveyVoteDate(BeginSurveyVoteReq req, SurveyVoteDO surveyVoteDO, Long userId) {
        SurveyVoteCustomerDO surveyVoteCustomerDO = CopierCopyUtils.convertTo(req, SurveyVoteCustomerDO.class);
        surveyVoteCustomerDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_CUSTOMER_CODE.getCode());
        surveyVoteCustomerDO.setSurveyVoteCode(surveyVoteDO.getCode());
        surveyVoteCustomerDO.setSurveyVoteVersionsCode(surveyVoteDO.getSurveyVoteVersionsCode());
        surveyVoteCustomerDO.setCustomerUserId(userId);
        surveyVoteCustomerDO.setCreateBy(userId);
        surveyVoteCustomerDO.setEntranceSource(StringUtils.isBlank(req.getEntranceSource())?TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO:req.getEntranceSource());
        //分享人编码：入参不再传，根据分享人id反查
        surveyVoteCustomerDO.setShareCustomerCode(getShareCustomerCodeByUserId(req.getShareCustomerUserId()));
        surveyVoteCustomerMapper.save(surveyVoteCustomerDO);
        return surveyVoteCustomerDO.getCode();
    }


    public Boolean submitSurveyVote(SubmitSurveyVoteReq req, Long userId) {

        //清除上次数据（未提交）
        SurveyVoteCustomerDO surveyVoteCustomerDO = surveyVoteCustomerMapper.getByCode(req.getSurveyVoteCustomerCode());
        if (surveyVoteCustomerDO == null) {
            log.info("客户调研问卷不存在{}", req.getSurveyVoteCustomerCode());
            return Boolean.FALSE;
        }
        //校验客户此调研问卷是否有数据(清除原来数据)
        deleteHistoricalData(req.getSurveyVoteCustomerCode(), userId);

        //保存数据
        saveSurveyVoteCustomerAnswer(req, userId);
        return Boolean.TRUE;
    }

    private void saveSurveyVoteCustomerAnswer(SubmitSurveyVoteReq req, Long userId) {
        List<SurveyVoteCustomerAnswerDO> dos = new ArrayList<>();
        List<SurveyVoteCustomerTitleDO> titleDOS = new ArrayList<>();
        List<TitleBannerDO> bannerDOS = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(req.getSubmitSurveyVoteSubTitleReqList())){
            //List<String> titleVersionsCodes = req.getSubmitSurveyVoteSubTitleReqList().stream().map(SubmitSurveyVoteSubTitleReq::getTitleVersionsCode).collect(Collectors.toList());
            //获取题目信息（答题方式）
            //Map<String, List<String>> titleAnswerWayInfoMap = getTitleAnswerWayInfo(titleVersionsCodes);
            HashMap<String, List<MaterialInfo>> aiActionTitleMap = new HashMap<>();
            req.getSubmitSurveyVoteSubTitleReqList().forEach(e -> {
                 SurveyVoteCustomerTitleDO titleDO = CopierCopyUtils.convertTo(e, SurveyVoteCustomerTitleDO.class);
                 titleDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_CUSTOMER_TITLE_CODE.getCode());
                 titleDO.setSurveyVoteCustomerCode(req.getSurveyVoteCustomerCode());
                 titleDO.setCreateBy(userId);
                 titleDO.setUpdateBy(userId);
                 titleDOS.add(titleDO);
                 if(CollectionUtils.isNotEmpty(e.getSubmitSurveyVoteItemReqList())){
                    e.getSubmitSurveyVoteItemReqList().forEach(item -> {
                        SurveyVoteCustomerAnswerDO surveyVoteCustomerAnswerDO = CopierCopyUtils.convertTo(item , SurveyVoteCustomerAnswerDO.class);
                        surveyVoteCustomerAnswerDO.setTitleCode(e.getTitleCode());
                        surveyVoteCustomerAnswerDO.setTitleVersionsCode(e.getTitleVersionsCode());
                        surveyVoteCustomerAnswerDO.setSurveyVoteCustomerCode(req.getSurveyVoteCustomerCode());
                        surveyVoteCustomerAnswerDO.setCreateBy(userId);
                        surveyVoteCustomerAnswerDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_CUSTOMER_ANSWER_CODE.getCode());
                        dos.add(surveyVoteCustomerAnswerDO);
                    });
                }
                 if (CollectionUtils.isNotEmpty(e.getMaterialInfo())){
                     e.getMaterialInfo().forEach(item -> {
                         TitleBannerDO titleBannerDO = CopierCopyUtils.convertTo(item, TitleBannerDO.class);
                         titleBannerDO.setCode(CodeGenerator.TITLE_BANK_BANNER_CODE.getCode());
                         titleBannerDO.setCreateTime(LocalDateTime.now());
                         titleBannerDO.setCreateBy(userId);
                         titleBannerDO.setTitleCode(e.getTitleCode());
                         titleBannerDO.setTitleVersionsCode(e.getTitleVersionsCode());
                         titleBannerDO.setContentType(TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_SURVEY_VOTE_CUSTOMER);
                         titleBannerDO.setRelevanceCode(req.getSurveyVoteCustomerCode());
                         bannerDOS.add(titleBannerDO);
                     });

                 }

                if (CollectionUtils.isNotEmpty(e.getMaterialInfo())) {
                    aiActionTitleMap.put(titleDO.getCode(), e.getMaterialInfo());

                    //log.info("客户上传文件AI处理参数{}", JSON.toJSONString(e.getMaterialInfo()));
                    ////AI异步处理客户上传的文件  延迟3分钟处理（目的是等titleDOS数据保存完成）
                    //ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
                    //scheduler.scheduleAtFixedRate(() ->
                    //                asyncAiUploadFile(e.getMaterialInfo(), e.getTitleVersionsCode(), req.getSurveyVoteCustomerCode(), userId)
                    //        , 3, Long.MAX_VALUE, TimeUnit.MINUTES);
                }
            });
            if (CollectionUtils.isNotEmpty(dos)){
                surveyVoteCustomerAnswerMapper.insertBatchSomeColumn(dos);
            }
            if (CollectionUtils.isNotEmpty(titleDOS)){
                surveyVoteCustomerTitleMapper.insertBatchSomeColumn(titleDOS);
            }
            if (CollectionUtils.isNotEmpty(bannerDOS)){
                titleBannerMapper.insertBatchSomeColumn(bannerDOS);
            }
            if (MapUtils.isNotEmpty(aiActionTitleMap)){
                //异步ai处理客户上传的文件
                CompletableFuture.runAsync(()->asyncAiActionTitle(aiActionTitleMap),taskExecutor);
            }
        }
        //修改客户调研问卷信息
        LambdaUpdateWrapper<SurveyVoteCustomerDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SurveyVoteCustomerDO::getCode, req.getSurveyVoteCustomerCode());
        updateWrapper.set(SurveyVoteCustomerDO::getUpdateTime, LocalDateTime.now());
        updateWrapper.set(SurveyVoteCustomerDO::getUpdateBy, userId);
        updateWrapper.set(SurveyVoteCustomerDO::getIsSubmit, req.getIsSubmit());
        updateWrapper.set(SurveyVoteCustomerDO::getUserTime, req.getUserTime());
        //如果是提交（计算分值）
        if (CommonConstant.YES.equals(req.getIsSubmit())) {
            Integer score = calculateScore(req.getSubmitSurveyVoteSubTitleReqList(),req.getSurveyVoteCustomerCode());
            //设置分值
            updateWrapper.set(SurveyVoteCustomerDO::getScore, score);
            updateWrapper.set(SurveyVoteCustomerDO::getSubmitTime, LocalDateTime.now());
        }

        surveyVoteCustomerMapper.update(updateWrapper);
    }
    private void asyncAiActionTitle(HashMap<String, List<MaterialInfo>> aiActionTitleMap) {
        if (MapUtils.isEmpty(aiActionTitleMap)) {
            return;
        }
        List<SurveyVoteCustomerTitleDO> surveyVoteCustomerTitleDOS = surveyVoteCustomerTitleMapper.lambdaQuery()
                .in(SurveyVoteCustomerTitleDO::getCode, aiActionTitleMap.keySet())
                .list();

        if (CollectionUtils.isEmpty(surveyVoteCustomerTitleDOS)) {
            return;
        }

        Map<String, String> contentMap = new HashMap<>();
        aiActionTitleMap.forEach((titleCode, materialInfos) -> {
            String content = asyncAiUploadFile(materialInfos);
            if (StringUtils.isNotBlank(content)) {
                contentMap.put(titleCode, content);
            }
        });

        if (MapUtils.isEmpty(contentMap)) {
            return;
        }

        List<SurveyVoteCustomerTitleDO> updateList = surveyVoteCustomerTitleDOS.stream()
                .filter(f -> contentMap.containsKey(f.getCode()))
                .peek(item -> item.setAiGeneratedContent(contentMap.get(item.getCode())))
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(updateList)) {
            surveyVoteCustomerTitleMapper.updateBatchById(updateList);
        }
    }

    private String asyncAiUploadFile(List<MaterialInfo> materialInfos) {

        String content = "";
        try {
            //AI提取文件
            content = aiTrimFile(CopierCopyUtils.convertTo(materialInfos, UploadMaterialInfoReq.class),
                    properties.getAiAnalyzeDocKey(), properties.getAiAnalyzeDocAppId());
            if (StringUtils.isNotBlank(content)) {
                //处理返回数据
                content = sectionContent(content);

            }
        } catch (Exception e) {
            log.error("AI文件提取失败{}", e);
        }
        return content;
    }

    private String sectionContent(String content) {
        if (StringUtils.isBlank(content)) {
            return "";
        }

        try {
            JSONArray jsonArray = JSON.parseArray(content);
            if (CollectionUtils.isEmpty(jsonArray)) {
                return "";
            }

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject item = jsonArray.getJSONObject(i);
                String type = item.getString("type");

                if ("text".equals(type)) {
                    JSONObject textObj = item.getJSONObject("text");
                    if (textObj != null) {
                        String textContent = textObj.getString("content");
                        if (StringUtils.isNotBlank(textContent)) {
                            sb.append(textContent);
                        }
                    }
                }
            }

            return sb.toString();
        } catch (Exception e) {
            log.error("解析sectionContent失败, content: {}", content, e);
            return "";
        }
    }

    private String aiTrimFile(List<UploadMaterialInfoReq> uploadMaterialInfoReqs, String apiKey, String appId) {
        log.info("AI处理请求参数{}",JSON.toJSONString(uploadMaterialInfoReqs));
        String content = "";
        try {
            if (CollectionUtils.isEmpty(uploadMaterialInfoReqs)) {
                log.warn("上传材料列表为空");
                return content;
            }
            String nowTimestatp = LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()+ RandomUtil.createNumberCode(6);

            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", "Bearer " + apiKey);
            headers.put("Content-Type", "application/json");

            List<Map<String, Object>> contentList = new ArrayList<>();

            for (UploadMaterialInfoReq materialInfo : uploadMaterialInfoReqs) {
                if (materialInfo == null) {
                    continue;
                }
                Map<String, Object> textContent = new HashMap<>();
                textContent.put("type", "text");
                if (StringUtils.isNotBlank(materialInfo.getContent())){
                    textContent.put("text", materialInfo.getContent());
                }else {
                    textContent.put("text", "帮我提取文件和图片的内容");
                }

                contentList.add(textContent);
                if (TitleConstant.FILE_TYPE_IMG.equals(materialInfo.getMaterialType())) {
                    Map<String, Object> imageUrlContent = new HashMap<>();
                    imageUrlContent.put("type", "image_url");

                    Map<String, Object> imageUrlObj = new HashMap<>();
                    imageUrlObj.put("url", materialInfo.getMaterialPath());
                    imageUrlContent.put("image_url", imageUrlObj);

                    contentList.add(imageUrlContent);
                } else {
                    if (StringUtils.isNotBlank(materialInfo.getMaterialPath())) {
                        Map<String, Object> fileUrlContent = new HashMap<>();
                        fileUrlContent.put("type", "file_url");
                        fileUrlContent.put("url", materialInfo.getMaterialPath());
                        String fileName = extractFileNameFromUrl(materialInfo.getMaterialPath());
                        fileUrlContent.put("name", fileName);
                        contentList.add(fileUrlContent);
                    }
                }
            }

            if (contentList.isEmpty()) {
                log.warn("没有有效的文件内容需要处理");
                return content;
            }

            List<Map<String, Object>> messages = new ArrayList<>();
            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", contentList);
            messages.add(message);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("chatId", nowTimestatp);
            requestBody.put("responseChatItemId", "");
            if (StringUtils.isNotBlank(uploadMaterialInfoReqs.get(0).getContent())){
                requestBody.put("title", uploadMaterialInfoReqs.get(0).getContent());
            }else {
                requestBody.put("title", "帮我提取文件和图片的内容");
            }
            requestBody.put("customUid", nowTimestatp);
            requestBody.put("stream", false);
            requestBody.put("appId", appId);
            requestBody.put("detail", true);
            requestBody.put("messages", messages);
            //字数限制
            if (uploadMaterialInfoReqs.get(0).getMaxLength() != null){
                Map<String, Object> variables = new HashMap<>();
                variables.put("max_length", uploadMaterialInfoReqs.get(0).getMaxLength());
                requestBody.put("variables", variables);
            }
            log.info("AI请求: {}", JSON.toJSONString(requestBody));
            String response = WebUtils.postJson("https://ai.youao.com/api/v1/chat/completions", JSON.toJSONString(requestBody), headers);
            log.info("AI响应: {}", response);

            if (response == null || response.isEmpty()) {
                log.error("AI接口返回为空");
                return content;
            }

            JSONObject jsonResponse = JSON.parseObject(response);

            if (jsonResponse.containsKey("choices")) {
                JSONArray choicesArray = jsonResponse.getJSONArray("choices");
                if (CollectionUtils.isNotEmpty(choicesArray)) {
                    JSONObject firstChoice = choicesArray.getJSONObject(0);
                    if (firstChoice != null) {
                        JSONObject message2 = firstChoice.getJSONObject("message");
                        if (message2 != null) {
                            String contentStr = message2.getString("content");
                            if (StringUtils.isNotBlank(contentStr)) {
                                content = contentStr;
                                log.info("从choices提取的文件内容长度: {}", content.length());
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
            log.error("AI调用失败", e);
        }
        log.info("ai生成的内容: {}", content);
        return content;
    }


    private String extractFileNameFromUrl(String url) {
        if (StringUtils.isBlank(url)) {
            return "";
        }

        int lastSlashIndex = url.lastIndexOf("/");
        if (lastSlashIndex >= 0 && lastSlashIndex < url.length() - 1) {
            return url.substring(lastSlashIndex + 1);
        }

        return url;
    }

    private Map<String,List<String>> getTitleAnswerWayInfo(List<String> titleVersionsCodes) {
        Map<String,List<String>> map = new HashMap<>();
        if (CollectionUtils.isEmpty(titleVersionsCodes)){
            return map;
        }
        List<SurveyVoteDtlDO> list = surveyVoteDtlMapper.lambdaQuery()
                .in(SurveyVoteDtlDO::getTitleVersionsCode, titleVersionsCodes)
                .list();
        if (CollectionUtils.isEmpty(list)){
            return map;
        }
        list.stream().filter(e -> e != null && StringUtils.isNotBlank(e.getAnswerWay()))
                .forEach(e -> {
                    map.put(e.getTitleVersionsCode(), Arrays.asList(e.getAnswerWay().split(",")));
                });
        return map;
    }

    private Integer calculateScore(List<SubmitSurveyVoteSubTitleReq> submitSurveyVoteSubTitleReqs, String surveyVoteCustomerCode) {
        // 校验输入参数
        if (submitSurveyVoteSubTitleReqs == null || CollectionUtils.isEmpty(submitSurveyVoteSubTitleReqs)) {
            return 0;
        }
        List<SubmitSurveyVoteItemReq> allOption = new ArrayList<>();
        for (SubmitSurveyVoteSubTitleReq req : submitSurveyVoteSubTitleReqs) {
            if (req.getSubmitSurveyVoteItemReqList() != null) {
                allOption.addAll(req.getSubmitSurveyVoteItemReqList());
            }
        }

        // 构建答题项映射（key: 选项编码, value: 答题项）
        Map<String, SubmitSurveyVoteItemReq> itemReqMap = allOption.stream()
                .filter(item -> item != null && StringUtils.isNotBlank(item.getCustomerAnswer()))
                .collect(Collectors.toMap(
                        SubmitSurveyVoteItemReq::getCustomerAnswer,
                        v -> v,
                        (k1, k2) -> k1
                ));

        // 获取选项分值基本信息
        List<OptionScoreInfoDTO> optionScoreInfoDTOS = surveyVoteCustomerAnswerMapper.getOptionScoreInfo(surveyVoteCustomerCode);
        if (CollectionUtils.isEmpty(optionScoreInfoDTOS)) {
            return 0;
        }

        // 计算总分
        return calculateTotalScore(optionScoreInfoDTOS, itemReqMap);
    }

    /**
     * 计算总分
     */
    private int calculateTotalScore(List<OptionScoreInfoDTO> optionScoreInfoDTOS,
                                    Map<String, SubmitSurveyVoteItemReq> itemReqMap) {
        // 先将负计分单选、负计分多选的满分值累加（作为基础分）
        int totalScore = optionScoreInfoDTOS.get(0).getAllLoseScore();

        for (OptionScoreInfoDTO optionInfo : optionScoreInfoDTOS) {
            if (optionInfo == null || StringUtils.isBlank(optionInfo.getTitleOptionCode())) {
                continue;
            }

            // 检查用户是否选择了该选项
            SubmitSurveyVoteItemReq itemReq = itemReqMap.get(optionInfo.getTitleOptionCode());
            if (itemReq == null || itemReq.getCustomerAnswer() == null) {
                continue;
            }

            // 正计分单选、正计分多选 -> 分数累加
            // 负计分单选、负计分多选 -> 分数累减(前端传的是负数 无需额外处理，直接计算即可)
            if ((TitleConstant.ACCOUNT_TYPE_RIGHT_SINGLE.equals(optionInfo.getCalculateType())
                    || TitleConstant.ACCOUNT_TYPE_RIGHT_MULTIPLE.equals(optionInfo.getCalculateType())
                    || TitleConstant.ACCOUNT_TYPE_WRONG_SINGLE.equals(optionInfo.getCalculateType())
                    || TitleConstant.ACCOUNT_TYPE_WRONG_MULTIPLE.equals(optionInfo.getCalculateType()))
            && optionInfo.getOptionScore() != null) {
                totalScore += optionInfo.getOptionScore();
            }
            // 根据核算类型计算分数
            //switch (optionInfo.getCalculateType()) {
            //    case TitleConstant.ACCOUNT_TYPE_RIGHT_SINGLE:
            //    case TitleConstant.ACCOUNT_TYPE_RIGHT_MULTIPLE:
            //        // 正计分单选、正计分多选 -> 分数累加
            //        totalScore += optionInfo.getOptionScore();
            //        break;
            //    case TitleConstant.ACCOUNT_TYPE_WRONG_SINGLE:
            //    case TitleConstant.ACCOUNT_TYPE_WRONG_MULTIPLE:
            //        // 负计分单选、负计分多选 -> 分数累减
            //        totalScore += optionInfo.getOptionScore();
            //        break;
            //    default:
            //        break;
            //}
        }

        return totalScore;
    }


    private void deleteHistoricalData(String surveyVoteCustomerCode,Long userId) {
        LambdaUpdateWrapper<SurveyVoteCustomerAnswerDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SurveyVoteCustomerAnswerDO::getSurveyVoteCustomerCode,surveyVoteCustomerCode);
        surveyVoteCustomerAnswerMapper.remove(updateWrapper,userId);

        LambdaUpdateWrapper<SurveyVoteCustomerTitleDO> updateWrapper1 = new LambdaUpdateWrapper<>();
        updateWrapper1.eq(SurveyVoteCustomerTitleDO::getSurveyVoteCustomerCode,surveyVoteCustomerCode);
        surveyVoteCustomerTitleMapper.remove(updateWrapper1,userId);

        LambdaUpdateWrapper<TitleBannerDO> updateWrapper2 = new LambdaUpdateWrapper<>();
        updateWrapper2.eq(TitleBannerDO::getRelevanceCode,surveyVoteCustomerCode);
        updateWrapper2.eq(TitleBannerDO::getContentType, TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_SURVEY_VOTE_CUSTOMER);
        titleBannerMapper.remove(updateWrapper2,userId);
    }

    public CustomerSurveyVoteDtlResp customerSurveyVoteDtl(CustomerSurveyVoteDtlReq req) {
        CustomerSurveyVoteDtlResp resp = new CustomerSurveyVoteDtlResp();
        CustomerSurveyVoteDtlDTO customerSurveyVoteDtlDTO = surveyVoteCustomerMapper.customerSurveyVoteDtl(req.getSurveyVoteCustomerCode());
        if (customerSurveyVoteDtlDTO == null) {
            return resp;
        }
        CopierCopyUtils.convertTo(customerSurveyVoteDtlDTO, resp);
        //获取身份
        resp.setVoteIdentityInfos(voteService.getIdentity(req.getSurveyVoteCustomerCode()));
        // 获取页码信息（包含矩阵、子问题、选项的完整层级结构）
        resp.setSurveyVotePageInfoRespList(getSurveyVotePageInfo(customerSurveyVoteDtlDTO.getSurveyVoteCode(), customerSurveyVoteDtlDTO.getSurveyVoteVersionsCode(),req.getSurveyVoteCustomerCode()));
        //客户基本信息
        List<GetCustomerKeyInfoFeignResp> customerKeyInfoFeignResps = titleMapper.getCustomerInfo(Collections.singletonList(customerSurveyVoteDtlDTO.getCustomerCode()));
        if (CollectionUtils.isNotEmpty(customerKeyInfoFeignResps)){
            resp.setCustomerName(customerKeyInfoFeignResps.get(0).getCustomerName());
        }
        //是否显示分数
        Boolean isShowScore = getIsShowScore(customerSurveyVoteDtlDTO.getSurveyVoteVersionsCode());
        if (!isShowScore){
            resp.setCustomerScore(null);
        }
        return resp;
    }

    private Boolean getIsShowScore(String surveyVoteVersionsCode) {
        List<String> calculateTypes = Arrays.asList(
                TitleConstant.ACCOUNT_TYPE_RIGHT_SINGLE,
                TitleConstant.ACCOUNT_TYPE_RIGHT_MULTIPLE,
                TitleConstant.ACCOUNT_TYPE_WRONG_SINGLE,
                TitleConstant.ACCOUNT_TYPE_WRONG_MULTIPLE
        );

        int count = Math.toIntExact(surveyVoteDtlMapper.lambdaQuery()
                .eq(SurveyVoteDtlDO::getSurveyVoteVersionsCode, surveyVoteVersionsCode)
                .in(SurveyVoteDtlDO::getCalculateType, calculateTypes)
                .count());

        return count > 0 ;
    }

    private MaterialInfo getMaterialInfo(String surveyVoteVersionsCode) {
        MaterialInfo materialInfo = new MaterialInfo();
        TitleBannerDO one = titleBannerMapper.lambdaQuery()
                .eq(TitleBannerDO::getContentType, TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_SURVEY_VOTE)
                .eq(TitleBannerDO::getRelevanceCode, surveyVoteVersionsCode)
                .one();
        if (!ObjectUtils.isEmpty(one)){
            CopierCopyUtils.convertTo(one,materialInfo);
        }
        return materialInfo;
    }

    private Map<String,List<SurveyVoteCustomerAnswerDO>> getSurveyVoteCustomerAnswerRespList(String surveyVoteCustomerCode) {
        if (StringUtils.isBlank(surveyVoteCustomerCode)){
            return new HashMap<>();
        }
        List<SurveyVoteCustomerAnswerDO> answerDOS = surveyVoteCustomerAnswerMapper.lambdaQuery()
                .eq(SurveyVoteCustomerAnswerDO::getSurveyVoteCustomerCode, surveyVoteCustomerCode)
                .list();
        return answerDOS.stream().collect(Collectors.groupingBy(SurveyVoteCustomerAnswerDO::getTitleVersionsCode));
    }

    public IPage<CustomerVoteStatsResp> customerVoteStatsPage(CustomerVoteStatsPageReq req) {
        //时间戳转换
        req.setSubmitTimeBegin(DateUtil.timestampToLocalDateTime(req.getSubmitTimeBeginLong()));
        req.setSubmitTimeEnd(DateUtil.timestampToLocalDateTime(req.getSubmitTimeEndLong()));
        IPage<CustomerVoteStatsPageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(CustomerVoteStatsPageReq.class, "tsvc.submit_time");
        page = surveyVoteMapper.customerVoteStatsPage(page, params);
        if (CollectionUtils.isEmpty(page.getRecords())){
            return new Page<>();
        }
        List<String> customerCodes = page.getRecords().stream().map(CustomerVoteStatsPageDTO::getCustomerCode).filter(Objects::nonNull).collect(Collectors.toList());
        List<String> shareCustomerCodes = page.getRecords().stream().map(CustomerVoteStatsPageDTO::getShareCustomerCode).filter(Objects::nonNull).collect(Collectors.toList());
        List<String> allCustomerCodes = new ArrayList<>(customerCodes);
        allCustomerCodes.addAll(shareCustomerCodes);
        List<String> entranceCodes = page.getRecords().stream().map(CustomerVoteStatsPageDTO::getEntranceCode).filter(Objects::nonNull).collect(Collectors.toList());


        //获取客户（分享人）基本信息
        Map<String, GetCustomerKeyInfoFeignResp> customerInfoMap=getCustomerInfo(allCustomerCodes);
        //关联信息
        Map<String, RelevanceInfo> relevanceInfoMap = paperService.getRelevanceInfoByEntranceCode(entranceCodes);
        List<String> surveyVoteVersionsCodes = page.getRecords().stream().map(CustomerVoteStatsPageDTO::getSurveyVoteVersionsCode).filter(Objects::nonNull).collect(Collectors.toList());
        //需要显示分数的调研问卷版本编码
        List<String> isShowScore = getIsShowScoreMap(surveyVoteVersionsCodes);
        return page.convert(e ->{
            CustomerVoteStatsResp resp = CopierCopyUtils.convertTo(e, CustomerVoteStatsResp.class);
            resp.setTerminalName(systemCacheService.getDictNameByCode(e.getTerminalCode()));
            String customerManagerManName = null;
            if (e.getCustomerManagerManName()!=null){
                customerManagerManName = e.getCustomerManagerManName();
                if (e.getCustomerManagerManCode()!=null){
                    customerManagerManName = customerManagerManName+"("+e.getCustomerManagerManCode()+")";
                }
            }
            resp.setCustomerManagerManName(customerManagerManName);

            //关联信息
            if (e.getEntranceCode()!=null && relevanceInfoMap.containsKey(e.getEntranceCode())){
                RelevanceInfo relevanceInfo = relevanceInfoMap.get(e.getEntranceCode());
                if (!ObjectUtils.isEmpty(relevanceInfo)){
                    resp.setRelevanceName(relevanceInfo.getRelevanceName());
                }
            }
            if (MapUtils.isNotEmpty(customerInfoMap)&&customerInfoMap.containsKey(e.getCustomerCode())){
                GetCustomerKeyInfoFeignResp customerKeyInfoFeignResp = customerInfoMap.get(e.getCustomerCode());
                if (customerKeyInfoFeignResp != null){
                    resp.setCustomerName(customerKeyInfoFeignResp.getCustomerName());
                    resp.setMobile(customerKeyInfoFeignResp.getPhone());
                }
            }
            if (MapUtils.isNotEmpty(customerInfoMap)&&customerInfoMap.containsKey(e.getShareCustomerCode())){
                GetCustomerKeyInfoFeignResp customerKeyInfoFeignResp = customerInfoMap.get(e.getShareCustomerCode());
                if (customerKeyInfoFeignResp != null){
                    resp.setShareCustomerName(customerKeyInfoFeignResp.getCustomerName());
                }
            }
            //时间戳转换
            resp.setSubmitTimeString(e.getSubmitTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            //是否显示分数
            if (!isShowScore.contains(e.getSurveyVoteVersionsCode())){
                resp.setTotalScore(null);
            }
            return resp;
        });
    }

    public List<String> getIsShowScoreMap(List<String> surveyVoteVersionsCodes) {
        if (CollectionUtils.isEmpty(surveyVoteVersionsCodes)) {
            return Collections.emptyList();
        }

        List<String> calculateTypes = Arrays.asList(
                TitleConstant.ACCOUNT_TYPE_RIGHT_SINGLE,
                TitleConstant.ACCOUNT_TYPE_RIGHT_MULTIPLE,
                TitleConstant.ACCOUNT_TYPE_WRONG_SINGLE,
                TitleConstant.ACCOUNT_TYPE_WRONG_MULTIPLE
        );

        List<SurveyVoteDtlDO> dtlList = surveyVoteDtlMapper.lambdaQuery()
                .in(SurveyVoteDtlDO::getSurveyVoteVersionsCode, surveyVoteVersionsCodes)
                .in(SurveyVoteDtlDO::getCalculateType, calculateTypes)
                .list();

        if (CollectionUtils.isEmpty(dtlList)){
            return Collections.emptyList();
        }

        return dtlList.stream().map(SurveyVoteDtlDO::getSurveyVoteVersionsCode).distinct().collect(Collectors.toList());
    }

    private Map<String, GetCustomerKeyInfoFeignResp> getCustomerInfo(List<String> allCustomerCodes) {
        Map<String, GetCustomerKeyInfoFeignResp> keyInfoFeignRespMap =new HashMap<>();
        List<GetCustomerKeyInfoFeignResp> data = titleMapper.getCustomerInfo(allCustomerCodes);
        if (CollectionUtils.isNotEmpty(data)){
            keyInfoFeignRespMap = data.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (v1, v2) -> v1));
        }
        return keyInfoFeignRespMap;
    }

    public List<ExportCustomerVoteDataResp> exportCustomerVoteData(CustomerVoteStatsPageReq req) {
        log.info("导出客户投票数据，请求参数：{}", JSON.toJSONString(req));
        req.setPageNum(1L);
        req.setPageSize(Long.MAX_VALUE);
        return customerVoteStatsPage(req).getRecords().stream().map(e -> {
            ExportCustomerVoteDataResp resp = CopierCopyUtils.convertTo(e, ExportCustomerVoteDataResp.class);
            if (e.getTotalScore() != null){
                resp.setTotalScore(new BigDecimal(e.getTotalScore()).setScale(2, RoundingMode.HALF_UP).doubleValue());
            }
            return resp;
        }).collect(Collectors.toList());
    }
    public SurveyVoteDetailResp getSurveyVoteDetail(CodeRequest req) {
        SurveyVoteDO surveyVoteDO = surveyVoteMapper.getByCode(req.getCode());
        if (ObjectUtils.isEmpty(surveyVoteDO)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "调研问卷不存在");
        }
        //调研问卷基础设置信息
        SurveyVoteDetailResp resp = CopierCopyUtils.convertTo(surveyVoteDO, SurveyVoteDetailResp.class);
        // 获取页码信息（包含矩阵、子问题、选项的完整层级结构）
        resp.setSurveyVotePageResps(getSurveyVotePageInfo(req.getCode(), surveyVoteDO.getSurveyVoteVersionsCode(),null));

        //获取身份
        resp.setVoteIdentityCodes(voteService.getIdentity(surveyVoteDO.getSurveyVoteVersionsCode()));

        return resp;
    }

    public String aiTrim(AiTrimReq req) {
        log.info("AI整理，请求参数：{}", JSON.toJSONString(req));
        if (StringUtils.isBlank(req.getSurveyVoteVersionsCode()) || StringUtils.isBlank(req.getTitleVersionsCode())){
            log.info("AI整理，surveyVoteVoteCode:{}或titleVersionsCode:{}为空", req.getSurveyVoteVersionsCode(), req.getTitleVersionsCode());
            return null;
        }
        //获取字数限制
        SurveyVoteDtlDO one = surveyVoteDtlMapper.lambdaQuery()
                .eq(SurveyVoteDtlDO::getSurveyVoteVersionsCode, req.getSurveyVoteVersionsCode())
                .eq(SurveyVoteDtlDO::getTitleVersionsCode, req.getTitleVersionsCode())
                .one();

        int maxLength = 0;
        if (one != null&&one.getLineText()!=null){
            if (TitleConstant.TEXT_LINE_TYPE_SINGLE.equals(one.getLineText())){
                maxLength = 200;
            }
            if (TitleConstant.TEXT_LINE_TYPE_MULTIPLE.equals(one.getLineText())){
                maxLength = 1000;
            }
        }
        if (maxLength == 0){
            log.info("获取字数限制0，需看后台设置");
            return null;
        }
        UploadMaterialInfoReq uploadMaterialInfoReq = new UploadMaterialInfoReq();
        uploadMaterialInfoReq.setMaterialType(TitleConstant.FILE_TYPE_TEXT);
        uploadMaterialInfoReq.setContent(req.getContent());
        uploadMaterialInfoReq.setMaxLength(maxLength);
        return aiTrimFile(Collections.singletonList(uploadMaterialInfoReq),properties.getAiTrimDocKey(),properties.getAiTrimDocAppId());
    }

    public static void main(String[] args) {
        UploadMaterialInfoReq uploadMaterialInfoReq = new UploadMaterialInfoReq();
        uploadMaterialInfoReq.setMaterialType(TitleConstant.FILE_TYPE_TEXT);
        //uploadMaterialInfoReq.setMaterialPath("https://r1-test.youao.com/public/pic/20241031/8b3ba2e6fded42e19b79cfa87e483d01.jpg");
        uploadMaterialInfoReq.setContent("组织架构犹如身体的骨骼\n" +
                "是公司立起来、有效运行的基础和保障!\n" +
                "是让公司实现战略目标的载体!\n" +
                "是公司决策权、管理权的划分体系，\n" +
                "以及各部门、各岗位的分工协作的指南针!\n" +
                "是团队看到明确前途的晋升体系!");
        uploadMaterialInfoReq.setMaxLength(20);
        //文档
        //aiTrimFile(Collections.singletonList(uploadMaterialInfoReq),"openapi-mjk3QDSdF1ZeyJFdZ3ngi7H3qbtWbDelgdE0BdYOqvRMGMyOFDRPEgdHhcwBKe","6a2b9e1a04198f67f30b1fde");
        //解析
        //aiTrimFile(Collections.singletonList(uploadMaterialInfoReq),"openapi-fRnutXylPI7pnh4oGaAv6z0mvnQpMFVOlBRVkIQJtrZJnMDd2NA3lnQfg","6a2b9ecc04198f67f30b2377");

    }

    public GetSurveyVotePosterUrlResp getSurveyVotePosterUrl(GetSurveyVotePosterUrlReq req) {
        GetSurveyVotePosterUrlResp resp = new GetSurveyVotePosterUrlResp();
        SurveyVoteVersionsDO surveyVoteVersionsDO = surveyVoteVersionsMapper.lambdaQuery()
                .select(SurveyVoteVersionsDO::getPosterUrl)
                .eq(SurveyVoteVersionsDO::getCode, req.getSurveyVoteVersionsCode())
                .one();
        resp.setPosterUrl(surveyVoteVersionsDO!=null?surveyVoteVersionsDO.getPosterUrl():properties.getPosterDefaultUrl());
        return resp;
    }

    public Boolean deleteCustomerSurveyVote(CodeRequest req, Long userId) {
        return surveyVoteCustomerMapper.lambdaUpdate()
                .set(SurveyVoteCustomerDO::getUpdateBy,userId)
                .set(SurveyVoteCustomerDO::getDeleted,1)
                .eq(SurveyVoteCustomerDO::getCode, req.getCode())
                .update();
    }

    public SurveyVoteShareInfoResp surveyVoteShareInfo(CodeRequest req) {
        return CopierCopyUtils.convertTo(surveyVoteVersionsMapper.getByCode(req.getCode()), SurveyVoteShareInfoResp.class);
    }
}
