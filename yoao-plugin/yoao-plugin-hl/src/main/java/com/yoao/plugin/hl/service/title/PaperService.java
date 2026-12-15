package com.yoao.plugin.hl.service.title;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CodeListRequest;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.common.SnowflakeIdGenerator;
import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.boot.excel.util.ExcelUtil;
import com.yoao.boot.excel.util.FileUtil;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.exception.ErrorCodeEnum;
import com.yoao.boot.poster.utils.PosterUtil;
import com.yoao.boot.storage.FileStorageService;
import com.yoao.boot.storage.StorageUploadResult;
import com.yoao.boot.utils.DateUtil;
import com.yoao.boot.utils.RandomUtil;
import com.yoao.boot.utils.WebUtils;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.constant.TitleConstant;
import com.yoao.plugin.hl.dto.title.dto.*;
import com.yoao.plugin.hl.dto.title.req.*;
import com.yoao.plugin.hl.entity.title.*;
import com.yoao.plugin.hl.mapper.title.*;
import com.yoao.plugin.hl.config.AudioProperties;
import com.yoao.plugin.hl.config.TitleProperties;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.vo.title.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import jakarta.servlet.http.HttpServletResponse;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.net.URLEncoder;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-19 09:14
 **/
@Service
@Slf4j
public class PaperService {
    @Autowired
    private PaperMapper paperMapper;
    @Autowired
    private TitleMapper titleMapper;
    @Autowired
    private TitleVersionsMapper titleVersionsMapper;
    @Autowired
    private PaperCustomerMapper paperCustomerMapper;
    @Autowired
    private PaperPushHisMapper paperPushHisMapper;
    @Autowired
    private PaperDtlMapper paperDtlMapper;

    @Autowired
    @Qualifier("taskExecutor")
    private Executor taskExecutor;

    @Autowired
    private PaperCustomerAnswerMapper paperCustomerAnswerMapper;

    @Autowired
    private TitleTagMapper titleTagMapper;

    @Autowired
    private TitleOptionMapper titleOptionMapper;

    @Autowired
    private TitleAnswerMapper titleAnswerMapper;

    @Autowired
    private TitleCustomerAnswerMapper titleCustomerAnswerMapper;

    @Autowired
    private PaperVersionsMapper paperVersionsMapper;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private SnowflakeIdGenerator snowflakeIdGenerator;

    @Autowired
    private TitleBannerMapper titleBannerMapper;

    @Autowired
    private RedisCacheService redisCacheService;
    @Autowired
    private SystemCacheService systemCacheService;

    @Autowired
    private TitleBlankRelevanceCourseMapper titleBlankRelevanceCourseManager;
    @Autowired
    private VoteMapper voteMapper;

    @Autowired
    private VoteVersionsMapper voteVersionsMapper;

    @Autowired
    @Lazy
    private QuestionTrackingService questionTrackingService;

    @Autowired
    private TitleProperties properties;

    @Autowired
    private AudioProperties audioProperties;

    @Autowired
    @Lazy
    private PaperService paperService;

    @Autowired
    private RecommendStudyMapper recommendStudyMapper;

    //@Autowired
    //private OnlineStudyFeignApi onlineStudyFeignApi;
    //
    //@Autowired
    //private StatisticsOnlineStudyLearnFeignApi statisticsOnlineStudyLearnFeignApi;

    //@Autowired
    //private OnlineStudyColumnFeignApi onlineStudyColumnFeignApi;

    @Autowired
    private CustomerBelongMapper customerBelongMapper;

    @Autowired
    private BackgroundPushMapper backgroundPushMapper;

    @Autowired
    private BackgroundPushDtlMapper backgroundPushDtlMapper;

    @Autowired
    private CustomerPushHisMapper customerPushHisMapper;
    
    @Autowired
    private VoteService voteService;

    @Autowired
    private TitleService titleService;

    @Autowired
    private TitleExchangeMapper titleExchangeMapper;

    @Autowired
    private PaperDtlCustomerRandomMapper paperDtlCustomerRandomMapper;
    @Autowired
    private SurveyVoteVersionsMapper surveyVoteVersionsMapper;
    @Autowired
    private SurveyVoteService surveyVoteService;
    @Autowired
    private SurveyVoteDtlMapper surveyVoteDtlMapper;
    @Autowired
    private SurveyVoteCustomerMapper surveyVoteCustomerMapper;

    // 身份type排序组装
    // 课期讲师4>助教2>班长团组织身份3>桌长1
    private static final Map<Integer, Integer> priorityMap = new HashMap<>();
    static {
        priorityMap.put(4, 4);
        priorityMap.put(2, 3);
        priorityMap.put(3, 2);
        priorityMap.put(1, 1);
    }

    public IPage<RelevancePaperPageResp> relevancePaperPage(RelevancePaperPageReq req) {
        IPage<RelevancePaperPageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(RelevancePaperPageReq.class, "create_time");
        page = paperMapper.relevancePaperPage(page, params);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }
        return page.convert(o -> {
            return CopierCopyUtils.convertTo(o, RelevancePaperPageResp.class);
        });
    }

    public Boolean setPaper(SetPaperReq req,Long userId) {
        //总分值
        int totalScore = 0;
        if (CollectionUtils.isNotEmpty(req.getTitleScoreInfos())) {
            totalScore = req.getTitleScoreInfos().stream().filter(f->f.getScore()!=null).mapToInt(TitleScoreInfo::getScore).sum();
        }
        //校验分值设置
        checkPaperTitleScore(req.getStatus(), req.getTitleScoreInfos(),totalScore);

        PaperDO paperDO = CopierCopyUtils.convertTo(req, PaperDO.class);
        paperDO.setCode(CodeGenerator.TITLE_BANK_PAPER_CODE.getShortCode());
        paperDO.setScore(totalScore);
        paperDO.setCreateTime(LocalDateTime.now());
        paperDO.setCreateBy(userId);
        paperDO.setUpdateBy(userId);

        //插入试卷版本
        PaperVersionsDO paperVersionsDO = CopierCopyUtils.convertTo(req, PaperVersionsDO.class);
        paperVersionsDO.setScore(totalScore);
        paperVersionsDO.setPaperCode(paperDO.getCode());
        paperVersionsDO.setCode(CodeGenerator.TITLE_BANK_PAPER_VERSIONS_CODE.getCode());
        paperVersionsDO.setCreateTime(LocalDateTime.now());
        paperVersionsDO.setCreateBy(userId);
        paperVersionsDO.setUpdateBy(userId);
        paperDO.setPaperVersionsCode(paperVersionsDO.getCode());
        //异步插入试卷试题和试卷标签、推荐学习、身份
        CompletableFuture.runAsync(() ->asyncInsertPaperTitleAndTag(req.getTitleScoreInfos(), req.getTags(), userId,
                paperDO.getCode(),paperVersionsDO, req.getRecommendStudyReqs(),req.getSmartRecommendStudyReqs(), req.getIdentityCodes()), taskExecutor);
        paperVersionsMapper.save(paperVersionsDO);
        paperMapper.save(paperDO);

        return Boolean.TRUE;

    }

    private void checkPaperTitleScore(String status, List<TitleScoreInfo> titleScoreInfos,int totalScore) {
        if (!TitleConstant.PAPER_STATUS_DRAFT.equals(status)) {
            //校验是否有分值未设置
            if (CollectionUtils.isNotEmpty(titleScoreInfos)) {
                AtomicInteger atomicInteger = new AtomicInteger(1);
                titleScoreInfos.forEach(t->{
                    int index = atomicInteger.getAndIncrement();
                    if (ObjectUtils.isEmpty(t.getScore())){
                        throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "title.blank.set.paper.score",index);
                    }
                });
            }
            //放开分值校验
            //if (totalScore != 100 * 100){
            //    throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "title.blank.set.paper.total.score.is.100");
            //}
        }
    }

    private void asyncInsertPaperTitleAndTag(List<TitleScoreInfo> titleScoreInfos, List<String> tags,
                                             Long userId, String paperCode, PaperVersionsDO paperVersionsDO,
                                             List<RecommendStudyReq> recommendStudyReqs,
                                             List<RecommendStudyReq> smartRecommendStudyReqs,
                                             List<String> paperIdentityCodes) {
        insertPaperTitle(titleScoreInfos, userId, paperCode, paperVersionsDO);
        insertPaperTag(tags, userId, paperCode, paperVersionsDO);
        //手动关联推荐学习
        insertRecommendStudy(recommendStudyReqs,userId,paperCode,paperVersionsDO.getCode(), TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_WAY_HAND);
        //智能关联推荐学习
        insertRecommendStudy(smartRecommendStudyReqs,userId,paperCode,paperVersionsDO.getCode(),TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_WAY_SMART);
        //身份
        voteService.addVoteIdentity(paperIdentityCodes,paperCode,paperVersionsDO.getCode(), userId);
    }
    public void insertRecommendStudy(List<RecommendStudyReq> recommendStudyReqs, Long userId, String paperCode, String versionsCode,String way) {
        if (CollectionUtils.isNotEmpty(recommendStudyReqs)) {
            LocalDateTime now = LocalDateTime.now();
            List<RecommendStudyDO> collect = recommendStudyReqs.stream()
                    .flatMap(item -> {
                        if (CollectionUtils.isNotEmpty(item.getAddRecommendInfoList())&& item.getRecommendType() != null) {
                            // 如果推荐信息列表不为空且推荐类型不为空
                            return item.getAddRecommendInfoList().stream()
                                    .map(o -> createRecommendStudyDO(o, item.getRecommendType(), paperCode, versionsCode, now, userId, TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_SITE_PAPER,way));
                        } else if (item.getRecommendType() != null) {
                            // 如果推荐信息列表为空且推荐类型不为空
                            return Stream.of(createRecommendStudyDO(null, item.getRecommendType(), paperCode, versionsCode, now, userId,TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_SITE_PAPER,way));
                        }
                        return Stream.empty();
                    })
                    .collect(Collectors.toList());
            recommendStudyMapper.insertBatchSomeColumn(collect);
        }
    }

    public RecommendStudyDO createRecommendStudyDO(AddRecommendInfo o, String recommendType, String paperCode, String versionsCode, LocalDateTime now, Long userId, String site, String way) {
        RecommendStudyDO recommendStudyDO = new RecommendStudyDO();
        recommendStudyDO.setCode(CodeGenerator.TITLE_BANK_PAPER_RECOMMEND_STUDY.getCode());
        recommendStudyDO.setRecommendType(recommendType);
        if (o != null) {
            recommendStudyDO.setRecommendCode(o.getRecommendCode());
            recommendStudyDO.setRecommendSubType(o.getRecommendSubType());
            recommendStudyDO.setRecommendName(o.getRecommendName());
            recommendStudyDO.setSort(o.getSort());
            recommendStudyDO.setImgMain(o.getImgMain());
        }
        recommendStudyDO.setPaperCode(paperCode);
        recommendStudyDO.setPaperVersionsCode(versionsCode);
        recommendStudyDO.setCreateTime(now);
        recommendStudyDO.setCreateBy(userId);
        recommendStudyDO.setSite(site);
        recommendStudyDO.setWay(way);
        return recommendStudyDO;
    }

    public IPage<PaperPageResp> paperPage(PaperPageReq req) {
        //时间戳转换
        req.setGmtCreateBegin(DateUtil.timestampToLocalDateTime(req.getGmtCreateBeginLong()));
        req.setGmtCreateEnd(DateUtil.timestampToLocalDateTime(req.getGmtCreateEndLong()));
        req.setGmtModifiedBegin(DateUtil.timestampToLocalDateTime(req.getGmtModifiedBeginLong()));
        req.setGmtModifiedEnd(DateUtil.timestampToLocalDateTime(req.getGmtModifiedEndLong()));

        IPage<PaperPageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(PaperPageResp.class, "p.create_time");
        if (CollectionUtils.isNotEmpty(req.getTags())) {
            List<String> paperCodes = getTagDtl(req.getTags(), 2);
            if (CollectionUtils.isNotEmpty(paperCodes)){
                params.put("paperCodes", paperCodes);
            }else {
                return new Page<>();
            }
        }
        if (!StringUtils.isEmpty(req.getStatus())) {
            List<String> statusList = Arrays.asList(req.getStatus().split(GlobalConstant.Symbol.COMMA));
            if (CollectionUtils.isNotEmpty(statusList)){
                params.put("statusList",statusList);
            }
        }
        page = paperMapper.paperPage(page, params);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }

        //标签
        List<String> paperVersionsCodes = page.getRecords().stream().map(PaperPageDTO::getPaperVersionsCode).collect(Collectors.toList());
        List<Long> createByIds = page.getRecords().stream().map(PaperPageDTO::getCreateBy).collect(Collectors.toList());
        List<Long> updateByIds = page.getRecords().stream().map(PaperPageDTO::getUpdateBy).collect(Collectors.toList());
        Map<String, List<String>> tagNamesMap = getPaperTagNames(paperVersionsCodes);

        //创建人、修改人
        List<Long> allUserIds = new ArrayList<>();
        allUserIds.addAll(createByIds);
        allUserIds.addAll(updateByIds);
        Map<Long, ListUsernamesResp> userIdMap = systemCacheService.listUsernamesByIds(allUserIds);

        return page.convert(o -> {
            PaperPageResp resp = CopierCopyUtils.convertTo(o, PaperPageResp.class);
            List<String> paperTagNames = tagNamesMap.get(o.getPaperCode());
            if (CollectionUtils.isNotEmpty(paperTagNames)) {
                resp.setTagNames(paperTagNames);
            }
            //创建人、修改人
            if (MapUtils.isNotEmpty(userIdMap) &&userIdMap.containsKey(o.getCreateBy())){
                ListUsernamesResp listUsernamesResp = userIdMap.get(o.getCreateBy());
                if (Objects.nonNull(listUsernamesResp)){
                    resp.setCreateBy(listUsernamesResp.getUsername()+"("+listUsernamesResp.getCode()+")");
                }
            }
            if (MapUtils.isNotEmpty(userIdMap) && userIdMap.containsKey(o.getUpdateBy())){
                ListUsernamesResp listUsernamesResp = userIdMap.get(o.getUpdateBy());
                if (Objects.nonNull(listUsernamesResp)){
                        resp.setUpdateBy(listUsernamesResp.getUsername()+"("+listUsernamesResp.getCode()+")");
                }
            }
            //重组题目数量、分值
            if (TitleConstant.CHOOSE_TITLE_TYPE_RANDOM.equals(o.getChooseTitleType())) {
                resp.setTitleNum(o.getChooseTitleNum() + "/" + o.getTitleNum());
                resp.setScore("--");
            }else {
                resp.setTitleNum(String.valueOf(o.getTitleNum()));
                resp.setScore(String.valueOf(o.getScore()));
            }
            return resp;
        });
    }

    public IPage<UaPaperOrVoteListResp> uaPaperOrVoteList(UaPaperOrVoteListReq req) {
        //问卷调查：数据取自调研问卷相关表
        if (TitleConstant.MINI_CATEGORY_SURVEY_INVESTIGATION.trim().equals(req.getMiniCategory())) {
            return surveyVoteService.uaSurveyVoteList(req);
        }
        //入学测评、日常刷题
        IPage<UaPaperOrVoteListDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(UaPaperOrVoteListResp.class, "p.update_time");
        page = paperMapper.uaPaperList(page, params);
        return page.convert(o -> CopierCopyUtils.convertTo(o, UaPaperOrVoteListResp.class));
    }

    /**
     * 试卷测评次数：客户已提交的答题次数（不含未提交）
     *
     * @param customerCode 客户编码
     * @return 已提交的答题次数
     */
    public Integer paperTestCount(String customerCode) {
        Integer count = paperCustomerMapper.countSubmittedTestByCustomer(customerCode);
        return count == null ? 0 : count;
    }

    /**
     * 我的测评列表：客户已提交的试卷/问卷、调研问卷
     *
     * @param req 请求参数（customerCode 取自登录态）
     * @return 测评记录列表
     */
    public IPage<UaMyEvaluationResp> uaMyEvaluationList(UaMyEvaluationReq req) {
        IPage<UaMyEvaluationDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap();
        page = paperCustomerMapper.uaMyEvaluationList(page, params);
        return page.convert(o -> {
            UaMyEvaluationResp resp = CopierCopyUtils.convertTo(o, UaMyEvaluationResp.class);
            //归属分组（学科）名称，调研问卷无归属分组
            if (StringUtils.isNotBlank(o.getBelongGroup())) {
                resp.setBelongGroupName(systemCacheService.getDictNameByCode(o.getBelongGroup()));
            }
            return resp;
        });
    }

    /**
     * 学科测评统计：学科下所有已提交的答题人次与平均分
     *
     * @param req 请求参数（belongGroup 学科）
     * @return 答题人次与平均分
     */
    public UaSubjectStatisticsResp uaSubjectStatistics(UaSubjectStatisticsReq req) {
        UaSubjectStatisticsDTO dto = paperCustomerMapper.uaSubjectStatistics(req);
        return CopierCopyUtils.convertTo(dto, UaSubjectStatisticsResp.class);
    }

    /**
     * 测评top：归属分组（学科）列表，仅返回存在已发布试卷的分组
     *
     * @return 归属分组（学科）列表
     */
    public List<UaEvaluationTopResp> uaEvaluationTopList() {
        List<UaEvaluationTopDTO> list = paperMapper.uaEvaluationTopList(TitleConstant.BELONG_GROUP_TYPE);
        return CopierCopyUtils.convertTo(list, UaEvaluationTopResp.class);
    }

    /**
     * @param tags
     * @return String>
     * @description: 根据标签code获取最新版本  题目编码、试卷编码、
     * type：1题目  2试卷
     * @author tdd
     * @date 2024/9/10 17:12
     **/
    public List<String> getTagDtl(List<String> tags, Integer type) {
        List<String> newCodes = new ArrayList<>();
        List<String> versionsCodes = titleTagMapper.lambdaQuery()
                .select(TitleTagDO::getVersionsCode)
                .in(TitleTagDO::getTag, tags).list()
                .stream()
                .filter(f -> f.getVersionsCode() != null)
                .map(TitleTagDO::getVersionsCode)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(versionsCodes)) {
            //题目
            if (GlobalConstant.Number.ONE_INT == type) {
                List<TitleDO> titleDOS = titleMapper.lambdaQuery()
                        .select(TitleDO::getCode)
                        .in(TitleDO::getTitleVersionsCode, versionsCodes)
                        .list();
                if (CollectionUtils.isNotEmpty(titleDOS)) {
                    newCodes = titleDOS.stream().map(TitleDO::getCode).collect(Collectors.toList());
                }
            }
            //试卷
            if (GlobalConstant.Number.TWO_INT == type) {
                List<PaperDO> paperDOS = paperMapper.lambdaQuery()
                        .select(PaperDO::getCode)
                        .in(PaperDO::getPaperVersionsCode, versionsCodes)
                        .list();
                if (CollectionUtils.isNotEmpty(paperDOS)) {
                    newCodes = paperDOS.stream().map(PaperDO::getCode).collect(Collectors.toList());
                }
            }
        }
        return newCodes;
    }

    public Map<String, List<String>> getPaperTagNames(List<String> paperVersionsCodes) {
        //Map<String, List<String>> tagMap = titleTagMapper.lambdaQuery().in(TitleTagDO::getVersionsCode, paperVersionsCodes)
        //        .list().stream().filter(f -> f.getTag() != null)
        //        .collect(Collectors.groupingBy(TitleTagDO::getTitleCode, Collectors.mapping(TitleTagDO::getTag, Collectors.toList())));
        //return tagMap.entrySet().parallelStream().collect(Collectors.toMap(
        //        Map.Entry::getKey,
        //        entry -> {
        //            List<GetTagCategoryInfoByTagCategoryCodeResp> data = tagCategoryFeignApi
        //                    .getTagCategoryInfoByTagCategoryCode(new CodeListEntity(entry.getValue())).data();
        //            return data != null ? data.stream().map(GetTagCategoryInfoByTagCategoryCodeResp::getName).collect(Collectors.toList()) : new ArrayList<>();
        //        }));
        return new HashMap<>();
    }

    public GetPaperDetailResp getPaperDetail(GetPaperDetailReq req) {
        //先解析出版本编码，保证读缓存与写缓存的 key 完全一致
        if (ObjectUtils.isEmpty(req.getPaperVersionsCode())) {
            //取最新的一条，避免同编码存在多条时 one() 抛异常，也保证拿到最新版本
            PaperDO paperDO = paperMapper.lambdaQuery()
                    .eq(PaperDO::getCode, req.getPaperCode())
                    .orderByDesc(PaperDO::getCreateTime)
                    .orderByDesc(PaperDO::getId)
                    .last("limit 1")
                    .one();
            if (ObjectUtils.isEmpty(paperDO)) {
                throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该试卷不存在");
            }
            req.setPaperVersionsCode(paperDO.getPaperVersionsCode());
        }
        //从缓存中查看试卷详情
        String paperDtlJsonStr = redisCacheService.getKey(TitleConstant.TITLE_CACHE_PAPER_DTL + req.getPaperVersionsCode(), String.class);
        if (StringUtils.isNotBlank(paperDtlJsonStr)) {
            return JSON.parseObject(paperDtlJsonStr, GetPaperDetailResp.class);
        }
        PaperVersionsDO paperVersionsDO = paperVersionsMapper.lambdaQuery()
                .eq(PaperVersionsDO::getCode, req.getPaperVersionsCode()).one();
        if (ObjectUtils.isEmpty(paperVersionsDO)) {
            return null;
        }
        GetPaperDetailResp resp = CopierCopyUtils.convertTo(paperVersionsDO, GetPaperDetailResp.class);
        resp.setGmtCreate(paperVersionsDO.getCreateTime());
        resp.setGmtModified(paperVersionsDO.getUpdateTime());

        List<PaperDtlDO> paperDtlDOS = paperDtlMapper.lambdaQuery()
                .eq(PaperDtlDO::getPaperCode, req.getPaperCode())
                .eq(PaperDtlDO::getPaperVersionsCode, req.getPaperVersionsCode()).list();

        List<CompletableFuture<Void>> futures = new ArrayList<>();
        //异步获取推荐学习
        futures.add(CompletableFuture.runAsync(() -> asyncGetRecommendStudy(paperVersionsDO,resp),taskExecutor));
        //异步获取题目信息
        if (CollectionUtils.isNotEmpty(paperDtlDOS)) {
            futures.add(CompletableFuture.runAsync(() -> syncGetTitleContentInfo(paperDtlDOS, resp), taskExecutor));
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        //加入缓存（一天时间）
        redisCacheService.setKey(TitleConstant.TITLE_CACHE_PAPER_DTL + req.getPaperVersionsCode(), JSON.toJSONString(resp), 60 * 60 * 24, String.class);
        return resp;
    }
    private void asyncGetRecommendStudy(PaperVersionsDO paperVersionsDO, GetPaperDetailResp resp) {
        List<RecommendStudyDO> recommendStudyDOS = recommendStudyMapper.lambdaQuery()
                .eq(RecommendStudyDO::getPaperCode, paperVersionsDO.getPaperCode())
                .eq(RecommendStudyDO::getPaperVersionsCode, paperVersionsDO.getCode())
                .eq(RecommendStudyDO::getSite, TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_SITE_PAPER)
                .list();

        if (CollectionUtils.isNotEmpty(recommendStudyDOS)) {
            Map<String, List<RecommendStudyDO>> recommendTypeMap = recommendStudyDOS.stream()
                    .collect(Collectors.groupingBy(RecommendStudyDO::getRecommendType));

            List<RecommendStudyReq> recommendInfos = new ArrayList<>();
            recommendTypeMap.forEach((s, studyDOS) -> {
                RecommendStudyReq recommendStudyReq = new RecommendStudyReq();
                recommendStudyReq.setRecommendType(s);

                if (CollectionUtils.isNotEmpty(studyDOS)) {
                    recommendStudyReq.setAddRecommendInfoList(studyDOS.stream()
                            .filter(f->f.getRecommendCode()!=null)
                            .map(o -> {
                                AddRecommendInfo recommendInfo = new AddRecommendInfo();
                                recommendInfo.setRecommendName(o.getRecommendName());
                                recommendInfo.setRecommendCode(o.getRecommendCode());
                                recommendInfo.setRecommendSubType(o.getRecommendSubType());
                                recommendInfo.setSort(o.getSort());
                                recommendInfo.setImgMain(o.getImgMain());
                                return recommendInfo;
                            })
                            .sorted(Comparator.comparing(AddRecommendInfo::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
                            .collect(Collectors.toList()));
                }
                recommendInfos.add(recommendStudyReq);
            });
            resp.setRecommendStudyReqs(recommendInfos);
        }
    }


    private void syncGetTitleContentInfo(List<PaperDtlDO> paperDtlDOS, GetPaperDetailResp resp) {

        List<TitleInfoReq> titleInfoReqs = paperDtlDOS.stream().map(e -> new TitleInfoReq(e.getTitleVersionsCode(), e.getExchangeCode())).collect(Collectors.toList());
        Map<String, GetTitleInfoResp> titleInfoMap = getTitleInfo(titleInfoReqs);
        resp.setTitleContentInfo(paperDtlDOS.stream()
                .filter(o -> o.getSort() != null)
                .map(e -> {
                    TitleContentInfo titleContentInfo = new TitleContentInfo();
                    GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(e.getTitleCode());
                    if (!ObjectUtils.isEmpty(getTitleInfoResp)) {
                        CopierCopyUtils.convertTo(getTitleInfoResp, titleContentInfo);
                    }
                    titleContentInfo.setTitleVersionsCode(e.getTitleVersionsCode());
                    titleContentInfo.setTitleCode(e.getTitleCode());
                    titleContentInfo.setScore(e.getScore());
                    titleContentInfo.setSort(e.getSort());

                    return titleContentInfo;
                }).sorted(Comparator.comparingInt(TitleContentInfo::getSort))
                .collect(Collectors.toList()));
    }

    private List<AnswerInfo> againAnswer(Map<String, List<TitleExchangeDO>> finalExchangeDOMap, String exchangeCode, String titleVersionsCode) {
        List<AnswerInfo> answerInfoList =  new ArrayList<>();
        if (MapUtils.isNotEmpty(finalExchangeDOMap)&&finalExchangeDOMap.containsKey(titleVersionsCode)){
            List<TitleExchangeDO> titleExchangeDOs = finalExchangeDOMap.get(titleVersionsCode);
            if (CollectionUtils.isNotEmpty(titleExchangeDOs)) {
                for (TitleExchangeDO item : titleExchangeDOs) {
                    if (!exchangeCode.equals(item.getCode())) {
                        AnswerInfo answerInfo = new AnswerInfo();
                        answerInfo.setName(item.getExchangeContent());
                        answerInfoList.add(answerInfo);
                        break;
                    }
                }
            }
        }
        return answerInfoList;
    }

    private TitleStemAndAnalysisInfo againGetTitleStemInfo(Map<String, List<TitleExchangeDO>> finalExchangeDOMap,
                                                           String titleStemName, String exchangeCode, String titleVersionsCode,
                                                           TitleStemAndAnalysisInfo titleStemInfo) {
        TitleStemAndAnalysisInfo titleStemAndAnalysisInfo =CopierCopyUtils.convertTo(titleStemInfo,TitleStemAndAnalysisInfo.class);
        if (MapUtils.isNotEmpty(finalExchangeDOMap) && finalExchangeDOMap.containsKey(titleVersionsCode)) {
            List<TitleExchangeDO> titleExchangeDOs = finalExchangeDOMap.get(titleVersionsCode);
            if (CollectionUtils.isNotEmpty(titleExchangeDOs)) {
                for (TitleExchangeDO item : titleExchangeDOs) {
                    if (exchangeCode.equals(item.getCode())) {
                        titleStemAndAnalysisInfo.setName(titleStemName.replace("{0}", item.getExchangeContent()));
                        titleStemAndAnalysisInfo.setExchangeCode(item.getCode());
                        break;
                    }
                }
            }
        }
        return titleStemAndAnalysisInfo;
    }


    public Boolean batchDeletePaper(BatchDeletePaperReq req, Long userId) {
        List<PaperDO> paperDOList = paperMapper.lambdaQuery()
                .in(PaperDO::getCode, req.getPaperCodes())
                .eq(PaperDO::getStatus, TitleConstant.PAPER_STATUS_RELEASE)
                .list();
        if (CollectionUtils.isNotEmpty(paperDOList)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "已经发布的不能删除");
        }
        paperMapper.lambdaUpdate()
                .set(PaperDO::getUpdateBy, userId)
                .set(PaperDO::getUpdateTime, LocalDateTime.now())
                .set(PaperDO::getDeleted, 1)
                .in(PaperDO::getCode, req.getPaperCodes())
                .update();
        return Boolean.TRUE;

    }

    /**
     * 批量获取题目详情
     */
    public Map<String, GetTitleInfoResp> getTitleInfo(List<TitleInfoReq> titleInfoReqs) {
        if (CollectionUtils.isEmpty(titleInfoReqs)){
            return new HashMap<>();
        }
        List<String> titleVersionsCodes = titleInfoReqs.stream().map(TitleInfoReq::getTitleVersionsCode).collect(Collectors.toList());
        Map<String, TitleInfoReq> reqMap = titleInfoReqs.stream().collect(Collectors.toMap(TitleInfoReq::getTitleVersionsCode, v -> v, (v1, v2) -> v1));
        List<TitleVersionsDO> titleVersionsDOS = titleVersionsMapper.lambdaQuery().in(TitleVersionsDO::getCode, titleVersionsCodes).list();
        if (CollectionUtils.isEmpty(titleVersionsDOS)) {
            return new HashMap<>();
        }
        Map<String, List<TitleExchangeDO>> exchangeDOMap = new HashMap<>();
        List<TitleExchangeDO> exchangeDOS = titleExchangeMapper.lambdaQuery().in(TitleExchangeDO::getTitleVersionsCode, titleVersionsCodes).list();
        if (CollectionUtils.isNotEmpty(exchangeDOS)){
            exchangeDOMap = exchangeDOS.stream().collect(Collectors.groupingBy(TitleExchangeDO::getTitleVersionsCode));
        }
        Map<String, List<TitleExchangeDO>> finalExchangeDOMap = exchangeDOMap;
        List<String> titleCodes = titleVersionsDOS.stream().map(TitleVersionsDO::getTitleCode).collect(Collectors.toList());
        //素材
        Map<String, List<TitleBannerDO>> titleBannerDOMap =
                CompletableFuture.supplyAsync(() -> syncGetTitleBanner(titleCodes, titleVersionsCodes), taskExecutor).join();
        //选项
        Map<String, List<TitleOptionDO>> titleOptionDOMap =
                CompletableFuture.supplyAsync(() -> syncGetTitleOptions(titleCodes, titleVersionsCodes), taskExecutor).join();
        //答案
        Map<String, List<TitleAnswerDO>> titleAnswerDOMap =
                CompletableFuture.supplyAsync(() -> syncGetTitleAnswers(titleCodes, titleVersionsCodes), taskExecutor).join();
        //标签
        Map<String, List<TagInfo>> titleTagDOMap =
                CompletableFuture.supplyAsync(() -> syncGetTitleTags(titleCodes, titleVersionsCodes), taskExecutor).join();

        return titleVersionsDOS.stream().map(titleVersionsDo -> {
            GetTitleInfoResp resp = CopierCopyUtils.convertTo(titleVersionsDo, GetTitleInfoResp.class);
            resp.setTitleVersionsCode(titleVersionsDo.getCode());
            resp.setTitleTypeName(systemCacheService.getDictNameByCode(titleVersionsDo.getTitleType()));
            TitleStemAndAnalysisInfo titleStemInfo = new TitleStemAndAnalysisInfo();
            titleStemInfo.setName(titleVersionsDo.getTitleStemName());
            TitleStemAndAnalysisInfo analysisInfo = new TitleStemAndAnalysisInfo();
            analysisInfo.setName(titleVersionsDo.getAnalysis());

            List<TitleBannerDO> titleBannerDOS = titleBannerDOMap.get(titleVersionsDo.getTitleCode());
            titleStemInfo.setMaterials(getMaterialInfo(titleBannerDOS, TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_STEM, titleVersionsDo.getTitleCode()));
            analysisInfo.setMaterials(getMaterialInfo(titleBannerDOS, TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_ANALYSIS, titleVersionsDo.getTitleCode()));

            resp.setTitleStemInfo(titleStemInfo);
            resp.setAnalysisInfo(analysisInfo);
            resp.setOptions(titleOptionDOMap.getOrDefault(titleVersionsDo.getTitleCode(), Collections.emptyList())
                    .stream()
                    .map(optionDO -> {
                        OptionsInfo optionsInfo = new OptionsInfo();
                        optionsInfo.setName(optionDO.getOption());
                        optionsInfo.setOptionCode(optionDO.getCode());
                        optionsInfo.setOptionSort(optionDO.getSort());
                        optionsInfo.setIsAnswer(optionDO.getIsAnswer());
                        optionsInfo.setMaterials(getMaterialInfo(titleBannerDOS, TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_OPTION, optionDO.getCode()));
                        return optionsInfo;
                    }).sorted(Comparator.comparing(OptionsInfo::getOptionSort, Comparator.nullsLast(Comparator.naturalOrder())))
                    .collect(Collectors.toList()));
            resp.setAnswers(titleAnswerDOMap.getOrDefault(titleVersionsDo.getTitleCode(), Collections.emptyList())
                    .stream()
                    .map(titleAnswerDO -> {
                        AnswerInfo answerInfo = new AnswerInfo();
                        answerInfo.setName(titleAnswerDO.getAnswer());
                        answerInfo.setAnswerSort(titleAnswerDO.getAnswerSort());
                        return answerInfo;
                    }).sorted(Comparator.comparing(AnswerInfo::getAnswerSort, Comparator.nullsLast(Comparator.naturalOrder())))
                    .collect(Collectors.toList()));

            resp.setTags(titleTagDOMap.getOrDefault(titleVersionsDo.getTitleCode(), Collections.emptyList()));
            if (TitleConstant.TITLE_BLANK_FILL_TYPE_EXCHANGE.equals(titleVersionsDo.getFillTitleType())&&reqMap.containsKey(titleVersionsDo.getCode())){
                String exchangeCode = reqMap.get(titleVersionsDo.getCode()).getExchangeCode();
                if (exchangeCode!=null){//已固定
                    //重新获取题干
                    resp.setTitleStemInfo(againGetTitleStemInfo(finalExchangeDOMap,titleVersionsDo.getTitleStemName(),exchangeCode,titleVersionsDo.getCode(),resp.getTitleStemInfo()));
                    //重新获取答案
                    resp.setAnswers(againAnswer(finalExchangeDOMap,exchangeCode,titleVersionsDo.getCode()));
                }else {//动态
                    //重新获取题干
                    resp.setTitleStemInfo(againGetTitleStemInfoDynamic(finalExchangeDOMap,titleVersionsDo.getTitleStemName(),titleVersionsDo.getCode(),resp.getTitleStemInfo()));
                    //重新获取答案
                    resp.setAnswers(againAnswerDynamic(finalExchangeDOMap,titleVersionsDo.getCode()));
                }
            }
            return resp;
        }).collect(Collectors.toMap(GetTitleInfoResp::getTitleCode, v->v,(v1,v2)->v1));
    }

    private List<AnswerInfo> againAnswerDynamic(Map<String, List<TitleExchangeDO>> finalExchangeDOMap, String titleVersionsCode) {
        List<AnswerInfo> answerInfoList = new ArrayList<>();
        if (MapUtils.isNotEmpty(finalExchangeDOMap) && finalExchangeDOMap.containsKey(titleVersionsCode)) {
            List<TitleExchangeDO> titleExchangeDOS = finalExchangeDOMap.get(titleVersionsCode);
            if (CollectionUtils.isNotEmpty(titleExchangeDOS)){
                answerInfoList.addAll(titleExchangeDOS.stream().map(e->{
                    AnswerInfo answerInfo = new AnswerInfo();
                    answerInfo.setName(e.getExchangeContent());
                    return answerInfo;
                }).collect(Collectors.toList()));
            }
        }
        return answerInfoList;
    }


    private TitleStemAndAnalysisInfo againGetTitleStemInfoDynamic(Map<String, List<TitleExchangeDO>> finalExchangeDOMap,
                                                                  String titleStemName, String titleVersionsCode,
                                                                  TitleStemAndAnalysisInfo titleStemInfo) {
        TitleStemAndAnalysisInfo titleStemAndAnalysisInfo =CopierCopyUtils.convertTo(titleStemInfo,TitleStemAndAnalysisInfo.class);
        if (MapUtils.isNotEmpty(finalExchangeDOMap) && finalExchangeDOMap.containsKey(titleVersionsCode)) {
            List<TitleExchangeDO> titleExchangeDOS = finalExchangeDOMap.get(titleVersionsCode);
            //随机取一个
            TitleExchangeDO titleExchangeDO = titleExchangeDOS.get(ThreadLocalRandom.current().nextInt(titleExchangeDOS.size()));
            if (titleExchangeDO!=null){
                titleStemAndAnalysisInfo.setName(titleStemName.replace("{0}",titleExchangeDO.getExchangeContent()));
                titleStemAndAnalysisInfo.setExchangeCode(titleExchangeDO.getCode());
            }
        }
        return titleStemAndAnalysisInfo;
    }

    public Map<String, List<TitleBannerDO>> syncGetTitleBanner(List<String> titleCodes, List<String> titleVersionsCodes) {
        List<TitleBannerDO> titleBannerDOS = titleBannerMapper.lambdaQuery()
                .in(TitleBannerDO::getTitleCode, titleCodes)
                .in(TitleBannerDO::getTitleVersionsCode, titleVersionsCodes)
                .list();
        return titleBannerDOS.stream()
                .collect(Collectors.groupingBy(TitleBannerDO::getTitleCode));
    }

    private Map<String, List<TagInfo>> syncGetTitleTags(List<String> titleCodes, List<String> titleVersionsCodes) {
        return new HashMap<>();
    }


    private Map<String, List<TitleAnswerDO>> syncGetTitleAnswers(List<String> titleCodes, List<String> titleVersionsCodes) {
        List<TitleAnswerDO> titleAnswerDOS = titleAnswerMapper.lambdaQuery().in(TitleAnswerDO::getTitleCode, titleCodes)
                .in(TitleAnswerDO::getTitleVersionsCode, titleVersionsCodes).list();
        if (CollectionUtils.isEmpty(titleAnswerDOS)) {
            return new HashMap<>();
        }
        return titleAnswerDOS.stream().collect(Collectors.groupingBy(TitleAnswerDO::getTitleCode));
    }

    public Map<String, List<TitleOptionDO>> syncGetTitleOptions(List<String> titleCodes, List<String> titleVersionsCodes) {
        List<TitleOptionDO> titleOptionDOS = titleOptionMapper.lambdaQuery().in(TitleOptionDO::getTitleCode, titleCodes)
                .in(TitleOptionDO::getTitleVersionsCode, titleVersionsCodes).list();
        if (CollectionUtils.isEmpty(titleOptionDOS)) {
            return new HashMap<>();
        }
        return titleOptionDOS.stream().collect(Collectors.groupingBy(TitleOptionDO::getTitleCode));
    }

    public List<MaterialInfo> getMaterialInfo(List<TitleBannerDO> titleBannerDOS, String contentType, String relevanceCode) {
        if (CollectionUtils.isEmpty(titleBannerDOS)) {
            return Collections.emptyList();
        }
        List<TitleBannerDO> filteredBanners = titleBannerDOS.stream()
                .filter(f -> f.getContentType().equals(contentType) && f.getRelevanceCode().equals(relevanceCode))
                .collect(Collectors.toList());
        return filteredBanners.stream()
                .map(o -> CopierCopyUtils.convertTo(o, MaterialInfo.class))
                .sorted(Comparator.comparingLong(MaterialInfo::getMaterialSort))
                .collect(Collectors.toList());
    }

    public List<TitleInfoResp> batchChoiceTitle(BatchChoiceTitleReq req) {
        if (ObjectUtils.isEmpty(req.getBatchChoiceTitle())) {
            return Collections.emptyList();
        }
        List<TitleDO> titleDOS = null;
        if (TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER.equals(req.getBelongModule())){
            titleDOS = titleMapper.lambdaQuery().in(TitleDO::getCode,
                            req.getBatchChoiceTitle().stream().map(BatchChoiceTitle::getTitleCode).collect(Collectors.toList()))
                    .in(TitleDO::getTitleType,
                            TitleConstant.TITLE_TYPE_SINGLE_CHOICE,
                            TitleConstant.TITLE_TYPE_MORE_CHOICE,
                            TitleConstant.TITLE_TYPE_ESTIMATE,
                            TitleConstant.TITLE_TYPE_FILL,
                            TitleConstant.TITLE_TYPE_QUESTION_AND_ANSWER)
                    .list();
        }else if (TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE.equals(req.getBelongModule())){
            titleDOS = titleMapper.lambdaQuery().in(TitleDO::getCode,
                            req.getBatchChoiceTitle().stream().map(BatchChoiceTitle::getTitleCode).collect(Collectors.toList()))
                    .eq(TitleDO::getTitleType,TitleConstant.TITLE_TYPE_VOTE)
                    .list();
        }
        //校验题目编码的合规性
        Set<String> titleCodes = titleDOS.stream().map(TitleDO::getCode).collect(Collectors.toSet());
        AtomicInteger atomicInteger = new AtomicInteger(1);
        req.getBatchChoiceTitle().forEach(e -> {
            int index = atomicInteger.getAndIncrement();
            if (!titleCodes.contains(e.getTitleCode())) {
                throw new BizException(ErrorCodeEnum.PARAM_ERROR_CODE.code(), "title.blank.batch.choice.title.code", index);
            }
        });

        Map<String, TitleDO> titleMap = titleDOS.stream().collect(Collectors.toMap(TitleDO::getCode, v->v,(v1,v2)->v1));

        List<TitleInfoReq> titleInfoReqs = titleDOS.stream().map(e -> new TitleInfoReq(e.getTitleVersionsCode())).collect(Collectors.toList());
        Map<String, GetTitleInfoResp> titleInfoMap = getTitleInfo(titleInfoReqs);

        //校验投票题可选数量是否合规
        if (TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE.equals(req.getBelongModule())){
            checkOptionISCompliance(titleInfoMap, req.getBatchChoiceTitle());
        }
        return req.getBatchChoiceTitle().stream().map(e -> {
            TitleInfoResp resp = new TitleInfoResp();
            TitleDO titleDO = titleMap.get(e.getTitleCode());
            if (!ObjectUtils.isEmpty(titleDO)) {
                resp.setTitleVersionsCode(titleDO.getTitleVersionsCode());
            }
            GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(e.getTitleCode());
            if (!ObjectUtils.isEmpty(getTitleInfoResp)) {
                CopierCopyUtils.convertTo(getTitleInfoResp, resp);
            }

            if (!ObjectUtils.isEmpty(e.getScore())) {
                resp.setScore(e.getScore());
            }
            if (!ObjectUtils.isEmpty(e.getVoteOptionNum())){
                resp.setVoteOptionNum(e.getVoteOptionNum());
            }
            return resp;
        }).collect(Collectors.toList());
    }

    private void checkOptionISCompliance(Map<String, GetTitleInfoResp> titleInfoMap, List<BatchChoiceTitle> batchChoiceTitle) {
        AtomicInteger atomicIntegerOption = new AtomicInteger(1);
        batchChoiceTitle.forEach(o -> {
            int index = atomicIntegerOption.getAndIncrement();
            if (titleInfoMap.containsKey(o.getTitleCode())) {
                GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(o.getTitleCode());
                if (!ObjectUtils.isEmpty(getTitleInfoResp) && getTitleInfoResp.getOptions().size() < o.getVoteOptionNum()) {
                    throw new BizException(ErrorCodeEnum.PARAM_ERROR_CODE.code(), "vote.option.num.than.the.number.of.options.in.this.question", index);
                }
            }
        });
    }

    public List<TitleInfoResp> smartChoiceTitle(SmartChoiceTitle req) {
        if (GlobalConstant.Number.ZERO_INT == req.getTitleNum()) {
            return Collections.emptyList();
        }
        //所有题目
        List<TitleDO> titleDOS = new ArrayList<>();
        List<TitleDO> titleDOSTag = new ArrayList<>();
        List<TitleDO> titleDOSType = new ArrayList<>();
        if (!ObjectUtils.isEmpty(req.getTags())) {//标签筛选
            List<TitleTagDO> titleTagDOS = titleTagMapper.lambdaQuery()
                    .in(TitleTagDO::getTag, req.getTags())
                    .like(TitleTagDO::getTitleCode, "TM%").list();
            if (CollectionUtils.isNotEmpty(titleTagDOS)) {
                List<TitleDO> tagTitleDOList = titleMapper.lambdaQuery()
                        .in(TitleDO::getTitleVersionsCode,
                                titleTagDOS.stream().map(TitleTagDO::getVersionsCode).collect(Collectors.toList()))
                        .in(TitleDO::getTitleType,
                                TitleConstant.TITLE_TYPE_SINGLE_CHOICE,
                                TitleConstant.TITLE_TYPE_MORE_CHOICE,
                                TitleConstant.TITLE_TYPE_ESTIMATE,
                                TitleConstant.TITLE_TYPE_FILL,
                                TitleConstant.TITLE_TYPE_QUESTION_AND_ANSWER)
                        .list();
                titleDOSTag.addAll(tagTitleDOList);
            }
        }
        if (!ObjectUtils.isEmpty(req.getTitleTypes())) {//题型筛选
            List<TitleDO> typeTitleDOList = titleMapper.lambdaQuery().in(TitleDO::getTitleType, req.getTitleTypes()).list();
            titleDOSType.addAll(typeTitleDOList);
        }
        if (CollectionUtils.isNotEmpty(titleDOSTag) && CollectionUtils.isEmpty(titleDOSType)) {
            titleDOS.addAll(titleDOSTag);
        } else if (CollectionUtils.isEmpty(titleDOSTag) && CollectionUtils.isNotEmpty(titleDOSType)) {
            titleDOS.addAll(titleDOSType);
        } else if (CollectionUtils.isNotEmpty(titleDOSTag) && CollectionUtils.isNotEmpty(titleDOSType)) {
            titleDOS.addAll(getCommonDO(titleDOSTag, titleDOSType));
        } else if (CollectionUtils.isEmpty(req.getTags()) && CollectionUtils.isEmpty(req.getTitleTypes())) {
            List<TitleDO> allTitleDOList = titleMapper.lambdaQuery()
                    .in(TitleDO::getTitleType,
                            TitleConstant.TITLE_TYPE_SINGLE_CHOICE,
                            TitleConstant.TITLE_TYPE_MORE_CHOICE,
                            TitleConstant.TITLE_TYPE_ESTIMATE,
                            TitleConstant.TITLE_TYPE_FILL,
                            TitleConstant.TITLE_TYPE_QUESTION_AND_ANSWER)
                    .list();
            titleDOS.addAll(allTitleDOList);
        }
        if (CollectionUtils.isEmpty(titleDOS)){
            return Collections.emptyList();
        }
        titleDOS = titleDOS.stream().distinct().collect(Collectors.toList());
        //过滤掉已存在的题目
        if (CollectionUtils.isNotEmpty(req.getExistTitleCodes())) {
            titleDOS = titleDOS.stream()
                    .filter(title -> !req.getExistTitleCodes().contains(title.getCode()))
                    .collect(Collectors.toList());
        }

        if (req.getTitleNum() > titleDOS.size()) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "所设置题目数量大于题库总数量无法进行此操作");
        }
        Collections.shuffle(titleDOS);
        List<TitleDO> newTitleDOS = new ArrayList<>(titleDOS.subList(0, req.getTitleNum()));

        List<TitleInfoReq> titleInfoReqs = newTitleDOS.stream().map(e -> new TitleInfoReq(e.getTitleVersionsCode())).collect(Collectors.toList());
        Map<String, GetTitleInfoResp> titleInfoMap = getTitleInfo(titleInfoReqs);

        return newTitleDOS.stream().map(e -> {
            TitleInfoResp resp = CopierCopyUtils.convertTo(e, TitleInfoResp.class);
            if (!ObjectUtils.isEmpty(req.getScore())) {
                resp.setScore(req.getScore());
            }
            if (titleInfoMap.containsKey(e.getCode())) {
                GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(e.getCode());
                if (!ObjectUtils.isEmpty(getTitleInfoResp)) {
                    CopierCopyUtils.convertTo(getTitleInfoResp, resp);
                }
            }
            return resp;
        }).collect(Collectors.toList());
    }

    private void setTitleInfo(TitleInfoResp resp, Map<String, TitleExchangeInfo> randomOneMap,String titleVersionsCode) {
        TitleStemAndAnalysisInfo analysisInfo = new TitleStemAndAnalysisInfo();
        List<AnswerInfo> answers = new ArrayList<>();
        AnswerInfo answerInfo = new AnswerInfo();
        if (randomOneMap.containsKey(titleVersionsCode)){
            TitleExchangeInfo titleExchangeInfo = randomOneMap.get(titleVersionsCode);
            if (titleExchangeInfo!=null){
                analysisInfo.setName(resp.getTitleStemInfo().getName().replace("{0}",titleExchangeInfo.getExchangeContentTitle()));
                analysisInfo.setExchangeCode(titleExchangeInfo.getExchangeCodeTitle());
                answerInfo.setName(titleExchangeInfo.getExchangeContentAnswer());
            }
        }
        answers.add(answerInfo);
        resp.setAnswers(answers);
        resp.setTitleStemInfo(analysisInfo);
    }


    public List<TitleInfoResp> manualChoiceTitle(ManualChoiceTitleReq req) {
        if (CollectionUtils.isEmpty(req.getChoiceTitleReqList())){
            return null;
        }
        List<String> titleCodes = req.getChoiceTitleReqList().stream().map(ChoiceTitleReq::getTitleCode).collect(Collectors.toList());
        List<TitleDO> titleDOS = titleMapper.lambdaQuery().in(TitleDO::getCode, titleCodes).list();
        if (CollectionUtils.isEmpty(titleDOS) || titleDOS.size() != titleCodes.size()) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "题目不存在");
        }
        Map<String, TitleDO> titleMap = titleDOS.stream().collect(Collectors.toMap(TitleDO::getCode, v -> v, (v1, v2) -> v1));

        Map<String, ChoiceTitleReq> reqMap = req.getChoiceTitleReqList().stream().collect(Collectors.toMap(ChoiceTitleReq::getTitleCode, v -> v, (v1, v2) -> v1));
        List<TitleInfoReq> titleInfoReqs = titleDOS.stream().map(e -> new TitleInfoReq(e.getTitleVersionsCode(),reqMap.get(e.getCode()).getExchangeCode())).collect(Collectors.toList());
        Map<String, GetTitleInfoResp> titleInfoMap = getTitleInfo(titleInfoReqs);
        return req.getChoiceTitleReqList().stream().map(e -> {
            TitleInfoResp resp = new TitleInfoResp();
            if (titleMap.containsKey(e.getTitleCode())) {
                CopierCopyUtils.convertTo(titleMap.get(e.getTitleCode()), resp);
            }
            if (titleInfoMap.containsKey(e.getTitleCode())) {
                GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(e.getTitleCode());
                if (!ObjectUtils.isEmpty(getTitleInfoResp)) {
                    CopierCopyUtils.convertTo(getTitleInfoResp, resp);
                }
            }
            return resp;
        }).collect(Collectors.toList());
    }

    public Boolean setTitleScore(SetTitleScoreReq req, Long userId) {
        return paperDtlMapper.lambdaUpdate()
                .set(PaperDtlDO::getScore, req.getScore())
                .set(PaperDtlDO::getUpdateTime, LocalDateTime.now())
                .set(PaperDtlDO::getUpdateBy, userId)
                .eq(PaperDtlDO::getPaperCode, req.getPaperCode())
                .eq(PaperDtlDO::getTitleCode, req.getTitleCode()).update();
    }

    public Boolean moveTitle(MoveTitleReq req,Long userId) {
        List<PaperDtlDO> paperDtlDOS = paperDtlMapper.lambdaQuery()
                .eq(PaperDtlDO::getPaperCode, req.getPaperCode()).list();
        if (paperDtlDOS == null || paperDtlDOS.isEmpty()) {
            return null;
        }
        PaperDtlDO paperDtlDO = paperDtlMapper.lambdaQuery()
                .eq(PaperDtlDO::getPaperCode, req.getPaperCode())
                .eq(PaperDtlDO::getTitleCode, req.getTitleCode()).one();
        if (paperDtlDO == null) {
            return null;
        }
        Integer oldSort = paperDtlDO.getSort();
        boolean isSortChanged = oldSort != req.getSort();

        paperDtlDOS.forEach(e -> {
            Integer currentSort = e.getSort();
            if (isSortChanged) {
                if (oldSort < req.getSort() && currentSort >= oldSort && currentSort <= req.getSort()) {
                    //向下拖动
                    paperDtlMapper.lambdaUpdate()
                            .set(PaperDtlDO::getSort, currentSort - 1)
                            .set(PaperDtlDO::getUpdateBy, userId)
                            .set(PaperDtlDO::getUpdateTime, LocalDateTime.now())
                            .eq(PaperDtlDO::getPaperCode, req.getPaperCode())
                            .eq(PaperDtlDO::getTitleCode, e.getTitleCode())
                            .update();
                } else if (oldSort > req.getSort() && currentSort >= req.getSort() && currentSort <= oldSort) {
                    //向上拖动
                    paperDtlMapper.lambdaUpdate()
                            .set(PaperDtlDO::getSort, currentSort + 1)
                            .set(PaperDtlDO::getUpdateBy, userId)
                            .set(PaperDtlDO::getUpdateTime, LocalDateTime.now())
                            .eq(PaperDtlDO::getPaperCode, req.getPaperCode())
                            .eq(PaperDtlDO::getTitleCode, e.getTitleCode())
                            .update();
                }
            }
        });
        return paperDtlMapper.lambdaUpdate()
                .set(PaperDtlDO::getSort, req.getSort())
                .set(PaperDtlDO::getUpdateBy, userId)
                .set(PaperDtlDO::getUpdateTime, LocalDateTime.now())
                .eq(PaperDtlDO::getPaperCode, req.getPaperCode())
                .eq(PaperDtlDO::getTitleCode, req.getTitleCode())
                .update();
    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteChoiceTitle(DeleteChoiceTitleReq req,Long userId) {
        //删除此题目，此题目后面的排序向上移动
        List<PaperDtlDO> paperDtlDOS = paperDtlMapper.lambdaQuery()
                .eq(PaperDtlDO::getPaperCode, req.getPaperCode()).list();
        if (paperDtlDOS == null || paperDtlDOS.isEmpty()) {
            return null;
        }
        PaperDtlDO paperDtlDO = paperDtlMapper.lambdaQuery()
                .eq(PaperDtlDO::getPaperCode, req.getPaperCode())
                .eq(PaperDtlDO::getTitleCode, req.getTitleCode()).one();
        if (paperDtlDO == null) {
            return null;
        }
        paperDtlDOS.stream().forEach(e -> {
            if (e.getSort() > paperDtlDO.getSort()) {
                paperDtlMapper.lambdaUpdate()
                        .set(PaperDtlDO::getSort, e.getSort() - 1)
                        .set(PaperDtlDO::getUpdateBy, userId)
                        .set(PaperDtlDO::getUpdateTime, LocalDateTime.now())
                        .eq(PaperDtlDO::getPaperCode, req.getPaperCode())
                        .eq(PaperDtlDO::getTitleCode, e.getTitleCode())
                        .update();
            }
        });
        return paperDtlMapper.lambdaUpdate()
                .set(PaperDtlDO::getUpdateBy, userId)
                .set(PaperDtlDO::getUpdateTime, LocalDateTime.now())
                .set(PaperDtlDO::getDeleted, 1)
                .eq(PaperDtlDO::getPaperCode, req.getPaperCode())
                .eq(PaperDtlDO::getTitleCode, req.getTitleCode())
                .update();

    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean updatePaperStatus(UpdatePaperStatusReq req,Long userId) {
        PaperDO paperDO = paperMapper.lambdaQuery().eq(PaperDO::getCode, req.getPaperCode()).one();
        if (ObjectUtils.isEmpty(paperDO)) {
            return Boolean.FALSE;
        }
        //if (paperDO.getScore() != 100 * 100) {
        //    throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "请设置该试卷总分值为100分");
        //}
        paperMapper.lambdaUpdate()
                .set(PaperDO::getStatus, req.getStatus())
                .set(PaperDO::getUpdateTime, LocalDateTime.now())
                .set(PaperDO::getUpdateBy, userId)
                .eq(PaperDO::getCode, req.getPaperCode()).update();
        //同步版本状态
        paperVersionsMapper.lambdaUpdate()
                .set(PaperVersionsDO::getStatus, req.getStatus())
                .set(PaperVersionsDO::getUpdateTime, LocalDateTime.now())
                .set(PaperVersionsDO::getUpdateBy, userId)
                .eq(PaperVersionsDO::getPaperCode, req.getPaperCode())
                .eq(PaperVersionsDO::getCode, paperDO.getPaperVersionsCode())
                .update();
        //如果有缓存，更新缓存数据
//        updateCacheData(paperDO.getPaperVersionsCode(), req.getStatus());

        return Boolean.TRUE;
    }

    private void updateCacheData(String paperVersionsCode,String status) {
        String paperInfoJsonStr = redisCacheService.getKey(TitleConstant.TITLE_CACHE_PAPER + paperVersionsCode, String.class);
        if (StringUtils.isNotBlank(paperInfoJsonStr)) {
            // 解析JSON字符串为对象
            GetPaperSetInfoResp paperSetInfo = JSON.parseObject(paperInfoJsonStr, GetPaperSetInfoResp.class);

            // 设置新状态
            paperSetInfo.setStatus(status);

            redisCacheService.setKey(TitleConstant.TITLE_CACHE_PAPER + paperVersionsCode, JSON.toJSONString(paperSetInfo), 60 * 60 * 24, String.class);
        }
    }
    public IPage<CheckAnswerGradeResp> checkAnswerGrade(CheckAnswerGradeReq req) {
        IPage<CheckAnswerGradeDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = getParams(req);
        page = paperCustomerMapper.checkAnswerGrade(page, params);
        if (CollectionUtils.isEmpty(page.getRecords())){
            return new Page<>();
        }
        //获取客户组号信息
        List<String> customerCodes = page.getRecords().stream()
                .map(CheckAnswerGradeDTO::getCustomerCode)
                .filter(org.springframework.util.StringUtils::hasText)
                .distinct().collect(Collectors.toList());

        List<GetCustomerKeyInfoFeignResp> customerKeyInfos = CollectionUtils.isNotEmpty(customerCodes)
                ? titleMapper.getCustomerInfo(customerCodes) : Collections.emptyList();
        Map<String, GetCustomerKeyInfoFeignResp> customerMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(customerKeyInfos)) {
            customerMap = customerKeyInfos.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (k1, k2) -> k1));
        }
        Map<String, GetCustomerKeyInfoFeignResp> finalCustomerMap = customerMap;
        //获取分享人名称
        List<String> shareCustomerCodes = page.getRecords().stream()
                .map(CheckAnswerGradeDTO::getShareCustomerCode)
                .filter(org.springframework.util.StringUtils::hasText)
                .distinct().collect(Collectors.toList());
        Map<String, String> shareCustomerNameMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(shareCustomerCodes)) {
            List<GetCustomerKeyInfoFeignResp> shareCustomerInfos = titleMapper.getCustomerInfo(shareCustomerCodes);
            if (CollectionUtils.isNotEmpty(shareCustomerInfos)) {
                shareCustomerInfos.stream()
                        .filter(f -> f.getCustomerCode() != null && f.getCustomerName() != null)
                        .forEach(f -> shareCustomerNameMap.put(f.getCustomerCode(), f.getCustomerName()));
            }
        }
        //关联信息
        Map<String, RelevanceInfo> relevanceInfoMap = getRelevanceInfoByEntranceCode(page.getRecords().stream().filter(f->f.getEntranceCode()!=null).map(CheckAnswerGradeDTO::getEntranceCode).collect(Collectors.toList()));

        return page.convert(e -> {
            CheckAnswerGradeResp resp = CopierCopyUtils.convertTo(e, CheckAnswerGradeResp.class);
            GetCustomerKeyInfoFeignResp customerUserInfo = finalCustomerMap.get(e.getCustomerCode());
            if (!ObjectUtils.isEmpty(customerUserInfo)) {
                resp.setCustomerName(customerUserInfo.getCustomerName());
                    resp.setCustomerUserId(customerUserInfo.getCustomerId());
                resp.setMobile(customerUserInfo.getPhone());
            }
            resp.setSourceName(systemCacheService.getDictNameByCode(e.getSource()));
            //分享人信息
            resp.setShareCustomerName(shareCustomerNameMap.get(e.getShareCustomerCode()));
            //所用时间
            resp.setUseTime(formatTime(e.getUseTime()));
            //关联信息
            if (MapUtils.isNotEmpty(relevanceInfoMap)){
                RelevanceInfo relevanceInfo = relevanceInfoMap.get(e.getEntranceCode());
                if (!ObjectUtils.isEmpty(relevanceInfo)){
                    resp.setRelevanceName(relevanceInfo.getRelevanceName());
                }
            }
            return resp;
        });
    }

    private Map<String, Object> getParams(CheckAnswerGradeReq req) {
        req.setSubmitTimeStart(DateUtil.timestampToLocalDateTime(req.getSubmitTimeStartStamp()));
        req.setSubmitTimeEnd(DateUtil.timestampToLocalDateTime(req.getSubmitTimeEndStamp()));
        Map<String, Object> beanMap = req.toBeanMap(CheckAnswerGradeReq.class, "pc.create_time");
        return beanMap;
    }

    /****
     * @description: 根据入口编码获取关联信息
     * @param entranceCode
     * @return String
     * @author tdd
     * @date 2024/10/12 14:14
     */
    public Map<String, RelevanceInfo> getRelevanceInfoByEntranceCode(List<String> entranceCode) {
        List<RelevanceInfo> relevanceInfos = new ArrayList<>();
        relevanceInfos.addAll(CompletableFuture.supplyAsync(()->questionTrackingService.getOnlineCourseName(entranceCode),taskExecutor).join());
        relevanceInfos.addAll(CompletableFuture.supplyAsync(()->questionTrackingService.getOfflineLessonName(entranceCode),taskExecutor).join());
        relevanceInfos.addAll(CompletableFuture.supplyAsync(()->questionTrackingService.getLiveSceneName(entranceCode),taskExecutor).join());
        if (CollectionUtils.isNotEmpty(relevanceInfos)){
            return relevanceInfos.stream().collect(Collectors.toMap(RelevanceInfo::getRelevanceProductCode, v -> v, (v1, v2) -> v1));
        }
        return new HashMap<>();
    }


    public String formatTime(Long useTime) {
        if (ObjectUtils.isEmpty(useTime)){
            return null;
        }
        long useTimeInSeconds = useTime; // 获取使用时间（单位：秒）
        long hours = useTimeInSeconds / 3600; // 计算小时
        long minutes = (useTimeInSeconds % 3600) / 60; // 计算分钟
        long seconds = useTimeInSeconds % 60; // 计算秒
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);

    }

    public Boolean deleteAnswerGrade(DeleteAnswerGrade req, Long userId) {
        return paperCustomerMapper.lambdaUpdate()
                .set(PaperCustomerDO::getUpdateBy, userId)
                .set(PaperCustomerDO::getUpdateTime, LocalDateTime.now())
                .set(PaperCustomerDO::getDeleted, 1)
                .eq(PaperCustomerDO::getCode, req.getPaperCustomerCode()).update();
    }

    public AnswerPaperDetailResp answerPaperDetail(AnswerPaperDetailReq req) {
        List<AnswerPaperDetailDTO> answerPaperDetailDTOList = paperCustomerMapper.getAnswerPaperDetail(req.toBeanMap());
        if (CollectionUtils.isEmpty(answerPaperDetailDTOList)) {
            return null;
        }
        AnswerPaperDetailResp resp = CopierCopyUtils.convertTo(answerPaperDetailDTOList.get(0), AnswerPaperDetailResp.class);
        resp.setUseTime(formatTime(answerPaperDetailDTOList.get(0).getUseTime()));
        resp.setIsAnswerShowScore(answerPaperDetailDTOList.get(0).getIsAnswerShowScore());
        resp.setMonitorGroupHighestIdentityName(answerPaperDetailDTOList.get(0).getCommentIdentityName());
        resp.setTitleNum(answerPaperDetailDTOList.size());
        resp.setScore(answerPaperDetailDTOList.stream().mapToInt(AnswerPaperDetailDTO::getTitleScore).sum());

        //获取试卷信息
        List<TitleInfoReq> titleInfoReqs = answerPaperDetailDTOList.stream().map(e -> new TitleInfoReq(e.getTitleVersionsCode(),e.getExchangeCode())).collect(Collectors.toList());
        Map<String, GetTitleInfoResp> titleInfoMap = getTitleInfo(titleInfoReqs);

        //获取客户答案
        Map<String, SubmitCustomerTitleInfo> submitCustomerTitleInfoMap =getSubmitCustomerTitleInfo(req.getPaperCustomerCode());
        //客户作答题目信息
        Map<String, AnswerInfoResp> stringAnswerInfoRespMap  = answerInfo(submitCustomerTitleInfoMap, answerPaperDetailDTOList.get(0).getPaperVersionsCode());
        AtomicInteger rowNum = new AtomicInteger(1);
        resp.setTitleInDetailList(answerPaperDetailDTOList.stream().map(e -> {

                    TitleInDetail titleInDetail = new TitleInDetail();
                    //组装客户作答题目信息
                    if (!stringAnswerInfoRespMap.isEmpty()) {
                        AnswerInfoResp answerInfoResp = stringAnswerInfoRespMap.get(e.getTitleCode());
                        if (!ObjectUtils.isEmpty(answerInfoResp)) {
                            CopierCopyUtils.convertTo(answerInfoResp, titleInDetail);
                        }
                    }
                    //如果是随机选题重新排序
                    if (TitleConstant.CHOOSE_TITLE_TYPE_RANDOM.equals(e.getChooseTitleType())) {
                        int currentRow = rowNum.getAndIncrement();
                        titleInDetail.setSort(currentRow);
                    }
                    //题目信息
                    GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(e.getTitleCode());
                    if (!ObjectUtils.isEmpty(getTitleInfoResp)) {
                        CopierCopyUtils.convertTo(getTitleInfoResp, titleInDetail);
                    }
                    if (e.getComment()!=null){
                        titleInDetail.setComment(e.getComment());
                    }
                    //题目分值
                    titleInDetail.setTitleScore(e.getTitleScore());
                    return titleInDetail;
                }).sorted(Comparator.comparing(TitleInDetail::getSort))
                .collect(Collectors.toList()));
        int customerScore = resp.getTitleInDetailList().stream().filter(e -> e.getScore() != null).mapToInt(TitleInDetail::getScore).sum();
        resp.setCustomerScore(customerScore);
        int tureNum = (int) resp.getTitleInDetailList().stream().filter(e -> e.getIsTrue() != null && e.getIsTrue().equals("TRUE")).count();
        resp.setAccuracy(resp.getTitleNum() != 0 ? tureNum * 100 * 100 / resp.getTitleNum() : 0);

        List<String> customerCodes = new ArrayList<>();
        customerCodes.add(resp.getCustomerCode());
        //获取点评人员班长团最高身份
        if (resp.getCommentCustomerCode()!=null){
            customerCodes.add(resp.getCommentCustomerCode());
        }
        // 客户信息
        Map<String, GetCustomerKeyInfoFeignResp> customerInfoMap = titleMapper.getCustomerInfo(customerCodes)
                .stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (v1, v2) -> v1));

        if (customerInfoMap.containsKey(resp.getCustomerCode())) {
            GetCustomerKeyInfoFeignResp infoFeignResp = customerInfoMap.get(resp.getCustomerCode());
            if (infoFeignResp!=null){
                resp.setMobile(infoFeignResp.getPhone());
                resp.setCustomerName(infoFeignResp.getCustomerName());
                resp.setCustomerCode(infoFeignResp.getCustomerCode());
            }
        }
        if (resp.getCommentCustomerCode()!=null&&customerInfoMap.containsKey(resp.getCommentCustomerCode())){
            GetCustomerKeyInfoFeignResp infoFeignResp = customerInfoMap.get(resp.getCommentCustomerCode());
            if (infoFeignResp!=null){
                resp.setCommentCustomerName(infoFeignResp.getCustomerName());
            }
        }
        return resp;
    }


    public TitleStatisticsResp titleStatistics(TitleStatisticsReq req) {
        req.setSubmitTimeStart(DateUtil.timestampToLocalDateTime(req.getSubmitTimeStartStamp()));
        req.setSubmitTimeEnd(DateUtil.timestampToLocalDateTime(req.getSubmitTimeEndStamp()));
        TitleStatisticsResp resp = new TitleStatisticsResp();
        //按照最新的试卷显示统计情况
        PaperDO paperDO = paperMapper.lambdaQuery().eq(PaperDO::getCode, req.getPaperCode()).one();
        if (Objects.isNull(paperDO)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "试卷不存在");
        }
        resp.setPaperVersionsCode(paperDO.getPaperVersionsCode());
        List<PaperCustomerDO> paperCustomerDOS = paperCustomerMapper.lambdaQuery()
                .eq(PaperCustomerDO::getPaperCode, paperDO.getCode())
                .eq(PaperCustomerDO::getPaperVersionsCode, paperDO.getPaperVersionsCode())
                .eq(StringUtils.isNotBlank(req.getCustomerCode()), PaperCustomerDO::getCustomerCode, req.getCustomerCode())
                .eq(StringUtils.isNotBlank(req.getEntranceCode()), PaperCustomerDO::getEntranceCode, req.getEntranceCode())
                .ge(Objects.nonNull(req.getSubmitTimeStart()), PaperCustomerDO::getSubmitTime, req.getSubmitTimeStart())
                .le(Objects.nonNull(req.getSubmitTimeEnd()), PaperCustomerDO::getSubmitTime, req.getSubmitTimeEnd())
                .list();
        if (CollectionUtils.isEmpty(paperCustomerDOS)) {
            return resp;
        }
        //分值区间信息
        CompletableFuture<TitleStatisticsResp> getScoreSectionInfoFuture =
                CompletableFuture.supplyAsync(() -> getScoreSectionInfo(resp, paperDO, paperCustomerDOS), taskExecutor);
        //题目选择信息
        CompletableFuture<TitleStatisticsResp> getTitleStatisticsInfoFuture =
                CompletableFuture.supplyAsync(() -> getTitleStatisticsInfo(resp, paperDO, paperCustomerDOS), taskExecutor);

        CompletableFuture.allOf(getScoreSectionInfoFuture, getTitleStatisticsInfoFuture).join();
        return resp;
    }

    private TitleStatisticsResp getScoreSectionInfo(TitleStatisticsResp resp, PaperDO paperDO, List<PaperCustomerDO> paperCustomerDOS) {
        resp.setPaperName(paperDO.getPaperName());
        resp.setPaperCode(paperDO.getCode());

        int customerNum = paperCustomerDOS.size();
        int totalScore = paperCustomerDOS
                .stream()
                .filter(f->f.getScore()!=null)
                .mapToInt(PaperCustomerDO::getScore)
                .sum();
        resp.setAnswerNum(customerNum);
        resp.setAverageScores(customerNum != 0 ? totalScore / customerNum : 0);
        //分值
        Map<String, Long> scoreGroups = new LinkedHashMap<>();
        String[] ranges = {"0-10分", "11-20分", "21-30分", "31-40分", "41-50分", "51-60分", "61-70分", "71-80分", "81-90分", "91-100分"};
        int rangeLength = ranges.length;

        for (String range : ranges) {
            scoreGroups.put(range, 0L);
        }
        scoreGroups.putAll(paperCustomerDOS.stream().filter(e -> e.getScore() != null)
                .collect(Collectors.groupingBy(
                        paperCustomer -> {
                            int score = paperCustomer.getScore();
                            if (score == 0 ){
                                return ranges[0];
                            }else {
                                for (int i = 0; i < rangeLength; i++) {
                                    if (score >= i * 100 * 10 + 1 && score <= (i + 1) * 100 * 10) {
                                        return ranges[i];
                                    }
                                }
                            }
                            return ranges[rangeLength - 1];
                        },
                        Collectors.counting()
                )));

        resp.setScoreSectionInfoList(scoreGroups.entrySet().stream().map(e -> {
            ScoreSectionInfo scoreSectionInfo = new ScoreSectionInfo();
            scoreSectionInfo.setScore(e.getKey());
            scoreSectionInfo.setNum(e.getValue());
            return scoreSectionInfo;
        }).collect(Collectors.toList()));
        return resp;
    }

    private TitleStatisticsResp getTitleStatisticsInfo(TitleStatisticsResp resp, PaperDO paperDO, List<PaperCustomerDO> paperCustomerDOS) {
        Map<Object, Object> params = new HashMap<>();
        params.put("paperCode", paperDO.getCode());
        params.put("paperVersionsCode", paperDO.getPaperVersionsCode());
        List<TitleStatisticsInfoDTO> titleStatisticsInfoDTOs = paperDtlMapper.getTitleStatisticsInfo(params);
        List<String> titleVersionsCodes = titleStatisticsInfoDTOs.stream().map(TitleStatisticsInfoDTO::getTitleVersionsCode).collect(Collectors.toList());

        List<String> paperCustomerCodes = paperCustomerDOS.stream().map(PaperCustomerDO::getCode).collect(Collectors.toList());

        //每个客户最后一次作答的题目信息
        Map<String, List<TitleCustomerAnswerDO>> titleCustomerAnswerDOMap =
                CompletableFuture.supplyAsync(() -> syncGetTitleCustomerAnswerDO(paperCustomerCodes), taskExecutor).join();

        //获取素材
        Map<String, GetTitleInfoResp> titleInfoMap =
                CompletableFuture.supplyAsync(() -> syncGetTitleInfo(titleStatisticsInfoDTOs), taskExecutor).join();

        //所有题目答案(填空题、问答题)
        Map<String, List<TitleAnswerDO>> titleAnswerDOMap =
                CompletableFuture.supplyAsync(() -> syncGetTitleAnswerDO(titleVersionsCodes), taskExecutor).join();

        //所有题目答案(判断题、填空题、问答题)
//        Map<String, List<TitleOptionDO>> titleAnswerOptionDOMap =
//                CompletableFuture.supplyAsync(() -> syncGetTitleAnswerOtionDO(titleVersionsCodes), taskExecutor).join();

        //获取客户最后一次作答分值
        Map<String, List<PaperCustomerAnswerDO>> paperCustomerAnswerDOMap =
                CompletableFuture.supplyAsync(() -> syncGetPaperCustomerAnswerDO(paperCustomerCodes), taskExecutor).join();

        if (CollectionUtils.isNotEmpty(titleStatisticsInfoDTOs)) {
            //组装返回参数
            resp.setTitleStatisticsInfoList(titleStatisticsInfoDTOs.stream()
                    .map(e -> convertToTitleStatisticsInfo(e, titleInfoMap, titleCustomerAnswerDOMap, titleAnswerDOMap,
                            paperCustomerAnswerDOMap,paperCustomerDOS))
                    .sorted(Comparator.comparingInt(TitleStatisticsInfo::getSort))
                    .collect(Collectors.toList()));
        }
        return resp;
    }

    private Map<String, List<TitleOptionDO>> syncGetTitleAnswerOtionDO(List<String> titleVersionsCodes) {
        //单选题、多选题、判断题
        return titleOptionMapper.lambdaQuery()
                .eq(TitleOptionDO::getIsAnswer, CommonConstant.YES)
                .in(TitleOptionDO::getTitleVersionsCode, titleVersionsCodes).list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleOptionDO::getTitleCode));
    }

    private Map<String, List<PaperCustomerAnswerDO>> syncGetPaperCustomerAnswerDO(List<String> paperCustomerCodes) {
        return paperCustomerAnswerMapper.lambdaQuery()
                .in(PaperCustomerAnswerDO::getPaperCustomerCode, paperCustomerCodes).list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(PaperCustomerAnswerDO::getTitleCode));
    }

    private Map<String, List<TitleAnswerDO>> syncGetTitleAnswerDO(List<String> titleVersionsCodes) {
        //判断题、填空题、问答题
        return titleAnswerMapper.lambdaQuery()
                .in(TitleAnswerDO::getTitleVersionsCode, titleVersionsCodes).list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleAnswerDO::getTitleCode));
    }


    private Map<String, List<TitleCustomerAnswerDO>> syncGetTitleCustomerAnswerDO(List<String> paperCustomerCodes) {
        return titleCustomerAnswerMapper.lambdaQuery()
                .in(TitleCustomerAnswerDO::getPaperCustomerCode, paperCustomerCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleCustomerAnswerDO::getTitleCode));
    }

    private Map<String, GetTitleInfoResp> syncGetTitleInfo(List<TitleStatisticsInfoDTO> titleStatisticsInfoDTOs) {
        List<TitleInfoReq> titleInfoReqs = titleStatisticsInfoDTOs.stream().map(e -> new TitleInfoReq(e.getTitleVersionsCode(),e.getExchangeCode())).collect(Collectors.toList());
        return getTitleInfo(titleInfoReqs);
    }

    private TitleStatisticsInfo convertToTitleStatisticsInfo(TitleStatisticsInfoDTO e,
                                                             Map<String, GetTitleInfoResp> titleInfoMap,
                                                             Map<String, List<TitleCustomerAnswerDO>> titleCustomerAnswerDOMap,
                                                             Map<String, List<TitleAnswerDO>> titleAnswerDOMap,
                                                             Map<String, List<PaperCustomerAnswerDO>> paperCustomerAnswerDOMap,
                                                             List<PaperCustomerDO> paperCustomerDOS) {
        TitleStatisticsInfo titleStatisticsInfo = CopierCopyUtils.convertTo(e, TitleStatisticsInfo.class);

        //获取素材
        GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(e.getTitleCode());
        if (!ObjectUtils.isEmpty(getTitleInfoResp)) {
            titleStatisticsInfo.setTitleStemInfo(getTitleInfoResp.getTitleStemInfo());
        }
        //本题目所有客户的答案
        List<TitleCustomerAnswerDO> titleCustomerAnswerDOS = titleCustomerAnswerDOMap.get(e.getTitleCode());
        //本题答案(填空、问答)
        List<TitleAnswerDO> titleAnswerDOS = titleAnswerDOMap.get(e.getTitleCode());
        //本题作答总人数
        int titleAnswerTotalCustomerCodes = paperCustomerDOS.size();
        if (TitleConstant.TITLE_TYPE_SINGLE_CHOICE.equals(e.getTitleType()) ||
                TitleConstant.TITLE_TYPE_MORE_CHOICE.equals(e.getTitleType()) ||
                TitleConstant.TITLE_TYPE_ESTIMATE.equals(e.getTitleType())) {//单选、多选、判断
            // 每题的选项
            List<OptionsInfo> optionsInfos = titleInfoMap.get(e.getTitleCode()).getOptions();
            if (CollectionUtils.isNotEmpty(optionsInfos)) {
                final int[] count = {0};
                titleStatisticsInfo.setOptionInfoList(optionsInfos.stream().map(o -> {
                    OptionInfo optionInfo = new OptionInfo();
                    if (CollectionUtils.isNotEmpty(titleCustomerAnswerDOS)){
                        count[0] = (int) titleCustomerAnswerDOS.stream().filter(f -> f.getAnswer()!=null && f.getAnswer().equals(o.getOptionCode())).count();
                    }
                    optionInfo.setNum(count[0]);
                    optionInfo.setSelectivity(titleAnswerTotalCustomerCodes != 0 ? count[0] * 100 * 100 / titleAnswerTotalCustomerCodes : 0);
                    optionInfo.setOption(o.getName());
                    optionInfo.setOptionMaterial(o.getMaterials());
                    optionInfo.setIsAnswer(o.getIsAnswer());
                    return optionInfo;
                }).collect(Collectors.toList()));
            }
        }
        if (TitleConstant.TITLE_TYPE_FILL.equals(e.getTitleType())) {//填空
            if (MapUtils.isNotEmpty(titleInfoMap)) {
                final int[] isTureNum = {0};
                titleStatisticsInfo.setAnswerSortInfos(titleAnswerDOS.stream()
                        .filter(f -> f.getAnswerSort() != null)
                        .map(a -> {
                            AnswerSortInfo answerSortInfo = new AnswerSortInfo();
                            answerSortInfo.setAnswer(a.getAnswer());
                            answerSortInfo.setAnswerSort(a.getAnswerSort());
                            if (CollectionUtils.isNotEmpty(titleCustomerAnswerDOS)){
                                isTureNum[0] = (int) titleCustomerAnswerDOS.stream()
                                        .filter(Objects::nonNull)
                                        .filter(f -> f.getAnswerSort()!=null && f.getAnswerSort().equals(a.getAnswerSort()))
                                        .filter(customerAnswerDO -> customerAnswerDO.getAnswer() !=null && a.getAnswer().equals(customerAnswerDO.getAnswer()))
                                        .count();
                            }
                            answerSortInfo.setAccuracy(titleAnswerTotalCustomerCodes != 0 ? isTureNum[0] * 100 * 100 / titleAnswerTotalCustomerCodes : 0);
                            return answerSortInfo;
                        })
                        .sorted(Comparator.comparing(AnswerSortInfo::getAnswerSort))
                        .collect(Collectors.toList()));
            }

        }
        if (TitleConstant.TITLE_TYPE_QUESTION_AND_ANSWER.equals(e.getTitleType())) {//问答
            if (MapUtils.isNotEmpty(titleInfoMap)) {
                List<String> answerList = titleAnswerDOS.stream()
                        .map(TitleAnswerDO::getAnswer)
                        .collect(Collectors.toList());
                if (!answerList.isEmpty()) {
                    AnswerSortInfo answerSortInfo = new AnswerSortInfo();
                    answerSortInfo.setAnswer(answerList.get(0));
                    List<AnswerSortInfo> answerSortInfos = new ArrayList<>();
                    answerSortInfos.add(answerSortInfo);
                    titleStatisticsInfo.setAnswerSortInfos(answerSortInfos);
                }
            }
        }
        //计算正确率
        int isTureNum = 0;
        List<PaperCustomerAnswerDO> paperCustomerAnswerDOS = paperCustomerAnswerDOMap.get(e.getTitleCode());
        if (MapUtils.isNotEmpty(paperCustomerAnswerDOMap)) {
            isTureNum = (int) paperCustomerAnswerDOS.stream().filter(f -> f.getScore()!=null && f.getScore().equals(e.getScore())).count();
        }
        titleStatisticsInfo.setAccuracy(titleAnswerTotalCustomerCodes != 0 ? isTureNum * 100 * 100 / titleAnswerTotalCustomerCodes : 0);
        return titleStatisticsInfo;
    }

    @Transactional(rollbackFor = Exception.class)
    public GetPaperSetInfoResp beginAnswer(BeginAnswerReq req) {
        //校验试卷状态
        PaperVersionsDO paperVersionsDO = paperVersionsMapper.lambdaQuery()
                .eq(PaperVersionsDO::getCode, req.getPaperVersionsCode()).one();
        if (ObjectUtils.isEmpty(paperVersionsDO)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该试卷不存在");
        }

        GetPaperSetInfoResp resp = CopierCopyUtils.convertTo(paperVersionsDO, GetPaperSetInfoResp.class);

        //校验客户身份
        Boolean identity = voteService.checkCustomerIdentity(req.getCustomerCode(), paperVersionsDO.getCode());
        resp.setIsHaveIdentity(identity?CommonConstant.YES:CommonConstant.NO);

        //校验是否可答
        checkCustomerIsCanAnswerPaper(req,paperVersionsDO,resp);
        //获取题目详情
        List<PaperDtlDO> paperDtlDOS = paperDtlMapper.lambdaQuery().eq(PaperDtlDO::getPaperVersionsCode, req.getPaperVersionsCode()).list();
        //校验是否是随机抽题
        if(TitleConstant.CHOOSE_TITLE_TYPE_RANDOM.equals(paperVersionsDO.getChooseTitleType())
                && CommonConstant.NO.equals(req.getIsPreview())){
            paperDtlDOS = randomChooseTitle(paperDtlDOS,paperVersionsDO.getChooseTitleNum());
        }
        if (CollectionUtils.isNotEmpty(paperDtlDOS)) {
            List<TitleInfoReq> titleInfoReqs = paperDtlDOS.stream().map(e -> new TitleInfoReq(e.getTitleVersionsCode(),e.getExchangeCode())).collect(Collectors.toList());
            Map<String, GetTitleInfoResp> titleInfoMap = getTitleInfo(titleInfoReqs);
            resp.setGetPaperTitlePageRespList(paperDtlDOS.stream().filter(o -> o.getSort() != null)
                    .map(e -> {
                        GetPaperTitlePageResp getPaperTitlePageResp = new GetPaperTitlePageResp();
                        GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(e.getTitleCode());
                        if (!ObjectUtils.isEmpty(getTitleInfoResp)) {
                            CopierCopyUtils.convertTo(getTitleInfoResp, getPaperTitlePageResp);

                            //返回答案排序(仅用于展示填空个数)
                            if (TitleConstant.TITLE_TYPE_FILL.equals(getTitleInfoResp.getTitleType())) {
                                if (TitleConstant.TITLE_BLANK_FILL_TYPE_EXCHANGE.equals(getTitleInfoResp.getFillTitleType())){
                                    getPaperTitlePageResp.setFillTitleNum(1);
                                }else {
                                    getPaperTitlePageResp.setFillTitleNum(
                                            getTitleInfoResp.getAnswers().stream()
                                                    .filter(f -> f.getAnswerSort() != null)
                                                    .max(Comparator.comparing(AnswerInfo::getAnswerSort))
                                                    .map(AnswerInfo::getAnswerSort)
                                                    .orElse(0));
                                }
                            }
                            //正式考试 清除答案
                            if (TitleConstant.TEST_TYPE_FORMAL.equals(paperVersionsDO.getTestType())) {
                                getPaperTitlePageResp.setAnswers(null);
                                getPaperTitlePageResp.setOptions(getPaperTitlePageResp.getOptions().stream().map(o->{
                                    OptionsInfo optionsInfo = CopierCopyUtils.convertTo(o, OptionsInfo.class);
                                    optionsInfo.setIsAnswer(null);
                                    return optionsInfo;
                                }).collect(Collectors.toList()));
                            }
                        }
                        getPaperTitlePageResp.setTitleVersionsCode(e.getTitleVersionsCode());
                        getPaperTitlePageResp.setTitleCode(e.getTitleCode());
                        getPaperTitlePageResp.setScore(e.getScore());
                        getPaperTitlePageResp.setSort(e.getSort());
                        return getPaperTitlePageResp;
                    }).sorted(Comparator.comparing(GetPaperTitlePageResp::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
                    .collect(Collectors.toList()));
        }

        return resp;
    }

    private List<PaperDtlDO> randomChooseTitle(List<PaperDtlDO> paperDtlDOS, Integer chooseTitleNum) {
        if (paperDtlDOS == null || paperDtlDOS.isEmpty()) {
            return new ArrayList<>();
        }

        if (chooseTitleNum == null || chooseTitleNum <= 0) {
            return new ArrayList<>();
        }

        int totalSize = paperDtlDOS.size();

        if (chooseTitleNum >= totalSize) {
            return new ArrayList<>(paperDtlDOS);
        }

        List<PaperDtlDO> shuffledList = new ArrayList<>(paperDtlDOS);
        Collections.shuffle(shuffledList);

        List<PaperDtlDO> resultList = shuffledList.subList(0, chooseTitleNum);
        //排序
        resultList.sort(Comparator.comparingInt(PaperDtlDO::getSort));

        for (int i = 0; i < resultList.size(); i++) {
            resultList.get(i).setSort(i + 1);
        }

        return resultList;
    }


    private void checkCustomerIsCanAnswerPaper(BeginAnswerReq req, PaperVersionsDO paperVersionsDO, GetPaperSetInfoResp resp) {
        //根据版本编码查试卷信息
        PaperDO paperDO = paperMapper.lambdaQuery().eq(PaperDO::getCode, paperVersionsDO.getPaperCode()).one();
        if (ObjectUtils.isEmpty(paperDO)){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该试卷不存在");
        }
        resp.setPaperVersionsCode(paperDO.getPaperVersionsCode());//获取最新版本编码
        resp.setIsCollecting(TitleConstant.PAPER_STATUS_RELEASE.equals(paperDO.getStatus())? CommonConstant.YES:CommonConstant.NO);
        LambdaQueryWrapper<PaperCustomerDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaperCustomerDO::getCustomerCode, req.getCustomerCode());
        queryWrapper.eq(PaperCustomerDO::getPaperCode, paperVersionsDO.getPaperCode());
        if (req.getEntranceSource() != null && !TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO.equals(req.getEntranceSource())) {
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

    private PaperCustomerDO saveCustomerPaper(SubmitCustomerPaperReq req, List<PaperDtlDO> paperDtlDOS,String terminal,String chooseTitleType,Long userId){
        //保留每次提交记录（不再删除历史答卷），同一客户同一试卷可多次作答
        //创建新数据
        PaperCustomerDO paperCustomerDO = new PaperCustomerDO();
        paperCustomerDO.setCode(CodeGenerator.TITLE_BANK_PAPER_CUSTOMER_CODE.getCode());
        paperCustomerDO.setPaperCode(req.getPaperCode());
        paperCustomerDO.setCreateTime(LocalDateTime.now());
        paperCustomerDO.setCreateBy(userId);
        paperCustomerDO.setCustomerCode(req.getCustomerCode());
        paperCustomerDO.setPaperVersionsCode(req.getPaperVersionsCode());
        paperCustomerDO.setCustomerUserId(userId);
        paperCustomerDO.setEntranceCode(req.getEntranceCode());
        paperCustomerDO.setEntranceSource(req.getEntranceSource()!=null?req.getEntranceSource():TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO);
        paperCustomerDO.setSource(terminal);
        paperCustomerDO.setSubmitTime(LocalDateTime.now());
        paperCustomerDO.setUseTime(req.getUseTime());
        //分享人信息：入参只传分享人id，分享人编码根据id反查
        paperCustomerDO.setShareCustomerUserId(req.getShareCustomerUserId());
        paperCustomerDO.setShareCustomerCode(getShareCustomerCodeByUserId(req.getShareCustomerUserId()));
        paperCustomerMapper.save(paperCustomerDO);

        //客户选取的题目
        List<String> customerChooseTitle = req.getSubmitCustomerTitleInfos().stream()
                .filter(f->f.getTitleCode()!=null)
                .map(SubmitCustomerTitleInfo::getTitleCode).collect(Collectors.toList());

        List<PaperDtlCustomerRandomDO> paperDtlCustomerRandomDOList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(paperDtlDOS)) {
            List<PaperCustomerAnswerDO> paperCustomerAnswerDOList = paperDtlDOS.stream().map(e -> {
                PaperCustomerAnswerDO paperCustomerAnswerDO = new PaperCustomerAnswerDO();
                paperCustomerAnswerDO.setCode(CodeGenerator.TITLE_BANK_PAPER_CUSTOMER_ANSWER_CODE.getCode());
                paperCustomerAnswerDO.setPaperCode(req.getPaperCode());
                paperCustomerAnswerDO.setTitleCode(e.getTitleCode());
                paperCustomerAnswerDO.setTitleVersionsCode(e.getTitleVersionsCode());
                paperCustomerAnswerDO.setCreateTime(LocalDateTime.now());
                paperCustomerAnswerDO.setCreateBy(userId);
                paperCustomerAnswerDO.setCustomerCode(req.getCustomerCode());
                paperCustomerAnswerDO.setPaperCustomerCode(paperCustomerDO.getCode());
                paperCustomerAnswerDO.setPaperVersionsCode(e.getPaperVersionsCode());
                paperCustomerAnswerDO.setCustomerUserId(userId);

                //如果改试卷是随机抽题方式，则将记录客户抽题记录
                if (TitleConstant.CHOOSE_TITLE_TYPE_RANDOM.equals(chooseTitleType)
                        && customerChooseTitle.contains(e.getTitleCode())) {
                    PaperDtlCustomerRandomDO paperDtlCustomerRandomDO = CopierCopyUtils.convertTo(e, PaperDtlCustomerRandomDO.class);
                    paperDtlCustomerRandomDO.setCode(CodeGenerator.TITLE_BANK_PAPER_DTL_CUSTOMER_RANDOM.getCode());
                    paperDtlCustomerRandomDO.setPaperCustomerCode(paperCustomerDO.getCode());
                    paperDtlCustomerRandomDO.setUpdateBy(userId);
                    paperDtlCustomerRandomDO.setCreateBy(userId);
                    paperDtlCustomerRandomDOList.add(paperDtlCustomerRandomDO);
                }
                return paperCustomerAnswerDO;

            }).collect(Collectors.toList());
            paperCustomerAnswerMapper.insertBatchSomeColumn(paperCustomerAnswerDOList);
            if (CollectionUtils.isNotEmpty(paperDtlCustomerRandomDOList)) {
                paperDtlCustomerRandomMapper.insertBatchSomeColumn(paperDtlCustomerRandomDOList);
            }
        }
        return paperCustomerDO;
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


    public SubmitCustomerPaperResp submitCustomerPaper(SubmitCustomerPaperReq req,Long userId){
        SubmitCustomerPaperResp resp = new SubmitCustomerPaperResp();
        PaperVersionsDO paperVersionsDO = paperVersionsMapper.getByCode(req.getPaperVersionsCode());
        if (paperVersionsDO == null) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该试卷不存在");
        }
        LambdaQueryWrapper<PaperDtlDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaperDtlDO::getPaperCode, req.getPaperCode());
        queryWrapper.eq(PaperDtlDO::getPaperVersionsCode, req.getPaperVersionsCode());
        //随机抽题
        if (TitleConstant.CHOOSE_TITLE_TYPE_RANDOM.equals(paperVersionsDO.getChooseTitleType())) {
            List<String> titleCodes = req.getSubmitCustomerTitleInfos().stream().map(SubmitCustomerTitleInfo::getTitleCode).collect(Collectors.toList());
           if (CollectionUtils.isEmpty(titleCodes)){
               queryWrapper.in(PaperDtlDO::getTitleCode, titleCodes);
           }
        }
        List<PaperDtlDO> paperDtlDOS = paperDtlMapper.list(queryWrapper);
        if (CollectionUtils.isEmpty(paperDtlDOS)){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该试卷未设置题目，请设置题目");
        }
        //创建客户试卷
        PaperCustomerDO paperCustomerDO = saveCustomerPaper(req, paperDtlDOS, req.getTerminalCode(),paperVersionsDO.getChooseTitleType(),userId);
        resp.setPaperCustomerCode(paperCustomerDO.getCode());

        if (CollectionUtils.isEmpty(req.getSubmitCustomerTitleInfos())) {
            return resp;
        }
        //插入客户答案、修改提交试卷时间
        syncInsertCustomerPaperAnswer(paperCustomerDO.getCode(), req, req.getSubmitCustomerTitleInfos(),userId);
        return resp;
    }

    //private void sendMessage(String paperCustomerCode,String type,Long userId,String customerCode,MessageTemplateEnum messageTemplateEnum) {
    //    PaperCustomerDO paperCustomerDO = paperCustomerMapper.getByCode(paperCustomerCode);
    //    if (paperCustomerDO==null){
    //        return;
    //    }
    //    //校验此版本试卷今日是否已经推送，若今日已经推送就不在推送
    //    LocalDateTime now = LocalDateTime.now();
    //    CustomerPushHisDO pushHisDO = customerPushHisMapper.lambdaQuery()
    //            .select(CustomerPushHisDO::getId)
    //            .eq(CustomerPushHisDO::getType, type)
    //            .eq(CustomerPushHisDO::getVersionsCode, paperCustomerDO.getPaperVersionsCode())
    //            .eq(CustomerPushHisDO::getCustomerCode, paperCustomerDO.getCustomerCode())
    //            .gt(CustomerPushHisDO::getCreateTime, DateUtil.getFirstTimeOfDay(now))
    //            .lt(CustomerPushHisDO::getCreateTime, DateUtil.getLastTimeOfDay(now))
    //            .one();
    //    if (pushHisDO!=null){
    //        return;
    //    }
    //    //组装参数
    //    SendCustomerPaperMsgReq sendCustomerPaperMsgReq =assembleParams(paperCustomerDO,customerCode,messageTemplateEnum);
    //
    //    if (sendCustomerPaperV2Msg(sendCustomerPaperMsgReq).size()>0){
    //        CustomerPushHisDO customerPushHisDO = new CustomerPushHisDO();
    //        customerPushHisDO.setCustomerCode(paperCustomerDO.getCustomerCode());
    //        customerPushHisDO.setCode(CodeGenerator.TITLE_BLANK_CUSTOMER_PUSH_HIS.getCode());
    //        customerPushHisDO.setCreateBy(userId);
    //        customerPushHisDO.setType(type);
    //        customerPushHisDO.setVersionsCode(paperCustomerDO.getPaperVersionsCode());
    //        customerPushHisMapper.save(customerPushHisDO);
    //    }
    //}

    //private SendCustomerPaperMsgReq assembleParams(PaperCustomerDO paperCustomerDO,String customerCode,MessageTemplateEnum messageTemplateEnum) {
    //    SendCustomerPaperMsgReq sendCustomerPaperMsgReq = new SendCustomerPaperMsgReq();
    //    sendCustomerPaperMsgReq.setMessageTemplateEnum(messageTemplateEnum);
    //    sendCustomerPaperMsgReq.setCustomerCodeList(Collections.singletonList(paperCustomerDO.getCustomerCode()));
    //    //试卷名称
    //    PaperVersionsDO paperVersionsDO = paperVersionsMapper.getByCode(paperCustomerDO.getPaperVersionsCode());
    //    if (paperVersionsDO!=null){
    //        sendCustomerPaperMsgReq.setPaperName(paperVersionsDO.getPaperName());
    //    }
    //    if (paperCustomerDO.getEntranceCode()!=null){
    //        //关联信息
    //        Map<String, RelevanceInfo> relevanceInfoMap = paperService.getRelevanceInfoByEntranceCode(Collections.singletonList(paperCustomerDO.getEntranceCode()));
    //        RelevanceInfo relevanceInfo = relevanceInfoMap.get(paperCustomerDO.getEntranceCode());
    //        if (relevanceInfo!=null){
    //            sendCustomerPaperMsgReq.setLiveOrCourseName(relevanceInfo.getRelevanceName());
    //        }
    //    }
    //    if (customerCode!=null){
    //        GetMonitorGroupHighestIdentityReq identityReq = new GetMonitorGroupHighestIdentityReq();
    //        identityReq.setCustomerCodes(Collections.singletonList(customerCode));
    //        identityReq.setLessonCode(paperCustomerDO.getEntranceCode());
    //        List<GetMonitorGroupHighestIdentityResp> identityResps = customerMonitorFeignApi.getMonitorGroupHighestIdentity(identityReq).data();
    //        sendCustomerPaperMsgReq.setPositionName(
    //                CollectionUtils.isNotEmpty(identityResps) && identityResps.get(0).getMonitorGroupHighestIdentityName() != null ?
    //                identityResps.get(0).getMonitorGroupHighestIdentityName() : "桌长");
    //        sendCustomerPaperMsgReq.setPositionCustomerCode(customerCode);
    //        }
    //    return sendCustomerPaperMsgReq;
    //}

    private void syncInsertCustomerPaperAnswer(String paperCustomerCode, SubmitCustomerPaperReq req, List<SubmitCustomerTitleInfo> submitCustomerTitleInfos,Long userId) {
        List<PaperCustomerAnswerDO> paperCustomerAnswerDOS = paperCustomerAnswerMapper.lambdaQuery()
                .eq(PaperCustomerAnswerDO::getPaperCustomerCode, paperCustomerCode).list();
        if (CollectionUtils.isEmpty(paperCustomerAnswerDOS)) {
            return;
        }
        Map<String, SubmitCustomerTitleInfo> titleMap = new HashMap<>();
        submitCustomerTitleInfos.forEach(info -> titleMap.put(info.getTitleCode(), info));

        List<TitleCustomerAnswerDO> titleCustomerAnswerDOS = new ArrayList<>();
        List<TitleBannerDO> titleBannerDOS = new ArrayList<>();
        //清除之前客户答案图片素材
        LambdaUpdateWrapper<TitleBannerDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(TitleBannerDO::getRelevanceCode,paperCustomerCode);
        wrapper.eq(TitleBannerDO::getContentType, TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_CUSTOMER_ANSWER);
        titleBannerMapper.remove(wrapper, userId);

        paperCustomerAnswerDOS.forEach(e -> {
            SubmitCustomerTitleInfo customerAnswers = titleMap.get(e.getTitleCode());
            if (customerAnswers == null) {
                return;
            }
            customerAnswers.getSubmitCustomerInfos().forEach(o -> {
                TitleCustomerAnswerDO titleCustomerAnswerDO = new TitleCustomerAnswerDO();
                titleCustomerAnswerDO.setCreateBy(userId);
                titleCustomerAnswerDO.setCreateTime(LocalDateTime.now());
                titleCustomerAnswerDO.setCode(CodeGenerator.TITLE_BANK_TITLE_CUSTOMER_ANSWER_CODE.getCode());
                titleCustomerAnswerDO.setTitleCode(e.getTitleCode());
                titleCustomerAnswerDO.setPaperCustomerCode(e.getPaperCustomerCode());
                titleCustomerAnswerDO.setPaperCode(req.getPaperCode());
                titleCustomerAnswerDO.setTitleVersionsCode(e.getTitleVersionsCode());
                titleCustomerAnswerDO.setPaperVersionsCode(e.getPaperVersionsCode());
                if (o.getName() != null) {
                    titleCustomerAnswerDO.setAnswer(o.getName());
                }
                if (o.getAnswerSort() != null) {
                    titleCustomerAnswerDO.setAnswerSort(o.getAnswerSort());
                }
                if (o.getFlowImg()!=null){
                    titleCustomerAnswerDO.setFlowImg(o.getFlowImg());
                    titleCustomerAnswerDO.setFlowText(o.getFlowText());
                }
                if (o.getCustomerExcelUrl()!=null){
                    titleCustomerAnswerDO.setCustomerExcelUrl(o.getCustomerExcelUrl());
                }
//                if(o.getAnnexUrl()!=null){
//                    titleCustomerAnswerDO.setAnnexUrl(o.getAnnexUrl());
//                }
                titleCustomerAnswerDO.setCustomerCode(req.getCustomerCode());
                titleCustomerAnswerDO.setCustomerUserId(userId);
                titleCustomerAnswerDOS.add(titleCustomerAnswerDO);
                //客户答案图片素材
                if (CollectionUtils.isNotEmpty(o.getCustomerAnswerImgList())) {
                    List<String> imgList = o.getCustomerAnswerImgList();
                    for (int index = 0; index < imgList.size(); index++) {
                        String t = imgList.get(index);
                        TitleBannerDO titleBannerDO = new TitleBannerDO();
                        titleBannerDO.setCreateTime(LocalDateTime.now());
                        titleBannerDO.setCreateBy(userId);
                        titleBannerDO.setContentType(TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_CUSTOMER_ANSWER);
                        titleBannerDO.setRelevanceCode(paperCustomerCode);
                        titleBannerDO.setTitleCode(e.getTitleCode());
                        titleBannerDO.setTitleVersionsCode(e.getTitleVersionsCode());
                        titleBannerDO.setCode(CodeGenerator.TITLE_BANK_BANNER_CODE.getCode());
                        titleBannerDO.setMaterialPath(t);
                        titleBannerDO.setMaterialType(TitleConstant.FILE_TYPE_IMG);
                        titleBannerDO.setMaterialSort((long) index);
                        titleBannerDOS.add(titleBannerDO);
                    }
                }
            });
        });
        titleCustomerAnswerMapper.insertBatchSomeColumn(titleCustomerAnswerDOS);
        titleBannerMapper.insertBatchSomeColumn(titleBannerDOS);
    }

    public Map<String, AnswerInfoResp> answerInfo(Map<String, SubmitCustomerTitleInfo> submitCustomerTitleInfoMap, String paperVersionsCode) {
        List<PaperDtlDO> paperDtlDOS = paperDtlMapper.lambdaQuery()
                .eq(PaperDtlDO::getPaperVersionsCode, paperVersionsCode).list();
        if (CollectionUtils.isEmpty(paperDtlDOS)) {
            return new HashMap<>();
        }
        List<String> titleVersionsCodes = paperDtlDOS.stream().filter(Objects::nonNull).map(PaperDtlDO::getTitleVersionsCode).collect(Collectors.toList());
        List<String> titleCodes = paperDtlDOS.stream().filter(Objects::nonNull).map(PaperDtlDO::getTitleCode).collect(Collectors.toList());
        Map<String, List<TitleAnswerDO>> titleAnswerDOMap = titleAnswerMapper.lambdaQuery()
                .in(TitleAnswerDO::getTitleVersionsCode, titleVersionsCodes)
                .in(TitleAnswerDO::getTitleCode, titleCodes).list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleAnswerDO::getTitleCode));

        Map<String, List<TitleOptionDO>> titleOptionMap = titleOptionMapper.lambdaQuery()
                .eq(TitleOptionDO::getIsAnswer,CommonConstant.YES)
                .in(TitleOptionDO::getTitleVersionsCode, titleVersionsCodes)
                .in(TitleOptionDO::getTitleCode, titleCodes).list()
                .stream()
                .collect(Collectors.groupingBy(TitleOptionDO::getTitleCode));

        Map<String, TitleVersionsDO> titleVersionsMap = titleVersionsMapper.lambdaQuery()
                .in(TitleVersionsDO::getTitleCode, titleCodes)
                .in(TitleVersionsDO::getCode, titleVersionsCodes).list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(TitleVersionsDO::getTitleCode, v->v,(v1,v2)->v1));
        //获取交换答案
        Map<String, List<TitleExchangeDO>> exchangeDOMap = titleExchangeMapper.lambdaQuery()
                .in(TitleExchangeDO::getTitleVersionsCode, titleVersionsCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleExchangeDO::getTitleVersionsCode));
        //智能校验答案
        Map<String, List<SmartCheckAnswer>> checkAnswerMap = new HashMap<>();
        Map<String, SmartCheckAnswerV2> checkAnswerV2Map = new HashMap<>();
        if(properties.getGradeWay() == 0) {
            checkAnswerMap = smartCheck(paperDtlDOS,titleAnswerDOMap,submitCustomerTitleInfoMap,exchangeDOMap,titleVersionsMap);
        }else {
            checkAnswerV2Map = smartCheckV2(paperDtlDOS,titleAnswerDOMap,submitCustomerTitleInfoMap,exchangeDOMap,titleVersionsMap);
        }
        Map<String, List<SmartCheckAnswer>> finalCheckAnswerMap = checkAnswerMap;
        Map<String, SmartCheckAnswerV2> finalCheckAnswerV2Map = checkAnswerV2Map;
        return paperDtlDOS.stream().map(e -> {
            AnswerInfoResp resp = new AnswerInfoResp();
            TitleVersionsDO titleVersionsDO = titleVersionsMap.get(e.getTitleCode());
            if (ObjectUtils.isEmpty(titleVersionsDO)) {
                return resp;
            }
            resp.setTitleVersionsCode(titleVersionsDO.getCode());
            resp.setTitleCode(e.getTitleCode());
            resp.setSort(e.getSort());

            SubmitCustomerTitleInfo customerAnswers = submitCustomerTitleInfoMap.get(e.getTitleCode());
            if (!ObjectUtils.isEmpty(customerAnswers)) {// 获取标准答案集合
                List<TitleAnswerDO> titleAnswerDOS = titleAnswerDOMap.get(e.getTitleCode());
                List<TitleOptionDO> titleOptionDOS = titleOptionMap.get(e.getTitleCode());
                //客户答案
                resp.setSubmitCustomerInfos(customerAnswers.getSubmitCustomerInfos());

                switch (titleVersionsDO.getTitleType()) {
                    case TitleConstant.TITLE_TYPE_SINGLE_CHOICE:      //单选题
                        getAnswerInfoRespSingleChoice(titleOptionDOS, resp, customerAnswers, e);
                        break;
                    case TitleConstant.TITLE_TYPE_MORE_CHOICE:        //多选题
                        getAnswerInfoRespMoreChoice(titleOptionDOS, resp, customerAnswers, e);
                        break;
                    case TitleConstant.TITLE_TYPE_ESTIMATE:           //判断题
                        getAnswerInfoRespEstimate(titleOptionDOS, resp, customerAnswers, e);
                        break;
                    case TitleConstant.TITLE_TYPE_FILL:               //填空题
                        if(properties.getGradeWay() == 0) {
                            getAnswerInfoRespFill(titleAnswerDOS, resp, customerAnswers, e,titleVersionsDO,exchangeDOMap, finalCheckAnswerMap);
                        }else {
                            getAnswerInfoRespFillV2(titleAnswerDOS, resp, customerAnswers, e,titleVersionsDO,exchangeDOMap, finalCheckAnswerV2Map);
                        }
                        break;
                    case TitleConstant.TITLE_TYPE_QUESTION_AND_ANSWER://问答题
                        if(properties.getGradeWay() == 0) {
                            getAnswerInfoRespQuestionAndAnswer(resp, customerAnswers, e, titleVersionsDO, finalCheckAnswerMap);
                        }else {
                            getAnswerInfoRespQuestionAndAnswerV2(resp, customerAnswers, e, titleVersionsDO, finalCheckAnswerV2Map);
                        }
                        break;
                }
            }else {
                resp.setScore(0);
                resp.setIsTrue("FALSE");
            }
            return resp;
        }).collect(Collectors.toMap(AnswerInfoResp::getTitleCode, v->v,(v1,v2)->v1));

    }

    private void getAnswerInfoRespQuestionAndAnswerV2(AnswerInfoResp resp, SubmitCustomerTitleInfo customerAnswers, PaperDtlDO e,
                                                      TitleVersionsDO titleVersionsDO,
                                                      Map<String, SmartCheckAnswerV2> checkAnswerMap) {
        resp.setIsTrue("FALSE");
        resp.setScore(0);
        if (MapUtils.isNotEmpty(checkAnswerMap)&&checkAnswerMap.containsKey(titleVersionsDO.getCode())) {
            SmartCheckAnswerV2 smartCheckAnswer = checkAnswerMap.get(titleVersionsDO.getCode());
            if (!ObjectUtils.isEmpty(smartCheckAnswer)){
                resp.setIsTrue(e.getScore().equals(smartCheckAnswer.getScore())?"TRUE":"FALSE");
                resp.setScore(smartCheckAnswer.getScore());
            }

        }
    }

    private void getAnswerInfoRespFillV2(List<TitleAnswerDO> titleAnswerDOS, AnswerInfoResp resp, SubmitCustomerTitleInfo customerAnswers, PaperDtlDO e,
                                         TitleVersionsDO titleVersionsDO, Map<String, List<TitleExchangeDO>> exchangeDOMap,
                                         Map<String, SmartCheckAnswerV2> checkAnswerMap) {
        resp.setIsTrue("FALSE");
        resp.setScore(0);
        int fillNum = (titleAnswerDOS != null) ? titleAnswerDOS.size() : 0;
        // 计算每空多少分
        if (!ObjectUtils.isEmpty(customerAnswers) && CollectionUtils.isNotEmpty(customerAnswers.getSubmitCustomerInfos())&&
                MapUtils.isNotEmpty(checkAnswerMap)&&checkAnswerMap.containsKey(e.getTitleVersionsCode())) {
                SmartCheckAnswerV2 smartCheckAnswerV2 = checkAnswerMap.get(e.getTitleVersionsCode());
                if (!Objects.isNull(smartCheckAnswerV2)){
                    if(TitleConstant.TITLE_BLANK_FILL_TYPE_EXCHANGE.equals(titleVersionsDO.getFillTitleType())){
                        //互换填空题
                        resp.setScore(smartCheckAnswerV2.getScore());
                        resp.setIsTrue(Objects.equals(smartCheckAnswerV2.getScore(), e.getScore()) ?"TRUE":"FALSE");
                    }else {
                        //常规填空题
                        resp.setScore(smartCheckAnswerV2.getScore());
                        resp.setIsTrue(Objects.equals(smartCheckAnswerV2.getScore(), e.getScore()) ?"TRUE":"FALSE");
                        Map<Integer, SmartCheckAnswerDtl> dtlMap = smartCheckAnswerV2.getSmartCheckAnswerDtlList().stream().collect(Collectors.toMap(SmartCheckAnswerDtl::getSort, v -> v, (v1, v2) -> v1));
                        if (CollectionUtils.isNotEmpty(smartCheckAnswerV2.getSmartCheckAnswerDtlList())){
                            List<FillAnswerInfo> fillAnswerInfoList =titleAnswerDOS.stream().map(s->{
                                FillAnswerInfo fillAnswerInfo = new FillAnswerInfo();
                                fillAnswerInfo.setAnswerSort(s.getAnswerSort());
                                if (MapUtils.isNotEmpty(dtlMap)&&dtlMap.containsKey(s.getAnswerSort())){
                                    SmartCheckAnswerDtl dtl = dtlMap.get(s.getAnswerSort());
                                    fillAnswerInfo.setIsTrue(dtl.getIsTrue()==GlobalConstant.Number.ONE_INT ? "TRUE" : "FALSE");
                                }else {
                                    fillAnswerInfo.setIsTrue("FALSE");
                                }
                                return fillAnswerInfo;
                            }).collect(Collectors.toList());
                            resp.setFillAnswerInfos(fillAnswerInfoList);
                            long trueCount = fillAnswerInfoList.stream().filter(f -> f.getIsTrue().equals("TRUE")).count();
                            if (trueCount == fillNum) {
                                resp.setIsTrue("TRUE");
                            } else if (trueCount == GlobalConstant.Number.ZERO_INT) {
                                resp.setIsTrue("FALSE");
                            } else {
                                resp.setIsTrue("HALF");//半对
                            }
                        }
                    }
                }
            }
        }


    private Map<String, SmartCheckAnswerV2> smartCheckV2(List<PaperDtlDO> paperDtlDOS,
                                                         Map<String, List<TitleAnswerDO>> titleAnswerDOMap,
                                                         Map<String, SubmitCustomerTitleInfo> submitCustomerTitleInfoMap,
                                                         Map<String, List<TitleExchangeDO>> exchangeDOMap,
                                                         Map<String, TitleVersionsDO> titleVersionsMap) {
        List<SmartCheckAnswerV2Req> list = new ArrayList<>();
        paperDtlDOS.stream()
                .filter(paperDtl -> titleVersionsMap.containsKey(paperDtl.getTitleCode()))
                .forEach(paperDtl -> {
                    TitleVersionsDO titleVersion = titleVersionsMap.get(paperDtl.getTitleCode());
                    if (titleVersion == null|| (!TitleConstant.TITLE_TYPE_FILL.equals(titleVersion.getTitleType())&&
                            !TitleConstant.TITLE_TYPE_QUESTION_AND_ANSWER.equals(titleVersion.getTitleType()))) return;
                    SubmitCustomerTitleInfo customerInfo = submitCustomerTitleInfoMap.get(paperDtl.getTitleCode());
                    if (customerInfo == null || CollectionUtils.isEmpty(customerInfo.getSubmitCustomerInfos())||
                            StringUtils.isEmpty(customerInfo.getSubmitCustomerInfos().get(0).getName())) {
                        return;
                    }
                    SmartCheckAnswerV2Req smartCheckAnswerV2Req = new SmartCheckAnswerV2Req();
                    String titleCode = paperDtl.getTitleCode();
                    String titleVersionsCode = paperDtl.getTitleVersionsCode();
                    smartCheckAnswerV2Req.setKernelKeyword(StringUtils.defaultString(titleVersion.getKernelKeyword()));
                    smartCheckAnswerV2Req.setTitleType(titleVersion.getTitleType());
                    smartCheckAnswerV2Req.setScore(paperDtl.getScore());
                    smartCheckAnswerV2Req.setTitleStemName(titleVersion.getTitleStemName());
                    smartCheckAnswerV2Req.setAnalysis(titleVersion.getAnalysis());
                    smartCheckAnswerV2Req.setTitleVersionsCode(titleVersionsCode);
                    // 问答题
                    if (TitleConstant.TITLE_TYPE_QUESTION_AND_ANSWER.equals(titleVersion.getTitleType())) {
                        processQaTitleV2(smartCheckAnswerV2Req, titleVersionsCode, titleCode,
                                submitCustomerTitleInfoMap, titleAnswerDOMap);
                    }
                    // 填空题
                    else if (TitleConstant.TITLE_TYPE_FILL.equals(titleVersion.getTitleType())) {
                        if (TitleConstant.TITLE_BLANK_FILL_TYPE_EXCHANGE.equals(titleVersion.getFillTitleType())) {
                            processExchangeFillTitleV2(smartCheckAnswerV2Req, titleVersionsCode, titleCode,
                                    titleVersion.getCode(), submitCustomerTitleInfoMap,
                                    exchangeDOMap,paperDtl);
                        } else {
                            processRegularFillTitleV2(smartCheckAnswerV2Req, titleVersionsCode, titleCode,
                                    submitCustomerTitleInfoMap, titleAnswerDOMap,titleVersion.getAnswerIsFixation());
                        }
                    }
                    list.add(smartCheckAnswerV2Req);
                });
        //智能判断
        List<SmartCheckAnswerV2> smartCheckAnswers = smartCheckAnswerV2(list);
        if (CollectionUtils.isEmpty(smartCheckAnswers)){
            return new HashMap<>();
        }
        return smartCheckAnswers.stream().collect(Collectors.toMap(SmartCheckAnswerV2::getTitleVersionsCode,v->v,(v1,v2)->v1));
    }

    private List<SmartCheckAnswerV2> smartCheckAnswerV2(List<SmartCheckAnswerV2Req> list) {
        if (CollectionUtils.isEmpty(list)){
            return Collections.emptyList();
        }
        List<SmartCheckAnswerV2> result = new ArrayList<>();
        try {
            JSONArray sentenceList = new JSONArray();
            list.forEach(o->{
                JSONObject sentencePair = new JSONObject();
                sentencePair.put("code", o.getTitleVersionsCode());
                sentencePair.put("max_score", o.getScore());
                sentencePair.put("question", o.getTitleStemName());
                sentencePair.put("analysis", o.getAnalysis());
                sentencePair.put("question_type", o.getTitleType());
                JSONArray answer = new JSONArray();
                if (CollectionUtils.isNotEmpty(o.getAnswerV2ReqDtlList())){
                    o.getAnswerV2ReqDtlList().forEach(e->{
                        JSONObject answerRequestBody = new JSONObject();
                        answerRequestBody.put("content",e.getAnswer());
                        answerRequestBody.put("code",e.getSort());
                        answer.add(answerRequestBody);
                    });
                }
                JSONArray customerAnswer = new JSONArray();
                if (CollectionUtils.isNotEmpty(o.getCustomerAnswerV2ReqDtlList())){
                    o.getCustomerAnswerV2ReqDtlList().forEach(e->{
                        JSONObject answerRequestBody = new JSONObject();
                        answerRequestBody.put("content",e.getAnswer());
                        answerRequestBody.put("code",e.getSort());
                        customerAnswer.add(answerRequestBody);
                    });
                }
                sentencePair.put("standard_answer", answer);
                sentencePair.put("student_answer", customerAnswer);
                sentencePair.put("unique_key",o.getTitleVersionsCode());
                sentenceList.add(sentencePair);
            });

            ExecutorService executor = Executors.newFixedThreadPool(200);
            List<Future<JSONObject>> futures = new ArrayList<>();
            for (int i = 0; i < sentenceList.size(); i++) {
                JSONObject req = sentenceList.getJSONObject(i);
                Callable<JSONObject> task = () -> {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Authorization", "Bearer "+properties.getGradeAIKey());

                    Map<String,Object> paramMap=new HashMap<>();
                    String nowTimestatp = LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()+ RandomUtil.createNumberCode(6);
                    paramMap.put("chatId",nowTimestatp);
                    paramMap.put("stream",false);
                    paramMap.put("detail",false);
                    JSONObject param = new JSONObject();
                    param.put("content", JSON.toJSONString(req));
                    param.put("role", "user");
                    paramMap.put("messages",Collections.singletonList(param));
                    paramMap.put("customUid",nowTimestatp);
                    JSONObject paramJsonObject=new JSONObject(paramMap);
                    String resp = WebUtils.postJson(audioProperties.getAudioMatchRateUrl(), paramJsonObject.toJSONString(),headers);
                    JSONArray choices = JSON.parseObject(resp).getJSONArray("choices");
                    String content = choices.getJSONObject(0).getJSONObject("message").getString("content");
                    return JSONObject.parseObject(content);
                };

                futures.add(executor.submit(task));
            }

            // 收集结果
            List<JSONObject> allResults = new ArrayList<>();
            for (Future<JSONObject> future : futures) {
                if(future.get() != null) {
                    allResults.add(future.get());
                }
            }
            allResults.forEach(item -> {
                log.info("智能校验返回参数{}",JSON.toJSONString(item));
                SmartCheckAnswerV2 smartCheckAnswer = new SmartCheckAnswerV2();
                smartCheckAnswer.setTitleVersionsCode(item.getString("uniqueId"));
                double similarity = item.getDouble("overall_similarity");
                smartCheckAnswer.setScore((int) similarity);

                JSONArray standardAnswerArray = item.getJSONArray("student_answer");
                List<SmartCheckAnswerDtl> smartCheckAnswerDtlList = new ArrayList<>();

                standardAnswerArray.forEach(t -> {
                    JSONObject tObj = (JSONObject) t;
                    SmartCheckAnswerDtl dtl = new SmartCheckAnswerDtl();
                    dtl.setSort(tObj.getInteger("code"));
                    dtl.setIsTrue(tObj.getInteger("correct"));
                    smartCheckAnswerDtlList.add(dtl);
                });
                smartCheckAnswer.setSmartCheckAnswerDtlList(smartCheckAnswerDtlList);
                result.add(smartCheckAnswer);
            });

        }catch (Exception e) {
            return new ArrayList<>();
        }
        return result;
    }
    private void processRegularFillTitleV2(SmartCheckAnswerV2Req smartCheckAnswerV2Req,
                                           String titleVersionsCode, String titleCode,
                                           Map<String, SubmitCustomerTitleInfo> submitCustomerTitleInfoMap,
                                           Map<String, List<TitleAnswerDO>> titleAnswerDOMap,
                                           String answerIsFixation) {
        SubmitCustomerTitleInfo customerInfo = submitCustomerTitleInfoMap.get(titleCode);
        if (customerInfo == null || CollectionUtils.isEmpty(customerInfo.getSubmitCustomerInfos())||
                StringUtils.isEmpty(customerInfo.getSubmitCustomerInfos().get(0).getName())) {
            return;
        }

        List<TitleAnswerDO> answers = titleAnswerDOMap.get(titleCode);
        if (CollectionUtils.isEmpty(answers)) {
            return;
        }
        if (CommonConstant.NO.equals(answerIsFixation)){
            smartCheckAnswerV2Req.setAnalysis("答案顺序不固定"+smartCheckAnswerV2Req.getAnalysis());
        }else {
            smartCheckAnswerV2Req.setAnalysis("答案顺序固定"+smartCheckAnswerV2Req.getAnalysis());
        }
        smartCheckAnswerV2Req.setTitleType("standard_answer");
        //标准答案
        List<SmartCheckAnswerV2ReqDtl> answerV2ReqDtlList = new ArrayList<>();
        answerV2ReqDtlList.addAll(answers.stream()
                .filter(answer -> answer != null && answer.getAnswer() != null)
                .map(answer ->  new SmartCheckAnswerV2ReqDtl(answer.getAnswer(),answer.getAnswerSort()))
                .collect(Collectors.toList()));
        smartCheckAnswerV2Req.setAnswerV2ReqDtlList(answerV2ReqDtlList);
        //客户答案
        List<SmartCheckAnswerV2ReqDtl> customerAnswerV2ReqDtlList = new ArrayList<>();
        customerAnswerV2ReqDtlList.addAll(customerInfo.getSubmitCustomerInfos().stream()
                .filter(f -> f.getName() != null&& !StringUtils.isEmpty(f.getName()))
                .map(e ->new SmartCheckAnswerV2ReqDtl(e.getName(),e.getAnswerSort())
                ).collect(Collectors.toList()));
        smartCheckAnswerV2Req.setCustomerAnswerV2ReqDtlList(customerAnswerV2ReqDtlList);
    }

    private void processExchangeFillTitleV2(SmartCheckAnswerV2Req smartCheckAnswerV2Req,
                                            String titleVersionsCode, String titleCode,
                                            String versionCode,
                                            Map<String, SubmitCustomerTitleInfo> submitCustomerTitleInfoMap,
                                            Map<String, List<TitleExchangeDO>> exchangeDOMap,
                                            PaperDtlDO paperDtlDO) {
        // 设置客户答案
        SubmitCustomerTitleInfo customerInfo = submitCustomerTitleInfoMap.get(titleCode);
        if (customerInfo == null || CollectionUtils.isEmpty(customerInfo.getSubmitCustomerInfos())||
                StringUtils.isEmpty(customerInfo.getSubmitCustomerInfos().get(0).getName())) {
            return;
        }
        List<SmartCheckAnswerV2ReqDtl> customerAnswerV2ReqDtlList = new ArrayList<>();
        customerAnswerV2ReqDtlList.add(new SmartCheckAnswerV2ReqDtl(customerInfo.getSubmitCustomerInfos().get(0).getName(),1));
        smartCheckAnswerV2Req.setCustomerAnswerV2ReqDtlList(customerAnswerV2ReqDtlList);
        smartCheckAnswerV2Req.setAnalysis("答案顺序固定"+smartCheckAnswerV2Req.getAnalysis());
        smartCheckAnswerV2Req.setTitleType("standard_answer");
        // 设置交换答案
        List<TitleExchangeDO> exchanges = exchangeDOMap.get(versionCode);
        if (CollectionUtils.isNotEmpty(exchanges)) {
            List<SmartCheckAnswerV2ReqDtl> answerV2ReqDtlList = new ArrayList<>();
            exchanges.stream()
                    .filter(f->!f.getCode().equals(paperDtlDO.getExchangeCode()))
                    .findFirst()
                    .ifPresent(exchange -> answerV2ReqDtlList.add(new SmartCheckAnswerV2ReqDtl(exchange.getExchangeContent(),1)));
            smartCheckAnswerV2Req.setAnswerV2ReqDtlList(answerV2ReqDtlList);
        }
    }

    private void processQaTitleV2(SmartCheckAnswerV2Req smartCheckAnswerV2Req,
                                  String titleVersionsCode, String titleCode,
                                  Map<String, SubmitCustomerTitleInfo> submitCustomerTitleInfoMap,
                                  Map<String, List<TitleAnswerDO>> titleAnswerDOMap) {

        // 设置客户答案
        SubmitCustomerTitleInfo customerInfo = submitCustomerTitleInfoMap.get(titleCode);
        if (customerInfo == null || CollectionUtils.isEmpty(customerInfo.getSubmitCustomerInfos())||
                StringUtils.isEmpty(customerInfo.getSubmitCustomerInfos().get(0).getName())) {
            return;
        }
        smartCheckAnswerV2Req.setTitleVersionsCode(titleVersionsCode);
        List<SmartCheckAnswerV2ReqDtl> customerAnswerV2ReqDtlList = new ArrayList<>();
        customerAnswerV2ReqDtlList.add(new SmartCheckAnswerV2ReqDtl(customerInfo.getSubmitCustomerInfos().get(0).getName(),1));
        smartCheckAnswerV2Req.setCustomerAnswerV2ReqDtlList(customerAnswerV2ReqDtlList);
        smartCheckAnswerV2Req.setTitleType("question");

        // 设置标准答案
        List<TitleAnswerDO> answers = titleAnswerDOMap.get(titleCode);
        if (CollectionUtils.isNotEmpty(answers)) {
            List<SmartCheckAnswerV2ReqDtl> answerV2ReqDtlList = new ArrayList<>();
            answerV2ReqDtlList.add(new SmartCheckAnswerV2ReqDtl(answers.get(0).getAnswer(),1));
            smartCheckAnswerV2Req.setCustomerAnswerV2ReqDtlList(customerAnswerV2ReqDtlList);
            smartCheckAnswerV2Req.setAnswerV2ReqDtlList(answerV2ReqDtlList);
        }


    }


    private Map<String, List<SmartCheckAnswer>> smartCheck(List<PaperDtlDO> paperDtlDOS,
                                                           Map<String, List<TitleAnswerDO>> titleAnswerDOMap,
                                                           Map<String, SubmitCustomerTitleInfo> submitCustomerTitleInfoMap,
                                                           Map<String, List<TitleExchangeDO>> exchangeDOMap,
                                                           Map<String, TitleVersionsDO> titleVersionsMap) {

        List<SmartCheckAnswerReq> checkAnswerReqs = new ArrayList<>();
        paperDtlDOS.stream()
                .filter(paperDtl -> titleVersionsMap.containsKey(paperDtl.getTitleCode()))
                .forEach(paperDtl -> {
                    TitleVersionsDO titleVersion = titleVersionsMap.get(paperDtl.getTitleCode());
                    if (titleVersion == null||!isScoreStandard(titleVersion.getScoreStandard())) return;
                    SubmitCustomerTitleInfo customerInfo = submitCustomerTitleInfoMap.get(paperDtl.getTitleCode());
                    if (customerInfo == null || CollectionUtils.isEmpty(customerInfo.getSubmitCustomerInfos())||
                            StringUtils.isEmpty(customerInfo.getSubmitCustomerInfos().get(0).getName())) {
                        return;
                    }
                    String titleCode = paperDtl.getTitleCode();
                    String titleVersionsCode = paperDtl.getTitleVersionsCode();

                    // 问答题
                    if (TitleConstant.TITLE_TYPE_QUESTION_AND_ANSWER.equals(titleVersion.getTitleType())) {
                        processQaTitle(checkAnswerReqs, titleVersionsCode, titleCode,
                                submitCustomerTitleInfoMap, titleAnswerDOMap);
                    }
                    // 填空题
                    else if (TitleConstant.TITLE_TYPE_FILL.equals(titleVersion.getTitleType())) {
                        if (TitleConstant.TITLE_BLANK_FILL_TYPE_EXCHANGE.equals(titleVersion.getFillTitleType())) {
                            processExchangeFillTitle(checkAnswerReqs, titleVersionsCode, titleCode,
                                    titleVersion.getCode(), submitCustomerTitleInfoMap,
                                    exchangeDOMap);
                        } else {
                            processRegularFillTitle(checkAnswerReqs, titleVersionsCode, titleCode,
                                    submitCustomerTitleInfoMap, titleAnswerDOMap,titleVersion.getAnswerIsFixation());
                        }
                    }
                });
        // 智能校验
        List<SmartCheckAnswer> smartCheckAnswers = smartCheckAnswer(checkAnswerReqs);
        log.info("智能校验:{}{}",checkAnswerReqs,smartCheckAnswers);

        return CollectionUtils.isEmpty(smartCheckAnswers) ?
                new HashMap<>() :
                smartCheckAnswers.stream()
                        .collect(Collectors.groupingBy(SmartCheckAnswer::getTitleVersionsCode));
    }


    private void processQaTitle(List<SmartCheckAnswerReq> checkAnswerReqs,
                                String titleVersionsCode, String titleCode,
                                Map<String, SubmitCustomerTitleInfo> submitCustomerTitleInfoMap,
                                Map<String, List<TitleAnswerDO>> titleAnswerDOMap) {

        // 设置客户答案
        SubmitCustomerTitleInfo customerInfo = submitCustomerTitleInfoMap.get(titleCode);
        if (customerInfo == null || CollectionUtils.isEmpty(customerInfo.getSubmitCustomerInfos())||
                StringUtils.isEmpty(customerInfo.getSubmitCustomerInfos().get(0).getName())) {
            return;
        }
        SmartCheckAnswerReq req = new SmartCheckAnswerReq();
        req.setTitleVersionsCode(titleVersionsCode);
        req.setCustomerAnswer(customerInfo.getSubmitCustomerInfos().get(0).getName());

        // 设置标准答案
        List<TitleAnswerDO> answers = titleAnswerDOMap.get(titleCode);
        if (CollectionUtils.isNotEmpty(answers)) {
            req.setAnswer(answers.get(0).getAnswer());
        }

        checkAnswerReqs.add(req);
    }

    // 处理交换填空题
    private void processExchangeFillTitle(List<SmartCheckAnswerReq> checkAnswerReqs,
                                          String titleVersionsCode, String titleCode,
                                          String versionCode,
                                          Map<String, SubmitCustomerTitleInfo> submitCustomerTitleInfoMap,
                                          Map<String, List<TitleExchangeDO>> exchangeDOMap) {
        // 设置客户答案
        SubmitCustomerTitleInfo customerInfo = submitCustomerTitleInfoMap.get(titleCode);
        if (customerInfo == null || CollectionUtils.isEmpty(customerInfo.getSubmitCustomerInfos())||
                StringUtils.isEmpty(customerInfo.getSubmitCustomerInfos().get(0).getName())) {
            return;
        }
        SmartCheckAnswerReq req = new SmartCheckAnswerReq();
        req.setTitleVersionsCode(titleVersionsCode);
        req.setCustomerAnswer(customerInfo.getSubmitCustomerInfos().get(0).getName());

        // 设置交换答案
        List<TitleExchangeDO> exchanges = exchangeDOMap.get(versionCode);
        if (CollectionUtils.isNotEmpty(exchanges)) {
            exchanges.stream()
                    .findFirst()
                    .ifPresent(exchange -> req.setAnswer(exchange.getExchangeContent()));
        }

        checkAnswerReqs.add(req);
    }

    // 处理常规填空题
    private void processRegularFillTitle(List<SmartCheckAnswerReq> checkAnswerReqs,
                                         String titleVersionsCode, String titleCode,
                                         Map<String, SubmitCustomerTitleInfo> submitCustomerTitleInfoMap,
                                         Map<String, List<TitleAnswerDO>> titleAnswerDOMap,
                                         String answerIsFixation) {
        SubmitCustomerTitleInfo customerInfo = submitCustomerTitleInfoMap.get(titleCode);
        if (customerInfo == null || CollectionUtils.isEmpty(customerInfo.getSubmitCustomerInfos())||
                StringUtils.isEmpty(customerInfo.getSubmitCustomerInfos().get(0).getName())) {
            return;
        }

        List<TitleAnswerDO> answers = titleAnswerDOMap.get(titleCode);
        if (CollectionUtils.isEmpty(answers)) {
            return;
        }
        if (CommonConstant.NO.equals(answerIsFixation)) {
            //答案不固定顺序

            checkAnswerReqs.addAll(customerInfo.getSubmitCustomerInfos().stream()
                    .filter(customer -> customer.getName() != null&& !customer.getName().trim().isEmpty()&& !StringUtils.isEmpty(customer.getName()))
//                    .collect(Collectors.toMap(SubmitCustomerInfo::getName,v -> v,(v1, v2) -> v1))//答案相同仅取第一条数据
//                    .values()
//                    .stream()
                    .flatMap(customer -> answers.stream()
                            .filter(answer -> answer != null && answer.getAnswer() != null)
                            .map(answer -> {
                                SmartCheckAnswerReq req = new SmartCheckAnswerReq();
                                req.setTitleVersionsCode(titleVersionsCode);
                                req.setAnswer(answer.getAnswer());
                                req.setCustomerAnswer(customer.getName());
                                req.setAnswerSort(customer.getAnswerSort());
                                return req;
                            }))
                    .collect(Collectors.toList()));
        } else {
            //答案固定顺序
            Map<Integer, TitleAnswerDO> answerMap = new HashMap<>();
            if (CollectionUtils.isNotEmpty(answers)) {
                answerMap = answers.stream()
                        .collect(Collectors.toMap(TitleAnswerDO::getAnswerSort, v -> v, (v1, v2) -> v1));
            }

            // 处理每个客户答案
            Map<Integer, TitleAnswerDO> finalAnswerMap = answerMap;
            checkAnswerReqs.addAll(customerInfo.getSubmitCustomerInfos().stream()
                    .filter(f -> f.getName() != null&& !StringUtils.isEmpty(f.getName()))
                    .map(customerAnswer->{
                        TitleAnswerDO standardAnswer = finalAnswerMap.get(customerAnswer.getAnswerSort());
                        SmartCheckAnswerReq req = new SmartCheckAnswerReq();
                        req.setTitleVersionsCode(titleVersionsCode);
                        req.setAnswer(standardAnswer.getAnswer());
                        req.setCustomerAnswer(customerAnswer.getName());
                        req.setAnswerSort(customerAnswer.getAnswerSort());
                        return req;
                    }).collect(Collectors.toList()));
        }
    }


    private void getAnswerInfoRespQuestionAndAnswer(AnswerInfoResp resp, SubmitCustomerTitleInfo customerAnswers, PaperDtlDO e,
                                                    TitleVersionsDO titleVersionsDO,
                                                    Map<String, List<SmartCheckAnswer>> checkAnswerMap) {
        resp.setIsTrue("FALSE");
        resp.setScore(0);
        if (!ObjectUtils.isEmpty(customerAnswers) && CollectionUtils.isNotEmpty(customerAnswers.getSubmitCustomerInfos())) {
            String customerAnswerSet = customerAnswers.getSubmitCustomerInfos().get(0).getName();
            if (isScoreStandard(titleVersionsDO.getScoreStandard())){
              //智能校验
                if(customerAnswerSet!=null){
                    if (MapUtils.isNotEmpty(checkAnswerMap)&&checkAnswerMap.containsKey(titleVersionsDO.getCode())){
                        SmartCheckAnswer smartCheckAnswer = checkAnswerMap.get(titleVersionsDO.getCode()).get(0);
                        if (smartCheckAnswer!=null&&smartCheckAnswer.getOverallSimilarity()*100*100>=titleVersionsDO.getScoreStandard()){
                            resp.setIsTrue("TRUE");
                            resp.setScore(e.getScore());
                        }
                    }
                }
            }else {
                // 核心关键词允许为空；没有关键词时无法按关键词判分，保持默认错误/0分
                if (StringUtils.isBlank(titleVersionsDO.getKernelKeyword())) {
                    return;
                }
                // 获取标准关键词集合（多个关键词用“、”分割的）
                Set<String> targetSet = new HashSet<>(Arrays.asList(titleVersionsDO.getKernelKeyword().split("、")));

                if (StringUtils.isNotEmpty(customerAnswerSet)){

                    // 计算每个关键字多少分值
                    int everyKernelKeyword = e.getScore() / targetSet.size();
                    int trueNum = 0;
                    for (String s : targetSet) {
                        if (s.contains("|")) {
                            HashSet<String> sets = new HashSet<>(Arrays.asList(s.split("\\|")));
                            boolean isTrue = sets.stream().anyMatch(customerAnswerSet::contains);
                            if (isTrue) {
                                trueNum += 1;
                            }
                        } else {
                            if (customerAnswerSet.contains(s)) {
                                trueNum += 1;
                            }
                        }
                    }
                    if (targetSet.size() == trueNum) {
                        resp.setIsTrue("TRUE");
                        resp.setScore(e.getScore());
                    } else if (trueNum==GlobalConstant.Number.ZERO_INT){
                        resp.setIsTrue("FALSE");
                        resp.setScore(0);
                    }else {
                        resp.setIsTrue("HALF");
                        resp.setScore(everyKernelKeyword * trueNum);
                    }
                }
            }
        }
    }

    private List<SmartCheckAnswer> smartCheckAnswer(List<SmartCheckAnswerReq> checkAnswerReq) {
        if (CollectionUtils.isEmpty(checkAnswerReq)){
            return Collections.emptyList();
        }
        List<SmartCheckAnswer> result = new ArrayList<>();
        try {
            if (CollectionUtils.isEmpty(checkAnswerReq)){
                return result;
            }

            JSONObject requestBody = new JSONObject();
            JSONArray sentenceList = new JSONArray();
            checkAnswerReq.forEach(o->{
                JSONObject sentencePair = new JSONObject();
                sentencePair.put("code", o.getTitleVersionsCode());
                sentencePair.put("uniqueId", o.getAnswerSort());
                sentencePair.put("sentence1", o.getAnswer());
                sentencePair.put("sentence2", o.getCustomerAnswer());
                sentenceList.add(sentencePair);
            });

            requestBody.put("sentenceList", sentenceList);
            log.info("智能校验客户答案请求参数：param:{},url:{}", JSONObject.toJSON(requestBody),properties.getSmartCheckAnswer());

            List<JSONObject> resList;
            if(properties.getGradeWay() == 0) {
                String response = WebUtils.postJson(properties.getSmartCheckAnswer(), requestBody.toJSONString());
                if (StringUtils.isEmpty(response)) {
                    return result;
                }
                resList = JSON.parseArray(response, JSONObject.class);
            } else {
                resList = grade(sentenceList);
            }

            if (CollectionUtils.isNotEmpty(resList)) {


                resList.forEach(item -> {
                    JSONObject data = item.getJSONObject("data");
                    if (data != null) {
                        SmartCheckAnswer smartCheckAnswer = new SmartCheckAnswer();
                        smartCheckAnswer.setAnswerSort(data.getInteger("uniqueId"));
                        smartCheckAnswer.setTitleVersionsCode(data.getString("code"));
                        smartCheckAnswer.setSentence1(data.getString("sentence1"));
                        smartCheckAnswer.setSentence2(data.getString("sentence2"));
                        smartCheckAnswer.setOverallSimilarity(data.getDouble("overall_similarity"));
                        smartCheckAnswer.setSemanticSimilarity(data.getDouble("semantic_similarity"));
                        smartCheckAnswer.setSentimentSimilarity(data.getDouble("sentiment_similarity"));
                        result.add(smartCheckAnswer);
                    }

//                    SmartCheckAnswer smartCheckAnswer = new SmartCheckAnswer();
//                    smartCheckAnswer.setTitleVersionsCode(item.getString("code"));
//                    smartCheckAnswer.setAnswerSort(item.getInteger("uniqueId"));
//                    smartCheckAnswer.setOverallSimilarity(item.getDouble("overall_similarity"));
//                    result.add(smartCheckAnswer);
                });
            }
        } catch (Exception e) {
            log.error("智能校验客户答案异常", e);
        }
        return result;
    }

    public List<JSONObject> grade(JSONArray sentenceList) {
        try {
            ExecutorService executor = Executors.newFixedThreadPool(200);
            List<Future<JSONObject>> futures = new ArrayList<>();
            for (int i = 0; i < sentenceList.size(); i++) {
                JSONObject req = sentenceList.getJSONObject(i);
                Callable<JSONObject> task = () -> {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Authorization", "Bearer "+properties.getGradeAIKey());


                    Map<String,Object> paramMap=new HashMap<>();
                    String nowTimestatp = LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()+RandomUtil.createNumberCode(6);
                    paramMap.put("chatId",nowTimestatp);
                    paramMap.put("stream",false);
                    paramMap.put("detail",false);
                    JSONObject param = new JSONObject();
                    param.put("content", JSON.toJSONString(req));
                    param.put("role", "user");
                    paramMap.put("messages",Collections.singletonList(param));
                    paramMap.put("customUid",nowTimestatp);
                    JSONObject paramJsonObject=new JSONObject(paramMap);
                    String resp = WebUtils.postJson(audioProperties.getAudioMatchRateUrl(), paramJsonObject.toJSONString(),headers);
                    JSONArray choices = JSON.parseObject(resp).getJSONArray("choices");
                    String content = choices.getJSONObject(0).getJSONObject("message").getString("content");
                    return JSONObject.parseObject(content);
                };

                futures.add(executor.submit(task));
            }

            // 收集结果
            List<JSONObject> allResults = new ArrayList<>();
            for (Future<JSONObject> future : futures) {
                if(future.get() != null) {
                    allResults.add(future.get());
                }
            }
            return allResults;
        } catch (Exception e) {
            return null;
        }

    }

    private boolean isScoreStandard(Integer scoreStandard) {
        if (scoreStandard!=null&&scoreStandard>=0&&scoreStandard<100*100){
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }


    private void getAnswerInfoRespFill(List<TitleAnswerDO> titleAnswerDOS, AnswerInfoResp resp, SubmitCustomerTitleInfo customerAnswers, PaperDtlDO e,
                                       TitleVersionsDO titleVersionsDO, Map<String, List<TitleExchangeDO>> exchangeDOMap,
                                       Map<String, List<SmartCheckAnswer>> checkAnswerMap) {
        resp.setIsTrue("FALSE");
        resp.setScore(0);
        // 计算每空多少分
        int fillNum = (titleAnswerDOS != null) ? titleAnswerDOS.size() : 0;
        int everyScore = (fillNum != 0) ? e.getScore() / fillNum : 0;
        if (!ObjectUtils.isEmpty(customerAnswers) && CollectionUtils.isNotEmpty(customerAnswers.getSubmitCustomerInfos())) {
            List<FillAnswerInfo> fillAnswerInfos = new ArrayList<>();
            if (isScoreStandard(titleVersionsDO.getScoreStandard())) {//存在得分标准情况，智能校验
                haveScoreStandard(fillAnswerInfos,titleVersionsDO,checkAnswerMap,customerAnswers);
            } else {//不存在得分标准情况，常规校验
                noScoreStandard(fillAnswerInfos,titleVersionsDO,titleAnswerDOS,customerAnswers,exchangeDOMap,e,everyScore);
            }
            resp.setFillAnswerInfos(fillAnswerInfos);
            long trueCount = fillAnswerInfos.stream()
                    .filter(f -> f.getIsTrue() != null && f.getIsTrue().equals("TRUE"))
                    .count();
            if (TitleConstant.TITLE_BLANK_FILL_TYPE_EXCHANGE.equals(titleVersionsDO.getFillTitleType())){
                fillNum = 1;//互换填空题填空位置就1个
            }
            if (trueCount == fillNum) {
                resp.setScore(e.getScore());
                resp.setIsTrue("TRUE");
            } else if (trueCount == GlobalConstant.Number.ZERO_INT) {
                resp.setScore(0);
                resp.setIsTrue("FALSE");
            } else {
                resp.setScore(everyScore * (int) trueCount);
                resp.setIsTrue("HALF");//半对
            }
        }
    }

    private void noScoreStandard(List<FillAnswerInfo> fillAnswerInfos,
                                 TitleVersionsDO titleVersionsDO,
                                 List<TitleAnswerDO> titleAnswerDOS,
                                 SubmitCustomerTitleInfo customerAnswers,
                                 Map<String, List<TitleExchangeDO>> exchangeDOMap,
                                 PaperDtlDO e,int everyScore) {
        if (TitleConstant.TITLE_BLANK_FILL_TYPE_EXCHANGE.equals(titleVersionsDO.getFillTitleType())) {
            SubmitCustomerInfo customerInfo = customerAnswers.getSubmitCustomerInfos().get(0);
            if (customerInfo != null) {
                TitleExchangeDO titleExchangeDO = exchangeDOMap.get(titleVersionsDO.getCode()).stream()
                        .filter(f -> !f.getCode().equals(e.getExchangeCode()))
                        .findFirst().orElse(null);
                if (titleExchangeDO != null) {
                    boolean isTure = titleExchangeDO.getExchangeContent().equals(customerInfo.getName());
                    FillAnswerInfo fillAnswerInfo = new FillAnswerInfo();
                    fillAnswerInfo.setAnswerSort(customerInfo.getAnswerSort());
                    fillAnswerInfo.setScore(0);
                    fillAnswerInfo.setIsTrue("FALSE");
                    if (isTure) {
                        fillAnswerInfo.setScore(e.getScore());
                        fillAnswerInfo.setIsTrue("TRUE");
                    }
                    fillAnswerInfos.add(fillAnswerInfo);
                }
            }
        } else {
            if (CommonConstant.NO.equals(titleVersionsDO.getAnswerIsFixation())) {
                // 不固定答案顺序
                customerAnswers.getSubmitCustomerInfos().forEach(n -> {
                    FillAnswerInfo fillAnswerInfo = new FillAnswerInfo();
                    fillAnswerInfo.setScore(0);
                    fillAnswerInfo.setIsTrue("FALSE");
                    fillAnswerInfo.setAnswerSort(n.getAnswerSort());

                    // 使用 Iterator 进行剔除数据
                    Iterator<TitleAnswerDO> iterator = titleAnswerDOS.iterator();
                    while (iterator.hasNext()) {
                        TitleAnswerDO t = iterator.next();
                        boolean isMatch = Arrays.stream(t.getAnswer().split("\\|"))
                                .anyMatch(ans -> ans.equals(n.getName()));
                        if (isMatch) {
                            fillAnswerInfo.setScore(everyScore);
                            fillAnswerInfo.setIsTrue("TRUE");
                            iterator.remove();
                            break;
                        }
                    }
                    fillAnswerInfos.add(fillAnswerInfo);
                });
            }
            else {
                //固定答案顺序
                Map<Integer, SubmitCustomerInfo> customerAnswerMap = customerAnswers.getSubmitCustomerInfos().stream()
                        .collect(Collectors.toMap(SubmitCustomerInfo::getAnswerSort, v->v, (v1, v2) -> v1));
                fillAnswerInfos.addAll(titleAnswerDOS.stream().map(o -> {
                    FillAnswerInfo fillAnswerInfo = new FillAnswerInfo();
                    SubmitCustomerInfo answerInfo = customerAnswerMap.get(o.getAnswerSort());
                    if (answerInfo != null && answerInfo.getName() != null) {
                        String answer = customerAnswerMap.get(o.getAnswerSort()).getName();
                        if (o.getAnswer().contains("|")) {
                            HashSet<String> sets = new HashSet<>(Arrays.asList(o.getAnswer().split("\\|")));
                            boolean isTrue = sets.stream().map(String::trim).anyMatch(answer::equals);
                            if (isTrue) {
                                fillAnswerInfo.setIsTrue("TRUE");
                                fillAnswerInfo.setScore(everyScore);
                            } else {
                                fillAnswerInfo.setIsTrue("FALSE");
                                fillAnswerInfo.setScore(0);
                            }
                        } else {
                            if (!ObjectUtils.isEmpty(answer) && answer.equals(o.getAnswer())) {
                                fillAnswerInfo.setIsTrue("TRUE");
                                fillAnswerInfo.setScore(everyScore);
                            } else {
                                fillAnswerInfo.setIsTrue("FALSE");
                                fillAnswerInfo.setScore(0);
                            }
                        }
                    } else {
                        fillAnswerInfo.setIsTrue("FALSE");
                        fillAnswerInfo.setScore(0);
                    }
                    fillAnswerInfo.setAnswerSort(o.getAnswerSort());
                    return fillAnswerInfo;
                }).collect(Collectors.toList()));
            }
        }
    }

    private void haveScoreStandard(List<FillAnswerInfo> fillAnswerInfos,
                                   TitleVersionsDO titleVersionsDO,
                                   Map<String, List<SmartCheckAnswer>> checkAnswerMap,
                                   SubmitCustomerTitleInfo customerAnswers) {
        if (TitleConstant.TITLE_BLANK_FILL_TYPE_EXCHANGE.equals(titleVersionsDO.getFillTitleType())){
            FillAnswerInfo fillAnswerInfo = new FillAnswerInfo();
            fillAnswerInfo.setAnswerSort(1);
            fillAnswerInfo.setIsTrue("FALSE");
            List<SmartCheckAnswer> smartCheckAnswers = checkAnswerMap.get(titleVersionsDO.getCode());
            if (CollectionUtils.isNotEmpty(smartCheckAnswers)&&
                    smartCheckAnswers.get(0).getOverallSimilarity() * 100 * 100 >= titleVersionsDO.getScoreStandard()) {
                fillAnswerInfo.setIsTrue("TRUE");
            }
            fillAnswerInfos.add(fillAnswerInfo);
        }else {
            fillAnswerInfos.addAll(customerAnswers.getSubmitCustomerInfos().stream().map(c->{
                FillAnswerInfo fillAnswerInfo = new FillAnswerInfo();
                fillAnswerInfo.setIsTrue("FALSE");
                fillAnswerInfo.setAnswerSort(c.getAnswerSort());
                if (checkAnswerMap.containsKey(titleVersionsDO.getCode())) {
                    List<SmartCheckAnswer> smartCheckAnswerList = checkAnswerMap.get(titleVersionsDO.getCode());
                    if (CollectionUtils.isNotEmpty(smartCheckAnswerList)) {
                        SmartCheckAnswer smartCheckAnswer = smartCheckAnswerList.stream()
                                .filter(f -> f.getAnswerSort().equals(c.getAnswerSort()))
                                .max(Comparator.comparing(SmartCheckAnswer::getOverallSimilarity))
                                .orElse(null);
                        if (smartCheckAnswer != null) {
                            if (smartCheckAnswer.getOverallSimilarity() * 100 * 100 >= titleVersionsDO.getScoreStandard()) {

                                fillAnswerInfo.setIsTrue("TRUE");
                                // 更新Map中的列表，移除已经匹配的答案.
                                List<SmartCheckAnswer> updatedList = smartCheckAnswerList.stream()
                                        .filter(f -> !f.getSentence1().equals(smartCheckAnswer.getSentence1()))
                                        .collect(Collectors.toList());
                                checkAnswerMap.put(titleVersionsDO.getCode(), updatedList);
                            }
                        }
                    }
                }
                return fillAnswerInfo;
            }).collect(Collectors.toList()));
        }
    }


    private void getAnswerInfoRespEstimate(List<TitleOptionDO> titleOptionDOS, AnswerInfoResp resp, SubmitCustomerTitleInfo customerAnswers, PaperDtlDO e) {
        if (!ObjectUtils.isEmpty(customerAnswers) && CollectionUtils.isNotEmpty(customerAnswers.getSubmitCustomerInfos())) {
            resp.setIsTrue(customerAnswers.getSubmitCustomerInfos().get(0).getName().equals(titleOptionDOS.get(0).getCode()) ? "TRUE" : "FALSE");
        } else {
            resp.setIsTrue("FALSE");
        }
        resp.setScore("TRUE".equals(resp.getIsTrue()) ? e.getScore() : 0);
    }

    private void getAnswerInfoRespMoreChoice(List<TitleOptionDO> titleOptionDOS, AnswerInfoResp resp, SubmitCustomerTitleInfo customerAnswers, PaperDtlDO e) {
        if (!ObjectUtils.isEmpty(customerAnswers) && CollectionUtils.isNotEmpty(customerAnswers.getSubmitCustomerInfos())) {
            List<String> answerSet = customerAnswers.getSubmitCustomerInfos().stream().map(SubmitCustomerInfo::getName).collect(Collectors.toList());
            List<String> optionCodes = titleOptionDOS.stream().map(TitleOptionDO::getCode).collect(Collectors.toList());
            boolean isEqual = CollectionUtils.isEqualCollection(answerSet, optionCodes);

            resp.setIsTrue(isEqual?"TRUE":"FALSE");
        } else {
            resp.setIsTrue("FALSE");
        }
        resp.setScore("TRUE".equals(resp.getIsTrue()) ? e.getScore() : 0);
    }


    private void getAnswerInfoRespSingleChoice(List<TitleOptionDO> titleOptionDOS, AnswerInfoResp resp, SubmitCustomerTitleInfo customerAnswers, PaperDtlDO e) {
        if (!ObjectUtils.isEmpty(customerAnswers) && CollectionUtils.isNotEmpty(customerAnswers.getSubmitCustomerInfos())) {
            resp.setIsTrue(customerAnswers.getSubmitCustomerInfos().get(0).getName().equals(titleOptionDOS.get(0).getCode()) ? "TRUE" : "FALSE");
        } else {
            resp.setIsTrue("FALSE");
        }
        resp.setScore("TRUE".equals(resp.getIsTrue()) ? e.getScore() : 0);
    }

    public AnswerPaperTitleAnalysisResp answerPaperTitleAnalysis(AnswerPaperTitleAnalysisReq req, Long userId) {
        AnswerPaperTitleAnalysisResp resp = new AnswerPaperTitleAnalysisResp();
        //客户作答试卷信息
        List<CheckPaperCustomerInfoDTO> paperCustomerAnswerDOS = paperCustomerAnswerMapper.myAnswerCard(req.toBeanMap());
        if (ObjectUtils.isEmpty(paperCustomerAnswerDOS)) {
            return resp;
        }
        CheckPaperCustomerInfoDTO checkPaperCustomerInfoDTO = paperCustomerAnswerDOS.get(0);
        if (checkPaperCustomerInfoDTO != null) {
            CopierCopyUtils.convertTo(checkPaperCustomerInfoDTO,resp);
            resp.setMonitorGroupHighestIdentityName(checkPaperCustomerInfoDTO.getCommentIdentityName());
            resp.setTitleNum(paperCustomerAnswerDOS.size());
            resp.setPaperVersionsCode(checkPaperCustomerInfoDTO.getNewPaperVersionsCode()!=null?checkPaperCustomerInfoDTO.getNewPaperVersionsCode():null);//最新的版本，用于重新答题
            resp.setIsOneself(checkPaperCustomerInfoDTO.getCustomerCode().equals(req.getCustomerCode())?CommonConstant.YES:CommonConstant.NO);
            resp.setScore(paperCustomerAnswerDOS.stream().mapToInt(CheckPaperCustomerInfoDTO::getTitleScore).sum());
        }

        //获取试卷详情
        List<TitleInfoReq> titleInfoReqs = paperCustomerAnswerDOS.stream().map(e -> new TitleInfoReq(e.getTitleVersionsCode(),e.getExchangeCode())).collect(Collectors.toList());
        Map<String, GetTitleInfoResp> titleInfoMap = getTitleInfo(titleInfoReqs);
        List<PaperCustomerAnswerDO> paperCustomerAnswerUpdate = new ArrayList<>();

        //获取客户答案
        Map<String, SubmitCustomerTitleInfo> submitCustomerTitleInfoMap = getSubmitCustomerTitleInfo(req.getPaperCustomerCode());
        //获取推荐学习信息
        getRecommendStudyImgMains(paperCustomerAnswerDOS.get(0).getPaperVersionsCode(), resp);
        //客户作答题目信息
        Map<String, AnswerInfoResp> stringAnswerInfoRespMap = answerInfo(submitCustomerTitleInfoMap, paperCustomerAnswerDOS.get(0).getPaperVersionsCode());

        AtomicInteger rowNum = new AtomicInteger(1);
        List<MyAnswerCardResp> myAnswerCardRespList = paperCustomerAnswerDOS.stream().map(e -> {

                    MyAnswerCardResp myAnswerCardResp = new MyAnswerCardResp();
                    //组装客户作答题目信息
                    if (!stringAnswerInfoRespMap.isEmpty()) {
                        AnswerInfoResp answerInfoResp = stringAnswerInfoRespMap.get(e.getTitleCode());
                        if (!ObjectUtils.isEmpty(answerInfoResp)) {
                            CopierCopyUtils.convertTo(answerInfoResp, myAnswerCardResp);
                        }
                    }
                    //如果是随机选题重新排序
                    if (TitleConstant.CHOOSE_TITLE_TYPE_RANDOM.equals(e.getChooseTitleType())) {
                        int currentRow = rowNum.getAndIncrement();
                        myAnswerCardResp.setSort(currentRow);
                    }
                    //题目信息
                    GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(e.getTitleCode());
                    if (!ObjectUtils.isEmpty(getTitleInfoResp)) {
                        CopierCopyUtils.convertTo(getTitleInfoResp, myAnswerCardResp);
                    }
                    //点评
                    if (e.getComment() != null) {
                        myAnswerCardResp.setComment(e.getComment());
                    }
                    //题目分值
                    myAnswerCardResp.setTitleScore(e.getTitleScore());
                    //更新客户作答表
                    PaperCustomerAnswerDO paperCustomerAnswerDO = new PaperCustomerAnswerDO();
                    paperCustomerAnswerDO.setId(e.getId());
                    paperCustomerAnswerDO.setScore(myAnswerCardResp.getScore());
                    paperCustomerAnswerUpdate.add(paperCustomerAnswerDO);

                    return myAnswerCardResp;
                }).sorted(Comparator.comparing(MyAnswerCardResp::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
        int customerScore = myAnswerCardRespList.stream().filter(e -> e.getScore() != null).mapToInt(MyAnswerCardResp::getScore).sum();
        resp.setCustomerScore(customerScore);
        int tureNum = (int) myAnswerCardRespList.stream().filter(e -> e.getIsTrue() != null && e.getIsTrue().equals("TRUE")).count();
        resp.setAccuracy(resp.getTitleNum() != 0 ? tureNum * 100 * 100 / resp.getTitleNum() : 0);
        resp.setMyAnswerCardRespList(myAnswerCardRespList);
        //处理数据
        syncActionPaperData(paperCustomerAnswerUpdate, submitCustomerTitleInfoMap, paperCustomerAnswerDOS, customerScore, req, resp,userId);

        // 客户信息
        List<String> customerCodes = new ArrayList<>();
        customerCodes.add(paperCustomerAnswerDOS.get(0).getCustomerCode());
        if (resp.getCommentCustomerCode()!=null){
            customerCodes.add(resp.getCommentCustomerCode());
        }
        Map<String, GetCustomerKeyInfoFeignResp> customerInfoMap = titleMapper.getCustomerInfo(customerCodes)
                .stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (v1, v2) -> v1));

        if (customerInfoMap.containsKey(paperCustomerAnswerDOS.get(0).getCustomerCode())) {
            GetCustomerKeyInfoFeignResp infoFeignResp = customerInfoMap.get(paperCustomerAnswerDOS.get(0).getCustomerCode());
            if (infoFeignResp!=null){
                resp.setCustomerName(infoFeignResp.getCustomerName());
                resp.setHeadImg(infoFeignResp.getHeadImg());
            }
        }
        if (resp.getCommentCustomerCode()!=null&&customerInfoMap.containsKey(resp.getCommentCustomerCode())){
            GetCustomerKeyInfoFeignResp infoFeignResp = customerInfoMap.get(resp.getCommentCustomerCode());
            if (infoFeignResp!=null){
                resp.setCommentCustomerName(infoFeignResp.getCustomerName());
            }
        }
        return resp;
    }

    private void getRecommendStudyImgMains(String paperVersionsCode, AnswerPaperTitleAnalysisResp resp) {
        List<RecommendStudyDO> recommendStudyDOS = recommendStudyMapper.lambdaQuery()
                .eq(RecommendStudyDO::getSite, TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_SITE_PAPER)
                .eq(RecommendStudyDO::getPaperVersionsCode, paperVersionsCode).list();
        if (CollectionUtils.isEmpty(recommendStudyDOS)){
            resp.setIsHaveRecommendStudy(CommonConstant.NO);
            return;
        }
        resp.setIsHaveRecommendStudy(CommonConstant.YES );
        List<String> imgMainList = recommendStudyDOS.stream().filter(f -> f.getImgMain() != null)
                .map(RecommendStudyDO::getImgMain).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(imgMainList)){
            resp.setRecommendStudyImgMainList(imgMainList);
        }
    }

    private void syncActionPaperData(List<PaperCustomerAnswerDO> paperCustomerAnswerUpdate,Map<String, SubmitCustomerTitleInfo> submitCustomerTitleInfoMap,
                                     List<CheckPaperCustomerInfoDTO> paperCustomerAnswerDOS,int customerScore,
                                     AnswerPaperTitleAnalysisReq req,AnswerPaperTitleAnalysisResp resp,Long userId) {
        //获取客户excel答案链接
        String url = getExportCustomerPaperFixedTemplateUrl(paperCustomerAnswerDOS,submitCustomerTitleInfoMap);
        paperCustomerAnswerMapper.updateBatchById(paperCustomerAnswerUpdate);
        LambdaUpdateWrapper<PaperCustomerDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(PaperCustomerDO::getUpdateBy, userId);
        updateWrapper.set(PaperCustomerDO::getScore, customerScore);
        if (url!=null){
            updateWrapper.set(PaperCustomerDO::getExcelUrl,url);
            resp.setExcelUrl(url);
        }
        updateWrapper.eq(PaperCustomerDO::getCode, req.getPaperCustomerCode());
        paperCustomerMapper.update(updateWrapper);
    }

    private Map<String, SubmitCustomerTitleInfo> getSubmitCustomerTitleInfo(String paperCustomerCode) {

        Map<String, SubmitCustomerTitleInfo> resultMap = new HashMap<>();
        Map<String, List<TitleCustomerAnswerDO>> titleCustomerAnswerDOMap = titleCustomerAnswerMapper.lambdaQuery()
                .eq(TitleCustomerAnswerDO::getPaperCustomerCode, paperCustomerCode)
                .list()
                .stream()
                .collect(Collectors.groupingBy(TitleCustomerAnswerDO::getTitleCode));

        if (titleCustomerAnswerDOMap.isEmpty()) {
            return resultMap;
        }
        //获取客户答案图片
        Map<String, List<TitleBannerDO>> titleBannerCustomerAnswerMap = titleBannerMapper.lambdaQuery()
                .eq(TitleBannerDO::getRelevanceCode, paperCustomerCode)
                .eq(TitleBannerDO::getContentType, TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_CUSTOMER_ANSWER)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleBannerDO::getTitleCode));

        titleCustomerAnswerDOMap.forEach((titleCode, titleCustomerAnswerDOs) -> {
            SubmitCustomerTitleInfo submitCustomerTitleInfo = new SubmitCustomerTitleInfo();
            submitCustomerTitleInfo.setTitleCode(titleCode);
            List<SubmitCustomerInfo> submitCustomerInfos = titleCustomerAnswerDOs.stream()
                    .filter(Objects::nonNull)
                    .map(t -> {
                        SubmitCustomerInfo submitCustomerInfo = new SubmitCustomerInfo();
                        submitCustomerInfo.setName(t.getAnswer());
                        submitCustomerInfo.setAnswerSort(t.getAnswerSort());
                        submitCustomerInfo.setFlowText(t.getFlowText());
                        submitCustomerInfo.setFlowImg(t.getFlowImg());
                        submitCustomerInfo.setCustomerExcelUrl(t.getCustomerExcelUrl());
//                        submitCustomerInfo.setAnnexUrl(t.getAnnexUrl());
                        if (titleBannerCustomerAnswerMap.containsKey(t.getTitleCode())){
                            List<TitleBannerDO> titleBannerDOS = titleBannerCustomerAnswerMap.get(t.getTitleCode());
                            if (CollectionUtils.isNotEmpty(titleBannerDOS)){
                                submitCustomerInfo.setCustomerAnswerImgList(titleBannerDOS.stream()
                                        .sorted(Comparator.comparing(TitleBannerDO::getMaterialSort, Comparator.nullsLast(Comparator.naturalOrder())))
                                        .map(TitleBannerDO::getMaterialPath)
                                        .collect(Collectors.toList()));
                            }
                        }
                        return submitCustomerInfo;
                    })
                    .collect(Collectors.toList());
            submitCustomerTitleInfo.setSubmitCustomerInfos(submitCustomerInfos);

            resultMap.put(titleCode, submitCustomerTitleInfo);
        });
        //将答案放入缓存
        //redisClient.setKey(TitleConstant.TITLE_CACHE_CUSTOMER_PAPER_ANSWER + paperCustomerCode, JSON.toJSONString(resultMap.values()), 60 * 60 * 24);
        return resultMap;
    }

    public Boolean copyPaper(CopyPaperReq req,Long userId) {
        PaperDO paperDO = paperMapper.lambdaQuery().eq(PaperDO::getCode, req.getPaperCode()).one();
        if (!ObjectUtils.isEmpty(paperDO)) {
            //试卷
            PaperDO addPaperDO = CopierCopyUtils.convertTo(paperDO, PaperDO.class);
            //拷贝会带入源试卷的 id，需置空让数据库自增重新分配，避免主键冲突
            addPaperDO.setId(null);
            addPaperDO.setCode(CodeGenerator.TITLE_BANK_PAPER_CODE.getShortCode());
            addPaperDO.setPaperName(addPaperDO.getPaperName() + "的副本");
            addPaperDO.setCreateBy(userId);
            addPaperDO.setCreateTime(LocalDateTime.now());
            addPaperDO.setUpdateTime(LocalDateTime.now());
            addPaperDO.setStatus(TitleConstant.PAPER_STATUS_DRAFT);

            //插入试卷版本
            PaperVersionsDO paperVersionsDO = CopierCopyUtils.convertTo(addPaperDO, PaperVersionsDO.class);
            //置空 id，避免带入源试卷版本已存在的 id 导致主键冲突
            paperVersionsDO.setId(null);
            paperVersionsDO.setPaperCode(addPaperDO.getCode());
            paperVersionsDO.setCode(CodeGenerator.TITLE_BANK_PAPER_VERSIONS_CODE.getCode());
            paperVersionsDO.setCreateTime(LocalDateTime.now());
            paperVersionsDO.setCreateBy(userId);
            paperVersionsMapper.save(paperVersionsDO);
            addPaperDO.setPaperVersionsCode(paperVersionsDO.getCode());
            paperMapper.save(addPaperDO);

            //异步插入试卷题目详情和试卷标签
            CompletableFuture.runAsync(() -> insertPaperTitleAndTagCopy(userId, req.getPaperCode(), paperDO.getPaperVersionsCode(),
                    addPaperDO.getCode(), paperVersionsDO.getCode()));
        }
        return Boolean.TRUE;
    }

    public void insertPaperTitleAndTagCopy(Long userId, String oldPaperCode, String oldPaperVersionsCode,
                                           String newPaperCode, String paperVersionsCode) {
        insertPaperTitleCopy(userId, oldPaperCode, oldPaperVersionsCode, newPaperCode, paperVersionsCode);
        insertPaperTagCopy(userId, oldPaperCode, oldPaperVersionsCode, newPaperCode, paperVersionsCode);
        insertRecommendStudyCopy(userId, oldPaperCode, oldPaperVersionsCode, newPaperCode, paperVersionsCode);
        voteService.insertVoteIdentityCopy(userId,oldPaperCode,oldPaperVersionsCode,newPaperCode,paperVersionsCode);
    }

    private Boolean insertRecommendStudyCopy(Long userId, String oldPaperCode, String oldPaperVersionsCode, String newPaperCode, String paperVersionsCode) {
        List<RecommendStudyDO> recommendStudyDOS = recommendStudyMapper.lambdaQuery()
                .eq(RecommendStudyDO::getPaperCode, oldPaperCode)
                .eq(RecommendStudyDO::getPaperVersionsCode, oldPaperVersionsCode)
                .eq(RecommendStudyDO::getSite, TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_SITE_PAPER)
                .list();
        if (CollectionUtils.isNotEmpty(recommendStudyDOS)){
            List<RecommendStudyDO> insertRecommendStudyDOS = recommendStudyDOS.stream().map(e -> {
                RecommendStudyDO recommendStudyDO = CopierCopyUtils.convertTo(e, RecommendStudyDO.class);
                recommendStudyDO.setCode(CodeGenerator.TITLE_BANK_PAPER_RECOMMEND_STUDY.getCode());
                recommendStudyDO.setCreateBy(userId);
                recommendStudyDO.setCreateTime(LocalDateTime.now());
                recommendStudyDO.setUpdateTime(LocalDateTime.now());
                recommendStudyDO.setPaperCode(newPaperCode);
                recommendStudyDO.setPaperVersionsCode(paperVersionsCode);
                return recommendStudyDO;
            }).collect(Collectors.toList());
            recommendStudyMapper.insertBatchSomeColumn(insertRecommendStudyDOS);
        }
        return Boolean.TRUE;
    }

    private Boolean insertPaperTagCopy(Long userId, String oldPaperCode, String oldPaperVersionsCode,
                                       String newPaperCode, String paperVersionsCode) {
        //标签
        List<TitleTagDO> titleTagDOS = titleTagMapper.lambdaQuery()
                .eq(TitleTagDO::getTitleCode, oldPaperCode)
                .eq(TitleTagDO::getVersionsCode, oldPaperVersionsCode).list();
        if (CollectionUtils.isNotEmpty(titleTagDOS)) {
            List<TitleTagDO> newPaperTagDOS = titleTagDOS.stream().map(e -> {
                TitleTagDO titleTagDO = CopierCopyUtils.convertTo(e, TitleTagDO.class);
                titleTagDO.setCode(CodeGenerator.TITLE_BANK_TITLE_TAG_CODE.getCode());
                titleTagDO.setTitleCode(newPaperCode);
                titleTagDO.setVersionsCode(paperVersionsCode);
                titleTagDO.setCreateTime(LocalDateTime.now());
                titleTagDO.setUpdateTime(LocalDateTime.now());
                titleTagDO.setCreateBy(userId);
                return titleTagDO;
            }).collect(Collectors.toList());
            titleTagMapper.insertBatchSomeColumn(newPaperTagDOS);
        }
        return Boolean.TRUE;
    }

    private Boolean insertPaperTitleCopy(Long userId, String oldPaperCode, String oldPaperVersionsCode,
                                         String newPaperCode, String paperVersionsCode) {
        //试卷题目详情
        List<PaperDtlDO> paperDtlDOS = paperDtlMapper.lambdaQuery()
                .eq(PaperDtlDO::getPaperCode, oldPaperCode)
                .eq(PaperDtlDO::getPaperVersionsCode, oldPaperVersionsCode).list();
        if (CollectionUtils.isNotEmpty(paperDtlDOS)) {
            List<PaperDtlDO> newPaperDtlDOS = paperDtlDOS.stream().map(e -> {
                PaperDtlDO paperDtlDO = CopierCopyUtils.convertTo(e, PaperDtlDO.class);
                paperDtlDO.setCode(CodeGenerator.TITLE_BANK_PAPER_DTL_CODE.getCode());
                paperDtlDO.setPaperCode(newPaperCode);
                paperDtlDO.setPaperVersionsCode(paperVersionsCode);
                paperDtlDO.setCreateTime(LocalDateTime.now());
                paperDtlDO.setUpdateTime(LocalDateTime.now());
                paperDtlDO.setCreateBy(userId);
                return paperDtlDO;
            }).collect(Collectors.toList());
            paperDtlMapper.insertBatchSomeColumn(newPaperDtlDOS);
        }
        return Boolean.TRUE;
    }

    public Boolean updatePaper(UpdatePaperReq req,Long userId) {
        //发布状态的试卷不能编辑
        PaperDO paperDO = paperMapper.lambdaQuery().eq(PaperDO::getCode, req.getPaperCode()).one();
        if (ObjectUtils.isEmpty(paperDO)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该试卷不存在");
        }
        //总分值
        int totalScore = 0;
        if (CollectionUtils.isNotEmpty(req.getTitleScoreInfos())) {
            totalScore = req.getTitleScoreInfos().stream().filter(f->f.getScore()!=null).mapToInt(TitleScoreInfo::getScore).sum();
        }
        //校验分值设置
        checkPaperTitleScore(req.getStatus(), req.getTitleScoreInfos(),totalScore);
        //异步处理数据
        int finalTotalScore = totalScore;
        CompletableFuture.runAsync(() -> syncActionData(finalTotalScore, req,paperDO.getPaperVersionsCode(),userId), taskExecutor);
        return Boolean.TRUE;
    }

    private void syncActionData(Integer totalScore, UpdatePaperReq req,String paperVersionsCode,Long userId) {
        //插入试卷版本
        PaperVersionsDO paperVersionsDO = CopierCopyUtils.convertTo(req, PaperVersionsDO.class);
        paperVersionsDO.setScore(totalScore);
        paperVersionsDO.setCode(CodeGenerator.TITLE_BANK_PAPER_VERSIONS_CODE.getCode());
        paperVersionsDO.setCreateTime(LocalDateTime.now());
        paperVersionsDO.setCreateBy(userId);
        paperVersionsMapper.save(paperVersionsDO);

        //插入试卷试题
        insertPaperTitle(req.getTitleScoreInfos(), userId, req.getPaperCode(), paperVersionsDO);
        //插入试卷标签
        insertPaperTag(req.getTags(), userId, req.getPaperCode(), paperVersionsDO);
        //身份
        voteService.addVoteIdentity(req.getIdentityCodes(), req.getPaperCode(),paperVersionsDO.getCode(), userId);
        //插入推荐学习-手动关联
        insertRecommendStudy(req.getRecommendStudyReqs(), userId, req.getPaperCode(),paperVersionsDO.getCode(),TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_WAY_HAND);
        //插入推荐学习-智能关联
        insertRecommendStudy(req.getSmartRecommendStudyReqs(), userId, req.getPaperCode(),paperVersionsDO.getCode(),TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_WAY_SMART);
        //修改试卷
        updateNewPaper(req, paperVersionsDO,userId);

        //校验课中作业是否有关联的次试卷，如果关联了更新最新的试卷、问卷版本
        checkTestRelevance(paperVersionsCode,paperVersionsDO.getCode());
    }

    public void checkTestRelevance(String oldVersionsCode, String newVersionsCode) {
        List<TitleBlankRelevanceCourseDO> relevanceCourseDOS = titleBlankRelevanceCourseManager.lambdaQuery()
                .in(TitleBlankRelevanceCourseDO::getBelongModule,
                        TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER,
                        TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE,
                        TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_SURVEY_VOTE)
                .eq(TitleBlankRelevanceCourseDO::getProductType, TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE)
                .eq(TitleBlankRelevanceCourseDO::getRelevanceCode, oldVersionsCode)
                .list();
        if (CollectionUtils.isNotEmpty(relevanceCourseDOS)){
            titleBlankRelevanceCourseManager.lambdaUpdate()
                    .set(TitleBlankRelevanceCourseDO::getRelevanceCode,newVersionsCode)
                    .in(TitleBlankRelevanceCourseDO::getCode, relevanceCourseDOS.stream().map(TitleBlankRelevanceCourseDO::getCode).collect(Collectors.toList()))
                    .update();
        }
    }

    private Boolean updateNewPaper(UpdatePaperReq req, PaperVersionsDO paperVersionsDO, Long userId) {
        return paperMapper.lambdaUpdate()
                .set(PaperDO::getUpdateBy, userId)
                .set(PaperDO::getUpdateTime, LocalDateTime.now())
                .set(PaperDO::getPaperName, req.getPaperName())
                .set(PaperDO::getExplain, req.getExplain())
                .set(PaperDO::getTitleShow, req.getTitleShow())
                .set(PaperDO::getAnswerTime, req.getAnswerTime())
                .set(PaperDO::getIsAnswerShowScore, req.getIsAnswerShowScore())
                .set(PaperDO::getIsJump, req.getIsJump())
                .set(PaperDO::getIsAgainAnswer, req.getIsAgainAnswer())
                .set(PaperDO::getStatus, req.getStatus())
                .set(PaperDO::getOtherConfiguration, req.getOtherConfiguration())
                .set(PaperDO::getIsConfigurationExplain, req.getIsConfigurationExplain())
                .set(PaperDO::getIsConfigurationTime, req.getIsConfigurationTime())
                .set(PaperDO::getPaperVersionsCode, paperVersionsDO.getCode())
                .set(PaperDO::getScore, paperVersionsDO.getScore())
                .set(PaperDO::getRelevanceRecommendStudyType,req.getRelevanceRecommendStudyType())
                .set(PaperDO::getSmartRecommendStudyNum, req.getSmartRecommendStudyNum())
                .set(PaperDO::getTitleTemplateUrl, req.getTitleTemplateUrl())
                .set(PaperDO::getTitleTemplateName, req.getTitleTemplateName())
                .set(PaperDO::getBelongGroup, req.getBelongGroup())
                .set(PaperDO::getTestType, req.getTestType())
                .set(PaperDO::getChooseTitleType, req.getChooseTitleType())
                .set(PaperDO::getChooseTitleNum, req.getChooseTitleNum())
                .set(PaperDO::getMiniCategory, req.getMiniCategory())
                .set(PaperDO::getPosterUrl, req.getPosterUrl())
                .eq(PaperDO::getCode, req.getPaperCode()).update();
    }

    private Boolean insertPaperTag(List<String> tags, Long userId, String paperCode, PaperVersionsDO paperVersionsDO) {
        if (CollectionUtils.isNotEmpty(tags)) {
            //标签
            List<TitleTagDO> titleTagDOS = tags.stream().map(e -> {
                TitleTagDO titleTagDO = new TitleTagDO();
                titleTagDO.setCode(CodeGenerator.TITLE_BANK_TITLE_TAG_CODE.getCode());
                titleTagDO.setCreateTime(LocalDateTime.now());
                titleTagDO.setCreateBy(userId);
                titleTagDO.setTitleCode(paperCode);
                titleTagDO.setTag(e);
                titleTagDO.setVersionsCode(paperVersionsDO.getCode());
                return titleTagDO;
            }).collect(Collectors.toList());
            titleTagMapper.insertBatchSomeColumn(titleTagDOS);

        }
        return Boolean.TRUE;
    }

    private Boolean insertPaperTitle(List<TitleScoreInfo> titleScoreInfos, Long userId, String paperCode, PaperVersionsDO paperVersionsDO) {
        if (CollectionUtils.isNotEmpty(titleScoreInfos)) {
            List<PaperDtlDO> paperDtlDOS = titleScoreInfos.stream().map(e -> {
                PaperDtlDO paperDtlDO = new PaperDtlDO();
                paperDtlDO.setCode(CodeGenerator.TITLE_BANK_PAPER_DTL_CODE.getCode());
                paperDtlDO.setCreateTime(LocalDateTime.now());
                paperDtlDO.setCreateBy(userId);
                paperDtlDO.setPaperCode(paperCode);
                paperDtlDO.setTitleCode(e.getTitleCode());
                paperDtlDO.setTitleVersionsCode(e.getTitleVersionsCode());
                paperDtlDO.setScore(e.getScore());
                paperDtlDO.setSort(e.getSort());
                paperDtlDO.setPaperVersionsCode(paperVersionsDO.getCode());
                paperDtlDO.setExchangeCode(e.getExchangeCode());
                return paperDtlDO;
            }).collect(Collectors.toList());
            paperDtlMapper.insertBatchSomeColumn(paperDtlDOS);
        }
        return Boolean.TRUE;
    }

    public String generatePaperTwoDimensionCode(GeneratePaperTwoDimensionCode req) {
        AtomicReference<String> url = new AtomicReference<>("");
        try {
            BufferedImage bi = new BufferedImage(req.getWidth(), req.getHeight(), BufferedImage.TYPE_INT_BGR);
            Graphics2D g = bi.createGraphics();
            BufferedImage image = PosterUtil.generateTwoDimensionCode(null, req.getUrl(), req.getWidth(), req.getHeight());
            // 计算二维码图片绘制的位置和大小
            int x = 0;  //  将x设置为0，让二维码图片水平居中
            int y = 0;  //  将y设置为0，让二维码图片垂直居中
            int width = req.getWidth();  //  将宽度设置为整个尺寸的宽度
            int height = req.getHeight();  //  将高度设置为整个尺寸的高度
            g.drawImage(image, x, y, width, height, null);
            g.dispose();

            try (ByteArrayOutputStream imgOut = new ByteArrayOutputStream()) {
                ImageIO.write(bi, "jpg", imgOut);
                byte[] content = imgOut.toByteArray();
                String key = "system/common/" + DateUtil.format(LocalDateTime.now(), DateUtil.YYYYMMDD) + "/" + snowflakeIdGenerator.nextId() + ".jpg";
                StorageUploadResult uploadResult = fileStorageService.upload(key, content);
                url.set(uploadResult.getUrl());
            }
        } catch (Exception e) {
            log.error("生成二维码失败", e);
        }
        return url.get();
    }

    public List<TestRecordResp> testRecord(TestRecordReq req) {
        IPage<TestRecordDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(VoteRecordReq.class, "t.create_time");
        //获取当前客户所有待签到、已签到的课期
        //List<GetAllLessonByCustomerCodeResp> data = offLineLessonFeignApi.getAllLessonByCustomerCode(new CodeEntity(req.getCustomerCode())).data();
        //List<String> lessonCodeList = CollectionUtils.isNotEmpty(data) ? data.stream().map(GetAllLessonByCustomerCodeResp::getLessonCode).collect(Collectors.toList()) : Collections.emptyList();
        //params.put("lessonCodeList", lessonCodeList);
        page =  paperCustomerMapper.testRecord(page,params);
        if (CollectionUtils.isEmpty(page.getRecords())){
            return Collections.emptyList();
        }
        List<String> entranceCodes = page.getRecords().stream().map(TestRecordDTO::getEntranceCode).distinct().collect(Collectors.toList());
        List<String> surveyVoteVersionsCodes = page.getRecords().stream().map(TestRecordDTO::getPaperVersionsCode).distinct().collect(Collectors.toList());
        //关联信息
        Map<String, RelevanceInfo> relevanceInfoMap = getRelevanceInfoByEntranceCode(entranceCodes);

        //需要显示分数的调研问卷版本编码
        List<String> isShowScore = surveyVoteService.getIsShowScoreMap(surveyVoteVersionsCodes);
        return page.convert(e -> {
            TestRecordResp resp = CopierCopyUtils.convertTo(e, TestRecordResp.class);
            resp.setEntranceSourceName(systemCacheService.getDictNameByCode(e.getEntranceSource()));
            if (e.getEntranceCode()!=null){
                RelevanceInfo relevanceInfo = relevanceInfoMap.get(e.getEntranceCode());
                if (!ObjectUtils.isEmpty(relevanceInfo)){
                    resp.setRelevanceType(relevanceInfo.getRelevanceType());
                    resp.setRelevanceName(relevanceInfo.getRelevanceName());
                }
            }
            if (StringUtils.isNotBlank(e.getPaperCode()) && e.getPaperCode().length() >= GlobalConstant.Number.TWO_INT) {
                String str = e.getPaperCode().substring(GlobalConstant.Number.ZERO_INT, GlobalConstant.Number.TWO_INT);
                if ("SJ".equals(str)) {
                    resp.setPaperType(GlobalConstant.Number.ONE_INT);
                } else if ("WJ".equals(str)) {
                    resp.setPaperType(GlobalConstant.Number.TWO_INT);
                }else if ("DY".equals(str)) {
                    resp.setPaperType(GlobalConstant.Number.THREE_INT);
                }
            }
            //是否显示分数
            if (GlobalConstant.Number.TWO_INT == resp.getPaperType()) {
                // 问卷类型：不显示分数
                resp.setScore(null);
            } else if (GlobalConstant.Number.THREE_INT == resp.getPaperType() && !isShowScore.contains(e.getPaperVersionsCode())) {
                // 调研类型：未配置显示分数的版本不显示
                resp.setScore(null);
            } else {
                // 试卷类型 或 允许显示分数的调研类型：计算并格式化分数
                Integer score = e.getScore();
                if (Objects.isNull(score)) {
                    resp.setScore("0");
                } else {
                    BigDecimal scoreDecimal = new BigDecimal(score).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
                    resp.setScore(scoreDecimal.stripTrailingZeros().toPlainString());
                }
            }

            return resp;
        }).getRecords();
    }
    public Map<String, RelevanceInfo> getRelevanceInfoEntrance(List<String> relevanceCodes) {
        if (CollectionUtils.isEmpty(relevanceCodes)) {
            return new HashMap<>();
        }
        Map<String, List<TitleBlankRelevanceCourseDO>> listMap = titleBlankRelevanceCourseManager.lambdaQuery()
                .in(TitleBlankRelevanceCourseDO::getBelongModule,
                        TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER,
                        TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE)
                .in(TitleBlankRelevanceCourseDO::getRelevanceCode, relevanceCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleBlankRelevanceCourseDO::getProductType));

        List<RelevanceInfo> relevanceInfos = new ArrayList<>();

        // 处理线上课程信息
        processRelevanceInfo(listMap, TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_ONLINE, relevanceInfos);
        // 处理线下课期信息
        processRelevanceInfo(listMap, TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON, relevanceInfos);
        // 处理直播细信息
        processRelevanceInfo(listMap, TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_LIVE, relevanceInfos);
        if (CollectionUtils.isEmpty(relevanceInfos)) {
            return Collections.emptyMap();
        }
        return relevanceInfos.stream().collect(Collectors.toMap(RelevanceInfo::getRelevanceCode, v -> v, (v1, v2) -> v1));
    }

    private void processRelevanceInfo(Map<String, List<TitleBlankRelevanceCourseDO>> listMap,
                                      String type,
                                      List<RelevanceInfo> relevanceInfos) {
        List<TitleBlankRelevanceCourseDO> titleBlankRelevanceCourseDOS = listMap.get(type);
        if (CollectionUtils.isNotEmpty(titleBlankRelevanceCourseDOS)) {
            List<String> relevanceCodes = titleBlankRelevanceCourseDOS.stream()
                    .map(TitleBlankRelevanceCourseDO::getRelevanceProductCode)
                    .collect(Collectors.toList());

            if (TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_ONLINE.equals(type)) {
                relevanceInfos.addAll(questionTrackingService.getOnlineCourseName(relevanceCodes));
            } else if (TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON.equals(type)) {
                relevanceInfos.addAll(questionTrackingService.getOfflineLessonName(relevanceCodes));
            } else if (TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_LIVE.equals(type)){
                relevanceInfos.addAll(questionTrackingService.getLiveSceneName(relevanceCodes));
            }
        }
    }

    public List<ExportAnswerGradeResp> exportAnswerGrade(CheckAnswerGradeReq req) {
        Map<String, Object> params = getParams(req);
        List<ExportAnswerGradeDTO> page = paperCustomerMapper.exportAnswerGrade(params);
        List<String> customerCodes = page.stream().map(ExportAnswerGradeDTO::getCustomerCode).collect(Collectors.toList());

        List<GetCustomerKeyInfoFeignResp> customerKeyInfos = titleMapper.getCustomerInfo(customerCodes);
        Map<String, GetCustomerKeyInfoFeignResp> customerMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(customerKeyInfos)) {
            customerMap = customerKeyInfos.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (k1, k2) -> k1));
        }
        Map<String, GetCustomerKeyInfoFeignResp> finalCustomerMap = customerMap;

        //获取分享人名称
        List<String> shareCustomerCodes = page.stream()
                .map(ExportAnswerGradeDTO::getShareCustomerCode)
                .filter(org.springframework.util.StringUtils::hasText)
                .distinct().collect(Collectors.toList());
        Map<String, String> shareCustomerNameMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(shareCustomerCodes)) {
            List<GetCustomerKeyInfoFeignResp> shareCustomerInfos = titleMapper.getCustomerInfo(shareCustomerCodes);
            if (CollectionUtils.isNotEmpty(shareCustomerInfos)) {
                shareCustomerInfos.stream()
                        .filter(f -> f.getCustomerCode() != null && f.getCustomerName() != null)
                        .forEach(f -> shareCustomerNameMap.put(f.getCustomerCode(), f.getCustomerName()));
            }
        }

        return page.stream().map(e -> {
            ExportAnswerGradeResp resp = CopierCopyUtils.convertTo(e, ExportAnswerGradeResp.class);
            if (finalCustomerMap.containsKey(e.getCustomerCode())) {
                GetCustomerKeyInfoFeignResp customerUserInfo = finalCustomerMap.get(e.getCustomerCode());
                //所用时间
                resp.setUseTime(formatTime(e.getUseTime()));
                //时间戳转换
                resp.setSubmitTime(e.getSubmitTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                resp.setCustomerName(customerUserInfo.getCustomerName());
                resp.setMobile(customerUserInfo.getPhone());
                resp.setCustomerUserId(customerUserInfo.getCustomerId());
            }
            //分享人名称
            resp.setShareCustomerName(shareCustomerNameMap.get(e.getShareCustomerCode()));
            return resp;
        }).collect(Collectors.toList());
    }

    public Integer smartChoiceTitleShowTitleNum(SmartChoiceTitleShowTitleNum req) {
        //所有题目
        List<TitleDO> titleDOS = new ArrayList<>();
        List<TitleDO> titleDOSTag = new ArrayList<>();
        List<TitleDO> titleDOSType = new ArrayList<>();

        if (!ObjectUtils.isEmpty(req.getTags())) {//标签筛选
            List<TitleTagDO> titleTagDOS = titleTagMapper.lambdaQuery()
                    .in(TitleTagDO::getTag, req.getTags())
                    .like(TitleTagDO::getTitleCode, "TM%").list();
            if (CollectionUtils.isNotEmpty(titleTagDOS)) {
                List<TitleDO> tagTitleDOList = titleMapper.lambdaQuery().in(TitleDO::getTitleVersionsCode,
                        titleTagDOS.stream().map(TitleTagDO::getVersionsCode).collect(Collectors.toList())).list();
                if (CollectionUtils.isNotEmpty(tagTitleDOList)){
                    titleDOSTag.addAll(tagTitleDOList);
                }
            }
        }
        if (!ObjectUtils.isEmpty(req.getTitleTypes())) {//题型筛选
            List<TitleDO> typeTitleDOList = titleMapper.lambdaQuery().in(TitleDO::getTitleType, req.getTitleTypes()).list();
            if (CollectionUtils.isNotEmpty(typeTitleDOList)){
                titleDOSType.addAll(typeTitleDOList);
            }
        }

        if (CollectionUtils.isNotEmpty(titleDOSTag) && CollectionUtils.isEmpty(titleDOSType)) {
            titleDOS.addAll(titleDOSTag);
        } else if (CollectionUtils.isEmpty(titleDOSTag) && CollectionUtils.isNotEmpty(titleDOSType)) {
            titleDOS.addAll(titleDOSType);
        } else if (CollectionUtils.isNotEmpty(titleDOSTag) && CollectionUtils.isNotEmpty(titleDOSType)) {
            titleDOS.addAll(getCommonDO(titleDOSTag, titleDOSType));
        } else if (CollectionUtils.isEmpty(req.getTags()) && CollectionUtils.isEmpty(req.getTitleTypes())) {
            List<TitleDO> allTitleDOList = titleMapper.lambdaQuery()
                    .in(TitleDO::getTitleType,
                            TitleConstant.TITLE_TYPE_SINGLE_CHOICE,
                            TitleConstant.TITLE_TYPE_MORE_CHOICE,
                            TitleConstant.TITLE_TYPE_ESTIMATE,
                            TitleConstant.TITLE_TYPE_FILL,
                            TitleConstant.TITLE_TYPE_QUESTION_AND_ANSWER)
                    .list();
            titleDOS.addAll(allTitleDOList);
        }
        if (CollectionUtils.isEmpty(titleDOS)){
            return 0;
        }
        titleDOS = titleDOS.stream().distinct().collect(Collectors.toList());
        //过滤掉已存在的题目
        if (CollectionUtils.isNotEmpty(req.getExistTitleCodes())) {
            titleDOS = titleDOS.stream()
                    .filter(title -> !req.getExistTitleCodes().contains(title.getCode()))
                    .collect(Collectors.toList());
        }
        return (int) titleDOS.stream().map(TitleDO::getCode).count();
    }
    private List<TitleDO> getCommonDO(List<TitleDO> titleDOSTag, List<TitleDO> titleDOSType) {
        Set<String> titleDOSTypeSet = titleDOSType.stream().map(TitleDO::getCode).collect(Collectors.toSet());
        return titleDOSTag.stream()
                .filter(f->titleDOSTypeSet.contains(f.getCode()))
                .collect(Collectors.toList());
    }

    public Boolean deletePaperTestRecord(CodeRequest codeEntity, Long userId) {
        return paperCustomerMapper.lambdaUpdate()
                .set(PaperCustomerDO::getDeleted, 1)
                .set(PaperCustomerDO::getUpdateTime, LocalDateTime.now())
                .set(PaperCustomerDO::getUpdateBy, userId)
                .eq(PaperCustomerDO::getCode, codeEntity.getCode())
                .update();
    }

    public List<String> getPaperCodesByPaperName(CodeRequest req) {
        return paperMapper.lambdaQuery()
                .select(PaperDO::getCode)
                .like(PaperDO::getPaperName, req.getCode())
                .list()
                .stream()
                .map(PaperDO::getCode)
                .collect(Collectors.toList());
    }

    public List<AddTestPaperListResp> addTestPaperList(AddTestPaperListReq req) {
        Map<String, Object> params = req.toBeanMap(AddTestPaperListReq.class, "p.create_time");
        return CopierCopyUtils.convertTo(paperMapper.addTestPaperList(params), AddTestPaperListResp.class);
    }

    private Map<String, Long> getLessonRelevanceNum(List<String> lessonCodes) {
        //作业数=关联的试卷数+投票问卷数
        return titleBlankRelevanceCourseManager.lambdaQuery()
                .in(TitleBlankRelevanceCourseDO::getRelevanceProductCode, lessonCodes)
                .in(TitleBlankRelevanceCourseDO::getBelongModule
                        , TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER
                        , TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        TitleBlankRelevanceCourseDO::getRelevanceProductCode,
                        Collectors.counting()));
    }

    public TestOfflineLessonDtlResp testOfflineLessonDtl(TestOfflineLessonDtlReq req) {
        TestOfflineLessonDtlResp resp = new TestOfflineLessonDtlResp();
        //GetLessonClassJobReq jobReq = new GetLessonClassJobReq();
        //jobReq.setCode(req.getCustomerCode());
        //if (req.getLessonCode() != null) {
        //    jobReq.setLessonCode(req.getLessonCode());
        //}
        //List<GetLessonClassJobResp> lessonClassJobResps = offLineLessonFeignApi.getLessonClassJob(jobReq).data();
        //if (CollectionUtils.isEmpty(lessonClassJobResps)) {
        //    return resp;
        //}
        ////身份优先级：课期讲师>助教>班长团组织身份>桌长
        //GetLessonClassJobResp getLessonClassJobResp = lessonClassJobResps.stream()
        //        .filter(f -> f.getType() == 4)  // 优先选择“讲师”
        //        .findFirst()
        //        .orElseGet(() -> lessonClassJobResps.stream() // 其次“助教”
        //                .filter(f -> f.getType() == 2)
        //                .findFirst()
        //                .orElseGet(() -> lessonClassJobResps.stream() // 其次“班长团组织身份”
        //                        .filter(f -> f.getType() == 3)
        //                        .findFirst()
        //                        .orElseGet(() -> lessonClassJobResps.stream() // 最后“桌长”
        //                                .filter(f -> f.getType() == 1)
        //                                .findFirst()
        //                                .orElse(null))));
        //
        //if (ObjectUtils.isEmpty(getLessonClassJobResp)){
        //    return resp;
        //}
        ////班长团身份
        //if (3 == getLessonClassJobResp.getType()) {
        //    GetMonitorGroupHighestIdentityReq identityReq = new GetMonitorGroupHighestIdentityReq();
        //    identityReq.setCustomerCodes(Collections.singletonList(req.getCustomerCode()));
        //    if (req.getLessonCode() != null) {
        //        identityReq.setLessonCode(req.getLessonCode());
        //    }
        //    List<GetMonitorGroupHighestIdentityResp> identityResps = customerMonitorFeignApi.getMonitorGroupHighestIdentity(identityReq).data();
        //    if (CollectionUtils.isNotEmpty(identityResps)
        //            && CommonConstant.YES.equals(identityResps.get(GlobalConstant.Number.ZERO_INT).getIsComment())) {
        //        resp.setIsComment(Boolean.TRUE);
        //    }
        //}
        //CopierCopyUtils.convertTo(getLessonClassJobResp, resp);
        //
        ////获取详细地址  省、市、区
        //resp.setAddressDtl(getLessonAddress(getLessonClassJobResp));
        //
        ////推送
        //List<String> pushVersionsList = pushInfo(getLessonClassJobResp.getOfflineLessonCode());
        //
        ////关联试卷和问卷信息
        //resp.setRelevancePaperOrVoteInfos(getRelevancePaperAndVoteInfo(getLessonClassJobResp.getOfflineLessonCode()
        //        , getLessonClassJobResp.getPeopleNum(), getLessonClassJobResp.getOfflineCourseCode(),getLessonClassJobResp.getCustomerCodes(),pushVersionsList));
        return resp;
    }

    private List<String> pushInfo(String offlineLessonCode) {
        return paperPushHisMapper.lambdaQuery().eq(PaperPushHisDO::getRelationCode,offlineLessonCode).list()
                .stream().filter(Objects::nonNull)
                .map(PaperPushHisDO::getPaperVersionsCode)
                .collect(Collectors.toList());
    }

    //private String getLessonAddress(GetLessonClassJobResp getLessonClassJobResp) {
    //    Map<String, String> addressMap = zoneFeignApi
    //            .getZoneNameByCodes(new CodesEntity(getSpliceAreaCode(getLessonClassJobResp)))
    //            .getResultNotNull("获取省市区名称接口调用失败,method:getAreaNameByCode,code:{}", getSpliceAreaCode(getLessonClassJobResp)).stream()
    //            .collect(Collectors.toMap(GetZoneNameByCodesResp::getCode, GetZoneNameByCodesResp::getAreaName, (k1, k2) -> k1));
    //    if (MapUtils.isEmpty(addressMap)){
    //        return null;
    //    }
    //    //拼装省市区
    //    StringBuilder addressBuilder = new StringBuilder();
    //    if (addressMap.get(getLessonClassJobResp.getCountryCode()) != null) {
    //        addressBuilder.append(addressMap.get(getLessonClassJobResp.getCountryCode())); //国家
    //    }
    //    if (addressMap.get(getLessonClassJobResp.getProvinceCode()) != null) {
    //        addressBuilder.append(addressMap.get(getLessonClassJobResp.getProvinceCode())); //省
    //    }
    //    if (addressMap.get(getLessonClassJobResp.getCityCode()) != null) {
    //        addressBuilder.append(addressMap.get(getLessonClassJobResp.getCityCode())); //市
    //    }
    //    if (addressMap.get(getLessonClassJobResp.getDistrictCode()) != null) {
    //        addressBuilder.append(addressMap.get(getLessonClassJobResp.getDistrictCode())); //区
    //    }
    //    if (getLessonClassJobResp.getAddress()!=null){
    //        addressBuilder.append(getLessonClassJobResp.getAddress());      //详细地址
    //    }
    //    return addressBuilder.toString();
    //}

    //private String getSpliceAreaCode(GetLessonClassJobResp getLessonClassJobResp) {
    //    List<String> areaCodeList = new ArrayList<>();
    //    if (StringUtils.isNotBlank(getLessonClassJobResp.getCountryCode())) {
    //        areaCodeList.add(getLessonClassJobResp.getCountryCode());
    //    }
    //    if (StringUtils.isNotBlank(getLessonClassJobResp.getProvinceCode())) {
    //        areaCodeList.add(getLessonClassJobResp.getProvinceCode());
    //    }
    //    if (StringUtils.isNotBlank(getLessonClassJobResp.getCityCode())) {
    //        areaCodeList.add(getLessonClassJobResp.getCityCode());
    //    }
    //    if (StringUtils.isNotBlank(getLessonClassJobResp.getDistrictCode())) {
    //        areaCodeList.add(getLessonClassJobResp.getDistrictCode());
    //    }
    //    return String.join(GlobalConstant.Symbol.COMMA, areaCodeList);
    //
    //}

    private List<RelevancePaperOrVoteInfo> getRelevancePaperAndVoteInfo(String lessonCode, Integer peopleNum,String courseCode,List<String> customerCodes,List<String> pushVersionsList) {
        List<RelevancePaperOrVoteInfo> resp = new ArrayList<>();
        List<TitleBlankRelevanceCourseDO> relevanceCourseDOS = titleBlankRelevanceCourseManager.lambdaQuery()
                .in(TitleBlankRelevanceCourseDO::getRelevanceProductCode, courseCode)
                .in(TitleBlankRelevanceCourseDO::getBelongModule
                        , TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER
                        , TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE
                        , TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_SURVEY_VOTE)
                .list();
        if (CollectionUtils.isEmpty(relevanceCourseDOS)){
            return resp;
        }
        Map<String, List<String>> codesMap = relevanceCourseDOS.stream().filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleBlankRelevanceCourseDO::getBelongModule,
                        Collectors.mapping(TitleBlankRelevanceCourseDO::getRelevanceCode, Collectors.toList())));

        Map<String, TitleBlankRelevanceCourseDO> relevanceCourseDOMap = relevanceCourseDOS.stream().filter(Objects::nonNull).collect(Collectors.toMap(TitleBlankRelevanceCourseDO::getRelevanceCode, v -> v, (v1, v2) -> v1));

        Map<String, Object> params = new HashMap<>();
            params.put("peopleNum", peopleNum);
            List<String> paperVersionsCodes = codesMap.get(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER);
            if (CollectionUtils.isNotEmpty(paperVersionsCodes)) {
                params.put("paperVersionsCodes", paperVersionsCodes);
                params.put("lessonCode", lessonCode);
                params.put("customerCodes", customerCodes);
                List<RelevancePaperOrVoteInfoDTO> relevancePaperOrVoteInfo = paperMapper.getRelevancePaperInfo(params);
                //获取试卷已答题的客户编码---注：不用sql方式而用此方式是防止数据过大导致长度受限出现异常
                Map<String, List<String>> answerCustomerCodeMap = getAnswerCustomerCodes(paperVersionsCodes,lessonCode,customerCodes);
                if (CollectionUtils.isNotEmpty(relevancePaperOrVoteInfo)){
                    resp.addAll(relevancePaperOrVoteInfo.stream().map(e->{
                        RelevancePaperOrVoteInfo relevancePaperInfo = CopierCopyUtils.convertTo(e, RelevancePaperOrVoteInfo.class);
                        relevancePaperInfo.setStatusName(systemCacheService.getDictNameByCode(e.getStatus()));
                        relevancePaperInfo.setRelevanceModuleName(systemCacheService.getDictNameByCode(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER));
                        relevancePaperInfo.setRelevanceModule(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER);
                        relevancePaperInfo.setIsPush(pushVersionsList.contains(e.getVersionsCode())?CommonConstant.YES:CommonConstant.NO);
                        if (relevanceCourseDOMap.containsKey(e.getVersionsCode())){
                            TitleBlankRelevanceCourseDO relevanceCourseDO = relevanceCourseDOMap.get(e.getVersionsCode());
                            if (!ObjectUtils.isEmpty(relevanceCourseDO)){
                                relevancePaperInfo.setSort(relevanceCourseDO.getSort());
                            }
                        }
                        if (MapUtils.isNotEmpty(answerCustomerCodeMap)&&answerCustomerCodeMap.containsKey(e.getVersionsCode())){
                            relevancePaperInfo.setAnswerCustomerCodes(answerCustomerCodeMap.get(e.getVersionsCode()));
                        }
                        //处理分值
                        if (TitleConstant.CHOOSE_TITLE_TYPE_RANDOM.equals(e.getChooseTitleType())){
                            relevancePaperInfo.setScore("--");
                        }else {
                            Integer score = e.getScore();
                            if (Objects.isNull(score)) {
                                relevancePaperInfo.setScore("0");
                            } else {
                                BigDecimal scoreDecimal = new BigDecimal(score).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
                                relevancePaperInfo.setScore(scoreDecimal.stripTrailingZeros().toPlainString());
                            }
                        }
                        return relevancePaperInfo;
                    }).collect(Collectors.toList()));
                }
            }
            List<String> voteVersionsCodes = codesMap.get(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE);
            if (CollectionUtils.isNotEmpty(voteVersionsCodes)) {
                params.put("voteVersionsCodes", voteVersionsCodes);
                params.put("lessonCode", lessonCode);
                params.put("customerCodes", customerCodes);
                List<RelevancePaperOrVoteInfoDTO> relevancePaperOrVoteInfo = voteMapper.getRelevanceVoteInfo(params);
                if (CollectionUtils.isNotEmpty(relevancePaperOrVoteInfo)){
                    resp.addAll(relevancePaperOrVoteInfo.stream().map(e->{
                        RelevancePaperOrVoteInfo relevanceVoteInfo = CopierCopyUtils.convertTo(e, RelevancePaperOrVoteInfo.class);
                        relevanceVoteInfo.setStatusName(systemCacheService.getDictNameByCode(e.getStatus()));
                        relevanceVoteInfo.setRelevanceModuleName(systemCacheService.getDictNameByCode(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE));
                        relevanceVoteInfo.setRelevanceModule(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE);
                        relevanceVoteInfo.setIsPush(pushVersionsList.contains(e.getVersionsCode())?CommonConstant.YES:CommonConstant.NO);
                        if (relevanceCourseDOMap.containsKey(e.getVersionsCode())){
                            TitleBlankRelevanceCourseDO relevanceCourseDO = relevanceCourseDOMap.get(e.getVersionsCode());
                            if (!ObjectUtils.isEmpty(relevanceCourseDO)){
                                relevanceVoteInfo.setSort(relevanceCourseDO.getSort());
                            }
                        }
                        return relevanceVoteInfo;
                    }).collect(Collectors.toList()));
                }
            }
        List<String> surveyVoteVersionsCodes = codesMap.get(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_SURVEY_VOTE);
        if (CollectionUtils.isNotEmpty(surveyVoteVersionsCodes)) {
            params.put("voteVersionsCodes", surveyVoteVersionsCodes);
            params.put("lessonCode", lessonCode);
            params.put("customerCodes", customerCodes);
            List<RelevancePaperOrVoteInfoDTO> relevancePaperOrVoteInfo = surveyVoteVersionsMapper.getRelevanceVoteInfo(params);
            if (CollectionUtils.isNotEmpty(relevancePaperOrVoteInfo)){
                resp.addAll(relevancePaperOrVoteInfo.stream().map(e->{
                    RelevancePaperOrVoteInfo relevanceVoteInfo = CopierCopyUtils.convertTo(e, RelevancePaperOrVoteInfo.class);
                    relevanceVoteInfo.setStatusName(systemCacheService.getDictNameByCode(e.getStatus()));
                    relevanceVoteInfo.setRelevanceModuleName(systemCacheService.getDictNameByCode(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_SURVEY_VOTE));
                    relevanceVoteInfo.setRelevanceModule(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_SURVEY_VOTE);
                    relevanceVoteInfo.setIsPush(pushVersionsList.contains(e.getVersionsCode())?CommonConstant.YES:CommonConstant.NO);
                    if (relevanceCourseDOMap.containsKey(e.getVersionsCode())){
                        TitleBlankRelevanceCourseDO relevanceCourseDO = relevanceCourseDOMap.get(e.getVersionsCode());
                        if (!ObjectUtils.isEmpty(relevanceCourseDO)){
                            relevanceVoteInfo.setSort(relevanceCourseDO.getSort());
                        }
                    }
                    return relevanceVoteInfo;
                }).collect(Collectors.toList()));
            }
        }

        return resp.stream().sorted(Comparator.comparing(RelevancePaperOrVoteInfo::getSort,Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    private Map<String, List<String>> getAnswerCustomerCodes(List<String> paperVersionsCodes, String lessonCode, List<String> customerCodes) {
        Map<String, List<String>> map = new HashMap<>();
        if (CollectionUtils.isNotEmpty(customerCodes)) {
            map = paperCustomerMapper.lambdaQuery()
                    .eq(PaperCustomerDO::getEntranceCode, lessonCode)
                    .in(PaperCustomerDO::getPaperVersionsCode, paperVersionsCodes)
                    .in(PaperCustomerDO::getCustomerCode, customerCodes)
                    .list()
                    .stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.groupingBy(PaperCustomerDO::getPaperVersionsCode,
                            Collectors.mapping(PaperCustomerDO::getCustomerCode, Collectors.toList())));
        }
        return map;
    }


    @Transactional(rollbackFor = Exception.class)
    public Boolean addTestList(AddTestListReq req, Long userId) {
        if (CollectionUtils.isEmpty(req.getTestPaperAndVoteInfos())){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "请添加试卷或者问卷信息");
        }
        List<TitleBlankRelevanceCourseDO> titleBlankRelevanceCourseDOS = req.getTestPaperAndVoteInfos().stream().map(e -> {
            TitleBlankRelevanceCourseDO relevanceCourseDO = new TitleBlankRelevanceCourseDO();
            relevanceCourseDO.setCode(CodeGenerator.TITLE_BANK_PLAN_TASK_RELEVANCE_COURSE_CODE.getCode());
            relevanceCourseDO.setCreateBy(userId);
            relevanceCourseDO.setCreateTime(LocalDateTime.now());
            relevanceCourseDO.setRelevanceCode(e.getVersionsCode());
            relevanceCourseDO.setRelevanceProductCode(req.getOfflineLessonCode());
            relevanceCourseDO.setProductType(TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON);
            relevanceCourseDO.setBelongModule(e.getBelongModule());
            relevanceCourseDO.setSort(e.getSort());
            return relevanceCourseDO;
        }).collect(Collectors.toList());
        titleBlankRelevanceCourseManager.insertBatchSomeColumn(titleBlankRelevanceCourseDOS);
        return Boolean.TRUE;
    }

    public List<String> getPaperVersionsCodesByPaperName(CodeRequest req) {
        return paperVersionsMapper.lambdaQuery()
                .select(PaperVersionsDO::getCode)
                .like(PaperVersionsDO::getPaperName, req.getCode())
                .list()
                .stream()
                .map(PaperVersionsDO::getCode)
                .collect(Collectors.toList());
    }

    public List<GetPaperInfoByPaperVersionsResp> getPaperInfoByPaperVersions(CodeListRequest req) {
        List<PaperVersionsDO> versionsDOS = paperVersionsMapper.lambdaQuery().in(PaperVersionsDO::getCode, req.getCodes()).list();
        if (CollectionUtils.isEmpty(versionsDOS)){
            return Collections.emptyList();
        }
        return CopierCopyUtils.convertTo(versionsDOS,GetPaperInfoByPaperVersionsResp.class);
    }

    public Boolean addTitleBlankRelevanceInfo(AddTitleBlankRelevanceInfoReq req) {
        TitleBlankRelevanceCourseDO taskRelevanceCourseDO = new TitleBlankRelevanceCourseDO();
        taskRelevanceCourseDO.setUpdateTime(LocalDateTime.now());
        taskRelevanceCourseDO.setCode(CodeGenerator.TITLE_BANK_PLAN_TASK_RELEVANCE_COURSE_CODE.getCode());
        taskRelevanceCourseDO.setRelevanceCode(req.getRelevanceCode());
        taskRelevanceCourseDO.setRelevanceProductCode(req.getRelevanceProductCode());
        taskRelevanceCourseDO.setProductType(req.getProductType());
        taskRelevanceCourseDO.setBelongModule(req.getBelongModule());
        return titleBlankRelevanceCourseManager.save(taskRelevanceCourseDO);
    }

    public QuestionBankShareResp paperShareInfo(String code){

        VoteDO voteDO = voteMapper.lambdaQuery().eq(VoteDO::getVoteVersionsCode, code).one();
        QuestionBankShareResp questionBankShareResp = new QuestionBankShareResp();
        questionBankShareResp.setTitle(voteDO.getVoteName());
        return questionBankShareResp;
    }

    public QuestionBankShareResp InTheCourseShareInfo(QuestionBankShareReq req){

        String paperOrVoteName = null;
        //试卷
        PaperVersionsDO paperVersionsDO = paperVersionsMapper.lambdaQuery().select(PaperVersionsDO::getPaperName).eq(PaperVersionsDO::getCode, req.getCode()).one();
        if (paperVersionsDO!=null){
            paperOrVoteName = paperVersionsDO.getPaperName();
        }
        //问卷
        VoteVersionsDO voteVersionsDO = voteVersionsMapper.lambdaQuery().select(VoteVersionsDO::getVoteName).eq(VoteVersionsDO::getCode, req.getCode()).one();
        if (voteVersionsDO!=null){
            paperOrVoteName = voteVersionsDO.getVoteName();
        }
        //调研问卷
        SurveyVoteVersionsDO surveyVoteVersionsDO = surveyVoteVersionsMapper.lambdaQuery().select(SurveyVoteVersionsDO::getVoteName).eq(SurveyVoteVersionsDO::getCode, req.getCode()).one();
        if (surveyVoteVersionsDO!=null){
            paperOrVoteName = surveyVoteVersionsDO.getVoteName();
        }
        if(paperOrVoteName == null)
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "req.code:" + req.getCode() + ",paper.in.the.course.data.error");

        //GetLessonSignUpCodeInfoResp lessonSignUpCodeInfoResp = offLineLessonFeignApi.getLessonSignUpCodeInfo(new CodeEntity(req.getOfflineLessonCode())).result();
        QuestionBankShareResp questionBankShareResp = new QuestionBankShareResp();
        questionBankShareResp.setPaperName(paperOrVoteName);
        //questionBankShareResp.setLessonName(lessonSignUpCodeInfoResp.getLessonName());
        //questionBankShareResp.setImg(lessonSignUpCodeInfoResp.getCourseImg());
        //if(CollectionUtils.isNotEmpty(lessonSignUpCodeInfoResp.getLecturerNameList())) {
        //    questionBankShareResp.setLecturerName(lessonSignUpCodeInfoResp.getLecturerNameList().size() <= 2
        //            ?StringUtils.join(lessonSignUpCodeInfoResp.getLecturerNameList(), " "):
        //            StringUtils.join(lessonSignUpCodeInfoResp.getLecturerNameList().subList(0,2), " ")+"等");
        //    questionBankShareResp.setMainLecturerHead(lessonSignUpCodeInfoResp.getMainLecturerHead());
        //}
        return questionBankShareResp;
    }

    public List<TestDtlByOfflineCodeResp> testDtlByOfflineCode(CodeRequest req) {
        List<TestDtlByOfflineCodeResp> resps = new ArrayList<>();
        Map<String, List<TitleBlankRelevanceCourseDO>> relevanceCodeMap = titleBlankRelevanceCourseManager.lambdaQuery()
                .in(TitleBlankRelevanceCourseDO::getBelongModule,
                        TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER,
                        TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE,
                        TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_SURVEY_VOTE)
                .eq(TitleBlankRelevanceCourseDO::getProductType, TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE)
                .eq(TitleBlankRelevanceCourseDO::getRelevanceProductCode, req.getCode())
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleBlankRelevanceCourseDO::getBelongModule));
        //试卷
        List<TitleBlankRelevanceCourseDO> paperRelevanceCourseDOS = relevanceCodeMap.get(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER);
        if (CollectionUtils.isNotEmpty(paperRelevanceCourseDOS)){
            List<TestDtlByOfflineCodeResp> paperInfo = getPaperInfo(paperRelevanceCourseDOS);
            if (CollectionUtils.isNotEmpty(paperInfo)){
                resps.addAll(paperInfo);
            }
        }
        //问卷
        List<TitleBlankRelevanceCourseDO> votepaperRelevanceCourseDOS = relevanceCodeMap.get(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE);
        if (CollectionUtils.isNotEmpty(votepaperRelevanceCourseDOS)){
            List<TestDtlByOfflineCodeResp> voteInfo = getVoteInfo(votepaperRelevanceCourseDOS);
            if (CollectionUtils.isNotEmpty(voteInfo)){
                resps.addAll(voteInfo);
            }
        }
        //调研问卷
        List<TitleBlankRelevanceCourseDO> surveyVoteRelevanceCourseDOS = relevanceCodeMap.get(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_SURVEY_VOTE);
        if (CollectionUtils.isNotEmpty(surveyVoteRelevanceCourseDOS)){
            List<TestDtlByOfflineCodeResp> surveyVoteInfo = getSurveyVoteInfo(surveyVoteRelevanceCourseDOS);
            if (CollectionUtils.isNotEmpty(surveyVoteInfo)){
                resps.addAll(surveyVoteInfo);
            }
        }
        return resps.stream().sorted(Comparator.comparing(TestDtlByOfflineCodeResp::getSort,Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    private List<TestDtlByOfflineCodeResp> getSurveyVoteInfo(List<TitleBlankRelevanceCourseDO> surveyVoteRelevanceCourseDOS) {
        List<String> surveyVoteVersionsCodes = surveyVoteRelevanceCourseDOS.stream().map(TitleBlankRelevanceCourseDO::getRelevanceCode).collect(Collectors.toList());
        Map<String, TitleBlankRelevanceCourseDO> courseDOMap = surveyVoteRelevanceCourseDOS.stream().collect(Collectors.toMap(TitleBlankRelevanceCourseDO::getRelevanceCode, v -> v, (v1, v2) -> v1));
        List<SurveyVoteVersionsDO> surveyVoteVersionsDOS = surveyVoteVersionsMapper.lambdaQuery().in(SurveyVoteVersionsDO::getCode, surveyVoteVersionsCodes).list();
        //获取题目数量
        Map<String, Long> getTitleNumMap = getTitleNumForSurveyVote(surveyVoteVersionsCodes);
        if (CollectionUtils.isNotEmpty(surveyVoteVersionsDOS)){
            return surveyVoteVersionsDOS.stream().map(e->{
                TestDtlByOfflineCodeResp resp = new TestDtlByOfflineCodeResp();
                resp.setBelongModuleName(systemCacheService.getDictNameByCode(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_SURVEY_VOTE));
                resp.setBelongModule(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_SURVEY_VOTE);
                resp.setPaperName(e.getVoteName());
                resp.setPaperCode(e.getSurveyVoteCode());
                resp.setStatus(e.getStatus());
                resp.setGmtCreate(e.getCreateTime());
                resp.setRelevanceCode(e.getCode());
                resp.setTitleNum(getTitleNumMap.get(e.getCode())!=null ? getTitleNumMap.get(e.getCode()).intValue() : 0);
                //排序
                if(courseDOMap.containsKey(e.getCode())){
                    TitleBlankRelevanceCourseDO relevanceCourseDO = courseDOMap.get(e.getCode());
                    if (!ObjectUtils.isEmpty(relevanceCourseDO)){
                        resp.setSort(relevanceCourseDO.getSort());
                    }
                }
                return resp;
            }).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private List<TestDtlByOfflineCodeResp> getVoteInfo(List<TitleBlankRelevanceCourseDO> votepaperRelevanceCourseDOS) {
        List<String> voteVersionsCodes = votepaperRelevanceCourseDOS.stream().map(TitleBlankRelevanceCourseDO::getRelevanceCode).collect(Collectors.toList());
        Map<String, TitleBlankRelevanceCourseDO> courseDOMap = votepaperRelevanceCourseDOS.stream().collect(Collectors.toMap(TitleBlankRelevanceCourseDO::getRelevanceCode, v -> v, (v1, v2) -> v1));
        List<VoteVersionsDO> voteVersionsDOS = voteVersionsMapper.lambdaQuery().in(VoteVersionsDO::getCode, voteVersionsCodes).list();
        //获取题目数量
        Map<String, Long> getTitleNumMap = getTitleNum(voteVersionsCodes);
        if (CollectionUtils.isNotEmpty(voteVersionsDOS)){
            return voteVersionsDOS.stream().map(e->{
                TestDtlByOfflineCodeResp resp = new TestDtlByOfflineCodeResp();
                resp.setBelongModuleName(systemCacheService.getDictNameByCode(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE));
                resp.setBelongModule(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE);
                resp.setPaperName(e.getVoteName());
                resp.setPaperCode(e.getVoteCode());
                resp.setStatus(e.getStatus());
                resp.setGmtCreate(e.getCreateTime());
                resp.setRelevanceCode(e.getCode());
                resp.setTitleNum(getTitleNumMap.get(e.getCode())!=null ? getTitleNumMap.get(e.getCode()).intValue() : 0);
                //排序
                if(courseDOMap.containsKey(e.getCode())){
                    TitleBlankRelevanceCourseDO relevanceCourseDO = courseDOMap.get(e.getCode());
                    if (!ObjectUtils.isEmpty(relevanceCourseDO)){
                        resp.setSort(relevanceCourseDO.getSort());
                    }
                }
                return resp;
            }).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private List<TestDtlByOfflineCodeResp> getPaperInfo(List<TitleBlankRelevanceCourseDO> paperRelevanceCourseDOS) {
        List<String> paperVersionsCodes = paperRelevanceCourseDOS.stream().map(TitleBlankRelevanceCourseDO::getRelevanceCode).collect(Collectors.toList());
        Map<String, TitleBlankRelevanceCourseDO> courseDOMap = paperRelevanceCourseDOS.stream().collect(Collectors.toMap(TitleBlankRelevanceCourseDO::getRelevanceCode, v -> v, (v1, v2) -> v1));
        List<PaperVersionsDO> paperVersionsDOS = paperVersionsMapper.lambdaQuery().in(PaperVersionsDO::getCode, paperVersionsCodes).list();
        //获取题目数量
        Map<String, Long> getTitleNumMap = getTitleNum(paperVersionsCodes);
        if (CollectionUtils.isNotEmpty(paperVersionsDOS)){
            return paperVersionsDOS.stream().map(e->{
                TestDtlByOfflineCodeResp resp = CopierCopyUtils.convertTo(e, TestDtlByOfflineCodeResp.class);
                resp.setBelongModuleName(systemCacheService.getDictNameByCode(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER));
                resp.setBelongModule(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER);
                if (TitleConstant.CHOOSE_TITLE_TYPE_RANDOM.equals(e.getChooseTitleType())){
                    resp.setTitleNum(e.getChooseTitleNum());
                    resp.setScore("--");
                }else{
                    resp.setTitleNum(getTitleNumMap.get(e.getCode())!=null ? getTitleNumMap.get(e.getCode()).intValue() : 0);
                    resp.setScore(String.valueOf(e.getScore()));
                }
                resp.setRelevanceCode(e.getCode());
                //排序
                if(courseDOMap.containsKey(e.getCode())){
                    TitleBlankRelevanceCourseDO relevanceCourseDO = courseDOMap.get(e.getCode());
                    if (!ObjectUtils.isEmpty(relevanceCourseDO)){
                        resp.setSort(relevanceCourseDO.getSort());
                    }
                }
                return resp;
            }).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private Map<String, Long> getTitleNum(List<String> versionsCodes) {
        return paperDtlMapper.lambdaQuery().in(PaperDtlDO::getPaperVersionsCode,versionsCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(PaperDtlDO::getPaperVersionsCode,Collectors.counting()));
    }
    private Map<String, Long> getTitleNumForSurveyVote(List<String> versionsCodes) {
        return surveyVoteDtlMapper.lambdaQuery().in(SurveyVoteDtlDO::getSurveyVoteVersionsCode,versionsCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(SurveyVoteDtlDO::getSurveyVoteVersionsCode,Collectors.counting()));
    }

    public Boolean updateOfflineInTest(UpdateOfflineInTestReq req,Long userId) {
        //清除线下课程所有关联的课中作业
        LambdaQueryWrapper<TitleBlankRelevanceCourseDO> relevanceTest = new LambdaQueryWrapper<>();
        relevanceTest.eq(TitleBlankRelevanceCourseDO::getRelevanceProductCode, req.getOfflineCode());
        relevanceTest.in(TitleBlankRelevanceCourseDO::getBelongModule,
                TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER,
                TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE,
                TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_SURVEY_VOTE);
        titleBlankRelevanceCourseManager.remove(relevanceTest, userId);
        //添加新课中作业
        if (CollectionUtils.isNotEmpty(req.getOfflineRelevanceInfoList())){
            List<TitleBlankRelevanceCourseDO> titleBlankRelevanceCourseDOS = req.getOfflineRelevanceInfoList().stream().map(e -> {
                TitleBlankRelevanceCourseDO taskRelevanceCourseDO = new TitleBlankRelevanceCourseDO();
                taskRelevanceCourseDO.setCreateBy(userId);
                taskRelevanceCourseDO.setUpdateTime(LocalDateTime.now());
                taskRelevanceCourseDO.setCode(CodeGenerator.TITLE_BANK_PLAN_TASK_RELEVANCE_COURSE_CODE.getCode());
                taskRelevanceCourseDO.setRelevanceCode(e.getRelevanceCode());
                taskRelevanceCourseDO.setRelevanceProductCode(req.getOfflineCode());
                taskRelevanceCourseDO.setProductType(TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE);
                taskRelevanceCourseDO.setBelongModule(e.getBelongModule());
                taskRelevanceCourseDO.setSort(e.getSort());
                return taskRelevanceCourseDO;
            }).collect(Collectors.toList());
            titleBlankRelevanceCourseManager.insertBatchSomeColumn(titleBlankRelevanceCourseDOS);
        }
        return Boolean.TRUE;
    }

    public Map<String, Integer> testNumByOfflineCourseCodes(CodeListRequest req) {
        return titleBlankRelevanceCourseManager.lambdaQuery()
                .in(TitleBlankRelevanceCourseDO::getRelevanceProductCode, req.getCodes())
                .in(TitleBlankRelevanceCourseDO::getBelongModule
                        , TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER
                        , TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE
                        , TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_SURVEY_VOTE)
                .eq(TitleBlankRelevanceCourseDO::getProductType,TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleBlankRelevanceCourseDO::getRelevanceProductCode, Collectors.summingInt(e -> 1)));
    }

    public CheckIsAnswerResp checkIsAnswer(CheckIsAnswerReq req) {
        CheckIsAnswerResp resp = new CheckIsAnswerResp();
        //试卷
        PaperVersionsDO paperVersionsDO = paperVersionsMapper.lambdaQuery().select(PaperVersionsDO::getCode,PaperVersionsDO::getStatus)
                .eq(PaperVersionsDO::getCode, req.getVersionsCode()).one();
        if (!ObjectUtils.isEmpty(paperVersionsDO)){
            resp.setIsCollecting(TitleConstant.PAPER_STATUS_RELEASE.equals(paperVersionsDO.getStatus())?CommonConstant.YES:CommonConstant.NO);
        }
        //问卷
        VoteVersionsDO voteVersionsDO = voteVersionsMapper.lambdaQuery()
                .select(VoteVersionsDO::getCode,VoteVersionsDO::getStartingTime,VoteVersionsDO::getDeadline,VoteVersionsDO::getStatus)
                .eq(VoteVersionsDO::getCode, req.getVersionsCode()).one();
        if (!ObjectUtils.isEmpty(voteVersionsDO)){
            //是否收集中
            resp.setIsCollecting(TitleConstant.PAPER_STATUS_RELEASE_COLLECTING.equals(voteVersionsDO.getStatus())?CommonConstant.YES:CommonConstant.NO);
        }
        PaperCustomerDO customerDO = paperCustomerMapper.lambdaQuery()
                .eq(PaperCustomerDO::getCustomerCode, req.getCustomerCode())
                .eq(PaperCustomerDO::getPaperVersionsCode, req.getVersionsCode())
                .eq(PaperCustomerDO::getEntranceSource, req.getEntranceSource())
                .eq(StringUtils.isNotBlank(req.getEntranceCode()),PaperCustomerDO::getEntranceCode, req.getEntranceCode())
                .orderByDesc(PaperCustomerDO::getCreateTime)
                .last("limit 1")
                .one();
        if (!ObjectUtils.isEmpty(customerDO)){
            resp.setPaperCustomerCode(customerDO.getCode());
            resp.setIsAnswered(CommonConstant.YES);
        }else {
            resp.setIsAnswered(CommonConstant.NO);
        }
        return resp;
    }
    public SubmitTestConditionResp submitTestCondition(SubmitTestConditionReq req) {
        SubmitTestConditionResp resp = new SubmitTestConditionResp();
        //GetLessonClassJobReq jobReq = new GetLessonClassJobReq();
        //jobReq.setCode(req.getCustomerCode());
        //jobReq.setLessonCode(req.getOfflineLessonCode());
        //List<GetLessonClassJobResp> lessonClassJobResps = offLineLessonFeignApi.getLessonClassJob(jobReq).data();
        //if (CollectionUtils.isEmpty(lessonClassJobResps)) {
        //    return resp;
        //}
        //
        ////身份优先级：课期讲师>助教>班长团组织身份>桌长
        //GetLessonClassJobResp getLessonClassJobResp = lessonClassJobResps.stream()
        //        .filter(f -> f.getType() == 4)  // 优先选择“讲师”
        //        .findFirst()
        //        .orElseGet(() -> lessonClassJobResps.stream() // 其次“助教”
        //                .filter(f -> f.getType() == 2)
        //                .findFirst()
        //                .orElseGet(() -> lessonClassJobResps.stream() // 其次“班长团住址身份”
        //                        .filter(f -> f.getType() == 3)
        //                        .findFirst()
        //                        .orElseGet(() -> lessonClassJobResps.stream() // 最后“桌长”
        //                                .filter(f -> f.getType() == 1)
        //                                .findFirst()
        //                                .orElse(null))));
        //
        //if (ObjectUtils.isEmpty(getLessonClassJobResp) || CollectionUtils.isEmpty(getLessonClassJobResp.getCustomerCodes())) {
        //    return resp;
        //}
        //
        //CopierCopyUtils.convertTo(getLessonClassJobResp, resp);
        //List<String> submitCustomerCodes = new ArrayList<>();
        //List<String> noSubmitCustomerCodes = new ArrayList<>();
        //List<String> allCustomerCodes = new ArrayList<>();
        //
        //// 获取已提交人（试卷、问卷）
        //List<PaperCustomerDO> customerDOS = paperCustomerMapper.lambdaQuery()
        //        .eq(PaperCustomerDO::getPaperCode, req.getPaperOrVoteCode())
        //        .eq(PaperCustomerDO::getEntranceCode, req.getOfflineLessonCode())
        //        .in(PaperCustomerDO::getCustomerCode, getLessonClassJobResp.getCustomerCodes()).list();
        //if (CollectionUtils.isNotEmpty(customerDOS)) {
        //    // 过滤出已提交的客户代码
        //    submitCustomerCodes.addAll(customerDOS.stream()
        //            .filter(f -> f.getSubmitTime() != null)
        //            .map(PaperCustomerDO::getCustomerCode)
        //            .distinct()
        //            .collect(Collectors.toList()));
        //}
        //
        //// 获取已提交人（调研问卷）
        //List<SurveyVoteCustomerDO> surveyVoteCustomerDOS = surveyVoteCustomerMapper.lambdaQuery()
        //        .eq(SurveyVoteCustomerDO::getSurveyVoteCode, req.getPaperOrVoteCode())
        //        .eq(SurveyVoteCustomerDO::getEntranceCode, req.getOfflineLessonCode())
        //        .in(SurveyVoteCustomerDO::getCustomerCode, getLessonClassJobResp.getCustomerCodes()).list();
        //if (CollectionUtils.isNotEmpty(surveyVoteCustomerDOS)) {
        //    // 过滤出已提交的客户代码
        //    submitCustomerCodes.addAll(surveyVoteCustomerDOS.stream()
        //            .filter(f -> CommonConstant.YES.equals(f.getIsSubmit()))
        //            .map(SurveyVoteCustomerDO::getCustomerCode)
        //            .distinct()
        //            .collect(Collectors.toList()));
        //}
        //if (CollectionUtils.isEmpty(submitCustomerCodes)) {
        //    // 如果没有已提交的客户，所有客户均为未提交
        //    noSubmitCustomerCodes = getLessonClassJobResp.getCustomerCodes();
        //}else {
        //    noSubmitCustomerCodes = getLessonClassJobResp.getCustomerCodes().stream()
        //            .filter(f -> !submitCustomerCodes.contains(f))
        //            .collect(Collectors.toList());
        //}
        //allCustomerCodes.addAll(submitCustomerCodes);
        //allCustomerCodes.addAll(noSubmitCustomerCodes);
        //
        //// 获取客户信息
        //List<GetCustomerKeyInfoFeignResp> customerKeyInfos = titleMapper.getCustomerInfo(allCustomerCodes);
        //Map<String, GetCustomerKeyInfoFeignResp> customerMap = new HashMap<>();
        //if (CollectionUtils.isNotEmpty(customerKeyInfos)) {
        //    customerMap = customerKeyInfos.stream()
        //            .collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (k1, k2) -> k1));
        //}
        //
        //Map<String, GetCustomerKeyInfoFeignResp> finalCustomerMap = customerMap;
        //SubmitTestInfo submitTestInfo = createSubmitTestInfo("1", submitCustomerCodes, finalCustomerMap);
        //SubmitTestInfo noSubmitTestInfo = createSubmitTestInfo("2", noSubmitCustomerCodes, finalCustomerMap);
        //
        //List<SubmitTestInfo> submitTestInfos = new ArrayList<>();
        //submitTestInfos.add(submitTestInfo);
        //submitTestInfos.add(noSubmitTestInfo);
        //resp.setSubmitTestInfos(submitTestInfos);
        return resp;
    }
    private SubmitTestInfo createSubmitTestInfo(String type, List<String> customerCodes, Map<String, GetCustomerKeyInfoFeignResp> customerMap) {
        SubmitTestInfo submitTestInfo = new SubmitTestInfo();
        submitTestInfo.setSubmitType(type);
        submitTestInfo.setNum(customerCodes.size());
        submitTestInfo.setProportion(customerCodes.size() * 100 * 100 / (customerMap.size() > 0 ? customerMap.size() : 1));

        // 设置客户头像信息
        submitTestInfo.setCustomerHeadImgInfos(customerCodes.stream().map(e -> {
            CustomerHeadImgInfo customerHeadImgInfo = new CustomerHeadImgInfo();
            if (customerMap.containsKey(e)) {
                GetCustomerKeyInfoFeignResp infoFeignResp = customerMap.get(e);
                if (!ObjectUtils.isEmpty(infoFeignResp)) {
                    customerHeadImgInfo.setHeadImg(infoFeignResp.getHeadImg());
                    customerHeadImgInfo.setCustomerCode(infoFeignResp.getCustomerCode());
                }
            }
            return customerHeadImgInfo;
        }).collect(Collectors.toList()));
        return submitTestInfo;
    }

    public Map<String, Integer> tableCornerMarkingNumber(TestOfflineLessonDtlReq req) {
        Map<String, Integer> tableMap = new HashMap<>();
        TestOfflineLessonDtlResp lessonDtlResp;

        try {
            lessonDtlResp = testOfflineLessonDtl(req);
        } catch (Exception e) {
            log.error("获取工作台课中作业角标发生异常: {}", e.getMessage());
            tableMap.put("test", 0);
            return tableMap;
        }

        List<RelevancePaperOrVoteInfo> relevanceInfos = lessonDtlResp.getRelevancePaperOrVoteInfos();
        if (ObjectUtils.isEmpty(lessonDtlResp) || CollectionUtils.isEmpty(relevanceInfos)) {
            tableMap.put("test", 0);
        } else {
            tableMap.put("test", relevanceInfos.size());
        }
        return tableMap;
    }

    /**
     * @description: 发送问卷或者作业消息
     * @author cc
     * @date 2024/10/16 10:10
     * @param
     * @return {@link Boolean}
     */
    public Boolean sendVoteOrPaperMessage(List<SendVoteOrPaperMessageReq> reqList) {
        log.info("发送问卷或者作业消息请求参数：{}", JSON.toJSONString(reqList));
        //if (CollectionUtils.isEmpty(reqList)) {
            return Boolean.FALSE;
        //}
        //try {
        //    List<String> customerCodes = reqList.stream().filter(item -> MessageTemplateEnum.CUSTOMER_COMMIT_QUESTION_MESSAGE.equals(item.getMessageTemplateEnum()))
        //            .map(SendVoteOrPaperMessageReq::getCustomerCode).collect(Collectors.toList());
        //    Map<String, GetCustomerKeyInfoFeignResp> customerMap = new HashMap<>();
        //    Map<String, List<GetCustomerBelongResp>> customerBelongMap = new HashMap<>();
        //    if (CollectionUtils.isNotEmpty(customerCodes)) {
        //        customerMap = titleMapper.getCustomerInfo(customerCodes).stream()
        //                .collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (v1, v2) -> v1));
        //        String customerCode = String.join(GlobalConstant.Symbol.COMMA, customerCodes);
        //        GetCustomerBelongTypeReq req = new GetCustomerBelongTypeReq();
        //        req.setCustomerCodes(customerCode);
        //        req.setMerchantCode(DictEntityConstant.DICT_MERCHANT_GC);
        //        customerBelongMap = customerBelongFeignApi.getCustomerBelong(req).data().stream().collect(Collectors.groupingBy(
        //                GetCustomerBelongResp::getCustomerCode
        //        ));
        //    }
        //    Map<String, GetCustomerKeyInfoFeignResp> finalCustomerMap = customerMap;
        //    Map<String, List<GetCustomerBelongResp>> finalCustomerBelongMap = customerBelongMap;
        //    reqList.forEach(sendVoteOrPaperMessageReq -> {
        //        if (CollectionUtils.isNotEmpty(sendVoteOrPaperMessageReq.getCustomerCodeList())
        //                || com.yoao.cloud.utils.StringUtils.isNotBlank(sendVoteOrPaperMessageReq.getCustomerCode())) {
        //            List<String> messageTypes = Arrays.asList(SEND_MESS_APP, SEND_MESS_SITE);
        //            if (MessageTemplateEnum.CUSTOMER_PAPER_MESSAGE.equals(sendVoteOrPaperMessageReq.getMessageTemplateEnum())||
        //                    CUSTOMER_PAPER_QUESTION_MESSAGE.equals(sendVoteOrPaperMessageReq.getMessageTemplateEnum())) {
        //                messageTypes = Arrays.asList(SEND_MESS_APP, SEND_MESS_SITE, SEND_MESS_WECHAT_OFFICIAL_ACCOUNT);
        //            } else if (MessageTemplateEnum.CUSTOMER_COMMIT_QUESTION_MESSAGE.equals(sendVoteOrPaperMessageReq.getMessageTemplateEnum())) {
        //                messageTypes = Collections.singletonList(SEND_MESS_WORK_WECHAT);
        //            }
        //            Map<String, Object> paramMap = sendVoteOrPaperMessageReq.toBeanMap();
        //            MessageBizDataDTO messageBizDataDTO = new MessageBizDataDTO();
        //            messageBizDataDTO.setBizMessageType(DictEntityConstant.BIZ_MESSAGE_TYPE_NOT_ORDER);
        //            messageBizDataDTO.setMessageType(DictEntityConstant.BIZ_MESSAGE_TYPE_NOT_ORDER);
        //            messageBizDataDTO.setBizDataCode(sendVoteOrPaperMessageReq.getRelationCode());
        //            messageBizDataDTO.setBizProductType(sendVoteOrPaperMessageReq.getRelationCode());
        //            messageBizDataDTO.setImgMain(StringUtils.isNotBlank(sendVoteOrPaperMessageReq.getRelationImg()) ?
        //                    sendVoteOrPaperMessageReq.getRelationImg() : properties.getDemandSupply().getIcon());
        //            SendUserMessageReq serviceSendUserMessageReq = null;
        //            if (MessageTemplateEnum.CUSTOMER_COMMIT_QUESTION_MESSAGE.equals(sendVoteOrPaperMessageReq.getMessageTemplateEnum())) {
        //                GetCustomerKeyInfoFeignResp customerInfo = finalCustomerMap.get(sendVoteOrPaperMessageReq.getCustomerCode());
        //                if (Objects.nonNull(customerInfo)) {
        //                    paramMap.put("customerName", customerInfo.getCustomerName());
        //                    if(MessageTemplateEnum.CUSTOMER_COMMIT_QUESTION_MESSAGE.equals(sendVoteOrPaperMessageReq.getMessageTemplateEnum())){
        //                        paramMap.put("customerMobile", com.yoao.cloud.utils.StringUtils.mobileNumberEncryption(customerInfo.getMobile()));
        //                    }else{
        //                        paramMap.put("customerMobile", com.yoao.cloud.utils.StringUtils.mobilePhoneNumberEncryption(customerInfo.getMobile()));
        //                    }
        //                    //paramMap.put("customerMobile", com.yoao.cloud.utils.StringUtils.mobilePhoneNumberEncryption(customerInfo.getMobile()));
        //                }
        //                List<GetCustomerBelongResp> customerBelongInfo = finalCustomerBelongMap.get(sendVoteOrPaperMessageReq.getCustomerCode());
        //                Set<GetCustomerBelongResp> customerBelongSet = customerBelongInfo.stream().filter(t ->
        //                                com.yoao.cloud.utils.StringUtils.isNotBlank(t.getStatus()) && EMPLOYEE_STATUS_WORK.equals(t.getStatus()) && (
        //                                        DICT_GC_SALES_MAN.equals(t.getBusinessBelongCode())
        //                                                || DICT_GC_SALES_SERVICE_MAN.equals(t.getBusinessBelongCode())))
        //                        .collect(Collectors.toSet());
        //                //String saleManName = "";
        //                Set<String> customeCodeSet = new HashSet<>();
        //                if (CollectionUtils.isNotEmpty(customerBelongSet)) {
        //                    customeCodeSet = customerBelongSet.stream().map(GetCustomerBelongResp::getEmployeeCustomerCode).collect(Collectors.toSet());
        //                    paramMap.put("saleMan", customerBelongSet.stream().findFirst().get().getEmployeeName());
        //                }
        //                if (CollectionUtils.isNotEmpty(customeCodeSet)) {
        //                    serviceSendUserMessageReq = SendUserMessageReq.builder()
        //                            .templateCode(sendVoteOrPaperMessageReq.getMessageTemplateEnum())
        //                            .messageTypes(messageTypes)
        //                            .users(customeCodeSet)
        //                            .messageParams(paramMap)
        //                            .messageBizDataDTO(messageBizDataDTO)
        //                            .build();
        //                }
        //            } else {
        //                serviceSendUserMessageReq = SendUserMessageReq.builder()
        //                        .templateCode(sendVoteOrPaperMessageReq.getMessageTemplateEnum())
        //                        .messageTypes(messageTypes)
        //                        .users(CollectionUtils.isNotEmpty(sendVoteOrPaperMessageReq.getCustomerCodeList()) ? sendVoteOrPaperMessageReq.getCustomerCodeList() :
        //                                Collections.singleton(sendVoteOrPaperMessageReq.getCustomerCode()))
        //                        .messageParams(paramMap)
        //                        .messageBizDataDTO(messageBizDataDTO)
        //                        .build();
        //            }
        //            if (Objects.nonNull(serviceSendUserMessageReq)) {
        //                messageFeignApi.sendUserMessage(serviceSendUserMessageReq);
        //            }
        //        }
        //    });
        //} catch (Exception e) {
        //    log.error("发送问卷或者作业消息异常：", e);
        //}
        //return Boolean.TRUE;
    }

    public Boolean sendVoteOrPaperMessage(SendVoteOrPaperMessageReq req) {
        List<SendVoteOrPaperMessageReq> reqList = new ArrayList<>();
        reqList.add(req);
        return sendVoteOrPaperMessage(reqList);
    }
    public String paperExplain(CodeRequest req) {
        PaperDO paperDO = paperMapper.lambdaQuery().select(PaperDO::getExplain).eq(PaperDO::getCode, req.getCode()).one();
        if (!ObjectUtils.isEmpty(paperDO)){
            return paperDO.getExplain();
        }
        return null;
    }

    public List<TestPaperTitleStatisticsResp> testPaperTitleStatistics(TestPaperTitleStatisticsReq req) {
        List<PaperDtlDO> paperDtlDOS = paperDtlMapper.lambdaQuery().eq(PaperDtlDO::getPaperVersionsCode, req.getVersionsCode()).list();
        if (CollectionUtils.isEmpty(paperDtlDOS)){
            return Collections.emptyList();
        }
        List<TitleInfoReq> titleInfoReqs = paperDtlDOS.stream().map(e -> new TitleInfoReq(e.getTitleVersionsCode(),e.getExchangeCode())).collect(Collectors.toList());
        Map<String, GetTitleInfoResp> titleInfoMap = getTitleInfo(titleInfoReqs);
        //客户答案
        Map<String, List<TitleCustomerAnswerDO>> titleCustomerAnswerDOMap = getAnswerTest(req.getVersionsCode(), req.getOfflineLessonCode());
        return paperDtlDOS.stream().map(e->{
                TestPaperTitleStatisticsResp resp = new TestPaperTitleStatisticsResp();
                if (e.getVoteOptionNum()!=null){
                    resp.setVoteOptionNum(e.getVoteOptionNum());
                }
            if (titleInfoMap.containsKey(e.getTitleCode())){
                GetTitleInfoResp getTitleInfoResp = titleInfoMap.get(e.getTitleCode());
                CopierCopyUtils.convertTo(getTitleInfoResp, resp);
                //选项单独处理
                if (CollectionUtils.isNotEmpty(getTitleInfoResp.getOptions())){
                    List<AnswerInfo> answerInfos = new ArrayList<>();
                    List<TitleCustomerAnswerDO> titleCustomerAnswerDOS = titleCustomerAnswerDOMap.get(e.getTitleCode());
                    resp.setOptions(getTitleInfoResp.getOptions().stream().map(o->{
                        AnswerInfo answerInfo = new AnswerInfo();
                        if (CommonConstant.YES.equals(o.getIsAnswer())){
                            answerInfo.setName(o.getName());
                            answerInfo.setAnswerSort(o.getOptionSort());
                            answerInfos.add(answerInfo);
                        }
                        TestTitleOptionsInfo optionsInfo = CopierCopyUtils.convertTo(o, TestTitleOptionsInfo.class);
                        if (CollectionUtils.isNotEmpty(titleCustomerAnswerDOS)) {
                            int titleAnswerNum = CollectionUtils.size(titleCustomerAnswerDOS.stream().map(TitleCustomerAnswerDO::getPaperCustomerCode).distinct().collect(Collectors.toList()));
                            int voteNum = CollectionUtils.size(titleCustomerAnswerDOS.stream().filter(a -> a.getAnswer().equals(o.getOptionCode())).collect(Collectors.toList()));
                            optionsInfo.setAnswerNum(voteNum);
                            optionsInfo.setProportion(titleAnswerNum != 0 ? voteNum * 100 * 100 / titleAnswerNum : 0);
                        } else {
                            optionsInfo.setAnswerNum(0);
                            optionsInfo.setProportion(0);
                        }
                        return optionsInfo;
                    }).collect(Collectors.toList()));
                    //将选项答案统一
                    resp.setAnswers(answerInfos);
                }
            }
            if (!ObjectUtils.isEmpty(e.getScore())){
                resp.setTitleScore(e.getScore());
            }
            return resp;
        }).collect(Collectors.toList());
    }

    private Map<String, List<TitleCustomerAnswerDO>> getAnswerTest(String versionsCode,String offlineLessonCode) {
        List<PaperCustomerDO> customerDOS = paperCustomerMapper.lambdaQuery()
                .eq(PaperCustomerDO::getPaperVersionsCode, versionsCode)
                .eq(PaperCustomerDO::getEntranceCode, offlineLessonCode)
                .list();
        if (CollectionUtils.isEmpty(customerDOS)){
            return new HashMap<>();
        }
        List<String> paperCustomerCodes = customerDOS.stream().map(PaperCustomerDO::getCode).distinct().collect(Collectors.toList());
        return titleCustomerAnswerMapper.lambdaQuery()
                .in(TitleCustomerAnswerDO::getPaperCustomerCode,paperCustomerCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleCustomerAnswerDO::getTitleCode));
    }

    public boolean inTheCoursePush(InTheCoursePushReq req,Long userId){
        int recCut = Math.toIntExact(paperPushHisMapper.lambdaQuery().eq(PaperPushHisDO::getRelationCode, req.getLiveOrLessonCode()).eq(PaperPushHisDO::getPaperVersionsCode, req.getVersionCode()).count());
        if(recCut>0) return false;

            PaperPushHisDO paperPushHisDO = new PaperPushHisDO();
            paperPushHisDO.setCode(CodeGenerator.PAPER_PUSH_HIS_CODE.getCode());
            paperPushHisDO.setPaperVersionsCode(req.getVersionCode());
            paperPushHisDO.setRelationCode(req.getLiveOrLessonCode());
            paperPushHisDO.setCreateBy(userId);
        return paperPushHisMapper.save(paperPushHisDO);
    }

    public boolean problemTrackingPush(ProblemTrackingPushReq req){

        //Object key = redisClient.getKey(req.getPushType() + req.getPaperCode());
        //if (!ObjectUtils.isEmpty(key)){
        //    throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "question.tracking.customer.already.pushed.it.today");
        //}
        SendVoteOrPaperMessageReq sendVoteOrPaperMessageReq = new SendVoteOrPaperMessageReq();
        sendVoteOrPaperMessageReq.setCustomerCode(req.getCustomerCode());
        sendVoteOrPaperMessageReq.setRelationCode(req.getPaperCode());
        sendVoteOrPaperMessageReq.setLiveOrCourseName(req.getLiveOrLessonName());

        //if(MessageTemplateEnum.CUSTOMER_LESSON_NOT_COMMIT_QUESTION_MESSAGE.getValue().equals(req.getPushType()))
        //    sendVoteOrPaperMessageReq.setMessageTemplateEnum(MessageTemplateEnum.CUSTOMER_LESSON_NOT_COMMIT_QUESTION_MESSAGE);
        //else if(MessageTemplateEnum.CUSTOMER_LESSON_COMMIT_QUESTION_MESSAGE.getValue().equals(req.getPushType()))
        //    sendVoteOrPaperMessageReq.setMessageTemplateEnum(MessageTemplateEnum.CUSTOMER_LESSON_COMMIT_QUESTION_MESSAGE);
        //else if(MessageTemplateEnum.CUSTOMER_LIVE_COMMIT_QUESTION_MESSAGE.getValue().equals(req.getPushType()))
        //    sendVoteOrPaperMessageReq.setMessageTemplateEnum(MessageTemplateEnum.CUSTOMER_LIVE_COMMIT_QUESTION_MESSAGE);
        //else if(MessageTemplateEnum.SALEMAN_SHARE_QUESTION_MESSAGE.getValue().equals(req.getPushType()))
        //    sendVoteOrPaperMessageReq.setMessageTemplateEnum(MessageTemplateEnum.SALEMAN_SHARE_QUESTION_MESSAGE);
        //else if(MessageTemplateEnum.CUSTOMER_COMMIT_QUESTION_MESSAGE.getValue().equals(req.getPushType()))
        //    sendVoteOrPaperMessageReq.setMessageTemplateEnum(MessageTemplateEnum.CUSTOMER_COMMIT_QUESTION_MESSAGE);
        //
        //redisClient.setKey(sendVoteOrPaperMessageReq.getMessageTemplateEnum().getValue()+ req.getPaperCode(),JSON.toJSONString(req.getCustomerCode()),getSecondEndOfTheDay());
        return sendVoteOrPaperMessage(sendVoteOrPaperMessageReq);
    }

    /**
     * @description:当前时间距离今日结束还有多少秒
     * @param
     * @return Long
     * @author tdd
     * @date 2024/11/7 17:15
     **/
    //public Long getSecondEndOfTheDay() {
    //    LocalDateTime now = LocalDateTime.now();
    //    LocalDateTime endOfDay = DateUtil.getLastTimeOfDay(now);
    //    return Duration.between(now, endOfDay).getSeconds();
    //}


    public List<PushLaterTestResp> pushLaterTest(PushLaterTestReq req) {
        if (CollectionUtils.isEmpty(req.getPushVersionsCodes())){
            return Collections.emptyList();
        }
        List<String> filterPushVersionsCodes = req.getPushVersionsCodes().stream().filter(Objects::nonNull).collect(Collectors.toList());
        Map<String, PaperCustomerDO> customerDOMap =
                CompletableFuture.supplyAsync(()->syncCustomerDOMap(filterPushVersionsCodes, req.getOfflineLessonCode(), req.getCustomerCode()),taskExecutor).join();

        //获取所有题目数量
        Map<String, Integer> versionsCountMap =
                CompletableFuture.supplyAsync(()->syncVersionsCountMap(filterPushVersionsCodes),taskExecutor).join();

        //校验问卷、试卷信息
        Map<String, PaperOrVoteInfo> checkPaperOrVoteMap =
                CompletableFuture.supplyAsync(()->checkPaperOrVote(filterPushVersionsCodes),taskExecutor).join();

        return filterPushVersionsCodes.stream().map(e -> {
            PushLaterTestResp resp = new PushLaterTestResp();
            resp.setVersionsCode(e);
            if (customerDOMap.containsKey(e)) {
                PaperCustomerDO paperCustomerDO = customerDOMap.get(e);
                if (!ObjectUtils.isEmpty(paperCustomerDO)) {
                    resp.setSubmitTime(paperCustomerDO.getSubmitTime());
                    resp.setScore(paperCustomerDO.getScore());
                    resp.setPaperCustomerCode(paperCustomerDO.getCode());
                }
            }
            if (versionsCountMap.containsKey(e)) {
                resp.setTitleNum(versionsCountMap.get(e));
            }
            if (checkPaperOrVoteMap.containsKey(e)){
                PaperOrVoteInfo paperOrVoteInfo = checkPaperOrVoteMap.get(e);
                if (!ObjectUtils.isEmpty(paperOrVoteInfo)){
                    resp.setPaperOrVoteType(paperOrVoteInfo.getPaperOrVoteType());
                    resp.setPaperName(paperOrVoteInfo.getPaperOrVoteName());
                    resp.setIsAnswerShowScore(paperOrVoteInfo.getIsAnswerShowScore()!=null?paperOrVoteInfo.getIsAnswerShowScore():null);
                }
            }
            return resp;
        }).collect(Collectors.toList());
    }

    private Map<String, PaperOrVoteInfo> checkPaperOrVote(List<String> pushVersionsCodes) {
        List<PaperOrVoteInfo> paperOrVoteInfos = new ArrayList<>();
        List<PaperVersionsDO> paperVersionsDOS = paperVersionsMapper.lambdaQuery()
                .in(PaperVersionsDO::getCode, pushVersionsCodes).list();
        if (CollectionUtils.isNotEmpty(paperVersionsDOS)){
            paperOrVoteInfos.addAll(paperVersionsDOS.stream().map(e->{
                PaperOrVoteInfo paperInfo = new PaperOrVoteInfo();
                paperInfo.setPaperOrVoteType("1");
                paperInfo.setPaperOrVoteName(e.getPaperName());
                paperInfo.setVersionsCode(e.getCode());
                paperInfo.setIsAnswerShowScore(e.getIsAnswerShowScore());
                return paperInfo;
            }).collect(Collectors.toList()));
        }
        List<VoteVersionsDO> voteVersionsDOS = voteVersionsMapper.lambdaQuery()
                .in(VoteVersionsDO::getCode, pushVersionsCodes).list();
        if (CollectionUtils.isNotEmpty(voteVersionsDOS)){
            paperOrVoteInfos.addAll(voteVersionsDOS.stream().map(e->{
                PaperOrVoteInfo voteInfo = new PaperOrVoteInfo();
                voteInfo.setPaperOrVoteType("2");
                voteInfo.setPaperOrVoteName(e.getVoteName());
                voteInfo.setVersionsCode(e.getCode());
                return voteInfo;
            }).collect(Collectors.toList()));
        }
        if (CollectionUtils.isEmpty(paperOrVoteInfos)){
            return new HashMap<>();
        }
        return paperOrVoteInfos.stream().collect(Collectors.toMap(PaperOrVoteInfo::getVersionsCode,v->v,(v1,v2)->v1));
    }

    private  Map<String, Integer> syncVersionsCountMap(List<String> pushVersionsCodes) {
        return paperDtlMapper.lambdaQuery()
                .in(PaperDtlDO::getPaperVersionsCode, pushVersionsCodes).list()
                .stream().filter(Objects::nonNull)
                .collect(Collectors.groupingBy(PaperDtlDO::getPaperVersionsCode, Collectors.summingInt(e -> 1)));

    }

    private Map<String, PaperCustomerDO> syncCustomerDOMap(List<String> pushVersionsCodes, String offlineLessonCode,String customerCode) {
        return paperCustomerMapper.lambdaQuery().in(PaperCustomerDO::getPaperVersionsCode, pushVersionsCodes)
                .eq(PaperCustomerDO::getCustomerCode,customerCode)
                .eq(PaperCustomerDO::getEntranceCode, offlineLessonCode).list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(PaperCustomerDO::getPaperVersionsCode, v -> v, (v1, v2) -> v1));
    }

    public List<String> pushTestByLessonCode(CodeRequest codeEntity) {
        return paperPushHisMapper.lambdaQuery().eq(PaperPushHisDO::getRelationCode,codeEntity.getCode()).list()
                .stream().filter(Objects::nonNull)
                .map(PaperPushHisDO::getPaperVersionsCode)
                .collect(Collectors.toList());
    }

    public String getPaperCustomerCode(GetPaperCustomerCodeReq req) {
        //根据版本编码获取试卷编码
        String paperCode = paperMapper.getPaperCustomerCode(req.getVersionsCode());
        if (paperCode == null){
            return null;
        }
        PaperCustomerDO paperCustomerDO = paperCustomerMapper.lambdaQuery()
                .select(PaperCustomerDO::getCode)
                .eq(PaperCustomerDO::getPaperCode, paperCode)
                .eq(PaperCustomerDO::getEntranceCode, req.getOfflineLessonCode())
                .eq(PaperCustomerDO::getCustomerCode, req.getCustomerCode())
                .orderByDesc(PaperCustomerDO::getSubmitTime).last("limit 1").one();
        if (!ObjectUtils.isEmpty(paperCustomerDO)){
            return paperCustomerDO.getCode();
        }
        SurveyVoteCustomerDO surveyVoteCustomerDO = surveyVoteCustomerMapper.lambdaQuery()
                .select(SurveyVoteCustomerDO::getCode)
                .eq(SurveyVoteCustomerDO::getSurveyVoteCode, paperCode)
                .eq(SurveyVoteCustomerDO::getEntranceCode, req.getOfflineLessonCode())
                .eq(SurveyVoteCustomerDO::getCustomerCode, req.getCustomerCode())
                .eq(SurveyVoteCustomerDO::getIsSubmit, CommonConstant.YES)
                .orderByDesc(SurveyVoteCustomerDO::getSubmitTime).one();
        if (!ObjectUtils.isEmpty(surveyVoteCustomerDO)){
            return surveyVoteCustomerDO.getCode();
        }
        return null;
    }

    public List<CustomerTestResp> customerTest(CustomerTestReq req) {
        List<CustomerTestResp> resps = new ArrayList<>();
        //EmployeeEntity employee = employeeCacheClient.getEmployeeByCustomerCode(req.getCustomerCode());
        //if (!Objects.nonNull(employee.getCode())){
        //    return resps;
        //}
        ////获取客户自己归属的客户
        //List<String> customerCodes = getCustomerCodesByBelongCodes(Collections.singletonList(employee.getCode()));
        //if (CollectionUtils.isEmpty(customerCodes)) {
        //    return resps;
        //}
        //if (req.getCustomerName()!=null){
        //    List<String> nameCustomerCodes = customerFeignApi.getCustomerCodeListByName(new CodeEntity(req.getCustomerName())).data();
        //    if (CollectionUtils.isEmpty(nameCustomerCodes)){
        //        return resps;
        //    }
        //    customerCodes = ListUtil.listCommon(nameCustomerCodes,customerCodes);
        //}
        List<String> customerCodes = Collections.singletonList(req.getCustomerCode());
        if(CollectionUtils.isEmpty(customerCodes)){
            return resps;
        }
        //获取回答试卷、问卷、调研问卷的信息
        List<CustomerTestDTO> customerTestDTOS = paperCustomerMapper.customerTest(customerCodes);
        if (CollectionUtils.isEmpty(customerTestDTOS)) {
            return resps;
        }

        //客户信息
        List<GetCustomerKeyInfoFeignResp> customerKeyInfos = titleMapper.getCustomerInfo(customerCodes);
        Map<String, GetCustomerKeyInfoFeignResp> customerMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(customerKeyInfos)) {
            customerMap = customerKeyInfos.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (o1, o2) -> o1));
        }
        Map<String, GetCustomerKeyInfoFeignResp> finalCustomerMap = customerMap;

        if (StringUtils.isNotBlank(req.getType()) || StringUtils.isNotBlank(req.getLessonCode())) {
            //有关联课期的（上课中、未开课、已节课）或者 通过课期code
            getHaveEntranceSources(customerTestDTOS, resps,  finalCustomerMap, req);
        } else {
            //有关联课期的
            getHaveEntranceSources(customerTestDTOS, resps,  finalCustomerMap, req);
            //无关联的
            getNOEntranceSources(customerTestDTOS, resps,  finalCustomerMap);
        }
        if (CollectionUtils.isEmpty(resps)){
            return resps;
        }
        //按照提交时间倒序
        resps = resps.stream().sorted(Comparator.comparing(CustomerTestResp::getSubmitTime).reversed()).collect(Collectors.toList());
        // 分页逻辑
        int startIdx = (int) ((req.getPageNum() - 1) * req.getPageSize());
        int endIdx = Math.min((int) (startIdx + req.getPageSize()), resps.size());
        if (startIdx >= resps.size()) {
            return Collections.emptyList();
        }
        return resps.subList(startIdx, endIdx);
    }

    private void getNOEntranceSources(List<CustomerTestDTO> customerTestDTOS, List<CustomerTestResp> resps,
                                      Map<String, GetCustomerKeyInfoFeignResp> finalCustomerMap) {

        List<CustomerTestDTO> noEntranceSources = customerTestDTOS.stream()
                .filter(f -> f.getEntranceSource()==null||TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO.equals(f.getEntranceSource()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(noEntranceSources)){
            return;
        }
        resps.addAll(noEntranceSources.stream().map(e->{
            CustomerTestResp customerTestResp = CopierCopyUtils.convertTo(e,CustomerTestResp.class);
            customerTestResp.setPaperCustomerCode(e.getPaperCustomerCode());
            //客户信息
            if (finalCustomerMap.containsKey(e.getCustomerCode())) {
                GetCustomerKeyInfoFeignResp infoFeignResp = finalCustomerMap.get(e.getCustomerCode());
                if (!ObjectUtils.isEmpty(infoFeignResp)) {
                    CopierCopyUtils.convertTo(infoFeignResp, customerTestResp);
                }
            }
            return customerTestResp;
        }).collect(Collectors.toList()));

    }

    private void getHaveEntranceSources(List<CustomerTestDTO> customerTestDTOS, List<CustomerTestResp> resps,
                                        Map<String, GetCustomerKeyInfoFeignResp> finalCustomerMap,
                                        CustomerTestReq req) {
        List<CustomerTestDTO> haveEntranceSources = customerTestDTOS.stream()
                .filter(f -> TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON.equals(f.getEntranceSource()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(haveEntranceSources)){
            return;
        }
        //关联信息
        List<String> lessonCodes = haveEntranceSources.stream().map(CustomerTestDTO::getEntranceCode).distinct().collect(Collectors.toList());
        //查询指定课期下面的
        if (StringUtils.isNotBlank(req.getLessonCode())) {
            lessonCodes = Collections.singletonList(req.getLessonCode());
            haveEntranceSources = haveEntranceSources.stream().filter(m -> req.getLessonCode().equals(m.getEntranceCode())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(haveEntranceSources)){
                return;
            }
        } else if (StringUtils.isNotBlank(req.getType())) {
            //根据type查询相关状态的课期集合
            String subStatus = "";
            //switch (req.getType()) {
            //    case TitleConstant.TITLE_BLANK_PAPER_TEST_COMMENT_LIST_TYPE_NO:
            //        subStatus = CourseConstant.DICT_OFFLINE_COURSE_LESSON_SUB_STATUS_WAITING_CLASS;
            //        break;
            //    case TitleConstant.TITLE_BLANK_PAPER_TEST_COMMENT_LIST_TYPE_ING:
            //        subStatus = CourseConstant.DICT_OFFLINE_COURSE_LESSON_SUB_STATUS_IN_CLASS;
            //        break;
            //    case TitleConstant.TITLE_BLANK_PAPER_TEST_COMMENT_LIST_TYPE_END:
            //        subStatus = CourseConstant.DICT_OFFLINE_COURSE_LESSON_SUB_STATUS_CLASS_ENDED;
            //        break;
            //}
            if (StringUtils.isNotBlank(subStatus)) {
                //List<GetLessonInfoByCodesResp> offLineLessonList = offLineLessonFeignApi.getLessonInfoByCodes(new GetLessonInfoByCodesReq(lessonCodes, subStatus)).data();
                //if (CollectionUtils.isEmpty(offLineLessonList)) {
                //    return;
                //}
                //List<String> lessCodeList = offLineLessonList.stream().map(GetLessonInfoByCodesResp::getCode).collect(Collectors.toList());
                //lessonCodes = lessCodeList;
                //haveEntranceSources = haveEntranceSources.stream().filter(m -> lessCodeList.contains(m.getEntranceCode())).collect(Collectors.toList());
                //if (CollectionUtils.isEmpty(haveEntranceSources)){
                //    return;
                //}
            }
        }
        Map<String, RelevanceInfo> relevanceInfoMap = paperService.getRelevanceInfoByEntranceCode(lessonCodes);
        Map<String, List<CustomerTestDTO>> listMap = haveEntranceSources.stream()
                .collect(Collectors.groupingBy(p -> p.getEntranceCode() + "_" + p.getCustomerCode()));
        resps.addAll(listMap.keySet().stream().map(e -> {

            CustomerTestResp customerTestResp = new CustomerTestResp();

            String[] keys = e.split("_");
            if (keys.length < 2) {
                return customerTestResp;
            }
            String entranceCode = keys[0];
            String customerCode = keys[1];

            //关联信息
            if (relevanceInfoMap.containsKey(entranceCode)) {
                customerTestResp.setRelevanceName(relevanceInfoMap.get(entranceCode).getRelevanceName());
            }
            //客户信息
            if (finalCustomerMap.containsKey(customerCode)) {
                GetCustomerKeyInfoFeignResp infoFeignResp = finalCustomerMap.get(customerCode);
                if (!ObjectUtils.isEmpty(infoFeignResp)) {
                    CopierCopyUtils.convertTo(infoFeignResp, customerTestResp);
                }
            }

            List<CustomerTestDTO> customerDOS = listMap.get(e);
            if (customerDOS != null && !customerDOS.isEmpty()) {
                Optional<CustomerTestDTO> paperCustomerDO = customerDOS.stream().max(Comparator.comparing(CustomerTestDTO::getSubmitTime));
                customerTestResp.setSubmitTime(paperCustomerDO.get().getSubmitTime());
                //组装客户提交信息
                customerTestResp.setCustomerSubmitInfos(customerDOS.stream().map(p->CopierCopyUtils.convertTo(p, CustomerSubmitInfo.class)).collect(Collectors.toList()));
                //提交数量
                customerTestResp.setSubmitNum(customerDOS.size());
            }else {
                customerTestResp.setSubmitNum(0);
            }
            return customerTestResp;
        }).collect(Collectors.toList()));
    }

    public List<PersonalRankingListResp> personalRankingList(PersonalRankingListReq req) {
        IPage<PersonalRankingListDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(PersonalRankingListReq.class, "submitTime");
        page = paperCustomerMapper.personalRankingList(page,params);
        if (CollectionUtils.isEmpty(page.getRecords())){
            return Collections.emptyList();
        }
        List<String> customerCodes = page.getRecords().stream().map(PersonalRankingListDTO::getCustomerCode).collect(Collectors.toList());
        //获取客户信息
        List<GetCustomerKeyInfoFeignResp> customerKeyInfos = titleMapper.getCustomerInfo(customerCodes);
        Map<String, GetCustomerKeyInfoFeignResp> customerMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(customerKeyInfos)) {
            customerMap = customerKeyInfos.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (o1, o2) -> o1));
        }

        Map<String, GetCustomerKeyInfoFeignResp> finalCustomerMap = customerMap;
        return page.convert(e->{
            PersonalRankingListResp resp = CopierCopyUtils.convertTo(e, PersonalRankingListResp.class);
            if (finalCustomerMap.containsKey(e.getCustomerCode())){
                GetCustomerKeyInfoFeignResp keyInfoFeignResp = finalCustomerMap.get(e.getCustomerCode());
                if (!ObjectUtils.isEmpty(keyInfoFeignResp)){
                    resp.setHeadImg(keyInfoFeignResp.getHeadImg());
                    resp.setCustomerName(keyInfoFeignResp.getCustomerName());
                }
            }
            return resp;
        }).getRecords();
    }

    public List<GroupRankingListResp> groupRankingList(PersonalRankingListReq req) {
        // 查找本课期所有的小组
        //GetLessonTicketInfoReq getLessonTicketInfoReq = new GetLessonTicketInfoReq();
        //getLessonTicketInfoReq.setLessonCodes(Collections.singletonList(req.getOfflineLessonCode()));
        //getLessonTicketInfoReq.setStatusList(Collections.singletonList(DICT_ORDER_CUSTOMER_OFFLINE_LESSON_STATUS_SIGN_ALREADY));
        //List<GetLessonTicketInfoResp> ticketInfoResps;
        //
        //try {
        //    ticketInfoResps = customerOfflineLessonFeignApi.getLessonTicketInfo(getLessonTicketInfoReq).data();
        //} catch (Exception e) {
        //    return Collections.emptyList();
        //}
        //
        //if (CollectionUtils.isEmpty(ticketInfoResps)) {
        //    return Collections.emptyList();
        //}
        //
        ////客户编码
        //List<String> customerCodes = ticketInfoResps.stream()
        //        .map(GetLessonTicketInfoResp::getCustomerCode)
        //        .collect(Collectors.toList());
        ////桌长编码
        //List<String> tableLeaderCodes = ticketInfoResps.stream()
        //        .map(GetLessonTicketInfoResp::getTableLeader)
        //        .collect(Collectors.toList());
        ////提交试卷、问卷、投票问卷信息
        //List<GroupRankingListDTO> groupRankingListDTOs = paperCustomerMapper.groupRankingList(req.getVersionsCode(),req.getOfflineLessonCode(),customerCodes);
        //Map<String, GroupRankingListDTO> groupRankingListDTOMap = new HashMap<>();
        //if (CollectionUtils.isNotEmpty(groupRankingListDTOs)) {
        //    groupRankingListDTOMap = groupRankingListDTOs.stream()
        //            .filter(Objects::nonNull)
        //            .collect(Collectors.toMap(GroupRankingListDTO::getCustomerCode, v -> v, (v1, v2) -> v1));
        //}
        //Map<String, String> tableLeaderMap = employeeFeignApi.listEmployeeByCodeList(new CodeListEntity(tableLeaderCodes)).data()
        //        .stream()
        //        .filter(Objects::nonNull)
        //        .collect(Collectors.toMap(ListEmployeeByCodeListResp::getCode, ListEmployeeByCodeListResp::getName, (k, v) -> k));
        //Map<String, List<GetLessonTicketInfoResp>> listMap = ticketInfoResps.stream().filter(f->f.getGroupNo()!=null)
        //        .collect(Collectors.groupingBy(GetLessonTicketInfoResp::getGroupNo));
        //
        //// 生成小组排名列表
        //Map<String, GroupRankingListDTO> finalGroupRankingListDTOMap = groupRankingListDTOMap;
        //List<GroupRankingListResp> rankingListResps = listMap.keySet().stream().map(groupNo -> {
        //    GroupRankingListResp groupRankingListResp = new GroupRankingListResp();
        //    List<GetLessonTicketInfoResp> groupTicketInfoResps = listMap.get(groupNo);
        //
        //    if (CollectionUtils.isEmpty(groupTicketInfoResps)) {
        //        groupRankingListResp.setIsFinish(CommonConstant.NO);
        //        return groupRankingListResp;
        //    }
        //
        //    List<String> groupCustomerCodes = groupTicketInfoResps.stream()
        //            .map(GetLessonTicketInfoResp::getCustomerCode)
        //            .collect(Collectors.toList());
        //
        //    long count = groupCustomerCodes.stream()
        //            .filter(finalGroupRankingListDTOMap::containsKey)
        //            .count();
        //
        //    LocalDateTime maxSubmitTime = groupCustomerCodes.stream()
        //            .filter(finalGroupRankingListDTOMap::containsKey)
        //            .map(finalGroupRankingListDTOMap::get)
        //            .filter(Objects::nonNull)
        //            .map(GroupRankingListDTO::getSubmitTime)
        //            .filter(Objects::nonNull)
        //            .max(LocalDateTime::compareTo)
        //            .orElse(null);
        //
        //    groupRankingListResp.setIsFinish(groupCustomerCodes.size() == count ? CommonConstant.YES : CommonConstant.NO);
        //    groupRankingListResp.setSubmitTime(maxSubmitTime);
        //    groupRankingListResp.setSubmitNum((int) count);
        //    groupRankingListResp.setGroupNo(groupNo);
        //    //获取主桌长信息
        //    if (tableLeaderMap.containsKey(groupTicketInfoResps.get(0).getTableLeader())){
        //        groupRankingListResp.setTableLeaderName(tableLeaderMap.get(groupTicketInfoResps.get(0).getTableLeader()));
        //    }
        //    return groupRankingListResp;
        //}).sorted(Comparator.comparing(GroupRankingListResp::getSubmitTime, Comparator.nullsLast(Comparator.naturalOrder())))
        //        .collect(Collectors.toList());
        //// 分页逻辑
        //int totalSize = rankingListResps.size();
        //int startIdx = (req.getPageNum().intValue() - 1) * req.getPageSize().intValue();
        //if (startIdx >= totalSize) {
        //     return Collections.emptyList();
        //}
        //int endIdx = Math.min(startIdx + req.getPageSize().intValue(), totalSize);
        //List<GroupRankingListResp> paginatedResps = rankingListResps.subList(startIdx, endIdx);
        //
        //List<GroupRankingListResp> finish = paginatedResps.stream()
        //        .filter(f -> CommonConstant.YES.equals(f.getIsFinish()))
        //        .sorted(Comparator.comparing(GroupRankingListResp::getSubmitTime, Comparator.nullsLast(Comparator.naturalOrder())))
        //        .collect(Collectors.toList());
        //
        //List<GroupRankingListResp> noFinish = paginatedResps.stream()
        //        .filter(f -> CommonConstant.NO.equals(f.getIsFinish()))
        //        .sorted(Comparator.comparing(GroupRankingListResp::getSubmitNum, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
        //        .collect(Collectors.toList());
        //
        //List<GroupRankingListResp> groupRankingListResps = new ArrayList<>();
        //groupRankingListResps.addAll(finish);
        //groupRankingListResps.addAll(noFinish);
        //return groupRankingListResps;
        return null;
    }

    public List<CheckCustomerAnsweredResp> checkCustomerAnswered(CheckCustomerAnsweredReq req) {
        List<CheckCustomerAnsweredDTO> dtos = paperCustomerMapper.checkCustomerAnswered(req.toBeanMap());
        if (CollectionUtils.isEmpty(dtos)){
            return Collections.emptyList();
        }

        return dtos.stream().map(e->{
            CheckCustomerAnsweredResp resp = CopierCopyUtils.convertTo(e, CheckCustomerAnsweredResp.class);
            if (e.getCommentIdentityName()!=null){
                resp.setMonitorGroupHighestIdentityName(e.getCommentIdentityName());
            }
            return resp;
        }).collect(Collectors.toList());
    }

    public RankingTabResp rankingTab(RankingTabReq req) {
        RankingTabResp resp = new RankingTabResp();
        // 查找本课期所有的小组
       // GetLessonTicketInfoReq getLessonTicketInfoReq = new GetLessonTicketInfoReq();
       // getLessonTicketInfoReq.setLessonCodes(Collections.singletonList(req.getOfflineLessonCode()));
       // getLessonTicketInfoReq.setStatusList(Collections.singletonList(DICT_ORDER_CUSTOMER_OFFLINE_LESSON_STATUS_SIGN_ALREADY));
       // List<GetLessonTicketInfoResp> ticketInfoResps;
       //
       // try {
       //     ticketInfoResps = customerOfflineLessonFeignApi.getLessonTicketInfo(getLessonTicketInfoReq).data();
       // } catch (Exception e) {
       //     return resp;
       // }
       //
       // if (CollectionUtils.isEmpty(ticketInfoResps)) {
       //     return resp;
       // }
       //
       // //客户编码
       // List<String> customerCodes = ticketInfoResps.stream()
       //         .map(GetLessonTicketInfoResp::getCustomerCode)
       //         .collect(Collectors.toList());
       // int submitNum = 0;
       // //试卷问卷提交记录
       // submitNum +=  paperCustomerMapper.lambdaQuery()
       //         .eq(PaperCustomerDO::getPaperVersionsCode, req.getVersionsCode())
       //         .eq(PaperCustomerDO::getEntranceSource, EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON)
       //         .eq(PaperCustomerDO::getEntranceCode, req.getOfflineLessonCode())
       //         .in(PaperCustomerDO::getCustomerCode, customerCodes)
       //         .list().size();
       // //调研问卷提交记录
       //submitNum += surveyVoteCustomerMapper.lambdaQuery()
       //         .eq(SurveyVoteCustomerDO::getSurveyVoteVersionsCode, req.getVersionsCode())
       //         .eq(SurveyVoteCustomerDO::getEntranceSource, EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON)
       //         .eq(SurveyVoteCustomerDO::getEntranceCode, req.getOfflineLessonCode())
       //         .eq(SurveyVoteCustomerDO::getIsSubmit, CommonConstant.YES)
       //         .in(SurveyVoteCustomerDO::getCustomerCode, customerCodes)
       //         .list().size();
       // resp.setIsWorking(customerCodes.size()!=submitNum?CommonConstant.YES:CommonConstant.NO);
        return resp;
    }

    public RecommendStudyDtlResp recommendStudyDtl(RecommendStudyDtlReq req) {
        //先从缓存中获取
//        String recommendJsonStr = redisClient.getKey(TITLE_CACHE_RECOMMEND + req.getPaperVersionsCode() + req.getCustomerCode());
//        if (StringUtils.isNotBlank(recommendJsonStr)){
//            return JSON.parseObject(recommendJsonStr, RecommendStudyDtlResp.class);
//        }
        RecommendStudyDtlResp resp = new RecommendStudyDtlResp();
        Map<String, Object> params = req.toBeanMap();
        List<RecommendStudyDTO> recommendStudyDOS = recommendStudyMapper.recommendStudyDtl(params);
        if (CollectionUtils.isEmpty(recommendStudyDOS)){
            return resp;
        }
        resp.setName(recommendStudyDOS.get(0).getName());
        Map<String, List<RecommendStudyDTO>> recommendDOMap = recommendStudyDOS.stream()
                .collect(Collectors.groupingBy(RecommendStudyDTO::getRecommendType));
        for (String type : recommendDOMap.keySet()) {
            List<RecommendStudyDTO> studyList = recommendDOMap.get(type);
            if (CollectionUtils.isNotEmpty(studyList)) {
                switch (type) {
                    case TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_ONLINE:
                        // 线上课程
                        CompletableFuture.runAsync(()->getOnlineRecommendStudyInfo(studyList, req.getCustomerCode(), req.getTerminalCode(), resp),taskExecutor).join();
                        break;
                    case TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_OFFLINE:
                        // 线下课程
                        CompletableFuture.runAsync(()->getOffCourse(studyList,req.getCustomerCode(), req.getTerminalCode(),resp),taskExecutor).join();
                        break;
                    case TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_PRODUCT:
                        // 商品
                        CompletableFuture.runAsync(()->getProductInfo(studyList, req.getCustomerCode(),resp),taskExecutor).join();
                        break;
                    case TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_WITNESS:
                        // 见证
                        CompletableFuture.runAsync(()->getWitness(studyList, req.getVersionsCode(), resp),taskExecutor).join();
                        break;
                }
            }
        }
//        redisClient.setKey(TitleConstant.TITLE_CACHE_RECOMMEND + req.getPaperVersionsCode() + req.getCustomerCode(),JSON.toJSONString(resp),60*60*24);
        return resp;
    }

    private void getProductInfo(List<RecommendStudyDTO> recommendStudyDOS, String customerCode, RecommendStudyDtlResp resp) {
        //List<String> productCodes = recommendStudyDOS.stream().map(RecommendStudyDTO::getRecommendCode).collect(Collectors.toList());
        ////商品基础信息(上架状态)
        //Map<String, getCustomerBuyGoodsInfoResp> goodsInfoRespMap = Optional.ofNullable(goodsInfoFeignApi.getCustomerBuyGoodsInfo(new CodeListEntity(productCodes)).data())
        //        .orElse(Collections.emptyList())
        //        .stream()
        //        .filter(Objects::nonNull)
        //        .filter(f -> GoodsConstant.GOODS_STATUS_PUT_SHELF.equals(f.getStatus()))
        //        .collect(Collectors.toMap(getCustomerBuyGoodsInfoResp::getCode, v -> v, (v1, v2) -> v1));
        ////是否购买
        //GetCustomerBookBuyInfoReq infoReq = new GetCustomerBookBuyInfoReq();
        //infoReq.setCustomerCode(customerCode);
        //infoReq.setGoodsList(productCodes);
        //Map<String, GetCustomerBookBuyInfoResp> buyInfoRespMap = orderFeignApi.getCustomerBuyInfo(infoReq).data()
        //        .stream()
        //        .filter(Objects::nonNull)
        //        .collect(Collectors.toMap(GetCustomerBookBuyInfoResp::getGoodsCode, v -> v, (v1, v2) -> v1));
        //List<RecommendProduct> productList = recommendStudyDOS.stream()
        //        .filter(f -> goodsInfoRespMap.containsKey(f.getRecommendCode()))
        //        .map(e -> {
        //            RecommendProduct recommendProduct = new RecommendProduct();
        //            recommendProduct.setSort(e.getSort());
        //            recommendProduct.setWay(e.getWay());
        //            recommendProduct.setRecommendType(TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_PRODUCT);
        //            recommendProduct.setRecommendTypeName(systemCacheService.getDictNameByCode(TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_PRODUCT));
        //            getCustomerBuyGoodsInfoResp goodsInfoResp = goodsInfoRespMap.get(e.getRecommendCode());
        //            if (!ObjectUtils.isEmpty(goodsInfoResp)) {
        //                convertTo(goodsInfoResp, recommendProduct);
        //            }
        //            if (buyInfoRespMap.containsKey(e.getRecommendCode())) {
        //                recommendProduct.setIsBuyNum(buyInfoRespMap.get(e.getRecommendCode()).getIsBuyNum());
        //            }
        //            return recommendProduct;
        //        }).sorted(Comparator.comparing(RecommendProduct::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
        //        .collect(Collectors.toList());
        //if (CollectionUtils.isNotEmpty(productList)){
        //    resp.setRecommendProductList(productList);
        //}
    }

    private void getOffCourse(List<RecommendStudyDTO> offlineStudy, String customerCode,String terminalCode, RecommendStudyDtlResp resp) {
        //GetCustomerCourseAndLessonEquityReq equityReq = new GetCustomerCourseAndLessonEquityReq();
        //equityReq.setCustomerCode(customerCode);
        //equityReq.setOfflineCourseCode(offlineStudy.get(0).getRecommendCode());
        //equityReq.setSysTerminal(terminalCode);
        //GetCustomerCourseAndLessonEquityResp equityResp = offlineCourseFeignApi.getCustomerCourseAndLessonEquity(equityReq).data();
        //if (!Objects.isNull(equityResp)) {
        //    RecommendOfflineCourse recommendOfflineCourse = CopierCopyUtils.convertTo(equityResp, RecommendOfflineCourse.class);
        //        if (equityResp.getStatus() != null) {
        //        if (CommonConstant.YES.equals(equityResp.getStatus())) {
        //            recommendOfflineCourse.setStatusName("已报名");
        //        } else if (DictEntityConstant.DICT_CUSTOMER_LESSON_SIGN_STATUS_WAIT.equals(equityResp.getStatus()) ||
        //                DictEntityConstant.DICT_CUSTOMER_LESSON_SIGN_STATUS_DONE.equals(equityResp.getStatus())) {
        //            recommendOfflineCourse.setStatusName(systemCacheService.getDictNameByCode(equityResp.getStatus()));
        //        }
        //    }
        //    recommendOfflineCourse.setRecommendType(TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_OFFLINE);
        //    recommendOfflineCourse.setRecommendTypeName(systemCacheService.getDictNameByCode(TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_OFFLINE));
        //    recommendOfflineCourse.setWay(offlineStudy.get(0).getWay());
        //    resp.setRecommendOfflineCourse(recommendOfflineCourse);
        //}
    }

    private void getWitness(List<RecommendStudyDTO> onlineRecommendStudyDOS,String paperVersionsCode,RecommendStudyDtlResp resp) {
        //List<String> witnessCodes = onlineRecommendStudyDOS.stream().map(RecommendStudyDTO::getRecommendCode).collect(Collectors.toList());
        //List<RecommendWitnessDTO> recommendWitnessDTOS = offlineCourseWitnessManager.getRecommendWitness(witnessCodes,paperVersionsCode);
        //if (CollectionUtils.isEmpty(recommendWitnessDTOS)){
        //    return;
        //}
        ////客户类别对应课程
        //List<String> witnessCustomerCodes = recommendWitnessDTOS.stream().map(RecommendWitnessDTO::getCustomerCode).collect(Collectors.toList());
        //Map<String, RecommendWitnessDTO> witnessDOMap = recommendWitnessDTOS.stream().collect(Collectors.toMap(RecommendWitnessDTO::getCode, v -> v, (v1, v2) -> v1));
        //Map<String, GetCustomerPartialInfoFeignResp> customerUserMap = getCustomerUserMap(new ArrayList<>(witnessCustomerCodes));
        //
        //List<String> customerCourseLevelCodes = new ArrayList<>();
        //customerUserMap.forEach((k, v) -> {
        //    customerCourseLevelCodes.add(v.getCustomerCourseLevel());
        //});
        //Map<String, GetOfflineCourseByCustomerCourseLevelResp> offlineCourseMap = offlineCourseWitnessService.getOfflineCourseByCustomerCourseLevelMap(customerCourseLevelCodes);
        //
        //List<RecommendWitness> witnessList = onlineRecommendStudyDOS.stream().map(e -> {
        //            RecommendWitness witness = new RecommendWitness();
        //            witness.setSort(e.getSort());
        //            witness.setWay(e.getWay());
        //            witness.setRecommendType(TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_WITNESS);
        //            witness.setRecommendTypeName(systemCacheService.getDictNameByCode(TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_WITNESS));
        //            if (witnessDOMap.containsKey(e.getRecommendCode())) {
        //                RecommendWitnessDTO recommendWitnessDTO = witnessDOMap.get(e.getRecommendCode());
        //                if (!ObjectUtils.isEmpty(recommendWitnessDTO)) {
        //                    witness.setCode(recommendWitnessDTO.getCode());
        //                    witness.setCreateTime(recommendWitnessDTO.getReleaseTime());
        //                    witness.setContent(recommendWitnessDTO.getContent());
        //                    witness.setMultiple(recommendWitnessDTO.getMultiple());
        //                    witness.setReleaseUserName(recommendWitnessDTO.getReleaseUserName());
        //                    GetCustomerPartialInfoFeignResp customerUser = customerUserMap.get(recommendWitnessDTO.getCustomerCode());
        //                    if (null != customerUser) {
        //                        witness.setReleaseUserHeader(customerUser.getHeadImg());
        //                        witness.setCustomerCourseLevelName(customerUser.getCustomerCourseLevelName());
        //                        if (MapUtils.isNotEmpty(offlineCourseMap) && offlineCourseMap.containsKey(customerUser.getCustomerCourseLevel())) {
        //                            GetOfflineCourseByCustomerCourseLevelResp offlineCourse = offlineCourseMap.get(customerUser.getCustomerCourseLevel());
        //                            if (com.yoao.cloud.utils.StringUtils.isNotBlank(offlineCourse.getConsumedMedal())) {
        //                                witness.setIcon(WebUrlHelper.getStaticUrl(offlineCourseMap.get(customerUser.getCustomerCourseLevel()).getConsumedMedal()));
        //                            } else {
        //                                witness.setIcon(properties.getDemandSupply().getIcon());
        //                            }
        //                        }
        //                    }
        //                }
        //                //见证文件
        //                witness.setImgList(recommendWitnessDTO.getRecommendWitnessFileList().stream()
        //                        .filter(s -> FILE_TYPE_IMG.equals(s.getWitnessFileType()))
        //                        .map(s -> WebUrlHelper.getStaticUrl(s.getWitnessFilePath())).collect(Collectors.toList()));
        //
        //                List<RecommendWitnessFileDTO> witnessFileResps = recommendWitnessDTO.getRecommendWitnessFileList().stream()
        //                        .filter(s -> FILE_TYPE_VIDEO.equals(s.getWitnessFileType())).collect(Collectors.toList());
        //                if (CollectionUtils.isNotEmpty(witnessFileResps)) {
        //                    witness.setVideo(witnessFileResps.get(0).getWitnessFilePath());
        //                    witness.setVideoCoverImg(witnessFileResps.get(0).getVideoCoverImg());
        //                }
        //            }
        //            return witness;
        //        }).sorted(Comparator.comparing(RecommendWitness::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
        //        .collect(Collectors.toList());
        //if (CollectionUtils.isNotEmpty(witnessList)){
        //    resp.setRecommendWitnessList(witnessList);
        //}
    }

    private void getOnlineRecommendStudyInfo(List<RecommendStudyDTO> recommendStudyDOS, String customerCode,String terminalCode, RecommendStudyDtlResp resp) {
        //List<String> onlineStudyCodes = recommendStudyDOS.stream().map(RecommendStudyDTO::getRecommendCode).collect(Collectors.toList());
        ////线上课程基本信息（上架状态）
        //GetOnlineStudyListOnTitleBankReq titleBankReq = new GetOnlineStudyListOnTitleBankReq();
        //titleBankReq.setOnlineStudyCodes(onlineStudyCodes);
        //titleBankReq.setTerminalCode(terminalCode);
        //List<GetOnlineStudyListResp> studyListResps = Optional.ofNullable(onlineStudyFeignApi.getOnlineStudyListOnTitleBank(titleBankReq).data())
        //        .orElse(Collections.emptyList())
        //        .stream()
        //        .filter(Objects::nonNull)
        //        .filter(f->CourseConstant.DICT_COURSE_STATUS_ON_SHELF.equals(f.getStatus()))
        //        .collect(Collectors.toList());
        //if (CollectionUtils.isEmpty(studyListResps)) {
        //    return;
        //}
        ////专栏数量
        //List<String> columnCodes = studyListResps.stream()
        //        .filter(f -> DICT_ONLINE_STUDY_TYPE_COLUMN.equals(f.getStudyType()))
        //        .map(GetOnlineStudyListResp::getCode)
        //        .collect(Collectors.toList());
        //Map<String, List<String>> columnInfoMap = new HashMap<>();
        //if (CollectionUtils.isNotEmpty(columnCodes)) {
        //    columnInfoMap = onlineStudyColumnFeignApi.getVideoCodesByColumnCode(new CodeListEntity(columnCodes)).data();
        //}
        //
        //// 创建统计学习过程请求
        //GetStatisticsStudyProcessReq processReq = new GetStatisticsStudyProcessReq();
        //processReq.setCustomerCode(customerCode);
        //processReq.setGetStatisticsOnStudyLearnDetailReqList(createStatisticsDetailReqs(studyListResps,columnInfoMap));
        //
        ////学习进度
        //Map<String, GetOnlineStudyProcessResp> processRespMap  = Optional.ofNullable(statisticsOnlineStudyLearnFeignApi.getStatisticsStudyProcess(processReq).data())
        //        .orElseGet(Collections::emptyList)
        //        .stream()
        //        .filter(Objects::nonNull)
        //        .collect(Collectors.toMap(GetOnlineStudyProcessResp::getCode, Function.identity(), (v1, v2) -> v1));
        //
        //Map<String, GetOnlineStudyListResp> studyListRespMap = studyListResps.stream().filter(Objects::nonNull)
        //        .collect(Collectors.toMap(GetOnlineStudyListResp::getCode, v -> v, (v1, v2) -> v1));
        //
        //Map<String, List<String>> finalColumnInfoMap = columnInfoMap;
        //List<RecommendOnlineStudy> onlineStudies = recommendStudyDOS.stream()
        //        .filter(f -> studyListRespMap.containsKey(f.getRecommendCode()))
        //        .map(item -> {
        //            // 组装返回参数
        //            RecommendOnlineStudy recommendOnlineStudy = new RecommendOnlineStudy();
        //            recommendOnlineStudy.setSort(item.getSort());
        //            recommendOnlineStudy.setWay(item.getWay());
        //            recommendOnlineStudy.setRecommendType(TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_ONLINE);
        //            recommendOnlineStudy.setRecommendTypeName(systemCacheService.getDictNameByCode(TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_ONLINE));
        //            GetOnlineStudyListResp studyListResp = studyListRespMap.get(item.getRecommendCode());
        //            if (!ObjectUtils.isEmpty(studyListResp)) {
        //                recommendOnlineStudy.setImg(studyListResp.getMainPicPath());
        //                recommendOnlineStudy.setProductName(studyListResp.getTitle());
        //                recommendOnlineStudy.setLecturerName(studyListResp.getLecturerName());
        //                recommendOnlineStudy.setOnlineStudyCode(studyListResp.getCode());
        //                recommendOnlineStudy.setStudyType(studyListResp.getStudyType());
        //                setScheduleForStudyType(recommendOnlineStudy, studyListResp, processRespMap, finalColumnInfoMap);
        //            }
        //            return recommendOnlineStudy;
        //        }).sorted(Comparator.comparing(RecommendOnlineStudy::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
        //        .collect(Collectors.toList());
        //if (CollectionUtils.isNotEmpty(onlineStudies)){
        //    resp.setRecommendOnlineStudyList(onlineStudies);
        //}
    }
    //public List<GetStatisticsStudyProcessDetailReq> createStatisticsDetailReqs(List<GetOnlineStudyListResp> studyListResps, Map<String, List<String>> columnInfoMap) {
    //    //组装请求参数
    //    return studyListResps.stream().flatMap(e -> {
    //        List<GetStatisticsStudyProcessDetailReq> detailReqList = new ArrayList<>();
    //        GetStatisticsStudyProcessDetailReq getStatisticsStudyProcessDetailReq = new GetStatisticsStudyProcessDetailReq();
    //        getStatisticsStudyProcessDetailReq.setStudyType(e.getStudyType());
    //
    //        if (DICT_ONLINE_STUDY_TYPE_VIDEO.equals(e.getStudyType()) || DICT_ONLINE_STUDY_TYPE_ARTICLE.equals(e.getStudyType())) {
    //            getStatisticsStudyProcessDetailReq.setCode(e.getCode());
    //            detailReqList.add(getStatisticsStudyProcessDetailReq);
    //        } else if (DICT_ONLINE_STUDY_TYPE_COLUMN.equals(e.getStudyType()) && MapUtils.isNotEmpty(columnInfoMap) && columnInfoMap.containsKey(e.getCode())) {
    //            List<String> onlineStudyCodes = columnInfoMap.get(e.getCode());
    //            if (CollectionUtils.isNotEmpty(onlineStudyCodes)) {
    //                onlineStudyCodes.forEach(o -> {
    //                    GetStatisticsStudyProcessDetailReq detailReq = new GetStatisticsStudyProcessDetailReq();
    //                    detailReq.setStudyType(e.getStudyType());
    //                    detailReq.setCode(e.getCode());
    //                    detailReq.setOnlineStudyCode(o);
    //                    detailReqList.add(detailReq);
    //                });
    //            }
    //        }
    //        return detailReqList.stream();
    //    }).collect(Collectors.toList());
    //}
    //public void setScheduleForStudyType(RecommendOnlineStudy recommendOnlineStudy, GetOnlineStudyListResp studyListResp,
    //                                     Map<String, GetOnlineStudyProcessResp> processRespMap, Map<String, List<String>> columnNumMap) {
    //
    //    // 获取当前线上课程对应的学习进度
    //    GetOnlineStudyProcessResp processResp = processRespMap.get(studyListResp.getCode());
    //    // 判断是否为视频类型的学习
    //    if (DICT_ONLINE_STUDY_TYPE_VIDEO.equals(studyListResp.getStudyType())
    //            && processResp != null
    //            && (processResp.getLearnPoint() != null && processResp.getLearnPoint() != 0)) {
    //        // 视频进度
    //        String schedule = getVideoSchedule(processResp.getLearnPoint(), studyListResp.getMediaTime());
    //        recommendOnlineStudy.setSchedule(schedule.equals("100.00%")?"已学完":schedule);
    //        recommendOnlineStudy.setIsFinish(schedule.equals("100.00%")?CommonConstant.YES:CommonConstant.NO);
    //    } else if (DICT_ONLINE_STUDY_TYPE_COLUMN.equals(studyListResp.getStudyType())
    //            && columnNumMap.containsKey(studyListResp.getCode())
    //            && processResp != null
    //            && (processResp.getTotalStudyNum() != null && processResp.getTotalStudyNum() != 0)) {
    //        // 专栏进度
    //        recommendOnlineStudy.setSchedule(processResp.getTotalStudyNum() + "/" + columnNumMap.get(studyListResp.getCode()).size());
    //        recommendOnlineStudy.setIsFinish(processResp.getTotalStudyNum() == columnNumMap.get(studyListResp.getCode()).size() ? CommonConstant.YES : CommonConstant.NO);
    //    } else if (DICT_ONLINE_STUDY_TYPE_ARTICLE.equals(studyListResp.getStudyType()) && processResp != null) {
    //        // 是否已查看
    //        recommendOnlineStudy.setIsSee(processResp.getIsSee());
    //        recommendOnlineStudy.setIsFinish(processResp.getIsSee());
    //    }
    //}

    private String getVideoSchedule(Long learnPoint, Long mediaTime) {
        BigDecimal ldLearnPoint = BigDecimal.valueOf(learnPoint);
        BigDecimal ldMediaTime = BigDecimal.valueOf(mediaTime);
        BigDecimal percentage = ldLearnPoint.multiply(BigDecimal.valueOf(100)).divide(ldMediaTime, 2, RoundingMode.HALF_UP);
        DecimalFormat df = new DecimalFormat("0.00");
        return df.format(percentage) + "%";
    }
    public Boolean commentAction(CommentActionReq req,Long userId) {
        //覆盖之前的点评时间、点评人员
        LambdaUpdateWrapper<PaperCustomerDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(PaperCustomerDO::getUpdateTime, LocalDateTime.now());
        updateWrapper.set(PaperCustomerDO::getUpdateBy, userId);

        List<PaperCustomerAnswerDO> paperCustomerAnswerDOS = paperCustomerAnswerMapper.lambdaQuery()
                .eq(PaperCustomerAnswerDO::getPaperCustomerCode, req.getPaperCustomerCode()).list();
        if (CollectionUtils.isEmpty(paperCustomerAnswerDOS)||paperCustomerAnswerDOS.size()==0) return Boolean.FALSE;
        //清空之前数据
        paperCustomerAnswerMapper.lambdaUpdate()
                .set(PaperCustomerAnswerDO::getUpdateTime,LocalDateTime.now())
                .set(PaperCustomerAnswerDO::getUpdateBy, userId)
                .set(PaperCustomerAnswerDO::getComment,null)
                .eq(PaperCustomerAnswerDO::getPaperCustomerCode, req.getPaperCustomerCode())
                .update();
        //开始点评
        List<PaperCustomerAnswerDO> updatePaperCustomerAnswerDOS = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(req.getCommentPaperTitleInfoList())){
            //获取登录人身份（班长团组织身份、桌长）
            String commentIdentityName = getCurrentIdentity(req.getCustomerCode(), req.getPaperCustomerCode());
            //保存点评人员、点评时间
            updateWrapper.set(PaperCustomerDO::getCommentCustomerCode, req.getCustomerCode());
            updateWrapper.set(PaperCustomerDO::getCommentTime, LocalDateTime.now());
            updateWrapper.set(PaperCustomerDO::getCommentIdentityName,commentIdentityName);

            Map<String, CommentPaperTitleInfo> commentPaperTitleInfoMap = req.getCommentPaperTitleInfoList()
                    .stream().collect(Collectors.toMap(CommentPaperTitleInfo::getTitleCode, v -> v, (v1, v2) -> v1));
            paperCustomerAnswerDOS.forEach(e->{
                PaperCustomerAnswerDO paperCustomerAnswerDO = new PaperCustomerAnswerDO();
                paperCustomerAnswerDO.setId(e.getId());
                if (commentPaperTitleInfoMap.containsKey(e.getTitleCode())){
                    paperCustomerAnswerDO.setComment(commentPaperTitleInfoMap.get(e.getTitleCode()).getComment());
                }
                paperCustomerAnswerDO.setCreateTime(LocalDateTime.now());
                paperCustomerAnswerDO.setUpdateBy(userId);
                updatePaperCustomerAnswerDOS.add(paperCustomerAnswerDO);
            });
            //发送消息给客服经理
            //CompletableFuture.runAsync(()->sendMessage(req.getPaperCustomerCode(),TITLE_BLANK_PUSH_MESSAGE_TYPE_COMMENT, userId, req.getCustomerCode(),MessageTemplateEnum.CUSTOMER_PAPER_COMMENT_MESSAGE),taskExecutor);
        }else {
            //如果修改评论时把评论清空，变为“未点评”状态，自动取消优秀作业
            updateWrapper.set(PaperCustomerDO::getCommentCustomerCode, null);
            updateWrapper.set(PaperCustomerDO::getCommentTime, null);
            updateWrapper.set(PaperCustomerDO::getCommentIdentityName,null);
            updateWrapper.set(PaperCustomerDO::getIsExcellent, CommonConstant.YES);
        }
        updateWrapper.eq(PaperCustomerDO::getCode, req.getPaperCustomerCode());
        paperCustomerMapper.update(updateWrapper);
        paperCustomerAnswerMapper.updateBatchById(updatePaperCustomerAnswerDOS);
        return Boolean.TRUE;
    }

    private String getCurrentIdentity(String customerCode, String paperCustomerCode) {
        //PaperCustomerDO paperCustomerDO = paperCustomerMapper.lambdaQuery().select(PaperCustomerDO::getEntranceCode)
        //        .eq(PaperCustomerDO::getCode, paperCustomerCode).one();
        //if (paperCustomerDO==null||paperCustomerDO.getEntranceCode()==null){
        //    return null;
        //}
        //GetMonitorGroupHighestIdentityReq identityReq = new GetMonitorGroupHighestIdentityReq();
        //identityReq.setCustomerCodes(Collections.singletonList(customerCode));
        //identityReq.setLessonCode(paperCustomerDO.getEntranceCode());
        //List<GetMonitorGroupHighestIdentityResp> identityResps = customerMonitorFeignApi.getMonitorGroupHighestIdentity(identityReq).data();
        //if (CollectionUtils.isEmpty(identityResps)){
            return "桌长";
        //}
        //return identityResps.get(0).getMonitorGroupHighestIdentityName();
    }

    public List<TestCommentListResp> testCommentList(TestCommentListReq req) {
        //List<GetIdentityLessonInfoResp> lessonCodes = customerMonitorFeignApi.getIdentityLessonInfo(new CodeEntity(req.getCustomerCode())).data();
        //String type = req.getType();
        ////未开课+已节课过滤身份
        //if(Arrays.asList(TITLE_BLANK_PAPER_TEST_COMMENT_LIST_TYPE_NO,TITLE_BLANK_PAPER_TEST_COMMENT_LIST_TYPE_END).contains(type)) {
        //    List<Integer> idenTypeList = new ArrayList<>();
        //    switch (type) {
        //        //未开课-只查询讲师与助教
        //        case TITLE_BLANK_PAPER_TEST_COMMENT_LIST_TYPE_NO:
        //            idenTypeList = Arrays.asList(4,2);
        //            break;
        //            //已结课-只查询讲师
        //        case TITLE_BLANK_PAPER_TEST_COMMENT_LIST_TYPE_END:
        //            idenTypeList = Collections.singletonList(4);
        //            break;
        //    }
        //    List<Integer> finalIdenTypeList = idenTypeList;
        //    lessonCodes = lessonCodes.stream().filter(m -> finalIdenTypeList.contains(m.getType())).collect(Collectors.toList());
        //}
        //List<String> lessonIdentityCodeList = new ArrayList<>();
        //Map<String, GetIdentityLessonInfoResp> mapIdentityLesson = new HashMap<>();
        //if (CollectionUtils.isNotEmpty(lessonCodes)){
        //    //取课期的最大身份
        //    mapIdentityLesson = lessonCodes.stream()
        //            .collect(Collectors.groupingBy(GetIdentityLessonInfoResp::getLessonCode))
        //            .entrySet().stream()
        //            .collect(Collectors.toMap(
        //                    Map.Entry::getKey,
        //                    entry -> entry.getValue().stream()
        //                            .max(Comparator.comparingInt(
        //                                    m -> priorityMap.getOrDefault(m.getType(), Integer.MAX_VALUE)
        //                            )).orElse(new GetIdentityLessonInfoResp())
        //            ));
        //    lessonIdentityCodeList = new ArrayList<>(mapIdentityLesson.keySet());
        //}
        ////查询当前客户归属客户的课期codes
        //List<String> lessonCodeList = getLessonCodeByCustomerCode(req.getCustomerCode());
        //if (CollectionUtils.isEmpty(lessonCodeList) && CollectionUtils.isEmpty(lessonIdentityCodeList)) {
        //    return Collections.emptyList();
        //}
        //List<String> allLessonCodeList = Stream.concat(lessonIdentityCodeList.stream(), lessonCodeList.stream())
        //        .distinct()
        //        .collect(Collectors.toList());
        //
        //List<ListLessonConfigurationInfoByCodeListResp> listResps = offLineLessonFeignApi.listLessonConfigurationInfoByCodeList(new CodeListEntity(allLessonCodeList)).data();
        //
        //if (CollectionUtils.isEmpty(listResps)){
        //    return Collections.emptyList();
        //}
        //List<ListLessonConfigurationInfoByCodeListResp> offlineCourseInfos =new ArrayList<>();
        //if (TitleConstant.TITLE_BLANK_PAPER_TEST_COMMENT_LIST_TYPE_NO.equals(req.getType())) {
        //    offlineCourseInfos = listResps.stream()
        //            .filter(f -> CourseConstant.DICT_OFFLINE_COURSE_LESSON_SUB_STATUS_WAITING_CLASS.equals(f.getSubStatus()))
        //            .collect(Collectors.toList());
        //} else if (TitleConstant.TITLE_BLANK_PAPER_TEST_COMMENT_LIST_TYPE_ING.equals(req.getType())) {
        //    offlineCourseInfos = listResps.stream()
        //            .filter(f -> CourseConstant.DICT_OFFLINE_COURSE_LESSON_SUB_STATUS_IN_CLASS.equals(f.getSubStatus()))
        //            .collect(Collectors.toList());
        //} else if (TitleConstant.TITLE_BLANK_PAPER_TEST_COMMENT_LIST_TYPE_END.equals(req.getType())) {
        //    offlineCourseInfos = listResps.stream()
        //            .filter(f -> CourseConstant.DICT_OFFLINE_COURSE_LESSON_SUB_STATUS_CLASS_ENDED.equals(f.getSubStatus()))
        //            .collect(Collectors.toList());
        //}
        //if (!ObjectUtils.isEmpty(req.getLessonName())){
        //    offlineCourseInfos = offlineCourseInfos.stream()
        //            .filter(f -> f.getLessonName() != null && f.getLessonName().contains(req.getLessonName()))
        //            .collect(Collectors.toList());
        //}
        //if (CollectionUtils.isEmpty(offlineCourseInfos)){
        //    return Collections.emptyList();
        //}
        ////获取关联作业数
        //List<String> offlineCourseCodes = listResps.stream().map(ListLessonConfigurationInfoByCodeListResp::getOfflineCourseCode).collect(Collectors.toList());
        //Map<String, Integer> testNumByOfflineCourseMap = testNumByOfflineCourseCodes(new CodeListEntity(offlineCourseCodes));
        //
        //Map<String, GetIdentityLessonInfoResp> finalMapIdentityLesson = mapIdentityLesson;
        //List<TestCommentListResp> commentListResps = offlineCourseInfos.stream()
        //        .filter(m -> testNumByOfflineCourseMap.containsKey(m.getOfflineCourseCode()) && testNumByOfflineCourseMap.get(m.getOfflineCourseCode()) > 0)
        //        .map(e -> {
        //    TestCommentListResp resp = CopierCopyUtils.convertTo(e, TestCommentListResp.class);
        //    if (testNumByOfflineCourseMap.containsKey(e.getOfflineCourseCode())) {
        //        resp.setTestNum(testNumByOfflineCourseMap.get(e.getOfflineCourseCode()));
        //    }
        //    if (finalMapIdentityLesson.containsKey(e.getLessonCode())) {
        //        resp.setType(finalMapIdentityLesson.get(e.getLessonCode()).getType());
        //    }
        //    return resp;
        //}).collect(Collectors.toList());
        //// 分页逻辑
        //int totalSize = commentListResps.size();
        //int startIdx = (req.getPageNum().intValue() - 1) * req.getPageSize().intValue();
        //if (startIdx >= totalSize) {
        //    return Collections.emptyList();
        //}
        //int endIdx = Math.min(startIdx + req.getPageSize().intValue(), totalSize);
        //return commentListResps.subList(startIdx, endIdx);
        return Collections.emptyList();
    }

    private List<String> getLessonCodeByCustomerCode(String customerCode) {
        List<String> allLessonCodes = new ArrayList<>();
        //EmployeeEntity employee = employeeCacheClient.getEmployeeByCustomerCode(customerCode);
        //if (!Objects.nonNull(employee.getCode())){
        //    return Collections.emptyList();
        //}
        //获取客户自己归属的客户
        List<String> customerCodes = Collections.singletonList(customerCode);
        if (CollectionUtils.isEmpty(customerCodes)) {
            return Collections.emptyList();
        }
        //试卷问卷
        List<PaperCustomerDO> paperCustomerDOS = paperCustomerMapper.lambdaQuery()
                .in(PaperCustomerDO::getCustomerCode, customerCodes)
                .list();
        if (CollectionUtils.isNotEmpty(paperCustomerDOS)) {
            allLessonCodes.addAll(paperCustomerDOS.stream()
                    .filter(f -> TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON.equals(f.getEntranceSource())
                    && StringUtils.isNotBlank(f.getEntranceCode()))
                    .map(PaperCustomerDO::getEntranceCode)
                    .distinct()
                    .collect(Collectors.toList()));
        }
        //调研问卷
        List<SurveyVoteCustomerDO> surveyVoteCustomerDOS = surveyVoteCustomerMapper.lambdaQuery()
                .in(SurveyVoteCustomerDO::getCustomerCode, customerCodes)
                .list();
        if (CollectionUtils.isNotEmpty(surveyVoteCustomerDOS)) {
            allLessonCodes.addAll(surveyVoteCustomerDOS.stream()
                    .filter(f -> TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON.equals(f.getEntranceSource())
                    && StringUtils.isNotBlank(f.getEntranceCode()))
                    .map(SurveyVoteCustomerDO::getEntranceCode)
                    .distinct()
                    .collect(Collectors.toList()));
        }
        return allLessonCodes;
    }

    public List<CustomerTestRecommendListResp> customerTestRecommendList(CustomerTestRecommendListReq req) {
        if (CollectionUtils.isEmpty(req.getAnswerCustomerCodes())){
            return Collections.emptyList();
        }
        List<PaperCustomerDO> paperCustomerDOS = paperCustomerMapper.lambdaQuery()
                .eq(PaperCustomerDO::getEntranceCode, req.getLessonCode())
                .in(PaperCustomerDO::getCustomerCode, req.getAnswerCustomerCodes())
                .eq(PaperCustomerDO::getPaperCode, req.getPaperCode())
                .eq(PaperCustomerDO::getPaperVersionsCode, req.getPaperVersionsCode())
                .list();
        if (CollectionUtils.isEmpty(paperCustomerDOS)){
            return Collections.emptyList();
        }
        if (req.getCommentType().equals("1")){//已点评
            paperCustomerDOS = paperCustomerDOS.stream().filter(f->!ObjectUtils.isEmpty(f.getCommentCustomerCode())).collect(Collectors.toList());
        }else if (req.getCommentType().equals("2")){//未点评
            paperCustomerDOS = paperCustomerDOS.stream().filter(f->ObjectUtils.isEmpty(f.getCommentCustomerCode())).collect(Collectors.toList());
        }
        List<String> customerCodes = paperCustomerDOS.stream().map(PaperCustomerDO::getCustomerCode).collect(Collectors.toList());

        List<CustomerTestRecommendListResp> customerTestRecommendListResps = paperCustomerDOS.stream().map(e -> {
            CustomerTestRecommendListResp resp = new CustomerTestRecommendListResp();
            resp.setSubmitTime(e.getCreateTime());
            resp.setCustomerCode(e.getCustomerCode());
            resp.setPaperCustomerCode(e.getCode());
                    resp.setIsExcellent(e.getIsExcellent() != null && CommonConstant.YES.equals(e.getIsExcellent()) ? CommonConstant.YES : CommonConstant.NO);

            if (e.getCommentCustomerCode() != null) {
                resp.setCommentCustomerCode(e.getCommentCustomerCode());
                resp.setIsOwnComment(req.getCustomerCode().equals(e.getCommentCustomerCode()) ? CommonConstant.YES : CommonConstant.NO);
                if (e.getCommentIdentityName()!=null){
                    resp.setMonitorGroupHighestIdentityName(e.getCommentIdentityName());
                }
                List<GetCustomerKeyInfoFeignResp> feignResps = titleMapper.getCustomerInfo(Collections.singletonList(e.getCommentCustomerCode()));
                if (CollectionUtils.isNotEmpty(feignResps)){
                    resp.setCommentCustomerName(feignResps.get(0).getCustomerName());
                }
            }
            return resp;
        }).sorted(Comparator.comparing(CustomerTestRecommendListResp::getSubmitTime, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collect(Collectors.toList());
        // 分页逻辑
        int totalSize = customerTestRecommendListResps.size();
        int startIdx = Math.toIntExact((req.getPageNum() - 1) * req.getPageSize());
        if (startIdx >= totalSize) {
            return Collections.emptyList();
        }
        int endIdx = Math.toIntExact(Math.min(startIdx + req.getPageSize(), totalSize));
        return customerTestRecommendListResps.subList(startIdx, endIdx);
    }

    public List<CheckIsHaveRecommendStudyResp> checkIsHaveRecommendStudy(String paperVersionsCode,String terminalCode) {
        PaperVersionsDO paperVersionsDO = paperVersionsMapper.lambdaQuery().eq(PaperVersionsDO::getCode, paperVersionsCode)
                .one();
        if (ObjectUtils.isEmpty(paperVersionsDO)){
            return Collections.emptyList();
        }
        List<RecommendStudyDO> recommendStudyDOS = new ArrayList<>();
        List<String> paperOrTitleVersionsCodes = new ArrayList<>();
        if (TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_RELEVANCE_TITLE.equals(paperVersionsDO.getRelevanceRecommendStudyType())){
            //获取此版本中所有题目版本编码
            List<PaperDtlDO> paperDtlDOS = paperDtlMapper.lambdaQuery().eq(PaperDtlDO::getPaperVersionsCode, paperVersionsCode).list();
            if (CollectionUtils.isNotEmpty(paperDtlDOS)){
                paperOrTitleVersionsCodes = paperDtlDOS.stream().map(PaperDtlDO::getTitleVersionsCode).collect(Collectors.toList());
                recommendStudyDOS = recommendStudyMapper.lambdaQuery()
                        .eq(RecommendStudyDO::getSite, TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_SITE_TITLE)
                        .in(RecommendStudyDO::getPaperVersionsCode, paperOrTitleVersionsCodes).list();
            }
        }else if (TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_RELEVANCE_PAPER.equals(paperVersionsDO.getRelevanceRecommendStudyType())){
             recommendStudyDOS = recommendStudyMapper.lambdaQuery()
                    .eq(RecommendStudyDO::getSite, TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_SITE_PAPER)
                    .in(RecommendStudyDO::getPaperVersionsCode, paperVersionsCode).list();
             paperOrTitleVersionsCodes = Collections.singletonList(paperVersionsCode);
        }


        if (CollectionUtils.isEmpty(recommendStudyDOS)) {
            return paperOrTitleVersionsCodes.stream().map(e -> {
                CheckIsHaveRecommendStudyResp resp = new CheckIsHaveRecommendStudyResp();
                resp.setIsHaveRecommendStudy(CommonConstant.NO);
                resp.setVersionsCode(e);
                return resp;
            }).collect(Collectors.toList());
        }
        List<RecommendStudy> recommendStudies = new ArrayList<>();

        Map<String, List<RecommendStudyDO>> recommendStudyGroupDOSMap = recommendStudyDOS.stream()
                .filter(f -> f.getRecommendCode() != null)
                .collect(Collectors.groupingBy(RecommendStudyDO::getRecommendType));

        recommendStudyGroupDOSMap.forEach((commendType, recommendStudyGroupDOS) -> {
            if (CollectionUtils.isNotEmpty(recommendStudyGroupDOS)) {
                switch (commendType) {
                    case TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_ONLINE:
                        // 线上课程
                        CompletableFuture.runAsync(() -> handleOnlineStudy(recommendStudies, recommendStudyGroupDOS,terminalCode), taskExecutor).join();
                        break;
                    case TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_OFFLINE:
                        // 线下课程
                        CompletableFuture.runAsync(() -> handleOfflineStudy(recommendStudies, recommendStudyGroupDOS,terminalCode), taskExecutor).join();
                        break;
                    case TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_PRODUCT:
                        // 商品
                        CompletableFuture.runAsync(() -> handleProductStudy(recommendStudies, recommendStudyGroupDOS), taskExecutor).join();
                        break;
                    case TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_WITNESS:
                        // 见证
                        getWitnessInfo(recommendStudies, recommendStudyGroupDOS);
                        break;
                }
            }
        });
        Map<String, List<RecommendStudy>> recommendStudyMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(recommendStudies)) {
            recommendStudyMap = recommendStudies.stream().collect(Collectors.groupingBy(RecommendStudy::getVersionsCode));
        }
        Map<String, List<RecommendStudy>> finalRecommendStudyMap = recommendStudyMap;
        return paperOrTitleVersionsCodes.stream().map(e -> {
            CheckIsHaveRecommendStudyResp resp = new CheckIsHaveRecommendStudyResp();
            if (!finalRecommendStudyMap.containsKey(e)){
                resp.setIsHaveRecommendStudy(CommonConstant.NO);
                return resp;
            }
            List<RecommendStudy> studies = finalRecommendStudyMap.get(e);
            if (CollectionUtils.isNotEmpty(studies)) {
                List<String> codeList = new ArrayList<>();
                List<String> imgList = new ArrayList<>();
                studies.forEach(item->{
                    if (item.getCode()!=null){
                        codeList.add(item.getCode());
                    }
                    if (item.getImg()!=null){
                        imgList.add(item.getImg());
                    }
                });
                resp.setIsHaveRecommendStudy(CollectionUtils.isEmpty(codeList) ? CommonConstant.NO : CommonConstant.YES);
                resp.setRecommendStudyImgMainList(CollectionUtils.isNotEmpty(imgList) ? imgList: Collections.emptyList());
                resp.setVersionsCode(e);
            }
            return resp;
        }).collect(Collectors.toList());
    }

    private void getWitnessInfo(List<RecommendStudy> recommendStudies, List<RecommendStudyDO> recommendStudyGroupDOS) {
        recommendStudyGroupDOS.forEach(e -> {
            RecommendStudy recommendStudy = new RecommendStudy();
            recommendStudy.setCode(e.getRecommendCode());
            recommendStudy.setVersionsCode(e.getPaperVersionsCode());
            recommendStudies.add(recommendStudy);
        });
    }

    //线上课程
    private void handleOnlineStudy(List<RecommendStudy> recommendStudies, List<RecommendStudyDO> recommendStudyGroupDOS,String terminalCode) {
        //List<String> recommendCodes = recommendStudyGroupDOS.stream().map(RecommendStudyDO::getRecommendCode).collect(Collectors.toList());
        //GetOnlineStudyListOnTitleBankReq bankReq = new GetOnlineStudyListOnTitleBankReq();
        //bankReq.setOnlineStudyCodes(recommendCodes);
        //bankReq.setTerminalCode(terminalCode);
        //Map<String,GetOnlineStudyListResp> onlineStudyListResps = Optional.ofNullable(
        //                onlineStudyFeignApi.getOnlineStudyListOnTitleBank(bankReq).data())
        //        .orElse(Collections.emptyList())
        //        .stream()
        //        .filter(Objects::nonNull)
        //        .filter(f -> CourseConstant.DICT_COURSE_STATUS_ON_SHELF.equals(f.getStatus()))
        //        .collect(Collectors.toMap(GetOnlineStudyListResp::getCode,v->v,(v1,v2)->v1));
        //recommendStudyGroupDOS.stream().filter(f->onlineStudyListResps.containsKey(f.getRecommendCode())).forEach(e->{
        //    GetOnlineStudyListResp onlineStudyListResp = onlineStudyListResps.get(e.getRecommendCode());
        //    if (!ObjectUtils.isEmpty(onlineStudyListResp)){
        //        RecommendStudy recommendStudy = new RecommendStudy();
        //        recommendStudy.setImg(onlineStudyListResp.getMainPicPath());
        //        recommendStudy.setCode(onlineStudyListResp.getCode());
        //        recommendStudy.setVersionsCode(e.getPaperVersionsCode());
        //        recommendStudies.add(recommendStudy);
        //    }
        //
        //});
    }

    // 线下课程
    private void handleOfflineStudy(List<RecommendStudy> recommendStudies, List<RecommendStudyDO> recommendStudyGroupDOS,String terminalCode) {
        //List<String> recommendCodes = recommendStudyGroupDOS.stream().map(RecommendStudyDO::getRecommendCode).collect(Collectors.toList());
        //GetOfflineCourseImgReq courseImgReq = new GetOfflineCourseImgReq();
        //courseImgReq.setOfflineCourseCodes(recommendCodes);
        //courseImgReq.setSysTerminal(terminalCode);
        //Map<String, GetOfflineCourseImgResp> courseByCodesRespMap = Optional.ofNullable(
        //                offlineCourseFeignApi.getOfflineCourseImg(courseImgReq).data())
        //        .orElse(Collections.emptyList())
        //        .stream()
        //        .filter(Objects::nonNull)
        //        .filter(f -> CourseConstant.DICT_COURSE_STATUS_ON_SHELF.equals(f.getStatus()))
        //        .collect(Collectors.toMap(GetOfflineCourseImgResp::getOfflineCourseCode,v->v,(v1,v2)->v1));
        //
        //recommendStudyGroupDOS.stream().filter(f->courseByCodesRespMap.containsKey(f.getRecommendCode())).forEach(e->{
        //    GetOfflineCourseImgResp courseByCodesResp = courseByCodesRespMap.get(e.getRecommendCode());
        //    if (!ObjectUtils.isEmpty(courseByCodesResp)){
        //        RecommendStudy recommendStudy = new RecommendStudy();
        //        recommendStudy.setImg(courseByCodesResp.getImgMain());
        //        recommendStudy.setCode(courseByCodesResp.getOfflineCourseCode());
        //        recommendStudy.setVersionsCode(e.getPaperVersionsCode());
        //        recommendStudies.add(recommendStudy);
        //    }
        //
        //});
    }

    // 商品
    private void handleProductStudy(List<RecommendStudy> recommendStudies, List<RecommendStudyDO> recommendStudyGroupDOS) {
        //List<String> recommendCodes = recommendStudyGroupDOS.stream().map(RecommendStudyDO::getRecommendCode).collect(Collectors.toList());
        //Map<String,getCustomerBuyGoodsInfoResp> goodsInfoRespMap = Optional.ofNullable(
        //                goodsInfoFeignApi.getCustomerBuyGoodsInfo(new CodeListEntity(recommendCodes)).data())
        //        .orElse(Collections.emptyList())
        //        .stream()
        //        .filter(Objects::nonNull)
        //        .filter(f -> GoodsConstant.GOODS_STATUS_PUT_SHELF.equals(f.getStatus()))
        //        .collect(Collectors.toMap(getCustomerBuyGoodsInfoResp::getCode,v->v,(v1,v2)->v1));
        //
        //recommendStudyGroupDOS.stream().filter(f->goodsInfoRespMap.containsKey(f.getRecommendCode())).forEach(e->{
        //    getCustomerBuyGoodsInfoResp buyGoodsInfoResp = goodsInfoRespMap.get(e.getRecommendCode());
        //    if (!ObjectUtils.isEmpty(buyGoodsInfoResp)){
        //        RecommendStudy recommendStudy = new RecommendStudy();
        //        recommendStudy.setCode(buyGoodsInfoResp.getCode());
        //        recommendStudy.setVersionsCode(e.getPaperVersionsCode());
        //        recommendStudies.add(recommendStudy);
        //    }
        //});
    }


    public GetCustomerTestUserLecturerResp getCustomerTestUserLecturer(GetCustomerTestUserLecturerReq req) {
        // 获取课程关联的所有作业
        List<GetCustomerTestUserLecturerDTO> getCustomerTestUserLecturerDTOS = paperMapper.getCustomerTestUserLecturer(req.getCourseCode());
        if (CollectionUtils.isEmpty(getCustomerTestUserLecturerDTOS)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该课程还未设置作业");
        }

        // 获取所有客户回答此课程作业的数据
        List<String> versionsCodes = getCustomerTestUserLecturerDTOS.stream()
                .map(GetCustomerTestUserLecturerDTO::getVersionsCode)
                .collect(Collectors.toList());

        List<PaperCustomerDO> paperCustomerDOS = paperCustomerMapper.lambdaQuery()
                .eq(PaperCustomerDO::getEntranceSource, TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON)
                .eq(PaperCustomerDO::getEntranceCode, req.getLessonCode())
                .in(PaperCustomerDO::getPaperVersionsCode, versionsCodes)
                .isNotNull(PaperCustomerDO::getSubmitTime)
                .list();

        if (CollectionUtils.isEmpty(paperCustomerDOS)) {
            return new GetCustomerTestUserLecturerResp();
        }

        // 获取客户信息
        Map<String, GetCustomerKeyInfoFeignResp> customerInfoMap = getCustomerInfoMap(paperCustomerDOS);

        // 组装返回参数
        return buildResponse(paperCustomerDOS, getCustomerTestUserLecturerDTOS, customerInfoMap,req);
    }

    private Map<String, GetCustomerKeyInfoFeignResp> getCustomerInfoMap(List<PaperCustomerDO> paperCustomerDOS) {
        List<String> customerCodes = paperCustomerDOS.stream()
                .map(PaperCustomerDO::getCustomerCode)
                .distinct()
                .collect(Collectors.toList());

        List<GetCustomerKeyInfoFeignResp> data = titleMapper.getCustomerInfo(customerCodes);
        return CollectionUtils.isEmpty(data) ? new HashMap<>() : data.stream()
                .collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (k1, k2) -> k2));
    }

    private GetCustomerTestUserLecturerResp buildResponse(List<PaperCustomerDO> paperCustomerDOS,
                                                          List<GetCustomerTestUserLecturerDTO> getCustomerTestUserLecturerDTOS,
                                                          Map<String, GetCustomerKeyInfoFeignResp> customerInfoMap,
                                                          GetCustomerTestUserLecturerReq req) {
        GetCustomerTestUserLecturerResp resp = new GetCustomerTestUserLecturerResp();
        resp.setSubmitCustomerNum((int) paperCustomerDOS.stream().map(PaperCustomerDO::getCustomerCode).distinct().count());
        resp.setSubmitTestNum(paperCustomerDOS.size());

        Map<String, List<PaperCustomerDO>> customerPaperMap = paperCustomerDOS.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(PaperCustomerDO::getCustomerCode));

        Map<String, GetCustomerTestUserLecturerDTO> testUserLecturerDTOMap = getCustomerTestUserLecturerDTOS.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(GetCustomerTestUserLecturerDTO::getVersionsCode, v -> v, (k1, k2) -> k2));

        List<CustomerCourseTestInfo> customerCourseTestInfoList = customerPaperMap.entrySet().stream()
                .map(entry -> buildCustomerCourseTestInfo(entry.getKey(), entry.getValue(), customerInfoMap, testUserLecturerDTOMap))
                .collect(Collectors.toList());

        // 分页逻辑
        int startIdx = Math.toIntExact((req.getPageNum() - 1) * req.getPageSize());
        int endIdx = Math.toIntExact(Math.min(startIdx + req.getPageSize(), customerCourseTestInfoList.size()));
        if (startIdx < customerCourseTestInfoList.size()) {
            resp.setCustomerCourseTestInfoList(customerCourseTestInfoList.subList(startIdx, endIdx));
        }
        return resp;
    }

    private CustomerCourseTestInfo buildCustomerCourseTestInfo(String customerCode, List<PaperCustomerDO> paperCustomers, Map<String, GetCustomerKeyInfoFeignResp> customerInfoMap, Map<String, GetCustomerTestUserLecturerDTO> testUserLecturerDTOMap) {
        CustomerCourseTestInfo courseTestInfo = new CustomerCourseTestInfo();
        courseTestInfo.setSubmitNum(paperCustomers.size());
        courseTestInfo.setCustomerCode(customerCode);
        if (customerInfoMap.containsKey(customerCode)) {
            courseTestInfo.setCustomerName(customerInfoMap.get(customerCode).getCustomerName());
        }

        courseTestInfo.setCourseTestInfoList(paperCustomers.stream()
                .filter(f -> testUserLecturerDTOMap.containsKey(f.getPaperVersionsCode()))
                .map(e -> buildCourseTestInfo(e, testUserLecturerDTOMap))
                .collect(Collectors.toList()));

        return courseTestInfo;
    }

    private CourseTestInfo buildCourseTestInfo(PaperCustomerDO paperCustomer, Map<String, GetCustomerTestUserLecturerDTO> testUserLecturerDTOMap) {
        CourseTestInfo testInfo = new CourseTestInfo();
        testInfo.setIsComment(paperCustomer.getCommentCustomerCode() != null ? CommonConstant.YES : CommonConstant.NO);
        testInfo.setSubmitTime(paperCustomer.getSubmitTime());
        testInfo.setPaperCustomerCode(paperCustomer.getCode());
        GetCustomerTestUserLecturerDTO lecturerDTO = testUserLecturerDTOMap.get(paperCustomer.getPaperVersionsCode());
        if (lecturerDTO != null) {
            testInfo.setType(lecturerDTO.getBelongModule());
            testInfo.setTypeName(systemCacheService.getDictNameByCode(lecturerDTO.getBelongModule()));
            testInfo.setName(lecturerDTO.getName());
        }

        return testInfo;
    }

    public Boolean backgroundPush(BackgroundPushReq req,Long userId) {
        //获取客户编码
        List<String> customerCodes = getCustomerCodes(req);
        //获取试卷、问卷名称
        BackgroundPushDTO backgroundPushDTO = paperVersionsMapper.backgroundPush(req.getVersionsCode());
        //发送消息
        Boolean isSend = CompletableFuture.supplyAsync(() ->
                sendCustomerPaperMsg(customerCodes, backgroundPushDTO.getPaperOrVoteName(), req.getVersionsCode(),req.getPushType(), req.getBelongModule(),req.getBelongCourseInfo()), taskExecutor).join();
        //保存记录
        LocalDateTime now = LocalDateTime.now();
        BackgroundPushDO backgroundPushDO = CopierCopyUtils.convertTo(req, BackgroundPushDO.class);
        backgroundPushDO.setPaperOrVoteCode(req.getCode());
        backgroundPushDO.setPushCustomerCode(req.getCustomerCode());
        backgroundPushDO.setCode(CodeGenerator.TITLE_BANK_BACKGROUND_PUSH.getCode());
        backgroundPushDO.setCreateBy(userId);
        backgroundPushDO.setCreateTime(now);
        backgroundPushDO.setIsSend(isSend ? CommonConstant.YES : CommonConstant.NO);
        if (CollectionUtils.isNotEmpty(req.getPushInfoList())){
            List<BackgroundPushDtlDO> backgroundPushDtlDOList = req.getPushInfoList().stream().map(e -> {
                BackgroundPushDtlDO backgroundPushDtlDO = CopierCopyUtils.convertTo(e, BackgroundPushDtlDO.class);
                backgroundPushDtlDO.setCode(CodeGenerator.TITLE_BANK_BACKGROUND_PUSH_DTL.getCode());
                backgroundPushDtlDO.setCreateBy(userId);
                backgroundPushDtlDO.setCreateTime(now);
                backgroundPushDtlDO.setBackgroundCode(backgroundPushDO.getCode());
                return backgroundPushDtlDO;
            }).collect(Collectors.toList());
            backgroundPushDtlMapper.insertBatchSomeColumn(backgroundPushDtlDOList);
        }
        return backgroundPushMapper.save(backgroundPushDO);
    }


    private List<String> getCustomerCodes(BackgroundPushReq req) {
        List<String> customerCodes = new ArrayList<>();

        try {
            if (TitleConstant.TITLE_BLANK_BACKGROUND_PUSH_TYPE_IDENTITY.equals(req.getPushType())){
                List<String> allIdentityCodes = req.getPushInfoList().stream().map(PushInfo::getSubType).collect(Collectors.toList());
                //根据身份获取所有客户编码
                //customerCodes = customerIdentityFeignApi.getCustomerByIdentityList(new CodeListEntity(allIdentityCodes)).data();

            }else if (TitleConstant.TITLE_BLANK_BACKGROUND_PUSH_TYPE_POSITION.equals(req.getPushType())){
                List<String> allStationEncodes = req.getPushInfoList().stream().map(PushInfo::getSubType).collect(Collectors.toList());
                //根据公司职位获取所有客户编码
                //customerCodes = employeeFeignApi.getCustomerCodesByStationEncode(new CodeListEntity(allStationEncodes)).data();

            }else if (TitleConstant.TITLE_BLANK_BACKGROUND_PUSH_TYPE_EMPLOYEE_CODE.equals(req.getPushType())) {
                //导入员工工号获取员工客户编码
                List<ExportEmployeeCodeResp> employeeData =  importExcelData(req.getUploadLinkUrl(),ExportEmployeeCodeResp.class);
                if (CollectionUtils.isNotEmpty(employeeData)&&
                        (employeeData.get(0).getEmployeeCode()==null||employeeData.get(0).getEmployeeName()==null)){
                    throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "file.format.false");
                }
                //员工工号
                List<String> employeeCodeList = employeeData.stream()
                        .map(ExportEmployeeCodeResp::getEmployeeCode)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());

                //if (CollectionUtils.isNotEmpty(employeeCodeList)) {
                //    List<EmployeeEntity> employees = employeeCacheClient.listEmployeeByCodes(employeeCodeList);
                //    customerCodes =  CollectionUtils.isEmpty(employees)
                //            ? Collections.emptyList()
                //            : employees.stream()
                //            .map(EmployeeEntity::getCustomerCode)
                //            .filter(Objects::nonNull)
                //            .collect(Collectors.toList());
                //}
            }else if (TitleConstant.TITLE_BLANK_BACKGROUND_PUSH_TYPE_CUSTOMER_USER_ID.equals(req.getPushType())){
                //导入客户ID获取客户编码
                List<ExportCustomerUserIdResp> employeeData = importExcelData(req.getUploadLinkUrl(), ExportCustomerUserIdResp.class);
                if (CollectionUtils.isNotEmpty(employeeData)&&
                        (employeeData.get(0).getCustomerUserId()==null||employeeData.get(0).getCustomerName()==null)){
                    throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "file.format.false");
                }
                //客户ID
                List<Long> customerUserIdList = employeeData.stream()
                        .map(ExportCustomerUserIdResp::getCustomerUserId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
                customerCodes = titleMapper.getCustomerCodeByIdList(customerUserIdList);
            }

        } catch (IOException e) {
            log.error("获取客户编码失败{}", e);
            throw new RuntimeException("获取客户编码失败: " + e.getMessage(), e);
        }
        return CollectionUtils.isNotEmpty(customerCodes)? customerCodes.stream().distinct().collect(Collectors.toList()):customerCodes;
    }


    public Boolean sendCustomerPaperMsg(List<String> customerCodeList, String paperName,
                                        String voteVersionsCode,String pushType,
                                        String belongModule,
                                        String pushContent) {
        log.info("发送试卷问卷消息：{},{},{},{},{}",JSON.toJSONString(customerCodeList),
                paperName,voteVersionsCode,pushType,belongModule);
        if (CollectionUtils.isEmpty(customerCodeList)) {
            return Boolean.FALSE;
        }
        customerCodeList = customerCodeList.stream().distinct().collect(Collectors.toList());
        List<List<String>> customerCodePartition = Lists.partition(customerCodeList, GlobalConstant.Number.FIVE_THOUSAND_INT);
        Map<String, Object> paramMap = new HashMap<>();
        if(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER.equals(belongModule)){
            paramMap.put("linkType", "paperAnswer");
            paramMap.put("versionType", "paperVersionsCode");
        }else if(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE.equals(belongModule)){
            paramMap.put("linkType", "voteAnswer");
            paramMap.put("versionType", "voteVersionsCode");
        }else if(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_SURVEY_VOTE.equals(belongModule)){
            paramMap.put("linkType", "surveyVote");
            paramMap.put("versionType", "surveyVoteVersionCode");
        }else{
            return Boolean.FALSE;
        }
        paramMap.put("paperName", paperName);
        paramMap.put("paperVersionsCode", voteVersionsCode);
        paramMap.put("pushContent",pushContent);
        //MessageBizDataDTO messageBizDataDTO = new MessageBizDataDTO();
        //messageBizDataDTO.setBizDataCode(voteVersionsCode);
        //messageBizDataDTO.setMessageType(DictEntityConstant.BIZ_MESSAGE_TYPE_NOT_ORDER);
        //messageBizDataDTO.setImgMain(properties.getDemandSupply().getIcon());
        //messageBizDataDTO.setBizProductType(pushType);
        //messageBizDataDTO.setBizMessageType(DictEntityConstant.BIZ_MESSAGE_TYPE_NOT_ORDER);
        //MessageTemplateEnum messageTemplateEnum = com.yoao.cloud.utils.StringUtils.isNotBlank(pushContent)
        //        ? MessageTemplateEnum.CUSTOMER_TEST_QUESTION_CUSTOMIZE_MESSAGE : MessageTemplateEnum.CUSTOMER_TEST_QUESTION_MESSAGE;
        //customerCodePartition.forEach(customerCodes -> {
        //    List<String> noWorkWechatCustomerCodes=null;
        //    List<String> workWechatCustomerCodes =null;
        //    List<GetEmployeeByCustomerCodeResp> employeeInfo = employeeFeignApi.getEmployeeByCustomerCode(new CodeListEntity(customerCodes)).data();
        //    if (CollectionUtils.isNotEmpty(employeeInfo)) {
        //        workWechatCustomerCodes = employeeInfo.stream().filter(t -> DictEntityConstant.EMPLOYEE_STATUS_WORK.equals(t.getStatus())
        //        &&DictEntityConstant.DICT_PERSON_COMPANY.equals(t.getEmployeeType())).map(GetEmployeeByCustomerCodeResp::getCustomerCode).collect(Collectors.toList());
        //    }
        //    if(!Arrays.asList(TitleConstant.TITLE_BLANK_BACKGROUND_PUSH_TYPE_POSITION,
        //            TitleConstant.TITLE_BLANK_BACKGROUND_PUSH_TYPE_EMPLOYEE_CODE).contains(pushType)){
        //        if (CollectionUtils.isEmpty(employeeInfo) || CollectionUtils.isEmpty(workWechatCustomerCodes)) {
        //            noWorkWechatCustomerCodes = customerCodes;
        //        } else {
        //            noWorkWechatCustomerCodes = ListUtil.listDifference(customerCodes, workWechatCustomerCodes);
        //        }
        //    }
        //
        //    if (CollectionUtils.isNotEmpty(workWechatCustomerCodes)) {
        //        SendUserMessageReq employeeMessageReq = SendUserMessageReq.builder()
        //                .templateCode(messageTemplateEnum)
        //                .messageTypes(SEND_MESS_WORK_WECHAT)
        //                .users(workWechatCustomerCodes)
        //                .messageParams(paramMap)
        //                .build();
        //        messageFeignApi.sendUserMessage(employeeMessageReq);
        //    }
        //
        //
        //    if (CollectionUtils.isNotEmpty(noWorkWechatCustomerCodes)) {
        //        SendUserMessageReq customerMessageReq = SendUserMessageReq.builder()
        //                .templateCode(messageTemplateEnum)
        //                .messageTypes(SEND_MESS_APP, SEND_MESS_SITE)
        //                .users(noWorkWechatCustomerCodes)
        //                .messageParams(paramMap)
        //                .messageBizDataDTO(messageBizDataDTO)
        //                .build();
        //        messageFeignApi.sendUserMessage(customerMessageReq);
        //    }
        //});
        return Boolean.TRUE;
    }


    public IPage<BackgroundPushDtlPageResp> backgroundPushDtlPage(BackgroundPushDtlPageReq req) {
        IPage<BackgroundPushDtlPageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(PaperPageResp.class, "tbp.create_time");
        page =backgroundPushMapper.backgroundPushDtlPage(page,params);
        if (CollectionUtils.isEmpty(page.getRecords())){
            return new Page<>();
        }
        List<String> customerCodes = page.getRecords().stream().map(BackgroundPushDtlPageDTO::getCustomerCode).collect(Collectors.toList());
        //获取推送人员信息
        Map<String, String> customerInfoMap =  new HashMap<>();
        List<GetCustomerKeyInfoFeignResp> customerKeyInfoFeignResps = titleMapper.getCustomerInfo(customerCodes);
        if (CollectionUtils.isNotEmpty(customerKeyInfoFeignResps)){
             customerInfoMap = customerKeyInfoFeignResps.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode,
                    GetCustomerKeyInfoFeignResp::getCustomerName, (v1, v2) -> v1));
        }
        Map<String, String> finalCustomerInfoMap = customerInfoMap;
        return page.convert(e->{
            BackgroundPushDtlPageResp resp = CopierCopyUtils.convertTo(e, BackgroundPushDtlPageResp.class);
            resp.setPushContentTypeName(systemCacheService.getDictNameByCode(e.getPushContentType()));
            resp.setPushTypeName(systemCacheService.getDictNameByCode(e.getPushType()));
            if (finalCustomerInfoMap.containsKey(e.getCustomerCode())){
                resp.setPushCustomer(finalCustomerInfoMap.get(e.getCustomerCode())+"("+e.getEmployeeCode()+")");
            }
            if (CollectionUtils.isNotEmpty(e.getSubPushTypeInfoList())){
                resp.setSubPushTypeName(e.getSubPushTypeInfoList().stream().map(SubPushTypeInfoDTO::getSubTypeName).collect(Collectors.joining(",")));
            }
            return resp;
        });
    }

    public void downloadPushDtlUrl(String url, HttpServletResponse response) {
        try (InputStream inputStream = new URL(url).openStream()) {
            response.setContentType("application/vnd.ms-excel;charset=UTF-8");
            response.setCharacterEncoding(GlobalConstant.Sys.UTF8);
            String fileName = URLEncoder.encode("下载推送详情地址".concat(".xlsx"), GlobalConstant.Sys.UTF8);
            response.setHeader("Content-disposition", "attachment;filename=" + fileName);
            FileUtil.write(inputStream, response.getOutputStream());
        } catch (IOException e) {
            log.error("下载推送详情地址失败：{}" ,e.getMessage());
        }
    }

    public void downloadEmployeeCodeUrl(HttpServletResponse response) {
        try (InputStream inputStream = new URL(properties.getDownloadEmployeeCodeUrl()).openStream()) {
            response.setContentType("application/vnd.ms-excel;charset=UTF-8");
            response.setCharacterEncoding(GlobalConstant.Sys.UTF8);
            String fileName = URLEncoder.encode("下载导入员工工号模版".concat(".xlsx"), GlobalConstant.Sys.UTF8);
            response.setHeader("Content-disposition", "attachment;filename=" + fileName);
            FileUtil.write(inputStream, response.getOutputStream());
        } catch (IOException e) {
            log.error("下载导入员工工号模版失败：{}" ,e.getMessage());
        }
    }

    public void downloadCustomerUserIdUrl(HttpServletResponse response) {
        try (InputStream inputStream = new URL(properties.getDownloadCustomerUserIdUrl()).openStream()) {
            response.setContentType("application/vnd.ms-excel;charset=UTF-8");
            response.setCharacterEncoding(GlobalConstant.Sys.UTF8);
            String fileName = URLEncoder.encode("下载导入客户ID模版".concat(".xlsx"), GlobalConstant.Sys.UTF8);
            response.setHeader("Content-disposition", "attachment;filename=" + fileName);
            FileUtil.write(inputStream, response.getOutputStream());
        } catch (IOException e) {
            log.error("下载导入客户ID模版失败：{}" ,e.getMessage());
        }
    }
    /**
     * @description: 路径转化成流的形式，并解析Excel数据
     * @param fileUrl
     * @param clazz
     * @return List<T>
     * @author tdd
     * @date 2025/4/9 17:23
     **/
    private <T> List<T> importExcelData(String fileUrl, Class<T> clazz) throws IOException {
        try (InputStream inputStream = new URL(fileUrl).openStream()) {
            List<T> data = ExcelUtil.importFun(inputStream, clazz);
            if (CollectionUtils.isEmpty(data)) {
                throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "title.blank.no.data");
            }
            return data;
        }
    }

    public Boolean setExcellent(SetExcellentReq req,Long userId) {
        return paperCustomerMapper.lambdaUpdate()
                .set(PaperCustomerDO::getIsExcellent, req.getIsExcellent())
                .set(PaperCustomerDO::getUpdateTime,LocalDateTime.now())
                .set(PaperCustomerDO::getUpdateBy, userId)
                .eq(PaperCustomerDO::getCode, req.getPaperCustomerCode())
                .update();
    }

    public ExcellentTestListResp excellentTestList(ExcellentTestListReq req) {
        ExcellentTestListResp resp = new ExcellentTestListResp();
        Map<String, Object> params = req.toBeanMap(ExcellentTestListReq.class);
        //1、首先：优秀作业显示在上面、非优秀作业显示在下面
        //2、其次：按照提交时间倒序排序
        List<ExcellentTestListDTO> excellentTestListDTOS = paperMapper.excellentTestList(params);
        if (CollectionUtils.isEmpty(excellentTestListDTOS)){
            return resp;
        }
        Map<String, GetCustomerKeyInfoFeignResp> customerInfoMap = new HashMap<>();
        List<String> customerCodes = excellentTestListDTOS.stream().map(ExcellentTestListDTO::getCustomerCode).collect(Collectors.toList());
        List<GetCustomerKeyInfoFeignResp> data = titleMapper.getCustomerInfo(customerCodes);
        if (CollectionUtils.isNotEmpty(data)){
            customerInfoMap = data.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (k1, k2) -> k2));
        }
//        List<String> commentCustomerCodes = excellentTestListDTOS.stream().map(ExcellentTestListDTO::getCommentCustomerCode).distinct()
//                .filter(Objects::nonNull).collect(Collectors.toList());
//        GetMonitorGroupHighestIdentityReq identityReq = new GetMonitorGroupHighestIdentityReq();
//        identityReq.setLessonCode(req.getOfflineLessonCode());
//        identityReq.setCustomerCodes(commentCustomerCodes);
//        //获取点评人员的班长团最高组织身份
//        Map<String, GetMonitorGroupHighestIdentityResp> monitorGroupHighestIdentityRespMap = Optional.ofNullable(customerMonitorFeignApi.getMonitorGroupHighestIdentity(identityReq).data())
//                .orElse(Collections.emptyList())
//                .stream()
//                .filter(Objects::nonNull)
//                .collect(Collectors.toMap(GetMonitorGroupHighestIdentityResp::getCustomerCode, v -> v, (v1, v2) -> v1));
        Map<String, GetCustomerKeyInfoFeignResp> finalCustomerInfoMap = customerInfoMap;
        List<ExcellentTestDtl> excellentTestDtls = excellentTestListDTOS.stream().map(e -> {
            ExcellentTestDtl excellentTestDtl = CopierCopyUtils.convertTo(e, ExcellentTestDtl.class);
            excellentTestDtl.setType(e.getBelongModule());
            excellentTestDtl.setTypeName(systemCacheService.getDictNameByCode(e.getBelongModule()));
            if (finalCustomerInfoMap.containsKey(e.getCustomerCode())) {
                GetCustomerKeyInfoFeignResp keyInfoFeignResp = finalCustomerInfoMap.get(e.getCustomerCode());
                if (keyInfoFeignResp != null) {
                    excellentTestDtl.setCustomerName(keyInfoFeignResp.getCustomerName());
                }
            }
            if (e.getCommentIdentityName()!=null){
                excellentTestDtl.setMonitorGroupHighestIdentityName(e.getCommentIdentityName());
            }
            return excellentTestDtl;
        }).collect(Collectors.toList());
        resp.setExcellentNum((int) excellentTestListDTOS.stream().filter(f->CommonConstant.YES.equals(f.getIsExcellent())).count());
        resp.setCommentTestNum((int) excellentTestListDTOS.stream().filter(f->f.getCommentCustomerCode()!=null).count());
        // 分页逻辑
        int startIdx = (int) ((req.getPageNum() - 1) * req.getPageSize());
        int endIdx = Math.toIntExact(Math.min(startIdx + req.getPageSize(), excellentTestDtls.size()));
        if (startIdx < excellentTestDtls.size()) {
            resp.setExcellentTestDtlList(excellentTestDtls.subList(startIdx, endIdx));
        }
        return resp;
    }

    public String getExportCustomerPaperFixedTemplateUrl(List<CheckPaperCustomerInfoDTO> paperCustomerAnswerDOS,Map<String, SubmitCustomerTitleInfo> submitCustomerTitleInfoMap) {
        //TODO
        String url = "";
        GetCustomerAnswerPaperBaseInfo answerPaperBaseInfo = getCustomerAnswerPaperBaseInfo(paperCustomerAnswerDOS,submitCustomerTitleInfoMap);
        if (answerPaperBaseInfo.getTitleTemplateUrl() == null) {
            return url;
        }
        // 从指定URL获取输入流
        try (InputStream inputStream = new URL(answerPaperBaseInfo.getTitleTemplateUrl()).openStream();
             Workbook workbook = new XSSFWorkbook(inputStream);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            log.info("处理文件: {}", JSON.toJSONString(answerPaperBaseInfo));
            // 存储替换关系
            Map<String, String> replacementMap = new HashMap<>();
            replacementMap.put(TitleConstant.ZH, answerPaperBaseInfo.getGroupNo() != null ? answerPaperBaseInfo.getGroupNo() : "");
            replacementMap.put(TitleConstant.XM, answerPaperBaseInfo.getCustomerName() != null ? answerPaperBaseInfo.getCustomerName() : "");
            replacementMap.put(TitleConstant.GS, answerPaperBaseInfo.getCompanyName() != null ? answerPaperBaseInfo.getCompanyName() : "");
            replacementMap.put(TitleConstant.HY, answerPaperBaseInfo.getIndustryName() != null ? answerPaperBaseInfo.getIndustryName() : "");
            replacementMap.put(TitleConstant.GM, answerPaperBaseInfo.getCompanySize() != null ? answerPaperBaseInfo.getCompanySize() : "");

            // 创建绘图工具
//            CreationHelper helper = workbook.getCreationHelper();
//            Drawing<?> drawing = workbook.createSheet().createDrawingPatriarch();

            // 遍历工作簿中的每个工作表
            for (Sheet sheet : workbook) {
                for (Row row : sheet) {
                    for (Cell cell : row) {
                        // 检查单元格类型并进行替换
                        if (cell.getCellTypeEnum().equals(CellType.STRING)) {
                            String cellValue = cell.getStringCellValue();
                            // 检查是否在替换中
                            if (replacementMap.containsKey(cellValue)) {
                                cell.setCellValue(replacementMap.get(cellValue)); // 替换单元格值
                            }
                            if (CollectionUtils.isNotEmpty(answerPaperBaseInfo.getTitleInfoList())) {
                                for (CustomerTitleInfo titleInfo : answerPaperBaseInfo.getTitleInfoList()) {
                                    if (cellValue.equals("Q" + titleInfo.getSort())) {
                                        cell.setCellValue(titleInfo.getCustomerAnswer()!=null?titleInfo.getCustomerAnswer():"");
//                                        getAnswerImg(workbook,cell,helper,drawing,titleInfo.getCustomerAnswerImgList());
                                    }
                                }
                            }else {
                                if (cellValue.matches("Q\\d+")) { // 匹配 "Q" 后跟一个或多个数字
                                    cell.setCellValue("");
                                }
                            }
                        }
                    }
                }
            }

            // 将修改后的Excel写入输出流
            workbook.write(outputStream);

            // 上传文件
            byte[] bytes = outputStream.toByteArray();
            String key = "system/common/" + DateUtil.format(LocalDateTime.now(), DateUtil.YYYYMMDD) + "/" + snowflakeIdGenerator.nextId() + ".xlsx";
            StorageUploadResult uploadResult = fileStorageService.upload(key, bytes);
            url = uploadResult.getUrl();

            log.info("处理文件成功: {}", JSON.toJSONString(answerPaperBaseInfo));
        } catch (IOException e) {
            log.error("处理文件失败，原因：{}，数据：{}", e.getMessage(), JSON.toJSONString(answerPaperBaseInfo));
        }
        return url;
    }

    private GetCustomerAnswerPaperBaseInfo getCustomerAnswerPaperBaseInfo(List<CheckPaperCustomerInfoDTO> paperCustomerAnswerDOS,Map<String, SubmitCustomerTitleInfo> submitCustomerTitleInfo) {
        GetCustomerAnswerPaperBaseInfo baseInfo = new GetCustomerAnswerPaperBaseInfo();
        if (CollectionUtils.isEmpty(paperCustomerAnswerDOS)) {
            return baseInfo;
        }
        String customerCode = paperCustomerAnswerDOS.get(0).getCustomerCode();

        List<String> titleVersionsCodes = paperCustomerAnswerDOS.stream().map(CheckPaperCustomerInfoDTO::getTitleVersionsCode).collect(Collectors.toList());
        //获取所有选项内容
        Map<String, String> optionMap = titleOptionMapper.lambdaQuery()
                .select(TitleOptionDO::getCode, TitleOptionDO::getOption)
                .in(TitleOptionDO::getTitleVersionsCode, titleVersionsCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(TitleOptionDO::getCode, TitleOptionDO::getOption, (v1, v2) -> v1));
        baseInfo.setTitleTemplateUrl(paperCustomerAnswerDOS.get(0).getTitleTemplateUrl());
        baseInfo.setCustomerCode(customerCode);
        baseInfo.setTitleInfoList(paperCustomerAnswerDOS.stream().map(e -> {
            CustomerTitleInfo titleInfo = CopierCopyUtils.convertTo(e, CustomerTitleInfo.class);
            if (submitCustomerTitleInfo.containsKey(e.getTitleCode())){
                SubmitCustomerTitleInfo customerTitleInfo = submitCustomerTitleInfo.get(e.getTitleCode());
                if (customerTitleInfo != null && CollectionUtils.isNotEmpty(customerTitleInfo.getSubmitCustomerInfos())) {
                    titleInfo.setCustomerAnswer(customerTitleInfo.getSubmitCustomerInfos().stream()
                            .filter(f -> f.getName() != null)
                            .map(o -> optionMap.containsKey(o.getName()) ? optionMap.get(o.getName()) : o.getName())
                            .collect(Collectors.joining(";")));
                    titleInfo.setCustomerAnswerImgList(customerTitleInfo.getSubmitCustomerInfos().stream()
                            .filter(f -> CollectionUtils.isNotEmpty(f.getCustomerAnswerImgList()))
                            .flatMap(f -> f.getCustomerAnswerImgList().stream())
                            .collect(Collectors.toList()));
                }
            }
            return titleInfo;
        }).collect(Collectors.toList()));
        return baseInfo;
    }

    private void getAnswerImg(Workbook workbook, Cell cell, CreationHelper helper, Drawing<?> drawing, List<String> answers) {
        if (CollectionUtils.isNotEmpty(answers)) {
            int rowIndex = cell.getRowIndex();
            int colIndex = cell.getColumnIndex();
            int pictureIndex = 0;

            for (String answer : answers) {
                if (answer.matches("^(http|https)://.*\\.(jpg|jpeg|png|gif)$")) {
                    try {
                        URL imageUrl = new URL(answer);
                        InputStream imageStream = imageUrl.openStream();
                        BufferedImage bufferedImage = ImageIO.read(imageStream);
                        ByteArrayOutputStream bos = new ByteArrayOutputStream();
                        ImageIO.write(bufferedImage, "png", bos);
                        byte[] bytes = bos.toByteArray();
                        pictureIndex = workbook.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);
                        imageStream.close();

                        // 设置行高和列宽
                        cell.getRow().setHeight((short) (bufferedImage.getHeight() * 20)); // 调整行高

                        int desiredWidth = bufferedImage.getWidth() * 37; // 计算期望的列宽
                        if (desiredWidth > 255 * 256) { // 检查宽度是否超过Excel的限制
                            desiredWidth = 255 * 256; // 如果超过，则设置为最大值
                        }
                        workbook.getSheetAt(0).setColumnWidth(colIndex, desiredWidth); // 调整列宽

                        ClientAnchor anchor = helper.createClientAnchor();
                        anchor.setCol1(colIndex);
                        anchor.setRow1(rowIndex + pictureIndex);
                        // 设置锚点的大小
                        anchor.setDx1(0);
                        anchor.setDy1(0);
                        anchor.setDx2(bufferedImage.getWidth());
                        anchor.setDy2(bufferedImage.getHeight());

                        drawing.createPicture(anchor, pictureIndex);
                    } catch (IOException e) {
                        log.error("下载图片失败: {}", answer, e);
                        cell.setCellValue("[图片加载失败]");
                    }
                } else {
                    cell.setCellValue(answer); // 非图片的答案
                }
            }
        } else {
            cell.setCellValue("");
        }
    }

    public void exportCustomerPaperFixedTemplate(ExportCustomerPaperFixedTemplateReq req, HttpServletResponse response) {
        PaperCustomerDO paperCustomerDO = paperCustomerMapper.lambdaQuery()
                .select(PaperCustomerDO::getExcelUrl, PaperCustomerDO::getCode)
                .eq(PaperCustomerDO::getCode, req.getPaperCustomerCode())
                .one();
        if (paperCustomerDO!=null){
            try (InputStream inputStream = new URL(paperCustomerDO.getExcelUrl()).openStream()) {
                response.setContentType("application/vnd.ms-excel;charset=UTF-8");
                response.setCharacterEncoding(GlobalConstant.Sys.UTF8);
                String fileName = URLEncoder.encode("下载客户excel答案链接".concat(".xlsx"), GlobalConstant.Sys.UTF8);
                response.setHeader("Content-disposition", "attachment;filename=" + fileName);
                FileUtil.write(inputStream, response.getOutputStream());
            } catch (IOException e) {
                log.error("下载客户excel答案链接：{}" ,e.getMessage());
            }
        }
    }


    //public List<String> sendCustomerPaperV2Msg(SendCustomerPaperMsgReq customerPaperMsgReq) {
    //    log.info("发送客户作业消息：{}",JSON.toJSONString(customerPaperMsgReq));
    //    if (CollectionUtils.isEmpty(customerPaperMsgReq.getCustomerCodeList())) {
    //        return Collections.emptyList();
    //    }
    //    List<String> getCustomerCodeList = new ArrayList<>(customerPaperMsgReq.getCustomerCodeList());
    //    if(StringUtils.isNotBlank(customerPaperMsgReq.getPositionCustomerCode())){
    //        getCustomerCodeList.add(customerPaperMsgReq.getPositionCustomerCode());
    //    }
    //    Map<String, GetCustomerKeyInfoFeignResp> customerMap = titleMapper.getCustomerInfo(getCustomerCodeList)
    //            .stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (v1, v2) -> v1));
    //    String customerCodes = String.join(GlobalConstant.Symbol.COMMA, customerPaperMsgReq.getCustomerCodeList());
    //    GetCustomerBelongTypeReq req = new GetCustomerBelongTypeReq();
    //    req.setCustomerCodes(customerCodes);
    //    req.setMerchantCode(DictEntityConstant.DICT_MERCHANT_GC);
    //    Map<String, List<GetCustomerBelongResp>> customerBelongMap = customerBelongFeignApi.getCustomerBelong(req).data().stream().collect(Collectors.groupingBy(
    //            GetCustomerBelongResp::getCustomerCode
    //    ));
    //
    //    return customerPaperMsgReq.getCustomerCodeList().stream().map(customerCode->{
    //        List<GetCustomerBelongResp> getCustomerBelongResps = customerBelongMap.get(customerCode);
    //        if(CollectionUtils.isEmpty(getCustomerBelongResps)){
    //            return null;
    //        }
    //        List<GetCustomerBelongResp> customerBelongInfo = customerBelongMap.get(customerCode);
    //        Set<GetCustomerBelongResp> customerBelongSet = customerBelongInfo.stream().filter(t ->
    //                        com.yoao.cloud.utils.StringUtils.isNotBlank(t.getStatus()) && EMPLOYEE_STATUS_WORK.equals(t.getStatus()) && (
    //                                DICT_GC_SERVICE_MANAGER.equals(t.getBusinessBelongCode())
    //                                        || DICT_GC_SALE_SERVICE_BEHIND_MANAGER.equals(t.getBusinessBelongCode())))
    //                .collect(Collectors.toSet());
    //        if(CollectionUtils.isEmpty(customerBelongSet)){
    //            return null;
    //        }
    //        Set<String> customeCodeSet = customerBelongSet.stream().map(GetCustomerBelongResp::getEmployeeCustomerCode).collect(Collectors.toSet());
    //        customerPaperMsgReq.setServiceName(customerBelongSet.stream().findFirst().get().getEmployeeName());
    //        if(MapUtils.isNotEmpty(customerMap)){
    //            GetCustomerKeyInfoFeignResp customerInfo = customerMap.get(customerCode);
    //            if(Objects.nonNull(customerInfo)){
    //                customerPaperMsgReq.setCustomerName(customerInfo.getCustomerName());
    //                customerPaperMsgReq.setCustomerMobile(com.yoao.cloud.utils.StringUtils.mobilePhoneNumberEncryption(customerInfo.getMobile()));
    //            }
    //
    //            if(StringUtils.isNotBlank(customerPaperMsgReq.getPositionCustomerCode())){
    //                GetCustomerKeyInfoFeignResp positionCustomerInfo = customerMap.get(customerPaperMsgReq.getPositionCustomerCode());
    //                if(Objects.nonNull(positionCustomerInfo)){
    //                    customerPaperMsgReq.setPositionCustomerName(positionCustomerInfo.getCustomerName());
    //                }
    //            }
    //        }
    //        SendUserMessageReq customerMessageReq = SendUserMessageReq.builder()
    //                .templateCode(customerPaperMsgReq.getMessageTemplateEnum())
    //                .messageTypes(SEND_MESS_WORK_WECHAT)
    //                .users(customeCodeSet)
    //                .messageParams(customerPaperMsgReq.toBeanMap())
    //                .build();
    //        Boolean sendSuccess = messageFeignApi.sendUserMessage(customerMessageReq).data();
    //        return sendSuccess?customerCode:null;
    //    }).filter(StringUtils::isNotBlank).collect(Collectors.toList());
    //}

    public Boolean pushMessage(PushMessageReq req, Long userId) {
        //校验此版本试卷的此题目今天是否已推送
        LocalDateTime now = LocalDateTime.now();
        CustomerPushHisDO pushHisDO = customerPushHisMapper.lambdaQuery()
                .select(CustomerPushHisDO::getId)
                .eq(CustomerPushHisDO::getVersionsCode, req.getVersionsCode())
                .eq(CustomerPushHisDO::getTitleVersionsCode, req.getTitleVersionsCode())
                .eq(CustomerPushHisDO::getType, TitleConstant.TITLE_BLANK_PUSH_MESSAGE_TYPE_NOT_CAN)
                .eq(CustomerPushHisDO::getCustomerCode, req.getCustomerCode())
                .gt(CustomerPushHisDO::getCreateTime, DateUtil.getFirstTimeOfDay(now))
                .lt(CustomerPushHisDO::getCreateTime, DateUtil.getLastTimeOfDay(now))
                .one();
        if (pushHisDO!=null){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "paper.versions.title.already.pushed.it.today");
        }
        //组装参数，并推送
        SendCustomerPaperMsgReq sendCustomerPaperMsgReq = CopierCopyUtils.convertTo(req,SendCustomerPaperMsgReq.class);
        //sendCustomerPaperMsgReq.setMessageTemplateEnum(MessageTemplateEnum.CUSTOMER_PAPER_NOT_DO_MESSAGE);
        sendCustomerPaperMsgReq.setCustomerCodeList(Collections.singletonList(req.getCustomerCode()));
        if (req.getEntranceCode()!=null){
            //关联信息
            Map<String, RelevanceInfo> relevanceInfoMap = paperService.getRelevanceInfoByEntranceCode(Collections.singletonList(req.getEntranceCode()));
            RelevanceInfo relevanceInfo = relevanceInfoMap.get(req.getEntranceCode());
            if (relevanceInfo!=null){
                sendCustomerPaperMsgReq.setLiveOrCourseName(relevanceInfo.getRelevanceName());
            }
        }
        //boolean b = sendCustomerPaperV2Msg(sendCustomerPaperMsgReq).size()>0;
        //if (b){
            CustomerPushHisDO customerPushHisDO = new CustomerPushHisDO();
            customerPushHisDO.setCustomerCode(req.getCustomerCode());
            customerPushHisDO.setCode(CodeGenerator.TITLE_BLANK_CUSTOMER_PUSH_HIS.getCode());
            customerPushHisDO.setCreateBy(userId);
            customerPushHisDO.setType(TitleConstant.TITLE_BLANK_PUSH_MESSAGE_TYPE_NOT_CAN);
            customerPushHisDO.setVersionsCode(req.getVersionsCode());
            customerPushHisDO.setTitleVersionsCode(req.getTitleVersionsCode());
            customerPushHisMapper.save(customerPushHisDO);
        //}
        return true;
    }

    public List<PushTestByLessonCodeListResp> pushTestByLessonCodeList(List<String> lessonCodes) {
        List<PaperPushHisDO> paperPushHisDOS = paperPushHisMapper.lambdaQuery()
                .in(PaperPushHisDO::getRelationCode, lessonCodes)
                .list();
        if (CollectionUtils.isEmpty(paperPushHisDOS)){
            return Collections.emptyList();
        }
        return paperPushHisDOS.stream().map(e->{
            PushTestByLessonCodeListResp resp = new PushTestByLessonCodeListResp();
            resp.setLessonCode(e.getRelationCode());
            resp.setVersionsCode(e.getPaperVersionsCode());
            return resp;
        }).collect(Collectors.toList());

    }

    public Boolean updateBelongEmployeeCodeV2(CodeRequest req) {
        //try {
        //    log.info("获取到的归属信息: {}", JSON.toJSONString(req));
        //    List<GetBelongInfoByCustomerCodeResp> data = customerBelongFeignApi.getBelongInfoByCustomerCode(new CodeEntity(req.getCode())).data();
        //    if (CollectionUtils.isEmpty(data)) {
        //        return Boolean.FALSE;
        //    }
        //
        //    List<String> codes = data.stream().map(GetBelongInfoByCustomerCodeResp::getCode).collect(Collectors.toList());
        //    // 查询现有的归属记录
        //    List<CustomerBelongDO> nowCustomerBelongDO = customerBelongMapper.lambdaQuery()
        //            .eq(CustomerBelongDO::getCustomerCode, req.getCode())
        //            .list();
        //
        //    Map<String, CustomerBelongDO> belongDOMap = new HashMap<>();
        //    if (CollectionUtils.isNotEmpty(nowCustomerBelongDO)) {
        //        belongDOMap = nowCustomerBelongDO.stream().collect(Collectors.toMap(CustomerBelongDO::getCode, v->v, (v1, v2) -> v1));
        //        // 删除的代码（不在新数据中）
        //        List<String> nowCodes = nowCustomerBelongDO.stream().map(CustomerBelongDO::getCode) .collect(Collectors.toList());
        //        List<String> codesToRemove = ListUtil.listDifference(nowCodes, codes);
        //        // 删除不再需要的归属记录
        //        if (CollectionUtils.isNotEmpty(codesToRemove)) {
        //            LambdaUpdateWrapper<CustomerBelongDO> wrapper = new LambdaUpdateWrapper<>();
        //            wrapper.in(CustomerBelongDO::getCode, codesToRemove);
        //            customerBelongMapper.remove(wrapper, userId);
        //        }
        //    }
        //    Map<String, CustomerBelongDO> finalBelongDOMap = belongDOMap;
        //    List<String> deleteCodes = new ArrayList<>();
        //    List<CustomerBelongDO> list = data.stream()
        //            .map(e -> {
        //                CustomerBelongDO resp = CopierCopyUtils.convertTo(e, CustomerBelongDO.class);
        //                // 检查是否已存在相同记录
        //                if (MapUtils.isNotEmpty(finalBelongDOMap) && finalBelongDOMap.containsKey(e.getCode())) {
        //                    CustomerBelongDO aDo = finalBelongDOMap.get(e.getCode());
        //                    if (aDo != null) {
        //                        if (checkIsSame(e, aDo)) {
        //                            return null;
        //                        }else {
        //                            //删除原有数据
        //                            deleteCodes.add(e.getCode());
        //                        }
        //                    }
        //                }
        //                return resp;
        //            }).filter(Objects::nonNull)
        //            .collect(Collectors.toList());
        //    // 批量插入新数据
        //    if (CollectionUtils.isNotEmpty(deleteCodes)) {
        //        customerBelongMapper.removeBatchByCodes(deleteCodes, userId);
        //    }
        //    if (CollectionUtils.isNotEmpty(list)) {
        //        customerBelongMapper.insertBatchSomeColumn(list);
        //    }
        //    return Boolean.TRUE;
        //} catch (Exception e) {
        //    log.error("同步归属失败: {}", e.getMessage(), e);
            return Boolean.FALSE;
        //}
    }


    //private Boolean checkIsSame(GetBelongInfoByCustomerCodeResp e,CustomerBelongDO aDo) {
    //    // 比较数据是否相同
    //    return new EqualsBuilder()
    //            .append(e.getCode(), aDo.getCode())
    //            .append(e.getCustomerUserId(), aDo.getCustomerUserId())
    //            .append(e.getCustomerCode(), aDo.getCustomerCode())
    //            .append(e.getMerchantCode(), aDo.getMerchantCode())
    //            .append(e.getBusinessBelongCode(), aDo.getBusinessBelongCode())
    //            .append(e.getBelongEmployeeCode(), aDo.getBelongEmployeeCode())
    //            .append(e.getBelongEmployeeName(), aDo.getBelongEmployeeName())
    //            .append(e.getBelongLockStatus(), aDo.getBelongLockStatus())
    //            .append(e.getLockStartTime(),aDo.getLockStartTime())
    //            .append(e.getLockEndTime(), aDo.getLockEndTime())
    //            .append(e.getCreateBy(),aDo.getCreateBy())
    //            .append(e.getUpdateBy(),aDo.getUpdateBy())
    //            .append(e.getFirstClassifyCode(), aDo.getFirstClassifyCode())
    //            .append(e.getSecondClassifyCode(), aDo.getSecondClassifyCode())
    //            .append(e.getThreeClassifyCode(), aDo.getThreeClassifyCode())
    //            .append(e.getLockExpireOperateType(), aDo.getLockExpireOperateType())
    //            .append(e.getLockExpireSourceCode(), aDo.getLockExpireSourceCode())
    //            .append(e.getRemarks(), aDo.getRemarks())
    //            .isEquals();
    //}

    public List<GetCustomerNoDoTestPageResp> getCustomerNoDoTestPage(GetCustomerNoDoTestPageReq req) {
        //获取所有代签到、已签到的课期
        //List<GetAllLessonByCustomerCodeResp> data = offLineLessonFeignApi.getAllLessonByCustomerCode(new CodeEntity(req.getCustomerCode())).data();
        //if (CollectionUtils.isEmpty(data)){
        //    return Collections.emptyList();
        //}
        //IPage<GetCustomerNoDoTestPageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        //Map<String, Object> params = req.toBeanMap(GetCustomerNoDoTestPageReq.class);
        //params.put("lessonCode",data.stream().map(GetAllLessonByCustomerCodeResp::getLessonCode).collect(Collectors.toList()));
        //page = paperMapper.getCustomerNoDoTestPage(page,params);
        //if (CollectionUtils.isEmpty(page.getRecords())){
        //    return Collections.emptyList();
        //}
        //List<String> lessonCodes = page.getRecords().stream().map(GetCustomerNoDoTestPageDTO::getLessonCode).collect(Collectors.toList());
        //List<ListLessonConfigurationInfoByCodeListResp> infoByCodeListResps = offLineLessonFeignApi.listLessonConfigurationInfoByCodeList(new CodeListEntity(lessonCodes)).data();
        //Map<String, ListLessonConfigurationInfoByCodeListResp> listRespMap =new HashMap<>();
        //if (CollectionUtils.isNotEmpty(infoByCodeListResps)){
        //    listRespMap = infoByCodeListResps.stream().collect(Collectors.toMap(ListLessonConfigurationInfoByCodeListResp::getLessonCode, v -> v, (v1, v2) -> v1));
        //}
        ////获取所有已推送的作业
        //List<PushTestByLessonCodeListResp> respList = pushTestByLessonCodeList(lessonCodes);
        //Map<String, List<PushTestByLessonCodeListResp>> listMap = new HashMap<>();
        //if (CollectionUtils.isNotEmpty(respList)){
        //    listMap = respList.stream().collect(Collectors.groupingBy(PushTestByLessonCodeListResp::getLessonCode));
        //}
        //
        //Map<String, ListLessonConfigurationInfoByCodeListResp> finalListRespMap = listRespMap;
        //Map<String,List<PushTestByLessonCodeListResp>> finalListMap = listMap;
        //return page.getRecords().stream().map(e->{
        //    GetCustomerNoDoTestPageResp resp = CopierCopyUtils.convertTo(e, GetCustomerNoDoTestPageResp.class);
        //    if (MapUtils.isNotEmpty(finalListRespMap)&& finalListRespMap.containsKey(e.getLessonCode())){
        //        ListLessonConfigurationInfoByCodeListResp listResp = finalListRespMap.get(e.getLessonCode());
        //        if (!ObjectUtils.isEmpty(listResp)){
        //            resp.setLessonName(listResp.getLessonName());
        //            resp.setLessonStartDate(listResp.getLessonStartDate());
        //            resp.setLessonEndDate(listResp.getLessonEndDate());
        //        }
        //    }
        //    if (MapUtils.isNotEmpty(finalListMap) && finalListMap.containsKey(e.getLessonCode())) {
        //        List<PushTestByLessonCodeListResp> listResps = finalListMap.get(e.getLessonCode());
        //        if (CollectionUtils.isNotEmpty(listResps)) {
        //            resp.setPushVersionsCodes(listResps.stream().map(PushTestByLessonCodeListResp::getVersionsCode).collect(Collectors.toList()));
        //        }
        //    }
        //    return resp;
        //}).collect(Collectors.toList());
        return Collections.emptyList();
    }

    /**
     * 获取试卷设置信息返回参数
     * @param req
     * @return {@link GetBeginAnswerNewResp}
     * @author CYS
     * @date 2025/12/11 8:45
     */
    public GetBeginAnswerNewResp getBeginAnswerNew(BeginAnswerReq req) {
        //校验试卷状态
        PaperVersionsDO paperVersionsDO = paperVersionsMapper.getByCode(req.getPaperVersionsCode());
        if (ObjectUtils.isEmpty(paperVersionsDO)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该试卷不存在");
        }
        //根据版本编码查试卷信息
        PaperDO paperDO = paperMapper.lambdaQuery().eq(PaperDO::getCode, paperVersionsDO.getPaperCode()).one();
        if (ObjectUtils.isEmpty(paperDO)){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该试卷不存在");
        }
        GetBeginAnswerNewResp resp = new GetBeginAnswerNewResp(paperDO.getPaperVersionsCode());
        LambdaQueryWrapper<PaperCustomerDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaperCustomerDO::getCustomerCode, req.getCustomerCode());
        queryWrapper.eq(PaperCustomerDO::getPaperCode, paperVersionsDO.getPaperCode());
        if (req.getEntranceSource() != null && !TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO.equals(req.getEntranceSource())) {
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

    public List<TitleInfoResp> excelImportTitle(List<ExcelImportTitleReq> data) {
        if (CollectionUtils.isEmpty(data)){
            return new ArrayList<>();
        }
        List<String> titleCodes = data.stream().map(ExcelImportTitleReq::getTitleCode).collect(Collectors.toList());
        List<TitleDO> titleDOList = titleMapper.lambdaQuery().in(TitleDO::getCode, titleCodes).list();
        if (CollectionUtils.isEmpty(titleDOList)){
            return new ArrayList<>();
        }
        List<TitleInfoReq> titleInfoReqs = titleDOList.stream().map(e -> new TitleInfoReq(e.getTitleVersionsCode())).collect(Collectors.toList());
        Map<String, GetTitleInfoResp> titleInfoMap = getTitleInfo(titleInfoReqs);
        return data.stream()
                .filter(e -> !ObjectUtils.isEmpty(e.getTitleCode()))
                .filter(e -> MapUtils.isNotEmpty(titleInfoMap)&&
                        !ObjectUtils.isEmpty(titleInfoMap.get(e.getTitleCode())))
                .map(e -> {
                    TitleInfoResp resp = CopierCopyUtils.convertTo(titleInfoMap.get(e.getTitleCode()), TitleInfoResp.class);
                    if (TitleConstant.TITLE_TYPE_VOTE.equals(resp.getTitleType())||
                            TitleConstant.TITLE_TYPE_QUESTION.equals(resp.getTitleType())){
                        return null;
                    }
            if (!ObjectUtils.isEmpty(e.getScore())) {
                resp.setScore((int) (e.getScore()*100));
            }else if (!ObjectUtils.isEmpty(e.getTitleCode())) {
                throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "该题目"+e.getTitleCode()+"的分值没有设置");
            }
            return resp;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public void exportTitleImportTemplate(HttpServletResponse response) {
        try (InputStream inputStream = new URL(properties.getDownloadTemplateExcelUrl()).openStream()) {
            response.setContentType("application/vnd.ms-excel;charset=UTF-8");
            response.setCharacterEncoding(GlobalConstant.Sys.UTF8);
            String fileName = URLEncoder.encode("下载Excel导入题目模版".concat(".xlsx"), GlobalConstant.Sys.UTF8);
            response.setHeader("Content-disposition", "attachment;filename=" + fileName);
            FileUtil.write(inputStream, response.getOutputStream());
        } catch (IOException e) {
            log.error("下载Excel导入题目模版失败：{}" ,e.getMessage());
        }
    }

    public Boolean batchUpdatePaperBelongGroup(BatchUpdatePaperBelongGroupReq req,Long userId) {
        if (CollectionUtils.isEmpty(req.getPaperCodes())){
            return false;
        }
        List<String> versionsCodeList = paperMapper.lambdaQuery()
                .select(PaperDO::getPaperVersionsCode)
                .in(PaperDO::getCode, req.getPaperCodes())
                .list()
                .stream()
                .filter(e -> e.getPaperVersionsCode() != null && !e.getPaperVersionsCode().isEmpty())
                .map(PaperDO::getPaperVersionsCode)
                .collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(versionsCodeList)){
            paperVersionsMapper.lambdaUpdate()
                    .set(PaperVersionsDO::getUpdateBy,userId)
                    .set(PaperVersionsDO::getBelongGroup, req.getBelongGroup())
                    .in(PaperVersionsDO::getCode, versionsCodeList)
                    .update();
        }
        return paperMapper.lambdaUpdate()
                .set(PaperDO::getUpdateBy,userId)
                .set(PaperDO::getBelongGroup, req.getBelongGroup())
                .in(PaperDO::getCode, req.getPaperCodes())
                .update();
    }

    public Boolean batchActionPaperTag(BatchActionPaperTagReq req,Long userId) {
        //试卷当前版本的信息
        List<PaperDO> paperDOS = paperMapper.lambdaQuery().in(PaperDO::getCode, req.getPaperCodes()).list();
        if (ObjectUtils.isEmpty(paperDOS)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "试卷不存在");
        }
        //移除原来标签
        LambdaQueryWrapper<TitleTagDO> titleWrapper = new LambdaQueryWrapper<>();
        titleWrapper.in(TitleTagDO::getVersionsCode, paperDOS.stream().map(PaperDO::getPaperVersionsCode).collect(Collectors.toList()));
        titleTagMapper.remove(titleWrapper, userId);

        List<TitleTagDO> titleTagDOS = req.getTag().stream()
                .flatMap(tagInfo -> paperDOS.stream()
                        .map(paperDO -> {
                            TitleTagDO titleTagDO = new TitleTagDO();
                            titleTagDO.setTag(tagInfo);
                            titleTagDO.setCode(CodeGenerator.TITLE_BANK_TITLE_TAG_CODE.getCode());
                            titleTagDO.setCreateTime(LocalDateTime.now());
                            titleTagDO.setCreateBy(userId);
                            titleTagDO.setTitleCode(paperDO.getCode());
                            titleTagDO.setVersionsCode(paperDO.getPaperVersionsCode());
                            return titleTagDO;
                        }))
                .collect(Collectors.toList());
        titleTagMapper.insertBatchSomeColumn(titleTagDOS);

        return Boolean.TRUE;
    }

    public List<PushLaterTestResp> pushLaterTestV2(PushLaterTestReq req) {
        return CopierCopyUtils.convertTo(paperMapper.pushLaterTestV2(req.toBeanMap()), PushLaterTestResp.class);
    }
}
