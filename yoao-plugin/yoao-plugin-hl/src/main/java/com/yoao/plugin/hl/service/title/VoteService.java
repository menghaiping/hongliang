package com.yoao.plugin.hl.service.title;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.common.CodeGenerator;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.exception.ErrorCodeEnum;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.constant.TitleConstant;
import com.yoao.plugin.hl.dto.title.dto.*;
import com.yoao.plugin.hl.dto.title.req.*;
import com.yoao.plugin.hl.entity.title.*;
import com.yoao.plugin.hl.config.TitleProperties;
import com.yoao.plugin.hl.mapper.title.*;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.vo.title.*;
import com.yoao.boot.cache.RedisCacheService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-01-24 11:16
 **/
@Service
@Slf4j
public class VoteService {
    @Autowired
    private VoteMapper voteMapper;
    @Autowired
    private VoteVersionsMapper voteVersionsMapper;
    @Autowired
    private TitleOptionMapper titleOptionMapper;
    @Autowired
    @Qualifier("taskExecutor")
    private Executor taskExecutor;
    @Autowired
    private TitleTagMapper titleTagMapper;
    @Autowired
    private PaperDtlMapper paperDtlMapper;
    @Autowired
    private PaperCustomerMapper paperCustomerMapper;
    @Autowired
    private PaperCustomerAnswerMapper paperCustomerAnswerMapper;
    @Autowired
    private TitleCustomerAnswerMapper titleCustomerAnswerMapper;
    @Autowired
    @Lazy
    private PaperService paperService;
    @Autowired
    private TitleMapper titleMapper;
    @Autowired
    private TitleVersionsMapper titleVersionsMapper;
    @Autowired
    private VoteIdentityMapper voteIdentityMapper;
    @Autowired
    private VoteRelevanceMapper voteRelevanceMapper;
    @Autowired
    private TitleBannerMapper titleBannerMapper;
    @Autowired
    private RedisCacheService redisCacheService;
    @Autowired
    private SystemCacheService systemCacheService;
    @Autowired
    private VoteService voteService;
    @Autowired
    private TitleProperties properties;

    public Boolean addVote(AddVoteReq req,Long userId) {
        //添加问卷
        VoteDO voteDO = CopierCopyUtils.convertTo(req, VoteDO.class);
        voteDO.setStartingTime(DateUtil.timestampToLocalDateTime(req.getStartingTime()));
        voteDO.setDeadline(DateUtil.timestampToLocalDateTime(req.getDeadline()));
        voteDO.setCode(CodeGenerator.TITLE_BANK_VOTE_CODE.getCode());
        voteDO.setCreateTime(LocalDateTime.now());
        voteDO.setIsConfigurationTime(CommonConstant.NO);
        voteDO.setCreateBy(userId);
        //新增问卷版本
        VoteVersionsDO voteVersionsDO = CopierCopyUtils.convertTo(req, VoteVersionsDO.class);
        voteVersionsDO.setStartingTime(DateUtil.timestampToLocalDateTime(req.getStartingTime()));
        voteVersionsDO.setDeadline(DateUtil.timestampToLocalDateTime(req.getDeadline()));
        voteVersionsDO.setCode(CodeGenerator.TITLE_BANK_VOTE_VERSIONS_CODE.getCode());
        voteVersionsDO.setVoteCode(voteDO.getCode());
        voteVersionsDO.setCreateTime(LocalDateTime.now());
        voteVersionsDO.setIsConfigurationTime(CommonConstant.NO);
        voteVersionsDO.setCreateBy(userId);
        voteVersionsMapper.save(voteVersionsDO);
        voteDO.setVoteVersionsCode(voteVersionsDO.getCode());
        voteMapper.save(voteDO);
        //新建问题
        newCreateQuestion(req.getVoteScoreInfos(), userId);

        //异步新增问卷信息、标签、关联选选项
        CompletableFuture.runAsync(()->syncAddVoteInfoAndTags(req.getVoteScoreInfos(), req.getVoteIdentityCodes(),voteDO.getCode(),
                voteVersionsDO.getCode(), userId),taskExecutor);
        return Boolean.TRUE;
    }

    private void relevanceOption(List<VoteScoreInfo> voteScoreInfos, Long userId, String voteCode, String voteVersionsCode) {
        if (CollectionUtils.isNotEmpty(voteScoreInfos)) {
            Map<Integer, VoteScoreInfo> integerVoteScoreInfoMap = voteScoreInfos.stream()
                    .collect(Collectors.toMap(VoteScoreInfo::getSort, v->v,(v1,v2)->v1));
            List<VoteRelevanceDO> voteRelevanceDOS = voteScoreInfos.stream()
                    .filter(e->CollectionUtils.isNotEmpty(e.getOptions()))
                    .flatMap(e -> e.getOptions().stream().filter(f -> f.getRelevanceSort() != null || f.getIsEnd() != null)
                            .map(o -> {
                                VoteRelevanceDO voteRelevanceDO = new VoteRelevanceDO();
                                voteRelevanceDO.setCode(CodeGenerator.TITLE_BANK_VOTE_OPTION_RELEVANCE_CODE.getCode());
                                voteRelevanceDO.setCreateBy(userId);
                                voteRelevanceDO.setCreateTime(LocalDateTime.now());
                                voteRelevanceDO.setTitleCode(e.getTitleCode());
                                voteRelevanceDO.setTitleVersionsCode(e.getTitleVersionsCode());
                                voteRelevanceDO.setPaperCode(voteCode);
                                voteRelevanceDO.setPaperVersionsCode(voteVersionsCode);
                                voteRelevanceDO.setOptionCode(o.getOptionCode());
                                voteRelevanceDO.setIsEnd(o.getIsEnd());
                                VoteScoreInfo voteScoreInfo = integerVoteScoreInfoMap.get(o.getRelevanceSort());
                                if (!ObjectUtils.isEmpty(voteScoreInfo)) {
                                    voteRelevanceDO.setRelevanceTitleCode(voteScoreInfo.getTitleCode());
                                }
                                return voteRelevanceDO;
                            }))
                    .collect(Collectors.toList());

            voteRelevanceMapper.insertBatchSomeColumn(voteRelevanceDOS);
        }
    }

    private void newCreateQuestion(List<VoteScoreInfo> voteScoreInfos,Long userId) {
        if(CollectionUtils.isNotEmpty(voteScoreInfos)){
            //题型‘问题’题目编码
            Map<String, TitleDO> titleDOMap =new HashMap<>();
            Map<String, TitleVersionsDO> titleVersionsDOMap =new HashMap<>();
            List<String> questionTitleCodes = voteScoreInfos.stream()
                    .filter(f -> !ObjectUtils.isEmpty(f.getTitleCode()) && TitleConstant.TITLE_TYPE_QUESTION.equals(f.getTitleType()))
                    .map(VoteScoreInfo::getTitleCode).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(questionTitleCodes)){
                titleDOMap = titleMapper.lambdaQuery().in(TitleDO::getCode, questionTitleCodes).list()
                        .stream().filter(Objects::nonNull).collect(Collectors.toMap(TitleDO::getCode, v -> v, (v1, v2) -> v1));
            }
            //题型‘问题’题目版本编码
            List<String> questionVersionsTitleCodes = voteScoreInfos.stream()
                    .filter(f -> !ObjectUtils.isEmpty(f.getTitleCode()) && TitleConstant.TITLE_TYPE_QUESTION.equals(f.getTitleType()))
                    .map(VoteScoreInfo::getTitleVersionsCode).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(questionVersionsTitleCodes)){
                titleVersionsDOMap = titleVersionsMapper.lambdaQuery().in(TitleVersionsDO::getCode, questionVersionsTitleCodes).list()
                        .stream().filter(Objects::nonNull).collect(Collectors.toMap(TitleVersionsDO::getCode, v -> v, (v1, v2) -> v1));
            }
            List<TitleDO> titleList = new LinkedList<>();
            List<TitleVersionsDO> titleVersionsList = new LinkedList<>();
            List<TitleDO> updateTitleList = new LinkedList<>();
            List<TitleVersionsDO> updateTitleVersionsList = new LinkedList<>();
            Map<String, TitleDO> finalTitleDOMap = titleDOMap;
            Map<String, TitleVersionsDO> finalTitleVersionsDOMap = titleVersionsDOMap;
            voteScoreInfos.forEach(e->{
                if (MapUtils.isNotEmpty(finalTitleDOMap)&& finalTitleDOMap.containsKey(e.getTitleCode())){
                    //修改题型‘问题’题干
                    TitleDO titleDO = CopierCopyUtils.convertTo(finalTitleDOMap.get(e.getTitleCode()), TitleDO.class);
                    titleDO.setTitleStemName(e.getTitleStemInfo().getName());
                    updateTitleList.add(titleDO);
                }
                if (MapUtils.isNotEmpty(finalTitleVersionsDOMap)&& finalTitleVersionsDOMap.containsKey(e.getTitleVersionsCode())){
                    //修改题型‘问题’题干
                    TitleVersionsDO titleVersionsDO = CopierCopyUtils.convertTo(finalTitleVersionsDOMap.get(e.getTitleVersionsCode()), TitleVersionsDO.class);
                    titleVersionsDO.setTitleStemName(e.getTitleStemInfo().getName());
                    updateTitleVersionsList.add(titleVersionsDO);
                }
                if (ObjectUtils.isEmpty(e.getTitleCode())){
                    TitleDO titleDO = new TitleDO();
                    titleDO.setTitleStemName(e.getTitleStemInfo().getName());
                    titleDO.setCreateTime(LocalDateTime.now());
                    titleDO.setCreateBy(userId);
                    titleDO.setTitleType(TitleConstant.TITLE_TYPE_QUESTION);
                    titleDO.setCode(CodeGenerator.TITLE_BANK_TITLE_CODE.getShortCode()+DateUtil.localDateTimeToTimestamp(LocalDateTime.now()));

                    TitleVersionsDO titleVersionsDO = new TitleVersionsDO();
                    titleVersionsDO.setTitleCode(titleDO.getCode());
                    titleVersionsDO.setTitleStemName(e.getTitleStemInfo().getName());
                    titleVersionsDO.setCreateTime(LocalDateTime.now());
                    titleVersionsDO.setCreateBy(userId);
                    titleVersionsDO.setTitleType(TitleConstant.TITLE_TYPE_QUESTION);
                    titleVersionsDO.setCode(CodeGenerator.TITLE_BANK_TITLE_VERSION_CODE.getCode());
                    titleDO.setTitleVersionsCode(titleVersionsDO.getCode());

                    titleList.add(titleDO);
                    titleVersionsList.add(titleVersionsDO);

                    e.setTitleCode(titleDO.getCode());
                    e.setTitleVersionsCode(titleVersionsDO.getCode());
                }
            });
            if (CollectionUtils.isNotEmpty(titleList)) {
                titleMapper.insertBatchSomeColumn(titleList);
            }
            if (CollectionUtils.isNotEmpty(titleVersionsList)) {
                titleVersionsMapper.insertBatchSomeColumn(titleVersionsList);
            }
            if (CollectionUtils.isNotEmpty(updateTitleList)) {
                titleMapper.updateBatchById(updateTitleList);
            }
            if (CollectionUtils.isNotEmpty(updateTitleVersionsList)) {
                titleVersionsMapper.updateBatchById(updateTitleVersionsList);
            }
        }
    }

    private void syncAddVoteInfoAndTags(List<VoteScoreInfo> voteScoreInfos, List<String> voteIdentityCodes,
                                        String voteCode, String voteVersionsCode, Long userId) {
        //问卷详情
        addVoteInfo(voteScoreInfos,voteCode,voteVersionsCode, userId);
        //身份
        addVoteIdentity(voteIdentityCodes,voteCode,voteVersionsCode, userId);
        //关联选选项
        relevanceOption(voteScoreInfos, userId,voteCode,voteVersionsCode);
    }

    private void addVoteInfo(List<VoteScoreInfo> voteScoreInfo, String voteCode, String voteVersionsCode, Long userId) {
        if (CollectionUtils.isNotEmpty(voteScoreInfo)) {
            List<PaperDtlDO> paperDtlDOS = voteScoreInfo.stream().map(e -> {
                PaperDtlDO paperDtlDO = new PaperDtlDO();
                paperDtlDO.setCode(CodeGenerator.TITLE_BANK_PAPER_DTL_CODE.getCode());
                paperDtlDO.setCreateTime(LocalDateTime.now());
                paperDtlDO.setCreateBy(userId);
                paperDtlDO.setPaperCode(voteCode);
                paperDtlDO.setTitleCode(e.getTitleCode());
                paperDtlDO.setTitleVersionsCode(e.getTitleVersionsCode());
                paperDtlDO.setVoteOptionNum(e.getVoteOptionNum());
                paperDtlDO.setSort(e.getSort());
                paperDtlDO.setPaperVersionsCode(voteVersionsCode);
                return paperDtlDO;
            }).collect(Collectors.toList());
            paperDtlMapper.insertBatchSomeColumn(paperDtlDOS);
        }
    }

    public void addVoteIdentity(List<String> voteIdentityCodes, String voteCode, String voteVersionsCode, Long userId) {
        if (CollectionUtils.isNotEmpty(voteIdentityCodes)) {
            List<VoteIdentityDO> voteIdentityDOS = voteIdentityCodes.stream().map(e -> {
                VoteIdentityDO voteIdentityDO = new VoteIdentityDO();
                voteIdentityDO.setCode(CodeGenerator.TITLE_BANK_VOTE_IDENTITY_CODE.getCode());
                voteIdentityDO.setCreateTime(LocalDateTime.now());
                voteIdentityDO.setCreateBy(userId);
                voteIdentityDO.setVoteCode(voteCode);
                voteIdentityDO.setIdentityCode(e);
                voteIdentityDO.setVoteVersionsCode(voteVersionsCode);
                return voteIdentityDO;
            }).collect(Collectors.toList());
            voteIdentityMapper.insertBatchSomeColumn(voteIdentityDOS);
        }
    }

    public Boolean updateVote(UpdateVoteReq req, Long userId) {
        //新增版本
        VoteVersionsDO voteVersionsDO = CopierCopyUtils.convertTo(req, VoteVersionsDO.class);
        voteVersionsDO.setStartingTime(DateUtil.timestampToLocalDateTime(req.getStartingTime()));
        voteVersionsDO.setDeadline(DateUtil.timestampToLocalDateTime(req.getDeadline()));
        voteVersionsDO.setCode(CodeGenerator.TITLE_BANK_VOTE_VERSIONS_CODE.getCode());
        voteVersionsDO.setVoteCode(req.getVoteCode());
        voteVersionsDO.setCreateTime(LocalDateTime.now());
        voteVersionsDO.setIsConfigurationTime(CommonConstant.NO);
        voteVersionsDO.setCreateBy(userId);
        voteVersionsMapper.save(voteVersionsDO);

        //新建问题
        newCreateQuestion(req.getVoteScoreInfos(), userId);

        //异步处理问卷信息和标签
        CompletableFuture.runAsync(()->
                syncAddVoteInfoAndTags(req.getVoteScoreInfos(), req.getVoteIdentityCodes(),req.getVoteCode(),voteVersionsDO.getCode(), userId),taskExecutor);
        //异步处理问卷号
        CompletableFuture.runAsync(()->
                syncActionVoteUpdate(req,voteVersionsDO.getCode(),userId),taskExecutor);
        return Boolean.TRUE;

    }

    private void syncActionVoteUpdate(UpdateVoteReq req, String voteVersionsCode,Long userId) {
        VoteDO voteDO = voteMapper.lambdaQuery().eq(VoteDO::getCode, req.getVoteCode()).one();
        if (ObjectUtils.isEmpty(voteDO)){
            return;
        }
        //校验课中作业是否有关联的次试卷，如果关联了更新最新的试卷、问卷版本
        paperService.checkTestRelevance(voteDO.getVoteVersionsCode(),voteVersionsCode);
        //修改问卷
        voteMapper.lambdaUpdate()
                .set(VoteDO::getUpdateBy, userId)
                .set(VoteDO::getUpdateTime, LocalDateTime.now())
                .set(VoteDO::getVoteName, req.getVoteName())
                .set(VoteDO::getVoteVersionsCode, voteVersionsCode)
                .set(VoteDO::getStatus, req.getStatus())
                .set(VoteDO::getIsAgainVote, req.getIsAgainVote())
                .set(VoteDO::getTitleShow, req.getTitleShow())
                .set(VoteDO::getVoteResult, req.getVoteResult())
                .set(VoteDO::getIsConfigurationTime, CommonConstant.NO)
                .set(VoteDO::getStartingTime, DateUtil.timestampSecondToLocalDateTime(req.getStartingTime()))
                .set(VoteDO::getDeadline, DateUtil.timestampSecondToLocalDateTime(req.getDeadline()))
                .set(VoteDO::getIsConfigurationUserIdentity, req.getIsConfigurationUserIdentity())
                .set(VoteDO::getPosterUrl, req.getPosterUrl())
                .set(VoteDO::getIsSkip, req.getIsSkip())
                .eq(VoteDO::getCode, req.getVoteCode()).update();
    }

    public IPage<VotePageResp> votePage(VotePageReq req) {
        //时间戳转换
        req.setGmtModifiedBegin(DateUtil.timestampToLocalDateTime(req.getGmtModifiedBeginLong()));
        req.setGmtModifiedEnd(DateUtil.timestampToLocalDateTime(req.getGmtModifiedEndLong()));
        req.setGmtCreateBegin(DateUtil.timestampToLocalDateTime(req.getGmtCreateBeginLong()));
        req.setGmtCreateEnd(DateUtil.timestampToLocalDateTime(req.getGmtCreateEndLong()));

        IPage<VotePageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(VotePageResp.class, "v.create_time");
        if (!StringUtils.isEmpty(req.getStatus())) {
            List<String> statusList = Arrays.asList(req.getStatus().split(GlobalConstant.Symbol.COMMA));
            if (CollectionUtils.isNotEmpty(statusList)){
                params.put("statusList",statusList);
            }
        }
        page=voteMapper.votePage(page,params);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }
        return page.convert(o -> {
            VotePageResp resp = CopierCopyUtils.convertTo(o, VotePageResp.class);
            resp.setStatusName(systemCacheService.getDictNameByCode(o.getStatus()));
            return resp;
        });
    }

    public VoteDetailResp voteDetail(VoteDetailReq req) {
        //从缓存中获取问卷详情
        String voteDetailJsonStr = redisCacheService.getKey(TitleConstant.TITLE_CACHE_VOTE_DTL +req.getVoteVersionsCode(),String.class);
        if (StringUtils.isNotBlank(voteDetailJsonStr)){
            return JSON.parseObject(voteDetailJsonStr,VoteDetailResp.class);
        }
        VoteVersionsDO voteVersionsDO = voteVersionsMapper.lambdaQuery()
                .eq(VoteVersionsDO::getVoteCode, req.getVoteCode())
                .eq(VoteVersionsDO::getCode, req.getVoteVersionsCode()).one();
        if (ObjectUtils.isEmpty(voteVersionsDO)){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该问卷存在");
        }
        VoteDetailResp resp = CopierCopyUtils.convertTo(voteVersionsDO, VoteDetailResp.class);
        resp.setVoteVersionsCode(req.getVoteVersionsCode());
        resp.setStatusName(systemCacheService.getDictNameByCode(voteVersionsDO.getStatus()));
        List<PaperDtlDO> paperDtlDOS = paperDtlMapper.lambdaQuery()
                .eq(PaperDtlDO::getPaperCode, req.getVoteCode())
                .eq(PaperDtlDO::getPaperVersionsCode, req.getVoteVersionsCode()).list();
        //获取被关联选项信息
        Map<String,List<ByRelevanceOptionInfoResp>> byRelevanceOptionInfoRespListMap = getByRelevanceOptionInfoRespList(resp.getVoteVersionsCode());
        if (CollectionUtils.isNotEmpty(paperDtlDOS)){
            List<String> titleVersionsCode = paperDtlDOS.stream().filter(Objects::nonNull).map(PaperDtlDO::getTitleVersionsCode).collect(Collectors.toList());
            Map<String, GetTitleInfoResp> titleInfoMap = getVoteTitleInfo(titleVersionsCode, req.getVoteVersionsCode());
            resp.setVoteInfos(paperDtlDOS.stream().map(e->{
                VoteScoreInfo voteScoreInfo = new VoteScoreInfo();
                GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(e.getTitleCode());
                if (!ObjectUtils.isEmpty(getTitleInfoResp)){
                    CopierCopyUtils.convertTo(getTitleInfoResp, voteScoreInfo);
                }
                voteScoreInfo.setSort(e.getSort());
                voteScoreInfo.setVoteOptionNum(e.getVoteOptionNum());
                if (byRelevanceOptionInfoRespListMap.containsKey(e.getTitleCode())){
                    voteScoreInfo.setByRelevanceOptionInfoRespList(byRelevanceOptionInfoRespListMap.get(e.getTitleCode()));
                }
                return voteScoreInfo;
            }).sorted(Comparator.comparingInt(VoteScoreInfo::getSort)).collect(Collectors.toList()));
        }
        //获取身份
        resp.setVoteIdentityInfos(getIdentity(voteVersionsDO.getCode()));

        //将问卷详情放到缓存（一天时间）
        redisCacheService.setKey(TitleConstant.TITLE_CACHE_VOTE_DTL +req.getVoteVersionsCode(),JSON.toJSONString(resp),60*60*24,String.class);
        return resp;
    }

    private Map<String, List<ByRelevanceOptionInfoResp>> getByRelevanceOptionInfoRespList(String voteVersionsCode) {
        List<VoteRelevanceDO> relevanceDOS = voteRelevanceMapper.lambdaQuery().eq(VoteRelevanceDO::getPaperVersionsCode, voteVersionsCode).list();
        if (CollectionUtils.isEmpty(relevanceDOS)){
            return new HashMap<>();
        }
        return relevanceDOS.stream().filter(f->f.getRelevanceTitleCode()!=null)
                .map(e -> CopierCopyUtils.convertTo(e, ByRelevanceOptionInfoResp.class))
                .collect(Collectors.groupingBy(ByRelevanceOptionInfoResp::getRelevanceTitleCode));
    }

    public List<IdentityInfo> getIdentity(String voteVersionsCode) {
        //List<VoteIdentityDO> voteIdentityDOS = voteIdentityMapper.lambdaQuery().eq(VoteIdentityDO::getVoteVersionsCode, voteVersionsCode).list();
        //if (CollectionUtils.isNotEmpty(voteIdentityDOS)){
        //    List<String> identityCodes = voteIdentityDOS.stream().map(VoteIdentityDO::getIdentityCode).collect(Collectors.toList());
        //    Map<String, String> identityMap = businessIdentityFeignApi.getBusinessIdentityName(new GetBusinessIdentityNameReq(identityCodes))
        //            .getResultNotNull("查询身份失败-getAllBusinessIdentityName")
        //            .stream()
        //            .collect(Collectors.toMap(ListBusinessIdentityDtlResp::getCode, ListBusinessIdentityDtlResp::getName, (k, v) -> k));
        //
        //    return voteIdentityDOS.stream().map(e->{
        //        IdentityInfo identityInfo = new IdentityInfo();
        //        identityInfo.setIdentityCode(e.getIdentityCode());
        //        String identityName = identityMap.get(e.getIdentityCode());
        //        if (!ObjectUtils.isEmpty(identityName)){
        //            identityInfo.setIdentityName(identityName);
        //        }
        //        return identityInfo;
        //    }).collect(Collectors.toList());
        //}
        return Collections.emptyList();
    }

    public BeginVoteResp beginVote(BeginVoteReq req) {
        BeginVoteResp resp = new BeginVoteResp();
        //校验客户身份
        Boolean identity = checkCustomerIdentity(req.getCustomerCode(), req.getVoteVersionsCode());
        resp.setIsHaveIdentity(identity?CommonConstant.YES:CommonConstant.NO);

        VoteVersionsDO voteVersionsDO = voteVersionsMapper.lambdaQuery()
                .eq(VoteVersionsDO::getCode, req.getVoteVersionsCode()).one();
        if (ObjectUtils.isEmpty(voteVersionsDO)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该问卷不存在");
        }
        //校验是否可答
        checkCustomerIsCanAnswerVote(req,voteVersionsDO,resp);

        VoteDetailReq voteDetailReq = new VoteDetailReq();
        voteDetailReq.setVoteCode(voteVersionsDO.getVoteCode());
        voteDetailReq.setVoteVersionsCode(resp.getVoteVersionsCode());
        CopierCopyUtils.convertTo(voteDetail(voteDetailReq),resp);
        return resp;
    }
    public Boolean checkCustomerIdentity(String customerCode,String voteVersionsCode) {
        //此版本问卷设置的身份
        //List<String> voteIdentityCodes = voteIdentityMapper.lambdaQuery().eq(VoteIdentityDO::getVoteVersionsCode, voteVersionsCode)
        //        .list()
        //        .stream()
        //        .filter(Objects::nonNull)
        //        .map(VoteIdentityDO::getIdentityCode)
        //        .collect(Collectors.toList());
        //if (CollectionUtils.isEmpty(voteIdentityCodes)){
        //    return Boolean.TRUE;
        //}
        //List<GetCustomerIdentityCodesResp> result = customerIdentityFeignApi.getCustomerIdentity(new CodesEntity(customerCode)).result();
        //if(org.apache.commons.collections4.CollectionUtils.isEmpty(result)){
        //    return Boolean.FALSE;
        //}
        ////获得该客户的所有身份
        //Set<String> customerIdentityCodes = result.stream()
        //        .filter(filter -> !ObjectUtils.isEmpty(filter) && org.apache.commons.collections4.CollectionUtils.isNotEmpty(filter.getBusinessIdentityCodeList()))
        //        .flatMap(item -> item.getBusinessIdentityCodeList().stream())
        //        .collect(Collectors.toSet());
        ////满足其中一个身份即可
        //return voteIdentityCodes.stream().anyMatch(customerIdentityCodes::contains);
        return Boolean.TRUE;

    }

    private void checkCustomerIsCanAnswerVote(BeginVoteReq req, VoteVersionsDO voteVersionsDO, BeginVoteResp resp) {
        //根据版本编码获取问卷信息
        VoteDO voteDO = voteMapper.lambdaQuery().eq(VoteDO::getCode, voteVersionsDO.getVoteCode()).one();
        if (ObjectUtils.isEmpty(voteDO)){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该问卷不存在");
        }
        resp.setVoteVersionsCode(voteDO.getVoteVersionsCode());//取问卷最新版本编码
        resp.setIsCollecting(getVoteStatus(voteDO));
        LambdaQueryWrapper<PaperCustomerDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaperCustomerDO::getCustomerCode, req.getCustomerCode());
        queryWrapper.eq(PaperCustomerDO::getPaperCode, voteVersionsDO.getVoteCode());
        if (req.getEntranceSource()!=null&&!TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO.equals(req.getEntranceSource())){
            queryWrapper.eq(PaperCustomerDO::getEntranceSource, req.getEntranceSource());
            queryWrapper.eq(PaperCustomerDO::getEntranceCode, req.getEntranceCode());
        }else {
            //不关联
            queryWrapper.eq(PaperCustomerDO::getEntranceSource,TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO);
        }
        queryWrapper.orderByDesc(PaperCustomerDO::getCreateTime);
        PaperCustomerDO customerDO = paperCustomerMapper.getOne(queryWrapper);
        if (!ObjectUtils.isEmpty(customerDO)){
            resp.setPaperCustomerCode(customerDO.getCode());
            resp.setIsAnswered(CommonConstant.YES);
        }else {
            resp.setIsAnswered(CommonConstant.NO);
        }
    }


    private String getVoteStatus(VoteDO voteDO) {
        if (TitleConstant.PAPER_STATUS_RELEASE_COLLECTING.equals(voteDO.getStatus())
                || TitleConstant.PAPER_STATUS_RELEASE.equals(voteDO.getStatus())) {
            // 配置了时间限制
            if (CommonConstant.YES.equals(voteDO.getIsConfigurationTime())) {
                boolean b = voteDO.getStartingTime().isBefore(LocalDateTime.now())
                        && voteDO.getDeadline().isAfter(LocalDateTime.now());
                //在时间内返回‘是’，否则‘否’
                return b? CommonConstant.YES:CommonConstant.NO;
            } else {
                // 未配置时间限制
                return CommonConstant.YES;
            }
        }
        // 不满足状态条件时
        return CommonConstant.NO;
    }
    /**
     * 批量获取题目（问卷题目）详情
     *
     * */
    public Map<String, GetTitleInfoResp> getVoteTitleInfo(List<String> titleVersionsCodes,String voteVersionsCode) {
        List<TitleVersionsDO> titleVersionsDOS = titleVersionsMapper.lambdaQuery().in(TitleVersionsDO::getCode, titleVersionsCodes).list();
        if (CollectionUtils.isEmpty(titleVersionsDOS)) {
            return new HashMap<>();
        }
        List<String> titleCodes = titleVersionsDOS.stream().map(TitleVersionsDO::getTitleCode).collect(Collectors.toList());
        //素材
        Map<String, List<TitleBannerDO>> titleBannerDOMap =
                CompletableFuture.supplyAsync(()->paperService.syncGetTitleBanner(titleCodes, titleVersionsCodes),taskExecutor).join();
        //选项
        Map<String, List<TitleOptionDO>> titleOptionDOMap =
                CompletableFuture.supplyAsync(()->paperService.syncGetTitleOptions(titleCodes, titleVersionsCodes),taskExecutor).join();

        //选项关联题目
        Map<String, VoteRelevanceDO> optionsRelevanceMap =
                CompletableFuture.supplyAsync(()->syncGetOptionsRelevance(titleCodes, titleVersionsCodes,voteVersionsCode),taskExecutor).join();

        return titleVersionsDOS.stream().map(titleVersionsDo -> {
            GetTitleInfoResp resp = CopierCopyUtils.convertTo(titleVersionsDo, GetTitleInfoResp.class);
            resp.setTitleVersionsCode(titleVersionsDo.getCode());
            TitleStemAndAnalysisInfo titleStemInfo = new TitleStemAndAnalysisInfo();
            titleStemInfo.setName(titleVersionsDo.getTitleStemName());

            List<TitleBannerDO> titleBannerDOS = titleBannerDOMap.get(titleVersionsDo.getTitleCode());
            titleStemInfo.setMaterials(paperService.getMaterialInfo(titleBannerDOS, TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_STEM, titleVersionsDo.getTitleCode()));
            resp.setTitleStemInfo(titleStemInfo);
            resp.setOptions(titleOptionDOMap.getOrDefault(titleVersionsDo.getTitleCode(), Collections.emptyList())
                    .stream()
                    .map(optionDO -> {
                        OptionsInfo optionsInfo = new OptionsInfo();
                        optionsInfo.setName(optionDO.getOption());
                        optionsInfo.setOptionCode(optionDO.getCode());
                        optionsInfo.setOptionSort(optionDO.getSort());
                        optionsInfo.setMaterials(paperService.getMaterialInfo(titleBannerDOS, TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_OPTION, optionDO.getCode()));
                        VoteRelevanceDO voteRelevanceDO = optionsRelevanceMap.get(optionDO.getCode());
                        if (!ObjectUtils.isEmpty(voteRelevanceDO)){
                            optionsInfo.setIsEnd(voteRelevanceDO.getIsEnd());
                            optionsInfo.setRelevanceTitleCode(voteRelevanceDO.getRelevanceTitleCode());
                        }
                        return optionsInfo;
                    }).sorted(Comparator.comparing(OptionsInfo::getOptionSort, Comparator.nullsLast(Comparator.naturalOrder())))
                    .collect(Collectors.toList()));
            return resp;
        }).collect(Collectors.toMap(GetTitleInfoResp::getTitleCode,v->v,(v1,v2)->v1));
    }

    private Map<String, VoteRelevanceDO> syncGetOptionsRelevance(List<String> titleCodes, List<String> titleVersionsCodes,String voteVersionsCode) {
        List<VoteRelevanceDO> voteRelevanceDOS = voteRelevanceMapper.lambdaQuery()
                .in(VoteRelevanceDO::getTitleCode, titleCodes)
                .in(VoteRelevanceDO::getTitleVersionsCode, titleVersionsCodes)
                .eq(VoteRelevanceDO::getPaperVersionsCode,voteVersionsCode)
                .list();
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(voteRelevanceDOS)){
            return voteRelevanceDOS.stream().filter(Objects::nonNull)
                    .collect(Collectors.toMap(VoteRelevanceDO::getOptionCode, v->v,(k1, k2)->k1));
        }
        return new HashMap<>();
    }

    private PaperCustomerDO asyncActionDatabase(SubmitVoteResultReq req,  String terminal,Long userId){
        //校验是否已经答过此问卷，如果答过将数据删除
        LambdaQueryWrapper<PaperCustomerDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaperCustomerDO::getCustomerCode, req.getCustomerCode());
        queryWrapper.eq(PaperCustomerDO::getPaperCode, req.getVoteCode());
        queryWrapper.eq(PaperCustomerDO::getPaperVersionsCode, req.getVoteVersionsCode());
        queryWrapper.eq(PaperCustomerDO::getEntranceSource, req.getEntranceSource()!=null?req.getEntranceSource():TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO);
        if (req.getEntranceCode()!=null){
            queryWrapper.eq(PaperCustomerDO::getEntranceCode, req.getEntranceCode());
        }
        PaperCustomerDO customerDO = paperCustomerMapper.getOne(queryWrapper);
        if (!ObjectUtils.isEmpty(customerDO)) {
            LambdaQueryWrapper<PaperCustomerDO> paperCustomerDOLambdaQueryWrapper = new LambdaQueryWrapper<>();
            paperCustomerDOLambdaQueryWrapper.eq(PaperCustomerDO::getCode, customerDO.getCode());
            paperCustomerMapper.remove(paperCustomerDOLambdaQueryWrapper, userId);
        }
        //创建客户问卷
        PaperCustomerDO addPaperCustomerDO = new PaperCustomerDO();
        addPaperCustomerDO.setCode(CodeGenerator.TITLE_BANK_PAPER_CUSTOMER_CODE.getCode());
        addPaperCustomerDO.setPaperCode(req.getVoteCode());
        addPaperCustomerDO.setCreateTime(LocalDateTime.now());
        addPaperCustomerDO.setCreateBy(userId);
        addPaperCustomerDO.setSource(terminal);
        addPaperCustomerDO.setCustomerCode(req.getCustomerCode());
        addPaperCustomerDO.setPaperVersionsCode(req.getVoteVersionsCode());
        addPaperCustomerDO.setCustomerUserId(userId);
        addPaperCustomerDO.setEntranceCode(req.getEntranceCode());
        addPaperCustomerDO.setEntranceSource(req.getEntranceSource()!=null? req.getEntranceSource():TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO);
        addPaperCustomerDO.setSubmitTime(LocalDateTime.now());
        addPaperCustomerDO.setUseTime(req.getUseTime());
        addPaperCustomerDO.setShareCustomerCode(req.getShareCustomerCode());
        addPaperCustomerDO.setShareCustomerUserId(req.getShareCustomerUserId());
        paperCustomerMapper.save(addPaperCustomerDO);

        return addPaperCustomerDO;
    }

    public SubmitVoteResultResp submitVote(SubmitVoteResultReq req, Long userId){
        SubmitVoteResultResp resp = new SubmitVoteResultResp();
        //处理数据
        PaperCustomerDO paperCustomerDO = asyncActionDatabase(req, req.getTerminalCode(),userId);
        //插入客户选项
        if (!ObjectUtils.isEmpty(paperCustomerDO)) {
            resp.setPaperCustomerCode(paperCustomerDO.getCode());
            //处理客户投票数据
            syncActionVoteData(req,paperCustomerDO.getCode(),userId);
        }
        return resp;
    }

    private void syncActionVoteData(SubmitVoteResultReq req, String paperCustomerCode,Long userId) {
        //清除原有作答数据
        LambdaQueryWrapper<TitleCustomerAnswerDO> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(TitleCustomerAnswerDO::getPaperCustomerCode, paperCustomerCode);
        titleCustomerAnswerMapper.remove(lambdaQueryWrapper, userId);
        //插入新作答数据
        List<TitleCustomerAnswerDO> titleCustomerAnswerDOS = new ArrayList<>();
        req.getCustomerOptionsInfos().forEach(e -> {
            if (CollectionUtils.isNotEmpty(e.getCustomerOptions())) {//"投票题"类型
                e.getCustomerOptions().forEach(o -> {
                    assembleData(titleCustomerAnswerDOS,req,e,paperCustomerCode,o,userId);
                });
            }
            if (!ObjectUtils.isEmpty(e.getCustomerAnswer())) {//"问题"类型
                assembleData(titleCustomerAnswerDOS,req,e,paperCustomerCode,e.getCustomerAnswer(),userId);
            }
        });
        titleCustomerAnswerMapper.insertBatchSomeColumn(titleCustomerAnswerDOS);

    }

    private void assembleData(List<TitleCustomerAnswerDO> titleCustomerAnswerDOS,SubmitVoteResultReq req,
                              CustomerOptionsInfo e,String paperCustomerCode, String answer,Long userId) {
        TitleCustomerAnswerDO titleCustomerAnswerDO = new TitleCustomerAnswerDO();
        titleCustomerAnswerDO.setCreateBy(userId);
        titleCustomerAnswerDO.setCreateTime(LocalDateTime.now());
        titleCustomerAnswerDO.setCode(CodeGenerator.TITLE_BANK_TITLE_CUSTOMER_ANSWER_CODE.getCode());
        titleCustomerAnswerDO.setTitleCode(e.getTitleCode());
        titleCustomerAnswerDO.setPaperCustomerCode(paperCustomerCode);
        titleCustomerAnswerDO.setPaperCode(req.getVoteCode());
        titleCustomerAnswerDO.setTitleVersionsCode(e.getTitleVersionsCode());
        titleCustomerAnswerDO.setPaperVersionsCode(req.getVoteVersionsCode());
        titleCustomerAnswerDO.setAnswer(answer);
        titleCustomerAnswerDO.setCustomerCode(req.getCustomerCode());
        titleCustomerAnswerDO.setCustomerUserId(userId);
        titleCustomerAnswerDOS.add(titleCustomerAnswerDO);
    }


    private Map<String, List<TitleCustomerAnswerDO>> asyncTitleCustomerAnswerDOMap(String voteVersionsCode,List<String> paperCustomerCodes) {
        if (CollectionUtils.isEmpty(paperCustomerCodes)){
            return new HashMap<>();
        }
        return titleCustomerAnswerMapper.lambdaQuery()
                .in(TitleCustomerAnswerDO::getPaperCustomerCode, paperCustomerCodes)
                .eq(TitleCustomerAnswerDO::getPaperVersionsCode, voteVersionsCode).list()
                .stream().filter(Objects::nonNull).collect(Collectors.groupingBy(TitleCustomerAnswerDO::getAnswer));
    }

    private Map<String, GetCustomerKeyInfoFeignResp> asyncCustomerInfoMap(String voteVersionsCode,List<String> paperCustomerCodes) {
        if (CollectionUtils.isEmpty(paperCustomerCodes)){
            return new HashMap<>();
        }
        List<String> customerCodes = titleCustomerAnswerMapper.lambdaQuery()
                .in(TitleCustomerAnswerDO::getPaperCustomerCode,paperCustomerCodes)
                .eq(TitleCustomerAnswerDO::getPaperVersionsCode, voteVersionsCode)
                .list().stream().map(TitleCustomerAnswerDO::getCustomerCode).collect(Collectors.toList());

        Map<String, GetCustomerKeyInfoFeignResp> customerInfoMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(customerCodes)) {
            List<GetCustomerKeyInfoFeignResp> keyInfoResps = titleMapper.getCustomerInfo(customerCodes);
            if (CollectionUtils.isNotEmpty(keyInfoResps)) {
                customerInfoMap = keyInfoResps.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (v1, v2) -> v1));
            }
        }
        return customerInfoMap;
    }

    private Map<String, Long> asyncVoteTotalMap(List<String> titleVersionsCodes,String voteVersionsCode) {
        if (CollectionUtils.isEmpty(titleVersionsCodes)){
            return new HashMap<>();
        }
        return titleCustomerAnswerMapper.lambdaQuery()
                .eq(TitleCustomerAnswerDO::getPaperVersionsCode,voteVersionsCode)
                .in(TitleCustomerAnswerDO::getTitleVersionsCode, titleVersionsCodes).list()
                .stream().collect(Collectors.groupingBy(TitleCustomerAnswerDO::getTitleCode, Collectors.counting()));
    }

    private Map<String, List<TitleOptionDO>> asyncTitleOptionDOMap(List<String> titleVersionsCodes) {
        if (CollectionUtils.isEmpty(titleVersionsCodes)){
            return new HashMap<>();
        }
        return titleOptionMapper.lambdaQuery()
                .in(TitleOptionDO::getTitleVersionsCode, titleVersionsCodes).list()
                .stream().collect(Collectors.groupingBy(TitleOptionDO::getTitleCode));
    }

    private TitleInfo convertToTitleInfo(CheckVoteRecordDTO checkVoteRecordDTO,
                                         Map<String, List<TitleOptionDO>> titleOptionDOMap,
                                         Map<String, List<TitleCustomerAnswerDO>> voteTotalMap,
                                         Map<String, GetCustomerKeyInfoFeignResp> customerInfoMap,
                                         Map<String, List<TitleCustomerAnswerDO>> titleCustomerAnswerDOMap,
                                         Map<String, GetTitleInfoResp> titleInfoMap,
                                         Map<String, List<TitleCustomerAnswerDO>> customerAnswerMap) {
        TitleInfo titleInfo = CopierCopyUtils.convertTo(checkVoteRecordDTO, TitleInfo.class);

        Map<String, OptionsInfo> optionInfoMap = new HashMap<>();
        GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(checkVoteRecordDTO.getTitleCode());
        if (!ObjectUtils.isEmpty(getTitleInfoResp)){
            CopierCopyUtils.convertTo(getTitleInfoResp,titleInfo);
            optionInfoMap = getTitleInfoResp.getOptions().stream().collect(Collectors.toMap(OptionsInfo::getOptionCode,v->v,(v1,v2)->v1));
        }
        List<TitleOptionDO> titleOptionDOS = titleOptionDOMap.get(checkVoteRecordDTO.getTitleCode());
        if (CollectionUtils.isNotEmpty(titleOptionDOS)) {
            int voteTotal = 0;
            List<TitleCustomerAnswerDO> totalTitleCustomerAnswerDOS = voteTotalMap.get(checkVoteRecordDTO.getTitleCode());
            if (CollectionUtils.isNotEmpty(totalTitleCustomerAnswerDOS)) {
                voteTotal = CollectionUtils.size(totalTitleCustomerAnswerDOS.stream().map(TitleCustomerAnswerDO::getPaperCustomerCode).distinct().collect(Collectors.toList()));
            }

            Map<String, OptionsInfo> finalOptionInfoMap = optionInfoMap;
            int finalVoteTotal = voteTotal;
            titleInfo.setOptions(titleOptionDOS.stream()
                    .map(o -> {
                        VoteOptionInfo optionInfo = new VoteOptionInfo();
                        optionInfo.setOption(o.getOption());
                        OptionsInfo option = finalOptionInfoMap.get(o.getCode());
                        if (option != null) {
                            CopierCopyUtils.convertTo(option,optionInfo);
                            optionInfo.setOptionMaterial(option.getMaterials());
                        }
                        List<TitleCustomerAnswerDO> titleCustomerAnswerDOS = titleCustomerAnswerDOMap.get(o.getCode());
                        optionInfo.setVoteNum(titleCustomerAnswerDOS == null ? 0 : titleCustomerAnswerDOS.size());
                        if (CollectionUtils.isNotEmpty(titleCustomerAnswerDOS)) {
                            List<String> headImgs = titleCustomerAnswerDOS.stream()
                                    .filter(e -> customerInfoMap.containsKey(e.getCustomerCode()))
                                    .map(e -> {
                                        GetCustomerKeyInfoFeignResp customerKeyInfoFeignResp = customerInfoMap.get(e.getCustomerCode());
                                        return (ObjectUtils.isEmpty(customerKeyInfoFeignResp) || customerKeyInfoFeignResp.getHeadImg() == null) ? null : customerKeyInfoFeignResp.getHeadImg();
                                    }).collect(Collectors.toList());
                            optionInfo.setCustomerHeadImg(headImgs);
                        }
                        if (finalVoteTotal != 0) {
                            optionInfo.setVotePercentage((optionInfo.getVoteNum() *100*100 / finalVoteTotal));
                        }
                        return optionInfo;
                    }).collect(Collectors.toList()));
        }
        //客户答案
        List<TitleCustomerAnswerDO> titleCustomerAnswerDOS = customerAnswerMap.get(checkVoteRecordDTO.getTitleCode());
        if (CollectionUtils.isNotEmpty(titleCustomerAnswerDOS)){
            titleInfo.setCustomerAnswers(titleCustomerAnswerDOS.stream().map(TitleCustomerAnswerDO::getAnswer).collect(Collectors.toList()));
        }
        return titleInfo;
    }

    public List<VoteRecordResp> voteRecord(VoteRecordReq req) {
        IPage<VoteRecordDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(VoteRecordReq.class, "t.create_time");
        page =  paperCustomerMapper.voteRecord(page,params);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return Collections.emptyList();
        }
        List<String> entranceCodes = page.getRecords().stream().map(VoteRecordDTO::getEntranceCode).collect(Collectors.toList());

        //关联信息
        Map<String, RelevanceInfo> relevanceInfoMap = paperService.getRelevanceInfoByEntranceCode(entranceCodes);
        return page.convert(e->{
            VoteRecordResp resp = CopierCopyUtils.convertTo(e, VoteRecordResp.class);
            resp.setEntranceSourceName(systemCacheService.getDictNameByCode(e.getEntranceSource()));
            RelevanceInfo relevanceInfo = relevanceInfoMap.get(e.getEntranceCode());
            if (!ObjectUtils.isEmpty(relevanceInfo)){
                resp.setRelevanceName(relevanceInfo.getRelevanceName());
                resp.setRelevanceType(relevanceInfo.getRelevanceType());
            }
            return resp;
        }).getRecords();
    }

    public Boolean batchDeleteVote(BatchDeleteVote req, Long userId) {
        return voteMapper.lambdaUpdate()
                .set(VoteDO::getUpdateTime, LocalDateTime.now())
                .set(VoteDO::getUpdateBy, userId)
                .set(VoteDO::getDeleted, 1)
                .in(VoteDO::getCode, req.getVoteCodes()).update();
    }

    public Boolean copyVote(CopyVoteReq req, Long userId) {
        VoteDO voteDO = voteMapper.lambdaQuery().eq(VoteDO::getCode, req.getVoteCode()).one();
        if (!ObjectUtils.isEmpty(voteDO)){
            //问卷
            VoteDO addVoteDO = CopierCopyUtils.convertTo(voteDO, VoteDO.class);
            addVoteDO.setCode(CodeGenerator.TITLE_BANK_VOTE_CODE.getCode());
            addVoteDO.setVoteName(addVoteDO.getVoteName() + "的副本");
            addVoteDO.setCreateBy(userId);
            addVoteDO.setCreateTime(LocalDateTime.now());
            addVoteDO.setUpdateTime(LocalDateTime.now());
            addVoteDO.setStatus(TitleConstant.PAPER_STATUS_DRAFT);
            //清空时间
            addVoteDO.setStartingTime(null);
            addVoteDO.setDeadline(null);

            //插入试卷版本
            VoteVersionsDO voteVersionsDO = CopierCopyUtils.convertTo(addVoteDO, VoteVersionsDO.class);
            voteVersionsDO.setVoteCode(addVoteDO.getCode());
            voteVersionsDO.setCode(CodeGenerator.TITLE_BANK_VOTE_VERSIONS_CODE.getCode());
            voteVersionsDO.setCreateTime(LocalDateTime.now());
            voteVersionsDO.setCreateBy(userId);
            voteVersionsDO.setStartingTime(null);
            voteVersionsDO.setDeadline(null);
            voteVersionsMapper.save(voteVersionsDO);
            addVoteDO.setVoteVersionsCode(voteVersionsDO.getCode());
            voteMapper.save(addVoteDO);

            //异步插入试卷题目详情和试卷标签
            CompletableFuture.runAsync(() -> insertPaperTitleAndTagCopy(userId, req.getVoteCode(), voteDO.getVoteVersionsCode(),
                    addVoteDO.getCode(), voteVersionsDO.getCode()));
        }
        return Boolean.TRUE;
    }

    private void insertPaperTitleAndTagCopy(Long userId, String oldVoteCode, String oldVoteVersionsCode, String newVoteCode, String newVoteVersionsCode) {
        insertVoteTitleCopy(userId,oldVoteCode,oldVoteVersionsCode,newVoteCode,newVoteVersionsCode);
        insertVoteIdentityCopy(userId,oldVoteCode,oldVoteVersionsCode,newVoteCode,newVoteVersionsCode);
        insertVoteOptionRelevanceCopy(userId,oldVoteCode,oldVoteVersionsCode,newVoteCode,newVoteVersionsCode);
    }

    private void insertVoteOptionRelevanceCopy(Long userId, String oldVoteCode, String oldVoteVersionsCode, String newVoteCode, String newVoteVersionsCode) {
        //试卷题目详情
        List<VoteRelevanceDO> voteRelevanceDOS = voteRelevanceMapper.lambdaQuery()
                .eq(VoteRelevanceDO::getPaperCode, oldVoteCode)
                .eq(VoteRelevanceDO::getPaperVersionsCode, oldVoteVersionsCode).list();
        if (CollectionUtils.isNotEmpty(voteRelevanceDOS)) {
            List<VoteRelevanceDO> newVoteRelevanceDOS = voteRelevanceDOS.stream().map(e -> {
                VoteRelevanceDO voteRelevanceDO = CopierCopyUtils.convertTo(e, VoteRelevanceDO.class);
                voteRelevanceDO.setCode(CodeGenerator.TITLE_BANK_VOTE_OPTION_RELEVANCE_CODE.getCode());
                voteRelevanceDO.setPaperCode(newVoteCode);
                voteRelevanceDO.setPaperVersionsCode(newVoteVersionsCode);
                voteRelevanceDO.setCreateTime(LocalDateTime.now());
                voteRelevanceDO.setUpdateTime(LocalDateTime.now());
                voteRelevanceDO.setCreateBy(userId);
                return voteRelevanceDO;
            }).collect(Collectors.toList());
            voteRelevanceMapper.insertBatchSomeColumn(newVoteRelevanceDOS);
        }
    }

    public void insertVoteIdentityCopy(Long userId, String oldVoteCode, String oldVoteVersionsCode, String newVoteCode, String newVoteVersionsCode) {
        //身份
        List<VoteIdentityDO> voteIdentityDOS = voteIdentityMapper.lambdaQuery()
                .eq(VoteIdentityDO::getVoteCode, oldVoteCode)
                .eq(VoteIdentityDO::getVoteVersionsCode, oldVoteVersionsCode).list();
        if (CollectionUtils.isNotEmpty(voteIdentityDOS)) {
            List<VoteIdentityDO> newPaperTagDOS = voteIdentityDOS.stream().map(e -> {
                VoteIdentityDO voteIdentityDO = CopierCopyUtils.convertTo(e, VoteIdentityDO.class);
                voteIdentityDO.setCode(CodeGenerator.TITLE_BANK_VOTE_IDENTITY_CODE.getCode());
                voteIdentityDO.setVoteCode(newVoteCode);
                voteIdentityDO.setVoteVersionsCode(newVoteVersionsCode);
                voteIdentityDO.setCreateTime(LocalDateTime.now());
                voteIdentityDO.setUpdateTime(LocalDateTime.now());
                voteIdentityDO.setCreateBy(userId);
                return voteIdentityDO;
            }).collect(Collectors.toList());
            voteIdentityMapper.insertBatchSomeColumn(newPaperTagDOS);
        }
    }

    public void insertVoteTitleCopy(Long userId, String oldVoteCode, String oldVoteVersionsCode, String newVoteCode, String newVoteVersionsCode) {
        //问卷题目详情
        List<PaperDtlDO> paperDtlDOS = paperDtlMapper.lambdaQuery()
                .eq(PaperDtlDO::getPaperCode, oldVoteCode)
                .eq(PaperDtlDO::getPaperVersionsCode, oldVoteVersionsCode).list();
        if (CollectionUtils.isNotEmpty(paperDtlDOS)) {
            List<PaperDtlDO> newPaperDtlDOS = paperDtlDOS.stream().map(e -> {
                PaperDtlDO paperDtlDO = CopierCopyUtils.convertTo(e, PaperDtlDO.class);
                paperDtlDO.setCode(CodeGenerator.TITLE_BANK_PAPER_DTL_CODE.getCode());
                paperDtlDO.setPaperCode(newVoteCode);
                paperDtlDO.setPaperVersionsCode(newVoteVersionsCode);
                paperDtlDO.setCreateTime(LocalDateTime.now());
                paperDtlDO.setUpdateTime(LocalDateTime.now());
                paperDtlDO.setCreateBy(userId);
                return paperDtlDO;
            }).collect(Collectors.toList());
            paperDtlMapper.insertBatchSomeColumn(newPaperDtlDOS);
        }
    }

    public Boolean updateVoteStatus(UpdateVoteStatusReq req, Long userId) {
        VoteDO voteDO = voteMapper.lambdaQuery().eq(VoteDO::getCode, req.getVoteCode()).one();
        if (ObjectUtils.isEmpty(voteDO)){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "问卷不存在");
        }
        voteMapper.lambdaUpdate()
                .set(VoteDO::getUpdateBy, userId)
                .set(VoteDO::getUpdateTime,LocalDateTime.now())
                .set(VoteDO::getStatus, req.getStatus())
                .eq(VoteDO::getCode, req.getVoteCode())
                .update();
        //同步版本状态
        voteVersionsMapper.lambdaUpdate()
                .set(VoteVersionsDO::getUpdateBy, userId)
                .set(VoteVersionsDO::getUpdateTime,LocalDateTime.now())
                .set(VoteVersionsDO::getStatus, req.getStatus())
                .eq(VoteVersionsDO::getCode,voteDO.getVoteVersionsCode())
                .eq(VoteVersionsDO::getVoteCode, req.getVoteCode())
                .update();
        return Boolean.TRUE;
    }

    public IPage<CheckVoteAnswerDataResp> checkVoteAnswerData(CheckVoteAnswerDataReq req) {
        IPage<CheckVoteAnswerDataDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = getParams(req);
        page = paperCustomerMapper.checkVoteAnswerData(page, params);
        if (CollectionUtils.isEmpty(page.getRecords())){
            return new Page<>();
        }
        params.put("voteVersionsCode",page.getRecords().get(0).getPaperVersionsCode());
        List<VoteCustomerInfoDTO> voteCustomerInfoList = paperDtlMapper.checkVoteAnswerData(params);
        List<String> customerCodes = page.getRecords().stream().map(CheckVoteAnswerDataDTO::getCustomerCode).distinct().collect(Collectors.toList());
        List<String> shareCustomerCodes = page.getRecords().stream().map(CheckVoteAnswerDataDTO::getShareCustomerCode).collect(Collectors.toList());
        List<String> paperCustomerCodes = page.getRecords().stream().map(CheckVoteAnswerDataDTO::getPaperCustomerCode).collect(Collectors.toList());
        List<String> entranceCodes = page.getRecords().stream().map(CheckVoteAnswerDataDTO::getEntranceCode).collect(Collectors.toList());

        //获取客户、分享人信息
        List<String> allCustomerCodes = new ArrayList<>();
        allCustomerCodes.addAll(customerCodes);
        allCustomerCodes.addAll(shareCustomerCodes);
        List<GetCustomerKeyInfoFeignResp> customerKeyInfos = titleMapper.getCustomerInfo(allCustomerCodes);
        Map<String, GetCustomerKeyInfoFeignResp> customerMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(customerKeyInfos)) {
            customerMap = customerKeyInfos.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (k1, k2) -> k1));
        }
        Map<String, GetCustomerKeyInfoFeignResp> finalCustomerMap = customerMap;
        List<String> titleVersionsCodes = voteCustomerInfoList.stream().map(VoteCustomerInfoDTO::getTitleVersionsCode).collect(Collectors.toList());
        List<String> titleCodes = voteCustomerInfoList.stream().map(VoteCustomerInfoDTO::getTitleCode).collect(Collectors.toList());
        //客户选项
        Map<String, List<TitleCustomerAnswerDO>> titleCustomerAnswerDOListMap = titleCustomerAnswerMapper.lambdaQuery()
                .in(TitleCustomerAnswerDO::getCustomerCode, customerCodes)
                .in(TitleCustomerAnswerDO::getTitleVersionsCode, titleVersionsCodes)
                .in(TitleCustomerAnswerDO::getPaperCustomerCode,paperCustomerCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleCustomerAnswerDO::getPaperCustomerCode));
        //投票题所有的选项
        Map<String, TitleOptionDO> optionDOMap = titleOptionMapper.lambdaQuery()
                .in(TitleOptionDO::getTitleVersionsCode, titleVersionsCodes).list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(TitleOptionDO::getCode, v->v,(v1,v2)->v1));
        //查询题干素材
        Map<String, List<TitleBannerDO>> titleBannerDOMap = titleBannerMapper.lambdaQuery()
                .in(TitleBannerDO::getTitleCode, titleCodes)
                .in(TitleBannerDO::getTitleVersionsCode, titleVersionsCodes)
                .in(TitleBannerDO::getRelevanceCode, titleCodes)
                .eq(TitleBannerDO::getContentType, TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_STEM)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleBannerDO::getTitleCode));
        //关联信息
        Map<String, RelevanceInfo> relevanceInfoMap = paperService.getRelevanceInfoByEntranceCode(entranceCodes);

        return page.convert(e -> {
            CheckVoteAnswerDataResp resp = CopierCopyUtils.convertTo(e, CheckVoteAnswerDataResp.class);
             if (finalCustomerMap.containsKey(e.getCustomerCode())) {
                GetCustomerKeyInfoFeignResp customerUserInfo = finalCustomerMap.get(e.getCustomerCode());
                //所用时间
                resp.setUseTime(paperService.formatTime(e.getUseTime()));
                resp.setCustomerName(customerUserInfo.getCustomerName());
                resp.setMobile(customerUserInfo.getPhone());
                resp.setCustomerUserId(customerUserInfo.getCustomerId());
             }
            if (finalCustomerMap.containsKey(e.getShareCustomerCode())) {
                GetCustomerKeyInfoFeignResp customerUserInfo = finalCustomerMap.get(e.getShareCustomerCode());
                //分享人:分享人姓名+客户ID
                resp.setShareCustomer(customerUserInfo.getCustomerName()+"("+e.getShareCustomerUserId()+")");
            }
            resp.setVoteCustomerInfoList(voteCustomerInfoList.stream().map(o -> {
                VoteCustomerInfo voteCustomerInfo = new VoteCustomerInfo();
                TitleStemAndAnalysisInfo titleStemInfo = new TitleStemAndAnalysisInfo();
                titleStemInfo.setName(o.getTitleStemName());
                //题干素材
                List<TitleBannerDO> titleBannerDOS = titleBannerDOMap.get(o.getTitleCode());
                if (CollectionUtils.isNotEmpty(titleBannerDOS)) {
                    titleStemInfo.setMaterials(titleBannerDOS.stream().map(titleBannerDO -> CopierCopyUtils.convertTo(titleBannerDO, MaterialInfo.class))
                            .sorted(Comparator.comparing(MaterialInfo::getMaterialSort))
                            .collect(Collectors.toList()));
                }
                voteCustomerInfo.setTitleStemName(titleStemInfo);
                //组装客户题目作答信息
                List<TitleCustomerAnswerDO> titleCustomerAnswerDOS = titleCustomerAnswerDOListMap.get(e.getPaperCustomerCode());
                if (CollectionUtils.isNotEmpty(titleCustomerAnswerDOS)) {
                    //投票题
                    if (TitleConstant.TITLE_TYPE_VOTE.equals(o.getTitleType())){
                        voteCustomerInfo.setCustomerAnswer(titleCustomerAnswerDOS.stream()
                                .filter(f -> f.getTitleVersionsCode().equals(o.getTitleVersionsCode()))
                                .map(t->optionDOMap.get(t.getAnswer()).getOption()).collect(Collectors.toList()));
                    }
                    //问题
                    if (TitleConstant.TITLE_TYPE_QUESTION.equals(o.getTitleType())){
                        voteCustomerInfo.setCustomerAnswer(titleCustomerAnswerDOS.stream()
                                .filter(f -> f.getTitleVersionsCode().equals(o.getTitleVersionsCode()))
                                .map(TitleCustomerAnswerDO::getAnswer).collect(Collectors.toList()));
                    }
                }
                //关联信息
                if (e.getEntranceCode()!=null && relevanceInfoMap.containsKey(e.getEntranceCode())){
                    RelevanceInfo relevanceInfo = relevanceInfoMap.get(e.getEntranceCode());
                    if (!ObjectUtils.isEmpty(relevanceInfo)){
                        resp.setRelevanceName(relevanceInfo.getRelevanceName());
                    }
                }
                resp.setSourceName(systemCacheService.getDictNameByCode(e.getSource()));
                resp.setEntranceSourceName(systemCacheService.getDictNameByCode(e.getEntranceSource()));
                return voteCustomerInfo;
            }).collect(Collectors.toList()));
            return resp;
        });
    }

    public List<List<String>> getDataToExport(CheckVoteAnswerDataReq req){
        List<List<String>> data = new ArrayList<>();
        Map<String, Object> params = getParams(req);
        List<VoteCustomerInfoDTO> voteCustomerInfoList = paperDtlMapper.checkVoteAnswerData(params);
        List<String> header = new ArrayList<>();
        header.add("用户ID");
        header.add("姓名");
        header.add("手机号");
        header.add("提交答卷时间");
        header.add("所用时间");
        header.add("关联入口");
        header.add("所属桌号");
        header.add("来源");
        header.add("分享人");
        if(CollectionUtils.isNotEmpty(voteCustomerInfoList)){
            voteCustomerInfoList.forEach(e -> header.add(e.getTitleStemName()));
        }
        data.add(header);
        List<CheckVoteAnswerDataResp> checkVoteAnswerData = getCheckVoteAnswerData(req,voteCustomerInfoList);
        if (CollectionUtils.isEmpty(checkVoteAnswerData)){
            return Collections.emptyList();
        }
        data.addAll(checkVoteAnswerData.stream().map(o -> {
            List<String> rowData = new ArrayList<>();
            rowData.add(String.valueOf(Optional.ofNullable(o.getCustomerUserId()).orElse(0L)));
            rowData.add(Optional.ofNullable(o.getCustomerName()).orElse(""));
            rowData.add(Optional.ofNullable(o.getMobile()).orElse(""));
            rowData.add(Optional.ofNullable(o.getSubmitTime()).map(Object::toString).orElse(""));
            rowData.add(Optional.ofNullable(o.getUseTime()).map(usageTime -> LocalTime.parse(usageTime).format(DateTimeFormatter.ofPattern("HH:mm:ss"))).orElse("00:00:00"));
            rowData.add(Optional.ofNullable(o.getRelevanceName()).orElse(""));
            rowData.add(Optional.ofNullable(o.getGroupNo()).orElse(""));
            rowData.add(Optional.ofNullable(o.getSourceName()).orElse(""));
            rowData.add(Optional.ofNullable(o.getShareCustomer()).orElse(""));
            if (CollectionUtils.isNotEmpty(o.getVoteCustomerInfoList())){
                o.getVoteCustomerInfoList().forEach(iter -> {
                    rowData.add(String.join(";", Optional.ofNullable(iter.getCustomerAnswer()).orElse(new ArrayList<>())));
                });
            }
            return rowData;
        }).collect(Collectors.toList()));
       return data;
    }

    private Map<String, Object> getParams(CheckVoteAnswerDataReq req) {
        req.setSubmitTimeStart(DateUtil.timestampToLocalDateTime(req.getSubmitTimeStartStamp()));
        req.setSubmitTimeEnd(DateUtil.timestampToLocalDateTime(req.getSubmitTimeEndStamp()));
        Map<String, Object> beanMap = req.toBeanMap(CheckVoteAnswerDataReq.class, "pc.create_time");
        return beanMap;
    }

    private List<CheckVoteAnswerDataResp> getCheckVoteAnswerData(CheckVoteAnswerDataReq req,List<VoteCustomerInfoDTO> voteCustomerInfoList) {
        Map<String, Object> params = req.toBeanMap(CheckVoteAnswerDataReq.class, "pc.create_time");
        List<CheckVoteAnswerDataDTO> checkVoteAnswerDataDTOList = paperCustomerMapper.getCheckVoteAnswerData(params);
        if (CollectionUtils.isEmpty(checkVoteAnswerDataDTOList)){
            return Collections.emptyList();
        }
        List<String> customerCodes = checkVoteAnswerDataDTOList.stream().map(CheckVoteAnswerDataDTO::getCustomerCode).collect(Collectors.toList());
        List<String> shareCustomerCodes = checkVoteAnswerDataDTOList.stream().map(CheckVoteAnswerDataDTO::getShareCustomerCode).collect(Collectors.toList());
        List<String> paperCustomerCodes = checkVoteAnswerDataDTOList.stream().map(CheckVoteAnswerDataDTO::getPaperCustomerCode).collect(Collectors.toList());
        List<String> entranceCodes = checkVoteAnswerDataDTOList.stream().map(CheckVoteAnswerDataDTO::getEntranceCode).collect(Collectors.toList());

        //获取客户、分享人信息
        List<String> allCustomerCodes = new ArrayList<>();
        allCustomerCodes.addAll(customerCodes);
        allCustomerCodes.addAll(shareCustomerCodes);
        List<GetCustomerKeyInfoFeignResp> customerKeyInfos = titleMapper.getCustomerInfo(allCustomerCodes);
        Map<String, GetCustomerKeyInfoFeignResp> customerMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(customerKeyInfos)) {
            customerMap = customerKeyInfos.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (k1, k2) -> k1));
        }
        Map<String, GetCustomerKeyInfoFeignResp> finalCustomerMap = customerMap;
        List<String> titleVersionsCodes = voteCustomerInfoList.stream().map(VoteCustomerInfoDTO::getTitleVersionsCode).collect(Collectors.toList());
        List<String> titleCodes = voteCustomerInfoList.stream().map(VoteCustomerInfoDTO::getTitleCode).collect(Collectors.toList());
        //客户选项
        Map<String, List<TitleCustomerAnswerDO>> titleCustomerAnswerDOListMap = titleCustomerAnswerMapper.lambdaQuery()
                .in(TitleCustomerAnswerDO::getCustomerCode, customerCodes)
                .in(TitleCustomerAnswerDO::getTitleVersionsCode, titleVersionsCodes)
                .in(TitleCustomerAnswerDO::getPaperCustomerCode,paperCustomerCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleCustomerAnswerDO::getCustomerCode));
        //投票题所有的选项
        Map<String, TitleOptionDO> optionDOMap = titleOptionMapper.lambdaQuery()
                .in(TitleOptionDO::getTitleVersionsCode, titleVersionsCodes).list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(TitleOptionDO::getCode, v->v,(v1,v2)->v1));
        //查询题干素材
        Map<String, List<TitleBannerDO>> titleBannerDOMap = titleBannerMapper.lambdaQuery()
                .in(TitleBannerDO::getTitleCode, titleCodes)
                .in(TitleBannerDO::getTitleVersionsCode, titleVersionsCodes)
                .in(TitleBannerDO::getRelevanceCode, titleCodes)
                .eq(TitleBannerDO::getContentType, TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_STEM)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleBannerDO::getTitleCode));
        //关联信息
        Map<String, RelevanceInfo> relevanceInfoMap = paperService.getRelevanceInfoByEntranceCode(entranceCodes);

        return checkVoteAnswerDataDTOList.stream().map(e->{
            CheckVoteAnswerDataResp resp = CopierCopyUtils.convertTo(e, CheckVoteAnswerDataResp.class);
            if (finalCustomerMap.containsKey(e.getCustomerCode())) {
                GetCustomerKeyInfoFeignResp customerUserInfo = finalCustomerMap.get(e.getCustomerCode());
                //所用时间
                resp.setUseTime(paperService.formatTime(e.getUseTime()));
                resp.setCustomerName(customerUserInfo.getCustomerName());
                resp.setMobile(customerUserInfo.getPhone());
                resp.setCustomerUserId(customerUserInfo.getCustomerId());
            }
            if (finalCustomerMap.containsKey(e.getShareCustomerCode())) {
                GetCustomerKeyInfoFeignResp customerUserInfo = finalCustomerMap.get(e.getShareCustomerCode());
                //分享人
                resp.setShareCustomer(customerUserInfo.getCustomerName()+"("+e.getShareCustomerUserId()+")");
            }
            resp.setVoteCustomerInfoList(voteCustomerInfoList.stream().map(o -> {
                VoteCustomerInfo voteCustomerInfo = new VoteCustomerInfo();
                TitleStemAndAnalysisInfo titleStemInfo = new TitleStemAndAnalysisInfo();
                titleStemInfo.setName(o.getTitleStemName());
                //题干素材
                List<TitleBannerDO> titleBannerDOS = titleBannerDOMap.get(o.getTitleCode());
                if (CollectionUtils.isNotEmpty(titleBannerDOS)) {
                    titleStemInfo.setMaterials(titleBannerDOS.stream().map(titleBannerDO -> CopierCopyUtils.convertTo(titleBannerDO, MaterialInfo.class))
                            .sorted(Comparator.comparing(MaterialInfo::getMaterialSort))
                            .collect(Collectors.toList()));
                }
                voteCustomerInfo.setTitleStemName(titleStemInfo);
                //组装客户题目作答信息
                List<TitleCustomerAnswerDO> titleCustomerAnswerDOS = titleCustomerAnswerDOListMap.get(e.getCustomerCode());
                if (CollectionUtils.isNotEmpty(titleCustomerAnswerDOS)) {
                    //投票题
                    if (TitleConstant.TITLE_TYPE_VOTE.equals(o.getTitleType())){
                        voteCustomerInfo.setCustomerAnswer(titleCustomerAnswerDOS.stream()
                                .filter(f -> f.getTitleVersionsCode().equals(o.getTitleVersionsCode()))
                                .map(t->optionDOMap.get(t.getAnswer()).getOption()).collect(Collectors.toList()));
                    }
                    //问题
                    if (TitleConstant.TITLE_TYPE_QUESTION.equals(o.getTitleType())){
                        voteCustomerInfo.setCustomerAnswer(titleCustomerAnswerDOS.stream()
                                .filter(f -> f.getTitleVersionsCode().equals(o.getTitleVersionsCode()))
                                .map(TitleCustomerAnswerDO::getAnswer).collect(Collectors.toList()));
                    }
                }
                //关联信息
                if (e.getEntranceCode()!=null && relevanceInfoMap.containsKey(e.getEntranceCode())){
                    RelevanceInfo relevanceInfo = relevanceInfoMap.get(e.getEntranceCode());
                    if (!ObjectUtils.isEmpty(relevanceInfo)){
                        resp.setRelevanceName(relevanceInfo.getRelevanceName());
                    }
                }
                resp.setSourceName(systemCacheService.getDictNameByCode(e.getSource()));
                resp.setEntranceSourceName(systemCacheService.getDictNameByCode(e.getEntranceSource()));
                return voteCustomerInfo;
            }).collect(Collectors.toList()));
            return resp;
        }).collect(Collectors.toList());
    }

    public IPage<CheckVoteQuestionDataResp> checkVoteQuestionData(CheckVoteQuestionDataReq req) {
        IPage<CheckVoteQuestionDataDTO> dtoList = getCheckVoteQuestionDataDTO(req);
        if (CollectionUtils.isEmpty(dtoList.getRecords())) {
            return new Page<>();
        }
        List<String> customerCode = dtoList.getRecords().stream().map(CheckVoteQuestionDataDTO::getCustomerCode).collect(Collectors.toList());
        List<String> paperCustomerCodes = dtoList.getRecords().stream().map(CheckVoteQuestionDataDTO::getPaperCustomerCode).collect(Collectors.toList());
        List<GetCustomerKeyInfoFeignResp> customerKeyInfos = titleMapper.getCustomerInfo(customerCode);
        Map<String, GetCustomerKeyInfoFeignResp> customerMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(customerKeyInfos)) {
            customerMap = customerKeyInfos.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (o1, o2) -> o1));
        }
        Map<String, GetCustomerKeyInfoFeignResp> finalCustomerMap = customerMap;
        //获取客户答案图片
        Map<String,List<TitleBannerDO>> customerAnswerImgMap = getCustomerAnswerImg(paperCustomerCodes);
        return dtoList.convert(e -> {
            CheckVoteQuestionDataResp resp = CopierCopyUtils.convertTo(e, CheckVoteQuestionDataResp.class);
            //获取客户信息
            if (finalCustomerMap.containsKey(e.getCustomerCode())) {
                GetCustomerKeyInfoFeignResp customerUserInfo = finalCustomerMap.get(e.getCustomerCode());
                resp.setCustomerName(customerUserInfo.getCustomerName());
                resp.setMobile(customerUserInfo.getPhone());
            }
            if (customerAnswerImgMap.containsKey(e.getPaperCustomerCode()+"_"+e.getTitleCode())){
                List<TitleBannerDO> titleBannerDOS = customerAnswerImgMap.get(e.getPaperCustomerCode() + "_" + e.getTitleCode());
                if (CollectionUtils.isNotEmpty(titleBannerDOS)){
                    resp.setCustomerAnswerImgList(titleBannerDOS.stream()
                            .sorted(Comparator.comparing(TitleBannerDO::getMaterialSort, Comparator.nullsLast(Comparator.naturalOrder())))
                            .map(TitleBannerDO::getMaterialPath)
                            .collect(Collectors.toList()));
                }
            }
            return resp;
        });
    }

    private Map<String, List<TitleBannerDO>> getCustomerAnswerImg(List<String> paperCustomerCodes) {
        if (CollectionUtils.isNotEmpty(paperCustomerCodes)){
            List<TitleBannerDO> titleBannerDOS = titleBannerMapper.lambdaQuery()
                    .in(TitleBannerDO::getRelevanceCode, paperCustomerCodes)
                    .eq(TitleBannerDO::getMaterialType, TitleConstant.FILE_TYPE_IMG)
                    .eq(TitleBannerDO::getContentType,TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_CUSTOMER_ANSWER)
                    .list();
            if (CollectionUtils.isNotEmpty(titleBannerDOS)){
                return titleBannerDOS.stream().collect(Collectors.groupingBy(p->p.getRelevanceCode()+"_"+p.getTitleCode()));
            }
        }
        return new HashMap<>();
    }

    private IPage<CheckVoteQuestionDataDTO> getCheckVoteQuestionDataDTO(CheckVoteQuestionDataReq req) {
        IPage<CheckVoteQuestionDataDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(CheckVoteQuestionDataReq.class, "pc.create_time");
        //根据客户手机号查找客户customerCode
        if (StringUtils.isNotBlank(req.getMobile())) {
            List<String> customerCodes = titleMapper.getCustomerCodesByMobiles(req.getMobile());
            if (CollectionUtils.isEmpty(customerCodes)) {
                return page;
            }
            params.put("customerCodes", customerCodes);
        }
        return paperCustomerMapper.checkVoteQuestionData(page,params);
    }

    public VoteTitleStatisticsResp voteTitleStatistics(VoteTitleStatisticsReq req) {
        req.setSubmitTimeStart(DateUtil.timestampToLocalDateTime(req.getSubmitTimeStartStamp()));
        req.setSubmitTimeEnd(DateUtil.timestampToLocalDateTime(req.getSubmitTimeEndStamp()));
        VoteDO voteDO = voteMapper.lambdaQuery().eq(VoteDO::getCode, req.getVoteCode()).one();
        if (ObjectUtils.isEmpty(voteDO)){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该问卷版本不存在");
        }
        VoteTitleStatisticsResp resp = CopierCopyUtils.convertTo(voteDO, VoteTitleStatisticsResp.class);
        List<PaperDtlDO> paperDtlDOS = paperDtlMapper.lambdaQuery()
                .eq(PaperDtlDO::getPaperCode, req.getVoteCode())
                .eq(PaperDtlDO::getPaperVersionsCode, voteDO.getVoteVersionsCode())
                .list();
        if (CollectionUtils.isEmpty(paperDtlDOS)){
            return resp;
        }
        List<String> titleVersionsCodes = paperDtlDOS.stream()
                .map(PaperDtlDO::getTitleVersionsCode)
                .collect(Collectors.toList());
        List<String> titleCodes = paperDtlDOS.stream()
                .map(PaperDtlDO::getTitleCode)
                .collect(Collectors.toList());
        Map<String, TitleVersionsDO> titleVersionsDOMap = titleVersionsMapper.lambdaQuery()
                .in(TitleVersionsDO::getTitleCode, titleCodes)
                .in(TitleVersionsDO::getCode, titleVersionsCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(TitleVersionsDO::getTitleCode, v->v,(v1,v2)->v1));
        //获取选项信息
        Map<String, GetTitleInfoResp> titleInfoMap = voteService.getVoteTitleInfo(titleVersionsCodes,voteDO.getVoteVersionsCode());

        List<String> paperCustomerCodes = paperCustomerMapper.lambdaQuery()
                .eq(PaperCustomerDO::getPaperVersionsCode,voteDO.getVoteVersionsCode())
                .eq(StringUtils.isNotBlank(req.getCustomerCode()), PaperCustomerDO::getCustomerCode, req.getCustomerCode())
                .eq(StringUtils.isNotBlank(req.getEntranceCode()), PaperCustomerDO::getEntranceCode, req.getEntranceCode())
                .ge(Objects.nonNull(req.getSubmitTimeStart()), PaperCustomerDO::getSubmitTime, req.getSubmitTimeStart())
                .le(Objects.nonNull(req.getSubmitTimeEnd()), PaperCustomerDO::getSubmitTime, req.getSubmitTimeEnd())
                .list()
                .stream()
                .filter(Objects::nonNull)
                .map(PaperCustomerDO::getCode)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(paperCustomerCodes)){
            return resp;
        }
        //获取客户作答数据
        Map<String, List<TitleCustomerAnswerDO>> titleCustomerAnswerDOMap = getDistinctPaperCustomerCodes(voteDO.getCode(),voteDO.getVoteVersionsCode(),paperCustomerCodes);

        //组装题目信息
        resp.setVoteTitleInfos(paperDtlDOS.stream()
                .map(e -> buildVoteTitleInfo(e, titleVersionsDOMap, titleInfoMap, titleCustomerAnswerDOMap))
                .sorted(Comparator.comparing(VoteTitleInfo::getSort))
                .collect(Collectors.toList()));
        return resp;
    }
    private Map<String, List<TitleCustomerAnswerDO>> getDistinctPaperCustomerCodes(String voteCode,String voteVersionsCode,List<String> paperCustomerCodes) {
        if (CollectionUtils.isEmpty(paperCustomerCodes)) {
            return Collections.emptyMap();
        }
        return titleCustomerAnswerMapper.lambdaQuery()
                .eq(TitleCustomerAnswerDO::getPaperCode,voteCode)
                .eq(TitleCustomerAnswerDO::getPaperVersionsCode, voteVersionsCode)
                .in(TitleCustomerAnswerDO::getPaperCustomerCode,paperCustomerCodes)
                .list()
                .stream()
                .filter(f->!ObjectUtils.isEmpty(f.getAnswer()))
                .collect(Collectors.groupingBy(TitleCustomerAnswerDO::getTitleCode));
    }
    private VoteTitleInfo buildVoteTitleInfo(PaperDtlDO e, Map<String, TitleVersionsDO> titleVersionsDOMap,
                                             Map<String, GetTitleInfoResp> titleInfoMap,
                                             Map<String, List<TitleCustomerAnswerDO>> titleCustomerAnswerDOMap) {
        VoteTitleInfo voteTitleInfo = new VoteTitleInfo();
        TitleVersionsDO titleVersionsDO = titleVersionsDOMap.get(e.getTitleCode());
        if (ObjectUtils.isNotEmpty(titleVersionsDO)) {
            voteTitleInfo.setTitleType(titleVersionsDO.getTitleType());
            voteTitleInfo.setTitleCode(titleVersionsDO.getTitleCode());
            voteTitleInfo.setTitleVersionsCode(titleVersionsDO.getCode());
        }
        voteTitleInfo.setVoteOptionNum(e.getVoteOptionNum());
        voteTitleInfo.setSort(e.getSort());
        List<TitleCustomerAnswerDO> titleCustomerAnswerDOS = titleCustomerAnswerDOMap.get(e.getTitleCode());
        voteTitleInfo.setAnswerNum(CollectionUtils.isEmpty(titleCustomerAnswerDOS) ? 0 : titleCustomerAnswerDOS.size());
        GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(e.getTitleCode());
        if (ObjectUtils.isNotEmpty(getTitleInfoResp)) {
            voteTitleInfo.setTitleStemInfo(getTitleInfoResp.getTitleStemInfo());
            voteTitleInfo.setOptions(getTitleInfoResp.getOptions().stream()
                    .map(o -> buildVoteOptionStatisticInfo(o, titleCustomerAnswerDOMap.get(e.getTitleCode())))
                    .collect(Collectors.toList()));
        }
        return voteTitleInfo;
    }
    private VoteOptionStatisticInfo buildVoteOptionStatisticInfo(OptionsInfo o, List<TitleCustomerAnswerDO> customerAnswerDOS) {
        VoteOptionStatisticInfo voteOptionStatisticInfo = new VoteOptionStatisticInfo();
        voteOptionStatisticInfo.setOption(o.getName());
        voteOptionStatisticInfo.setOptionMaterial(o.getMaterials());
        if (CollectionUtils.isNotEmpty(customerAnswerDOS)) {
            int titleAnswerNum = CollectionUtils.size(customerAnswerDOS.stream().map(TitleCustomerAnswerDO::getPaperCustomerCode).distinct().collect(Collectors.toList()));
            int voteNum = CollectionUtils.size(customerAnswerDOS.stream().filter(a -> a.getAnswer().equals(o.getOptionCode())).collect(Collectors.toList()));
            voteOptionStatisticInfo.setVoteNum(voteNum);
            voteOptionStatisticInfo.setVotePercentage(titleAnswerNum != 0 ? voteNum * 100 * 100 / titleAnswerNum : 0);
        } else {
            voteOptionStatisticInfo.setVoteNum(0);
            voteOptionStatisticInfo.setVotePercentage(0);
        }
        return voteOptionStatisticInfo;
    }

    public CheckVoteRecordResp checkVoteRecord(CheckVoteRecordReq req,String loginCustomerCode) {
        CheckVoteRecordResp resp = new CheckVoteRecordResp();

        List<CheckVoteRecordDTO> checkVoteRecordDTOS =voteVersionsMapper.checkVoteRecord(req.toBeanMap());
        if (CollectionUtils.isEmpty(checkVoteRecordDTOS)){
            return resp;
        }
        CopierCopyUtils.convertTo(checkVoteRecordDTOS.get(0), resp);
        //校验最新版本问卷是否收集中
        resp.setIsCollecting(TitleConstant.PAPER_STATUS_RELEASE_COLLECTING.equals(checkVoteRecordDTOS.get(0).getStatus())?CommonConstant.YES:CommonConstant.NO);
        resp.setVoteVersionsCode(checkVoteRecordDTOS.get(0).getNewVoteVersionsCode());//取问卷最新版本
        //校验是否本人
        resp.setIsOneself(loginCustomerCode.equals(checkVoteRecordDTOS.get(0).getCustomerCode())?CommonConstant.YES:CommonConstant.NO);
        //获取所有不同渠道答题的客户
        List<String> paperCustomerCodes = getPaperCustomerCode(resp.getVoteVersionsCode());

        List<String> titleVersionsCodes = checkVoteRecordDTOS.stream().map(CheckVoteRecordDTO::getTitleVersionsCode).collect(Collectors.toList());
        //问卷所有选项（所有投票题的选项）
        CompletableFuture<Map<String, List<TitleOptionDO>>> titleOptionDOMapFuture = CompletableFuture.supplyAsync(()->
                asyncTitleOptionDOMap(titleVersionsCodes),taskExecutor);
        //问卷的投票数
        CompletableFuture<Map<String, List<TitleCustomerAnswerDO>>> voteTotalMapFuture = CompletableFuture.supplyAsync(()->
                getDistinctPaperCustomerCodes(resp.getVoteCode(), resp.getVoteVersionsCode(),paperCustomerCodes),taskExecutor);
        //客户信息
        CompletableFuture<Map<String, GetCustomerKeyInfoFeignResp>> customerInfoMapFuture = CompletableFuture.supplyAsync(()->
                asyncCustomerInfoMap(resp.getVoteVersionsCode(),paperCustomerCodes),taskExecutor);
        //所有客户投票
        CompletableFuture<Map<String, List<TitleCustomerAnswerDO>>> titleCustomerAnswerDOMapFuture = CompletableFuture.supplyAsync(()->
                asyncTitleCustomerAnswerDOMap(resp.getVoteVersionsCode(),paperCustomerCodes),taskExecutor);
        //客户答案
        CompletableFuture<Map<String, List<TitleCustomerAnswerDO>>> customerAnswerMapFuture = CompletableFuture.supplyAsync(()->
                asyncCustomerAnswerDOMap(resp.getVoteVersionsCode(),req.getPaperCustomerCode()),taskExecutor);
        //题目信息
        CompletableFuture<Map<String, GetTitleInfoResp>> getTitleInfoFuture =
                CompletableFuture.supplyAsync(() -> getVoteTitleInfo(titleVersionsCodes,resp.getVoteVersionsCode()), taskExecutor);
        //客户信息和最高身份
        CompletableFuture<Void> getCustomerInfoAndIdentityFuture =
                CompletableFuture.runAsync(() -> getCustomerInfoAndIdentity(checkVoteRecordDTOS.get(0).getCustomerCode(),resp), taskExecutor);

        CompletableFuture.allOf(titleOptionDOMapFuture,voteTotalMapFuture,customerInfoMapFuture,titleCustomerAnswerDOMapFuture,
                customerAnswerMapFuture,getTitleInfoFuture,getCustomerInfoAndIdentityFuture);
        resp.setTitleInfos(checkVoteRecordDTOS.stream()
                .map(e -> convertToTitleInfo(e, titleOptionDOMapFuture.join(), voteTotalMapFuture.join(),customerInfoMapFuture.join()
                        ,titleCustomerAnswerDOMapFuture.join(),getTitleInfoFuture.join(),customerAnswerMapFuture.join()))
                .sorted(Comparator.comparingInt(TitleInfo::getSort)).collect(Collectors.toList()));
        return resp;
    }

    private void getCustomerInfoAndIdentity(String customerCode, CheckVoteRecordResp resp) {
        if (customerCode != null) {
            //获取客户信息
            List<GetCustomerKeyInfoFeignResp> customerKeyInfoFeignResps = titleMapper.getCustomerInfo(Collections.singletonList(customerCode));
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(customerKeyInfoFeignResps)) {
                GetCustomerKeyInfoFeignResp customerKeyInfoFeignResp = customerKeyInfoFeignResps.get(0);
                if (!ObjectUtils.isEmpty(customerKeyInfoFeignResp)) {
                    resp.setCustomerName(customerKeyInfoFeignResp.getCustomerName());
                    resp.setHeadImg(customerKeyInfoFeignResp.getHeadImg());
                }
            }
        }
    }

    private List<String> getPaperCustomerCode(String voteVersionsCode) {
        return paperCustomerMapper.lambdaQuery()
                .eq(PaperCustomerDO::getPaperVersionsCode,voteVersionsCode)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .map(PaperCustomerDO::getCode)
                .collect(Collectors.toList());
    }

    private Map<String, List<TitleCustomerAnswerDO>> asyncCustomerAnswerDOMap(String voteVersionsCode,String paperCustomerCode) {
        return titleCustomerAnswerMapper.lambdaQuery()
//                .eq(TitleCustomerAnswerDO::getPaperVersionsCode, voteVersionsCode)
                .eq(TitleCustomerAnswerDO::getPaperCustomerCode,paperCustomerCode)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleCustomerAnswerDO::getTitleCode));
    }

    public Boolean deleteVoteTestRecord(CodeRequest codeEntity, Long userId) {
        return paperCustomerMapper.lambdaUpdate()
                .set(PaperCustomerDO::getDeleted,1)
                .set(PaperCustomerDO::getUpdateTime,LocalDateTime.now())
                .set(PaperCustomerDO::getUpdateBy, userId)
                .eq(PaperCustomerDO::getCode,codeEntity.getCode())
                .update();
    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean setVoteTime(SetVoteTimeReq req, Long userId) {
        voteMapper.lambdaUpdate()
                .set(VoteDO::getUpdateTime,LocalDateTime.now())
                .set(VoteDO::getUpdateBy, userId)
                .set(VoteDO::getIsConfigurationTime,CommonConstant.YES)
                .set(VoteDO::getStartingTime,!ObjectUtils.isEmpty(req.getStartingTimeLong())?DateUtil.timestampToLocalDateTime(req.getStartingTimeLong()):null)
                .set(VoteDO::getDeadline,!ObjectUtils.isEmpty(req.getDeadlineLong())?DateUtil.timestampToLocalDateTime(req.getDeadlineLong()):null)
                .eq(VoteDO::getCode, req.getVoteCode()).update();

        return voteVersionsMapper.lambdaUpdate()
                .set(VoteVersionsDO::getUpdateTime,LocalDateTime.now())
                .set(VoteVersionsDO::getUpdateBy, userId)
                .set(VoteVersionsDO::getIsConfigurationTime,CommonConstant.YES)
                .set(VoteVersionsDO::getStartingTime,!ObjectUtils.isEmpty(req.getStartingTimeLong())?DateUtil.timestampToLocalDateTime(req.getStartingTimeLong()):null)
                .set(VoteVersionsDO::getDeadline,!ObjectUtils.isEmpty(req.getDeadlineLong())?DateUtil.timestampToLocalDateTime(req.getDeadlineLong()):null)
                .eq(VoteVersionsDO::getCode, req.getVoteVersionsCode()).update();
    }

    public List<AddTestVoteListResp> addTestVoteList(AddTestVoteListReq req) {
        Map<String, Object> params = req.toBeanMap(AddTestVoteListReq.class, "v.create_time");
        return CopierCopyUtils.convertTo(voteVersionsMapper.addTestVoteList(params),AddTestVoteListResp.class);
    }

    public Boolean timedUpdateVoteStatus(BaseRequest req) {
         voteMapper.timedUpdateVoteStatus();
         return Boolean.TRUE;
    }

    public GetPosterUrlResp getPosterUrl(GetPosterUrlReq req) {
        GetPosterUrlResp resp = new GetPosterUrlResp();
        VoteVersionsDO voteVersionsDO = voteVersionsMapper.lambdaQuery()
                .select(VoteVersionsDO::getPosterUrl)
                .eq(VoteVersionsDO::getCode, req.getVersionsCode())
                .one();
        resp.setPosterUrl(voteVersionsDO!=null?voteVersionsDO.getPosterUrl():properties.getPosterDefaultUrl());
        return resp;
    }

    public void saveCustomerVoteAnswer(SaveCustomerVoteAnswerReq req, Long userId) {
        //校验是否已经答过此问卷，如果答过将数据删除
        LambdaQueryWrapper<PaperCustomerDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaperCustomerDO::getCustomerCode, req.getCustomerCode());
        queryWrapper.eq(PaperCustomerDO::getPaperCode, req.getVoteCode());
        queryWrapper.eq(PaperCustomerDO::getPaperVersionsCode, req.getVoteVersionsCode());
        queryWrapper.eq(PaperCustomerDO::getEntranceSource, req.getEntranceSource()!=null?req.getEntranceSource():TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO);
        if (req.getEntranceCode()!=null){
            queryWrapper.eq(PaperCustomerDO::getEntranceCode, req.getEntranceCode());
        }
        PaperCustomerDO customerDO = paperCustomerMapper.getOne(queryWrapper);
        if (!ObjectUtils.isEmpty(customerDO)) {
            LambdaQueryWrapper<PaperCustomerDO> paperCustomerDOLambdaQueryWrapper = new LambdaQueryWrapper<>();
            paperCustomerDOLambdaQueryWrapper.eq(PaperCustomerDO::getCode, customerDO.getCode());
            paperCustomerMapper.remove(paperCustomerDOLambdaQueryWrapper, userId);
        }
        //创建客户问卷
        PaperCustomerDO addPaperCustomerDO = new PaperCustomerDO();
        addPaperCustomerDO.setCode(CodeGenerator.TITLE_BANK_PAPER_CUSTOMER_CODE.getCode());
        addPaperCustomerDO.setPaperCode(req.getVoteCode());
        addPaperCustomerDO.setCreateTime(LocalDateTime.now());
        addPaperCustomerDO.setCreateBy(userId);
        addPaperCustomerDO.setSource(req.getTerminalCode());
        addPaperCustomerDO.setCustomerCode(req.getCustomerCode());
        addPaperCustomerDO.setPaperVersionsCode(req.getVoteVersionsCode());
        addPaperCustomerDO.setCustomerUserId(userId);
        addPaperCustomerDO.setEntranceCode(req.getEntranceCode());
        addPaperCustomerDO.setEntranceSource(req.getEntranceSource()!=null? req.getEntranceSource():TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO);
        addPaperCustomerDO.setSubmitTime(LocalDateTime.now());
        addPaperCustomerDO.setUseTime(req.getUseTime());
        paperCustomerMapper.save(addPaperCustomerDO);

        //客户答案
        //清除原有作答数据
        LambdaQueryWrapper<TitleCustomerAnswerDO> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(TitleCustomerAnswerDO::getPaperCustomerCode, addPaperCustomerDO.getCode());
        titleCustomerAnswerMapper.remove(lambdaQueryWrapper, userId);
        //插入新作答数据
        List<TitleCustomerAnswerDO> titleCustomerAnswerDOS = new ArrayList<>();
        req.getCustomerOptionsInfos().forEach(e -> {
            if (CollectionUtils.isNotEmpty(e.getCustomerOptions())) {//"投票题"类型
                e.getCustomerOptions().forEach(o -> {
                    saveAssembleData(titleCustomerAnswerDOS,req,e,addPaperCustomerDO.getCode(),o,userId);
                });
            }
            if (!ObjectUtils.isEmpty(e.getCustomerAnswer())) {//"问题"类型
                saveAssembleData(titleCustomerAnswerDOS,req,e,addPaperCustomerDO.getCode(),e.getCustomerAnswer(),userId);
            }
        });
        titleCustomerAnswerMapper.insertBatchSomeColumn(titleCustomerAnswerDOS);

    }
    private void saveAssembleData(List<TitleCustomerAnswerDO> titleCustomerAnswerDOS,SaveCustomerVoteAnswerReq req,
                                  SaveCustomerOptionsInfo e,String paperCustomerCode, String answer,Long userId) {
        TitleCustomerAnswerDO titleCustomerAnswerDO = new TitleCustomerAnswerDO();
        titleCustomerAnswerDO.setCreateBy(userId);
        titleCustomerAnswerDO.setCreateTime(LocalDateTime.now());
        titleCustomerAnswerDO.setCode(CodeGenerator.TITLE_BANK_TITLE_CUSTOMER_ANSWER_CODE.getCode());
        titleCustomerAnswerDO.setTitleCode(e.getTitleCode());
        titleCustomerAnswerDO.setPaperCustomerCode(paperCustomerCode);
        titleCustomerAnswerDO.setPaperCode(req.getVoteCode());
        titleCustomerAnswerDO.setTitleVersionsCode(e.getTitleVersionsCode());
        titleCustomerAnswerDO.setPaperVersionsCode(req.getVoteVersionsCode());
        titleCustomerAnswerDO.setAnswer(answer);
        titleCustomerAnswerDO.setCustomerCode(req.getCustomerCode());
        titleCustomerAnswerDO.setCustomerUserId(userId);
        titleCustomerAnswerDOS.add(titleCustomerAnswerDO);
    }

    public GetCustomerVoteInfoResp getCustomerVoteInfo(String customerCode) {
        String voteCode = properties.getVoteCode();
        if (ObjectUtils.isEmpty(voteCode)){
            return null;
        }
        //获取最新版本问卷
        VoteVersionsDO voteVersionsDO = voteVersionsMapper.lambdaQuery()
                .select(VoteVersionsDO::getCode,VoteVersionsDO::getVoteCode)
                .eq(VoteVersionsDO::getVoteCode, voteCode)
                .eq(VoteVersionsDO::getStatus,TitleConstant.PAPER_STATUS_RELEASE_COLLECTING)
                .orderByDesc(VoteVersionsDO::getCreateTime)
                .one();
        if (ObjectUtils.isEmpty(voteVersionsDO)){
            return null;
        }
        GetCustomerVoteInfoResp resp = CopierCopyUtils.convertTo(voteVersionsDO, GetCustomerVoteInfoResp.class);
        resp.setVoteVersionsCode(voteVersionsDO.getCode());
        resp.setCustomerQuestionRespList(CopierCopyUtils.convertTo(voteVersionsMapper.getCustomerVoteInfo(voteVersionsDO.getCode(),customerCode),CustomerQuestionResp.class));
        return resp;
    }

    /**
     * 开始投票前获取最新版本信息
     * @param req
     * @return {@link GetBeginVoteNewResp}
     * @author CYS
     * @date 2025/12/11 13:08
     */
    public GetBeginVoteNewResp getBeginVoteNewInfo(BeginVoteReq req) {
        VoteVersionsDO voteVersionsDO = voteVersionsMapper.lambdaQuery()
                .eq(VoteVersionsDO::getCode, req.getVoteVersionsCode()).one();
        if (ObjectUtils.isEmpty(voteVersionsDO)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该问卷不存在");
        }
        //根据版本编码获取问卷信息
        VoteDO voteDO = voteMapper.lambdaQuery().eq(VoteDO::getCode, voteVersionsDO.getVoteCode()).one();
        if (ObjectUtils.isEmpty(voteDO)){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该问卷不存在");
        }
        GetBeginVoteNewResp resp = new GetBeginVoteNewResp(voteDO.getVoteVersionsCode());//取问卷最新版本编码
        LambdaQueryWrapper<PaperCustomerDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaperCustomerDO::getCustomerCode, req.getCustomerCode());
        queryWrapper.eq(PaperCustomerDO::getPaperCode, voteVersionsDO.getVoteCode());
        if (req.getEntranceSource()!=null&&!TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO.equals(req.getEntranceSource())){
            queryWrapper.eq(PaperCustomerDO::getEntranceSource, req.getEntranceSource());
            queryWrapper.eq(PaperCustomerDO::getEntranceCode, req.getEntranceCode());
        }else {
            //不关联
            queryWrapper.eq(PaperCustomerDO::getEntranceSource,TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO);
        }
        queryWrapper.orderByDesc(PaperCustomerDO::getCreateTime);
        PaperCustomerDO customerDO = paperCustomerMapper.getOne(queryWrapper);
        if (!ObjectUtils.isEmpty(customerDO)){
            resp.setPaperCustomerCode(customerDO.getCode());
            resp.setIsAnswered(CommonConstant.YES);
        }else {
            resp.setIsAnswered(CommonConstant.NO);
        }
        return resp;
    }

}
