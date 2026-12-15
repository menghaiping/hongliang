package com.yoao.plugin.hl.service.title;

import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.storage.FileStorageService;
import com.yoao.boot.storage.StorageUploadResult;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.boot.excel.util.FileUtil;
import com.yoao.boot.excel.util.ListUtil;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.exception.ErrorCodeEnum;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.constant.FilePathEnum;
import com.yoao.plugin.hl.constant.TitleConstant;
import com.yoao.plugin.hl.dto.title.dto.TitleDTO;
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
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFPalette;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.*;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.hemf.draw.HemfGraphics;
import org.apache.poi.hemf.record.emf.HemfRecord;
import org.apache.poi.hemf.usermodel.HemfPicture;
import org.apache.poi.hwmf.draw.HwmfGraphics;
import org.apache.poi.hwmf.draw.HwmfGraphicsState;
import org.apache.poi.hwmf.record.HwmfFont;
import org.apache.poi.hwmf.record.HwmfRecord;
import org.apache.poi.hwmf.record.HwmfText;
import org.apache.poi.hwmf.usermodel.HwmfPicture;
import org.apache.poi.sl.draw.Drawable;
import org.apache.poi.util.LocaleUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import com.yoao.boot.common.CommonMessageResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import jakarta.servlet.http.HttpServletResponse;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLEncoder;
import java.time.Duration;
import java.util.Base64;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-19 09:11
 **/
@Service
@Slf4j
public class TitleService {
    private static final float BRACKET_RUN_HORIZONTAL_SCALE = 0.62f;
    private static final Pattern FORMULA_DATA_URI_PATTERN = Pattern.compile("data:image/png;base64,[A-Za-z0-9+/=]+");
    private static final Pattern RICH_TEXT_ASSET_HASH_PATTERN = Pattern.compile("public/rich/([0-9a-fA-F]{32})\\.png");
    private static final String DOCX_BLANK_ANSWER_TEXT = "________";

    @Autowired
    private TitleMapper titleMapper;
    @Autowired
    private TitleVersionsMapper titleVersionsMapper;
    @Autowired
    private PaperDtlMapper paperDtlMapper;
    @Autowired
    private PaperCustomerAnswerMapper paperCustomerAnswerMapper;
    @Autowired
    private TitleOptionMapper titleOptionMapper;
    @Autowired
    private TitleAnswerMapper titleAnswerMapper;
    @Autowired
    private TitleTagMapper titleTagMapper;
    @Autowired
    private TitleProperties properties;
    @Autowired
    private PaperMapper paperMapper;
    @Autowired
    private PaperVersionsMapper paperVersionsMapper;
    @Autowired
    @Qualifier("taskExecutor")
    private Executor taskExecutor;
    @Autowired
    private TitleBannerMapper titleBannerMapper;
    @Autowired
    private RedisCacheService redisCacheService;
    @Autowired
    @Lazy
    private PaperService paperService;
    @Autowired
    private VoteMapper voteMapper;
    @Autowired
    private VoteVersionsMapper voteVersionsMapper;
    @Autowired
    private RecommendStudyMapper recommendStudyMapper;
    @Autowired
    private TitleExchangeMapper titleExchangeMapper;
    @Autowired
    private RichTextAssetMapper richTextAssetMapper;
    @Autowired
    private RichTextAssetRefMapper richTextAssetRefMapper;
    @Autowired
    private SystemCacheService systemCacheService;
    @Autowired
    private CommonMessageResolver commonMessageResolver;
    @Autowired
    private FileStorageService fileStorageService;
    @Autowired
    private SurveyVoteDtlMapper surveyVoteDtlMapper;
    @Autowired
    private SurveyVoteMapper surveyVoteMapper;
    @Autowired
    private SurveyVoteVersionsMapper surveyVoteVersionsMapper;
    @Autowired
    private SurveyVotePageMapper surveyVotePageMapper;
    @Autowired
    private SurveyVoteMatrixMapper surveyVoteMatrixMapper;
    @Autowired
    private SurveyVoteDtlOptionMapper surveyVoteDtlOptionMapper;

    public IPage<TitlePageResp> titlePage(TitlePageReq req) {
        //时间戳转换
        req.setGmtCreateBegin(DateUtil.timestampToLocalDateTime(req.getGmtCreateBeginLong()));
        req.setGmtCreateEnd(DateUtil.timestampToLocalDateTime(req.getGmtCreateEndLong()));
        req.setGmtModifiedBegin(DateUtil.timestampToLocalDateTime(req.getGmtModifiedBeginLong()));
        req.setGmtModifiedEnd(DateUtil.timestampToLocalDateTime(req.getGmtModifiedEndLong()));
        IPage<TitleDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(TitlePageResp.class, "t.create_time");

        //组装参数
        if (CollectionUtils.isNotEmpty(req.getTags())||!ObjectUtils.isEmpty(req.getPaperName())||!ObjectUtils.isEmpty(req.getVoteName())){
            List<String> titleCodes = assembleData(req);
            if (CollectionUtils.isNotEmpty(titleCodes)){
                params.put("titleCodes",titleCodes);
            }else {
                return new Page<>();
            }
        }
        //题目类型
        if (!ObjectUtils.isEmpty(req.getTitleType())){
            params.put("titleTypes", req.getTitleType().split(","));
        }
        page = titleMapper.titlePage(page, params);

        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }
        List<String> titleCodes = page.getRecords().stream().map(TitleDTO::getTitleCode).collect(Collectors.toList());
        List<String> titleVersionsCodes = page.getRecords().stream().map(TitleDTO::getTitleVersionsCode).collect(Collectors.toList());
        List<Long> createByIds = page.getRecords().stream().filter(Objects::nonNull).map(TitleDTO::getCreateBy).collect(Collectors.toList());
        List<Long> updateByIds = page.getRecords().stream().filter(Objects::nonNull).map(TitleDTO::getUpdateBy).collect(Collectors.toList());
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

        //交换填空题的交换体
        Map<String, TitleExchangeInfo> randomOneMap = getRandomOne(titleVersionsCodes);

        //选项信息
        Map<String, List<TitleOptionInfo>> titleOptionInfoMap = getTitleOptionInfo(titleVersionsCodes);

        //创建人、修改人
        List<Long> allUserIds = new ArrayList<>();
        allUserIds.addAll(createByIds);
        allUserIds.addAll(updateByIds);
        Map<Long, ListUsernamesResp> userIdMap = systemCacheService.listUsernamesByIds(allUserIds);
        return page.convert(o -> {
            TitlePageResp resp = CopierCopyUtils.convertTo(o, TitlePageResp.class);
            TitleStemAndAnalysisInfo titleStemInfo = new TitleStemAndAnalysisInfo();
            titleStemInfo.setName(o.getTitleStemName());
            if (TitleConstant.TITLE_BLANK_FILL_TYPE_EXCHANGE.equals(o.getFillTitleType())){
                if (CommonConstant.YES.equals(req.getIsManualChoiceTitle())){
                    if (MapUtils.isNotEmpty(randomOneMap)&&randomOneMap.containsKey(o.getTitleVersionsCode())){
                        TitleExchangeInfo randomOne = randomOneMap.get(o.getTitleVersionsCode());
                        if (randomOne!=null){
                            titleStemInfo.setName(o.getTitleStemName().replace("{0}",randomOne.getExchangeContentTitle()));
                            titleStemInfo.setExchangeCode(randomOne.getExchangeCodeTitle());
                        }
                    }
                }else {
                    titleStemInfo.setName(o.getTitleStemName().replace("{0}","【】"));
                }
            }

            List<TitleBannerDO> titleBannerDOS = titleBannerDOMap.get(o.getTitleCode());
            if (CollectionUtils.isNotEmpty(titleBannerDOS)) {
                titleStemInfo.setMaterials(titleBannerDOS.stream().map(titleBannerDO -> CopierCopyUtils.convertTo(titleBannerDO, MaterialInfo.class))
                        .sorted(Comparator.comparing(MaterialInfo::getMaterialSort))
                        .collect(Collectors.toList()));
            }
            resp.setTitleStemInfo(titleStemInfo);
            if (o.getAnswerTime()== GlobalConstant.Number.ZERO_INT){
                //题目没有人答的时候，正确率应该显示空，正确率为0的时候才显示0
                resp.setAccuracy(null);
            }
            if (MapUtils.isNotEmpty(titleOptionInfoMap)&&titleOptionInfoMap.containsKey(o.getTitleVersionsCode())){
                List<TitleOptionInfo> titleOptionInfos = titleOptionInfoMap.get(o.getTitleVersionsCode());
                if (CollectionUtils.isNotEmpty(titleOptionInfos)){
                    resp.setTitleOptionInfos(titleOptionInfos);
                }
            }
            if (MapUtils.isNotEmpty(userIdMap) &&userIdMap.containsKey(o.getCreateBy())){
                ListUsernamesResp listUsernamesResp = userIdMap.get(o.getCreateBy());
                if (Objects.nonNull(listUsernamesResp)){
                    resp.setCreateBy(listUsernamesResp.getUsername()+listUsernamesResp.getCode());
                }
            }
            if (MapUtils.isNotEmpty(userIdMap) && userIdMap.containsKey(o.getUpdateBy())){
                ListUsernamesResp listUsernamesResp = userIdMap.get(o.getUpdateBy());
                if (Objects.nonNull(listUsernamesResp)){
                    resp.setUpdateBy(listUsernamesResp.getUsername()+listUsernamesResp.getCode());
                }
            }
            return resp;
        });
    }

    private Map<String, List<TitleOptionInfo>> getTitleOptionInfo(List<String> titleVersionsCodes) {
        List<TitleOptionDO> titleOptionDOS = titleOptionMapper.lambdaQuery().in(TitleOptionDO::getTitleVersionsCode, titleVersionsCodes).list();
        if (CollectionUtils.isEmpty(titleOptionDOS)){
            return new HashMap<>();
        }
        return titleOptionDOS.stream().map(titleOptionDO -> {
            TitleOptionInfo titleOptionInfo = CopierCopyUtils.convertTo(titleOptionDO, TitleOptionInfo.class);
            titleOptionInfo.setOptionCode(titleOptionDO.getCode());
            titleOptionInfo.setOptionName(titleOptionDO.getOption());
            titleOptionInfo.setIsAnswer(titleOptionDO.getIsAnswer());
            return titleOptionInfo;
        }).collect(Collectors.groupingBy(TitleOptionInfo::getTitleVersionsCode));
    }

    /**
     * @description: 根据题目版本编码随机获取其中换一个交换体
     * @param titleVersionsCodes
     * @return TitleExchangeDO
     * @author tdd
     * @date 2025/8/1 14:19
     **/
    public Map<String,TitleExchangeInfo> getRandomOne(List<String> titleVersionsCodes) {
        Map<String, TitleExchangeInfo> randomOneMap = new HashMap<>();
        List<TitleExchangeDO> list = titleExchangeMapper.lambdaQuery()
                .in(TitleExchangeDO::getTitleVersionsCode, titleVersionsCodes)
                .list();
        if (CollectionUtils.isEmpty(list)){
            return new HashMap<>();
        }
        Map<String, List<TitleExchangeDO>> listMap = list.stream().collect(Collectors.groupingBy(TitleExchangeDO::getTitleVersionsCode));
        listMap.forEach((titleVersionsCode,titleExchangeDOS)->{
            TitleExchangeInfo exchangeInfo = new TitleExchangeInfo();
            TitleExchangeDO titleExchangeDO = titleExchangeDOS.get(ThreadLocalRandom.current().nextInt(titleExchangeDOS.size()));
            if (titleExchangeDO!=null){
                exchangeInfo.setExchangeCodeTitle(titleExchangeDO.getCode());
                exchangeInfo.setExchangeContentTitle(titleExchangeDO.getExchangeContent());
                TitleExchangeDO titleExchangeDOAnswer = titleExchangeDOS.stream()
                        .filter(f -> !f.getCode().equals(titleExchangeDO.getCode()))
                        .findFirst()
                        .orElse(null);
                if (titleExchangeDOAnswer!=null){
                    exchangeInfo.setExchangeCodeAnswer(titleExchangeDOAnswer.getCode());
                    exchangeInfo.setExchangeContentAnswer(titleExchangeDOAnswer.getExchangeContent());
                }
            }
            randomOneMap.put(titleVersionsCode,exchangeInfo);
        });

        return randomOneMap;
    }

    private List<String> assembleData(TitlePageReq req) {
        List<String> titleCodesTag = null;
        List<String> titleCodesPaper = null;
        List<String> titleCodesVote = null;
        if(CollectionUtils.isNotEmpty(req.getTags())){
            List<String> titleCodes = paperService.getTagDtl(req.getTags(), 1);
            if (CollectionUtils.isNotEmpty(titleCodes)){
                titleCodesTag = titleCodes;
            }
        }
        if (!ObjectUtils.isEmpty(req.getPaperName())){//试卷
            List<PaperDO> paperDOS = paperMapper.lambdaQuery().like(PaperDO::getPaperName, req.getPaperName()).list();
            if (CollectionUtils.isNotEmpty(paperDOS)){
                List<String> paperVersionsCodes = paperDOS.stream().map(PaperDO::getPaperVersionsCode).collect(Collectors.toList());
                List<PaperDtlDO> paperDtlDOS = paperDtlMapper.lambdaQuery().in(PaperDtlDO::getPaperVersionsCode, paperVersionsCodes).list();
                if (CollectionUtils.isNotEmpty(paperDtlDOS)){
                    titleCodesPaper = paperDtlDOS.stream().map(PaperDtlDO::getTitleCode).collect(Collectors.toList());
                }
            }
        }
        if (!ObjectUtils.isEmpty(req.getVoteName())){//问卷
            List<SurveyVoteDO> surveyVoteDOS = surveyVoteMapper.lambdaQuery().like(SurveyVoteDO::getVoteName, req.getVoteName()).list();
            if (CollectionUtils.isNotEmpty(surveyVoteDOS)){
                List<String> paperVersionsCodes = surveyVoteDOS.stream().map(SurveyVoteDO::getSurveyVoteVersionsCode).collect(Collectors.toList());
                List<SurveyVoteDtlDO> surveyVoteDtlDOS = surveyVoteDtlMapper.lambdaQuery().in(SurveyVoteDtlDO::getSurveyVoteVersionsCode, paperVersionsCodes).list();
                if (CollectionUtils.isNotEmpty(surveyVoteDtlDOS)){
                    titleCodesVote = surveyVoteDtlDOS.stream().map(SurveyVoteDtlDO::getTitleCode).collect(Collectors.toList());
                }
            }
        }
        if (!ObjectUtils.isEmpty(req.getPaperName()) && ObjectUtils.isEmpty(req.getVoteName()) && CollectionUtils.isEmpty(req.getTags())) {
            return titleCodesPaper;
        } else if (ObjectUtils.isEmpty(req.getPaperName()) && !ObjectUtils.isEmpty(req.getVoteName()) && CollectionUtils.isEmpty(req.getTags())) {
            return titleCodesVote;
        } else if (ObjectUtils.isEmpty(req.getPaperName()) && ObjectUtils.isEmpty(req.getVoteName()) && CollectionUtils.isNotEmpty(req.getTags())) {
            return titleCodesTag;
        } else if (!ObjectUtils.isEmpty(req.getPaperName()) && !ObjectUtils.isEmpty(req.getVoteName()) && CollectionUtils.isEmpty(req.getTags())) {
            return ListUtil.listCommon(titleCodesPaper, titleCodesVote);
        } else if (!ObjectUtils.isEmpty(req.getPaperName()) && ObjectUtils.isEmpty(req.getVoteName()) && CollectionUtils.isNotEmpty(req.getTags())) {
            return ListUtil.listCommon(titleCodesPaper, titleCodesTag);
        } else if (ObjectUtils.isEmpty(req.getPaperName()) && !ObjectUtils.isEmpty(req.getVoteName()) && CollectionUtils.isNotEmpty(req.getTags())) {
            return ListUtil.listCommon(titleCodesVote, titleCodesTag);
        } else if (!ObjectUtils.isEmpty(req.getPaperName()) && !ObjectUtils.isEmpty(req.getVoteName()) && CollectionUtils.isNotEmpty(req.getTags())) {
            return ListUtil.listCommon(ListUtil.listCommon(titleCodesPaper, titleCodesVote), titleCodesTag);
        }
        return null;
    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean batchAddTitle(BatchAddTitleReq req,Long userId) {
        // 添加阶段统一上传公式图片，并把 data URI 替换成正式 URL
        resolveBatchAddTitleFormulaImages(req, userId);
        List<TitleDO> titleList = new ArrayList<>();
        List<TitleVersionsDO> titleVersionsList = new ArrayList<>();
        List<TitleBannerDO> titleBannerList = new ArrayList<>();
        List<TitleTagDO> titleTagDOS = new ArrayList<>();
        List<TitleOptionDO> titleOptionDOS = new ArrayList<>();
        List<TitleAnswerDO> titleAnswerDOS = new ArrayList<>();
        List<RecommendStudyDO> recommendStudyDOS = new ArrayList<>();
        List<TitleExchangeDO> titleExchangeDOS = new ArrayList<>();
        req.getAddTitleReqList().forEach(e -> {
            //添加题目
            TitleDO titleDO = CopierCopyUtils.convertTo(e, TitleDO.class);
            titleDO.setTitleStemName(e.getTitleStemInfo().getName());
            titleDO.setCreateTime(LocalDateTime.now());
            titleDO.setCreateBy(userId);
            titleDO.setUpdateBy(userId);
            titleDO.setKernelKeyword(StringUtils.defaultString(e.getKernelKeyword()));
            titleDO.setAnalysis(e.getAnalysisInfo().getName());
            titleDO.setCode(CodeGenerator.TITLE_BANK_TITLE_CODE.getSeqShortCode());
            //添加版本号
            TitleVersionsDO titleVersionsDO = CopierCopyUtils.convertTo(e, TitleVersionsDO.class);
            titleVersionsDO.setCreateTime(LocalDateTime.now());
            titleVersionsDO.setCreateBy(userId);
            titleVersionsDO.setUpdateBy(userId);
            titleVersionsDO.setTitleStemName(e.getTitleStemInfo().getName());
            titleVersionsDO.setKernelKeyword(StringUtils.defaultString(e.getKernelKeyword()));
            titleVersionsDO.setAnalysis(e.getAnalysisInfo().getName());
            titleVersionsDO.setCode(CodeGenerator.TITLE_BANK_TITLE_VERSION_CODE.getCode());
            titleVersionsDO.setTitleCode(titleDO.getCode());
            titleVersionsList.add(titleVersionsDO);
            titleDO.setTitleVersionsCode(titleVersionsDO.getCode());
            titleList.add(titleDO);

            //处理交换填空题
            if (TitleConstant.TITLE_BLANK_FILL_TYPE_EXCHANGE.equals(e.getFillTitleType())){
                insertTitleExchange(titleVersionsDO.getCode(), e.getExchangeContent(), userId, titleVersionsDO.getTitleCode(),titleExchangeDOS);
                e.setAnswers(setFillTitleAnswers(e.getExchangeContent()));//互换填空题将交换体set进答案中
            }
            //处理参数和素材
            actionBanner(titleVersionsDO, e.getOptions(), e.getTitleStemInfo(), e.getAnalysisInfo(),e.getAnswers(),
                    userId, titleDO, titleBannerList,titleOptionDOS,titleAnswerDOS);
            //标签
            saveTitleTags(titleVersionsDO.getCode(), e.getTags(), userId, titleVersionsDO.getTitleCode(),titleTagDOS);
            //推荐学习-手动
            insertRecommendStudyTitle(e.getRecommendStudyReqs(),recommendStudyDOS,titleVersionsDO.getTitleCode(),titleVersionsDO.getCode(),userId,TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_WAY_HAND);
            //推荐学习-智能
            insertRecommendStudyTitle(e.getSmartRecommendStudyReqs(),recommendStudyDOS,titleVersionsDO.getTitleCode(),titleVersionsDO.getCode(),userId,TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_WAY_SMART);
        });
        titleMapper.insertBatchSomeColumn(titleList);
        titleVersionsMapper.insertBatchSomeColumn(titleVersionsList);
        titleBannerMapper.insertBatchSomeColumn(titleBannerList);
        titleTagMapper.insertBatchSomeColumn(titleTagDOS);
        titleOptionMapper.insertBatchSomeColumn(titleOptionDOS);
        titleAnswerMapper.insertBatchSomeColumn(titleAnswerDOS);
        recommendStudyMapper.insertBatchSomeColumn(recommendStudyDOS);
        titleExchangeMapper.insertBatchSomeColumn(titleExchangeDOS);
        //记录富文本图片引用关系
        saveRichTextRefsForTitleBatch(titleList, titleVersionsList, titleOptionDOS, titleAnswerDOS, titleExchangeDOS, userId);
        return Boolean.TRUE;
    }

    private List<AnswerInfo> setFillTitleAnswers(List<String> exchangeContent) {
        List<AnswerInfo> answers = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(exchangeContent)) {
            for (int i = 0; i < exchangeContent.size(); i++) {
                AnswerInfo answerInfo = new AnswerInfo();
                answerInfo.setName(exchangeContent.get(i));
                answerInfo.setAnswerSort(i + 1);
                answers.add(answerInfo);
            }
        }
        return answers;
    }
    private void insertTitleExchange(String titleVersionsCode, List<String> exchangeContent, Long userId, String titleCode, List<TitleExchangeDO> titleExchangeDOS) {
        if (CollectionUtils.isNotEmpty(exchangeContent)){
            exchangeContent.forEach(e->{
                TitleExchangeDO exchangeDO = new TitleExchangeDO();
                exchangeDO.setCode(CodeGenerator.TITLE_BLANK_EXCHANGE_CODE.getCode());
                exchangeDO.setCreateBy(userId);
                exchangeDO.setTitleCode(titleCode);
                exchangeDO.setTitleVersionsCode(titleVersionsCode);
                exchangeDO.setExchangeContent(e);
                titleExchangeDOS.add(exchangeDO);
            });
        }
    }

    private void insertRecommendStudyTitle(List<RecommendStudyReq> recommendStudyReqs, List<RecommendStudyDO> recommendStudyDOS, String titleCode, String titleVersionsCode, Long userId,String way) {
        if (CollectionUtils.isNotEmpty(recommendStudyReqs)) {
            LocalDateTime now = LocalDateTime.now();
            List<RecommendStudyDO> collect = recommendStudyReqs.stream()
                    .flatMap(item -> {
                        if (CollectionUtils.isNotEmpty(item.getAddRecommendInfoList())&& item.getRecommendType() != null) {
                            // 如果推荐信息列表不为空且推荐类型不为空
                            return item.getAddRecommendInfoList().stream()
                                    .map(o -> paperService.createRecommendStudyDO(o, item.getRecommendType(), titleCode, titleVersionsCode, now, userId,TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_SITE_TITLE,way));
                        } else if (item.getRecommendType() != null) {
                            // 如果推荐信息列表为空且推荐类型不为空
                            return Stream.of(paperService.createRecommendStudyDO(null, item.getRecommendType(), titleCode, titleVersionsCode, now, userId,TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_SITE_TITLE,way));
                        }
                        return Stream.empty();
                    })
                    .collect(Collectors.toList());
            recommendStudyDOS.addAll(collect);
        }
    }

    //处理素材
    private void actionBanner(TitleVersionsDO titleVersionsDO,
                              List<AddTitleOptionsInfo> options,
                              TitleStemAndAnalysisInfo titleStemInfo,
                              TitleStemAndAnalysisInfo analysisInfo,
                              List<AnswerInfo> answers, Long userId,
                              TitleDO titleDO, List<TitleBannerDO> titleBannerList,
                              List<TitleOptionDO> titleOptionDOS, List<TitleAnswerDO> titleAnswerDOS) {
        //题干素材
        if (CollectionUtils.isNotEmpty(titleStemInfo.getMaterials())) {
            titleBannerList.addAll(addBanner(titleStemInfo.getMaterials(), TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_STEM,
                    titleDO.getCode(),titleDO, titleVersionsDO, userId));
        }
        //解析素材
        if (CollectionUtils.isNotEmpty(analysisInfo.getMaterials())) {
            titleBannerList.addAll(addBanner(analysisInfo.getMaterials(), TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_ANALYSIS,
                    titleDO.getCode(),titleDO, titleVersionsDO, userId));
        }
        //选项（素材）
        if (CollectionUtils.isNotEmpty(options)) {
            titleOptionDOS.addAll(options.stream().map(o -> {
                TitleOptionDO titleOptionDO = new TitleOptionDO();
                titleOptionDO.setOption(o.getName());
                titleOptionDO.setCreateBy(userId);
                titleOptionDO.setCreateTime(LocalDateTime.now());
                titleOptionDO.setTitleVersionsCode(titleVersionsDO.getCode());
                titleOptionDO.setTitleCode(titleDO.getCode());
                titleOptionDO.setSort(o.getOptionSort());
                titleOptionDO.setCode(CodeGenerator.TITLE_BANK_TITLE_OPTION_CODE.getCode());
                titleOptionDO.setIsAnswer(o.getIsAnswer());
                //选项素材
                if (CollectionUtils.isNotEmpty(o.getMaterials())) {
                    titleBannerList.addAll(addBanner(o.getMaterials(), TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_OPTION,
                            titleOptionDO.getCode(),titleDO, titleVersionsDO, userId));
                }
                //增加选项答案
                if (CommonConstant.YES.equals(o.getIsAnswer())){
                    AnswerInfo answerInfo = new AnswerInfo();
                    answerInfo.setName(o.getOptionCode());
                }
                return titleOptionDO;
            }).collect(Collectors.toList()));
        }
        //答案（素材）
        if (CollectionUtils.isNotEmpty(answers)) {
            titleAnswerDOS.addAll(answers.stream().map(a -> {
                TitleAnswerDO titleAnswerDO = new TitleAnswerDO();
                titleAnswerDO.setAnswer(a.getName());
                titleAnswerDO.setCreateBy(userId);
                titleAnswerDO.setCreateTime(LocalDateTime.now());
                titleAnswerDO.setTitleVersionsCode(titleVersionsDO.getCode());
                titleAnswerDO.setTitleCode(titleDO.getCode());
                titleAnswerDO.setCode(CodeGenerator.TITLE_BANK_TITLE_ANSWER_CODE.getCode());
                if (a.getAnswerSort() != null) {
                    titleAnswerDO.setAnswerSort(a.getAnswerSort());
                }
                return titleAnswerDO;
            }).collect(Collectors.toList()));
        }
    }
    private List<TitleBannerDO> addBanner(List<MaterialInfo> materialList, String contentType, String relevanceCode,
                                          TitleDO titleDO, TitleVersionsDO titleVersionsDO, Long userId) {
        if (CollectionUtils.isEmpty(materialList)){
            return Collections.emptyList();
        }
        return materialList.stream().map(b->{
            TitleBannerDO titleBannerDO = CopierCopyUtils.convertTo(b, TitleBannerDO.class);
            titleBannerDO.setCode(CodeGenerator.TITLE_BANK_BANNER_CODE.getCode());
            titleBannerDO.setCreateTime(LocalDateTime.now());
            titleBannerDO.setCreateBy(userId);
            titleBannerDO.setTitleCode(titleDO.getCode());
            titleBannerDO.setTitleVersionsCode(titleVersionsDO.getCode());
            titleBannerDO.setContentType(contentType);
            titleBannerDO.setRelevanceCode(relevanceCode);
            return titleBannerDO;
        }).collect(Collectors.toList());

    }

    public void saveTitleTags(String versionsCode, List<String> tags, Long userId, String titleCode,List<TitleTagDO> titleTagDOS) {
        if (CollectionUtils.isEmpty(tags)) {
            return;
        }
        titleTagDOS.addAll(tags.stream().map(s -> {
            TitleTagDO titleTagDO = new TitleTagDO();
            titleTagDO.setTag(s);
            titleTagDO.setCreateBy(userId);
            titleTagDO.setCreateTime(LocalDateTime.now());
            titleTagDO.setVersionsCode(versionsCode);
            titleTagDO.setTitleCode(titleCode);
            titleTagDO.setCode(CodeGenerator.TITLE_BANK_TITLE_TAG_CODE.getCode());
            return titleTagDO;
        }).collect(Collectors.toList()));
    }


    @Transactional(rollbackFor = Exception.class)
    public Boolean updateTitle(UpdateTitleReq req,Long userId) {
        // 修改题目时同样处理公式 data URI，避免把 base64 写进数据库
        resolveUpdateTitleFormulaImages(req, userId);
        TitleDO titleDO = titleMapper.lambdaQuery().eq(TitleDO::getCode, req.getTitleCode()).one();
        List<TitleBannerDO> titleBannerList = new ArrayList<>();
        List<TitleTagDO> titleTagDOS = new ArrayList<>();
        List<TitleOptionDO> titleOptionDOS = new ArrayList<>();
        List<TitleAnswerDO> titleAnswerDOS = new ArrayList<>();
        List<RecommendStudyDO> recommendStudyDOS = new ArrayList<>();
        List<TitleExchangeDO> titleExchangeDOS = new ArrayList<>();
        if (titleDO!=null){
            TitleVersionsDO titleVersionsDO = CopierCopyUtils.convertTo(req, TitleVersionsDO.class);
            titleVersionsDO.setCode(CodeGenerator.TITLE_BANK_TITLE_VERSION_CODE.getCode());
            titleVersionsDO.setTitleStemName(req.getTitleStemInfo().getName());
            titleVersionsDO.setAnalysis(req.getAnalysisInfo().getName());
            titleVersionsDO.setKernelKeyword(StringUtils.defaultString(req.getKernelKeyword()));
            titleVersionsDO.setTitleType(titleDO.getTitleType());
            titleVersionsDO.setCreateBy(userId);
            titleVersionsDO.setCreateTime(LocalDateTime.now());
            titleVersionsMapper.save(titleVersionsDO);

            //处理参数和素材
            actionBanner(titleVersionsDO, req.getOptions(), req.getTitleStemInfo(), req.getAnalysisInfo(),req.getAnswers(),
                    userId, titleDO, titleBannerList,titleOptionDOS,titleAnswerDOS);
            //标签
            saveTitleTags(titleVersionsDO.getCode(), req.getTags(), userId, titleVersionsDO.getTitleCode(),titleTagDOS);

            //推荐学习-手动
            insertRecommendStudyTitle(req.getRecommendStudyReqs(),recommendStudyDOS,titleVersionsDO.getTitleCode(),titleVersionsDO.getCode(),userId,TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_WAY_HAND);

            //处理交换填空题
            if (TitleConstant.TITLE_BLANK_FILL_TYPE_EXCHANGE.equals(req.getFillTitleType())){
                insertTitleExchange(titleVersionsDO.getCode(), req.getExchangeContent(), userId, titleVersionsDO.getTitleCode(),titleExchangeDOS);
            }

            titleBannerMapper.insertBatchSomeColumn(titleBannerList);
            titleTagMapper.insertBatchSomeColumn(titleTagDOS);
            titleAnswerMapper.insertBatchSomeColumn(titleAnswerDOS);
            titleOptionMapper.insertBatchSomeColumn(titleOptionDOS);
            recommendStudyMapper.insertBatchSomeColumn(recommendStudyDOS);
            titleExchangeMapper.insertBatchSomeColumn(titleExchangeDOS);
            //更新题目主表引用，旧版本引用保留，避免历史试卷中的公式图片被 GC
            deleteRichTextRefsByBizCodes(Collections.singletonList(req.getTitleCode()), userId);
            saveRichTextRefsForTitleUpdate(req, titleVersionsDO, titleOptionDOS, titleAnswerDOS, titleExchangeDOS, userId);
            //修改题目数据
            return titleMapper.lambdaUpdate()
                    .set(TitleDO::getUpdateBy, userId)
                    .set(TitleDO::getUpdateTime,LocalDateTime.now())
                    .set(TitleDO::getTitleStemName, req.getTitleStemInfo().getName())
                    .set(TitleDO::getAnalysis, req.getAnalysisInfo().getName())
                    .set(TitleDO::getTitleVersionsCode,titleVersionsDO.getCode())
                    .set(TitleDO::getKernelKeyword, StringUtils.defaultString(req.getKernelKeyword()))
                    .set(TitleDO::getTitleExcelUrl, req.getTitleExcelUrl())
                    .set(TitleDO::getTitleExcelName, req.getTitleExcelName())
                    .set(TitleDO::getSmartRecommendStudyNum, req.getSmartRecommendStudyNum())
                    .set(TitleDO::getFillTitleType, req.getFillTitleType())
                    .set(TitleDO::getAnswerIsFixation, req.getAnswerIsFixation())
                    .set(TitleDO::getScoreStandard, req.getScoreStandard())
                    .set(TitleDO::getBelongGroup, req.getBelongGroup())
                    .eq(TitleDO::getCode, req.getTitleCode()).update();
        }
        return Boolean.TRUE;
    }
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchDeleteTitle(BatchDeleteTitleReq req,Long userId) {
        if (req != null && CollectionUtils.isNotEmpty(req.getTitleCode())) {
            //只解除题目主表引用；历史版本引用保留，避免旧试卷仍在使用时图片被 GC
            deleteRichTextRefsByBizCodes(req.getTitleCode(), userId);
        }
        return titleMapper.lambdaUpdate()
                .set(TitleDO::getUpdateTime,LocalDateTime.now())
                .set(TitleDO::getUpdateBy, userId)
                .set(TitleDO::getDeleted,1)
                .in(TitleDO::getCode, req.getTitleCode())
                .update();
    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean batchSynchronousUpdateTitle(BatchSynchronousUpdateTitleReq req,Long userId) {
        TitleVersionsDO titleVersionsDO = titleVersionsMapper.lambdaQuery()
                .eq(TitleVersionsDO::getTitleCode, req.getTitleCode())
                .orderByDesc(TitleVersionsDO::getCreateTime)
                .last("limit 1")
                .one();
        if (ObjectUtils.isEmpty(titleVersionsDO)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "试题不存在");
        }
        List<String> versionsCodes = null;
        List<VoteDO> voteDOS = null;
        List<PaperDO> paperDOS = null;
        if (TitleConstant.TITLE_TYPE_VOTE.equals(titleVersionsDO.getTitleType())||
                TitleConstant.TITLE_TYPE_QUESTION.equals(titleVersionsDO.getTitleType())){
            //  查询每张问卷的参数
            voteDOS = voteMapper.lambdaQuery()
                    .in(VoteDO::getCode, req.getPaperOrVoteCodes())
                    .list();
            if (CollectionUtils.isEmpty(voteDOS)){
                return Boolean.FALSE;
            }
            //问卷版本编码
            versionsCodes = voteDOS.stream().map(VoteDO::getVoteVersionsCode).collect(Collectors.toList());
        }else {
            //  查询每张试卷的参数
            paperDOS = paperMapper.lambdaQuery()
                    .in(PaperDO::getCode, req.getPaperOrVoteCodes())
                    .list();
            if (CollectionUtils.isEmpty(paperDOS)){
                return Boolean.FALSE;
            }
            //试卷版本
            versionsCodes = paperDOS.stream().map(PaperDO::getPaperVersionsCode).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(versionsCodes)){
            return Boolean.FALSE;
        }

        //试卷详情
        Map<String, List<PaperDtlDO>> paperDtlDOMap = paperDtlMapper.lambdaQuery()
                .in(PaperDtlDO::getPaperCode, req.getPaperOrVoteCodes())
                .in(PaperDtlDO::getPaperVersionsCode, versionsCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(PaperDtlDO::getPaperCode));
        //试卷标签
        Map<String, List<TitleTagDO>> titleTagDOMap = titleTagMapper.lambdaQuery()
                .in(TitleTagDO::getTitleCode, req.getPaperOrVoteCodes())
                .in(TitleTagDO::getVersionsCode, versionsCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleTagDO::getTitleCode));

        //同步数据
        actionData(paperDOS,voteDOS,userId,paperDtlDOMap,titleTagDOMap, req.getTitleCode(),titleVersionsDO);

        return Boolean.TRUE;
    }

    private void actionData(List<PaperDO> paperDOS,List<VoteDO> voteDOS,Long userId,
                            Map<String, List<PaperDtlDO>> paperDtlDOMap,
                            Map<String, List<TitleTagDO>> titleTagDOMap,
                            String titleCode,TitleVersionsDO titleVersionsDO) {
        List<PaperVersionsDO> newPaperVersionsDOS = new ArrayList<>();
        List<VoteVersionsDO> newVoteVersionsDOS = new ArrayList<>();
        List<PaperDtlDO> newPaperDtlDOS = new ArrayList<>();
        List<TitleTagDO> newPaperTagDOS = new ArrayList<>();
        List<PaperDO> updatePaperDOS = new ArrayList<>();
        List<VoteDO> updateVoteDOS = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(paperDOS)){
            paperDOS.forEach(p -> processPaper(p, userId,paperDtlDOMap,titleTagDOMap,newPaperVersionsDOS,
                    newPaperDtlDOS,newPaperTagDOS,updatePaperDOS,titleCode,titleVersionsDO));
        }
        if (CollectionUtils.isNotEmpty(voteDOS)){
            voteDOS.forEach(v -> processVote(v, userId,paperDtlDOMap,newVoteVersionsDOS,
                    newPaperDtlDOS,updateVoteDOS,titleCode,titleVersionsDO));
        }
        if (CollectionUtils.isNotEmpty(newPaperVersionsDOS)) {
            paperVersionsMapper.insertBatchSomeColumn(newPaperVersionsDOS);
        }
        if (CollectionUtils.isNotEmpty(newVoteVersionsDOS)) {
            voteVersionsMapper.insertBatchSomeColumn(newVoteVersionsDOS);
        }
        if (CollectionUtils.isNotEmpty(newPaperDtlDOS)) {
            paperDtlMapper.insertBatchSomeColumn(newPaperDtlDOS);
        }
        if (CollectionUtils.isNotEmpty(newPaperTagDOS)) {
            titleTagMapper.insertBatchSomeColumn(newPaperTagDOS);
        }
        if (CollectionUtils.isNotEmpty(updatePaperDOS)) {
            paperMapper.updateBatchById(updatePaperDOS);
        }
        if (CollectionUtils.isNotEmpty(updateVoteDOS)) {
            voteMapper.updateBatchById(updateVoteDOS);
        }

    }

    private void processVote(VoteDO voteDO, Long userId,
                             Map<String, List<PaperDtlDO>> paperDtlDOMap,
                             List<VoteVersionsDO> newVoteVersionsDOS,
                             List<PaperDtlDO> newPaperDtlDOS,
                             List<VoteDO> updateVoteDOS,
                             String titleCode,
                             TitleVersionsDO titleVersionsDO) {
        VoteVersionsDO voteVersionsDO = CopierCopyUtils.convertTo(voteDO, VoteVersionsDO.class);
        voteVersionsDO.setVoteCode(voteDO.getCode());
        voteVersionsDO.setCode(CodeGenerator.TITLE_BANK_VOTE_VERSIONS_CODE.getCode());
        voteVersionsDO.setCreateBy(userId);
        voteVersionsDO.setCreateTime(LocalDateTime.now());
        newVoteVersionsDOS.add(voteVersionsDO);
        //处理试卷详情
        processPaperDetails(voteDO.getCode(), voteVersionsDO.getCode(),userId, paperDtlDOMap,newPaperDtlDOS,titleCode,titleVersionsDO);
        //同步试卷版本号
        VoteDO updateVoteDO = new VoteDO();
        updateVoteDO.setUpdateBy(userId);
        updateVoteDO.setUpdateTime(LocalDateTime.now());
        updateVoteDO.setVoteVersionsCode(voteVersionsDO.getCode());
        updateVoteDO.setId(voteDO.getId());
        updateVoteDOS.add(updateVoteDO);
    }

    private void processPaper(PaperDO paperDO, Long userId,
                              Map<String, List<PaperDtlDO>> paperDtlDOMap,
                              Map<String, List<TitleTagDO>> titleTagDOMap,
                              List<PaperVersionsDO> newPaperVersionsDOS,
                              List<PaperDtlDO> newPaperDtlDOS,
                              List<TitleTagDO> newPaperTagDOS,
                              List<PaperDO> updatePaperDOS,
                              String titleCode,
                              TitleVersionsDO titleVersionsDO) {

        PaperVersionsDO paperVersionsDO = CopierCopyUtils.convertTo(paperDO, PaperVersionsDO.class);
        paperVersionsDO.setPaperCode(paperDO.getCode());
        paperVersionsDO.setCode(CodeGenerator.TITLE_BANK_PAPER_VERSIONS_CODE.getCode());
        paperVersionsDO.setCreateBy(userId);
        paperVersionsDO.setCreateTime(LocalDateTime.now());
        newPaperVersionsDOS.add(paperVersionsDO);
        //处理试卷详情
        processPaperDetails(paperDO.getCode(), paperVersionsDO.getCode(),userId, paperDtlDOMap,newPaperDtlDOS,titleCode,titleVersionsDO);
        //处理标签
        processPaperTags(paperDO, paperVersionsDO, userId,titleTagDOMap,newPaperTagDOS);
        //同步试卷版本号
        PaperDO updatePaperDO = new PaperDO();
        updatePaperDO.setUpdateBy(userId);
        updatePaperDO.setUpdateTime(LocalDateTime.now());
        updatePaperDO.setPaperVersionsCode(paperVersionsDO.getCode());
        updatePaperDO.setId(paperDO.getId());
        updatePaperDOS.add(updatePaperDO);
    }

    private void processPaperDetails(String paperCode, String versionsCode,Long userId,
                                     Map<String, List<PaperDtlDO>> paperDtlDOMap,
                                     List<PaperDtlDO> newPaperDtlDOS,
                                     String titleCode,
                                     TitleVersionsDO titleVersionsDO) {
        List<PaperDtlDO> paperDtlDOS = paperDtlDOMap.get(paperCode);
        if (CollectionUtils.isNotEmpty(paperDtlDOS)) {
            newPaperDtlDOS.addAll(paperDtlDOS.stream().map(o -> {
                PaperDtlDO paperDtlDO = CopierCopyUtils.convertTo(o, PaperDtlDO.class);
                if (titleCode.equals(o.getTitleCode())){
                    paperDtlDO.setTitleVersionsCode(titleVersionsDO.getCode());
                }
                paperDtlDO.setCode(CodeGenerator.TITLE_BANK_PAPER_DTL_CODE.getCode());
                paperDtlDO.setCreateTime(LocalDateTime.now());
                paperDtlDO.setCreateBy(userId);
                paperDtlDO.setPaperVersionsCode(versionsCode);
                return paperDtlDO;
            }).collect(Collectors.toList()));
        }
    }

    private void processPaperTags(PaperDO paperDO, PaperVersionsDO paperVersionsDO,Long userId,
                                  Map<String,List<TitleTagDO>> titleTagDOMap,
                                  List<TitleTagDO> newPaperTagDOS) {
        List<TitleTagDO> paperTagDOS = titleTagDOMap.get(paperDO.getCode());
        if (CollectionUtils.isNotEmpty(paperTagDOS)) {
             newPaperTagDOS.addAll(paperTagDOS.stream().map(t -> {
                TitleTagDO titleTagDO = CopierCopyUtils.convertTo(t, TitleTagDO.class);
                titleTagDO.setVersionsCode(paperVersionsDO.getCode());
                titleTagDO.setCreateBy(userId);
                titleTagDO.setCreateTime(LocalDateTime.now());
                titleTagDO.setCode(CodeGenerator.TITLE_BANK_TITLE_TAG_CODE.getCode());
                return titleTagDO;
            }).collect(Collectors.toList()));
        }
    }

    public CheckTitleInfoResp checkTitleInfo(CheckTitleInfoReq req) {
        CheckTitleInfoResp resp = new CheckTitleInfoResp();
        String titleVersionCode = null;
        if (!ObjectUtils.isEmpty(req.getPaperCode())){
            String str = req.getPaperCode().substring(GlobalConstant.Number.ZERO_INT, GlobalConstant.Number.TWO_INT);
            if ("DY".equals(str)) {
                SurveyVoteDtlDO surveyVoteDtlDO = surveyVoteDtlMapper.lambdaQuery()
                        .eq(SurveyVoteDtlDO::getTitleCode, req.getTitleCode())
                        .eq(SurveyVoteDtlDO::getSurveyVoteCode, req.getPaperCode())
                        .orderByDesc(SurveyVoteDtlDO::getCreateTime).last("LIMIT 1").one();
                if (!ObjectUtils.isEmpty(surveyVoteDtlDO)){
                    titleVersionCode = surveyVoteDtlDO.getTitleVersionsCode();
                }
            }else {
                PaperDtlDO paperDtlDO = paperDtlMapper.lambdaQuery()
                        .eq(PaperDtlDO::getTitleCode, req.getTitleCode())
                        .eq(PaperDtlDO::getPaperCode, req.getPaperCode())
                        .orderByDesc(PaperDtlDO::getCreateTime).last("LIMIT 1").one();
                if (!ObjectUtils.isEmpty(paperDtlDO)){
                    titleVersionCode = paperDtlDO.getTitleVersionsCode();
                }
            }
        }else {
            TitleDO titleDO = titleMapper.lambdaQuery()
                    .eq(TitleDO::getCode, req.getTitleCode()).one();
            if (!ObjectUtils.isEmpty(titleDO)){
                titleVersionCode =titleDO.getTitleVersionsCode();
            }
        }
        if (titleVersionCode ==null){
            return resp;
        }
        //从缓存中获取
        String titleInfoJsonStr = redisCacheService.getKey(TitleConstant.TITLE_CACHE_TITLE_DTL + titleVersionCode, String.class);
        if (StringUtils.isNotBlank(titleInfoJsonStr)){
            return JSON.parseObject(titleInfoJsonStr,CheckTitleInfoResp.class);
        }

        TitleVersionsDO titleVersionsDO = titleVersionsMapper.lambdaQuery().eq(TitleVersionsDO::getTitleCode, req.getTitleCode())
                .eq(TitleVersionsDO::getCode, titleVersionCode).one();
        if (!ObjectUtils.isEmpty(titleVersionsDO)){
            CopierCopyUtils.convertTo(titleVersionsDO, resp);
            //题干（素材）
            CompletableFuture<TitleStemAndAnalysisInfo> titleStemFuture = CompletableFuture.supplyAsync(()->
                    syncGetTitleStem(req.getTitleCode(), req.getTitleCode(),titleVersionsDO),taskExecutor);
            //解析（素材）
            CompletableFuture<TitleStemAndAnalysisInfo> titleAnalysisFuture = CompletableFuture.supplyAsync(()->
                    syncGetTitleAnalysis(titleVersionsDO.getAnalysis(),req.getTitleCode(), titleVersionsDO.getCode(), req.getTitleCode()),taskExecutor);
            //选项（素材）
            CompletableFuture<List<OptionsInfo>> titleOptionFuture = CompletableFuture.supplyAsync(()->
                    syncGetTitleOptions(req.getTitleCode(),titleVersionsDO.getCode()),taskExecutor);
            //答案（素材）
            CompletableFuture<List<AnswerInfo>> titleAnswerFuture = CompletableFuture.supplyAsync(()->
                    syncGetTitleAnswers(req.getTitleCode(),titleVersionsDO.getCode()),taskExecutor);
            //标签
            CompletableFuture<List<TagInfo>> titleTagFuture = CompletableFuture.supplyAsync(()->
                    syncGetTitleTags(titleVersionsDO.getCode()),taskExecutor);
            //推荐学习(题目)
            CompletableFuture<List<RecommendStudyReq>> asyncGetRecommendStudyFuture = CompletableFuture.supplyAsync(()->
                    asyncGetRecommendStudyTitle(titleVersionsDO),taskExecutor);
            //获取交换体
            CompletableFuture<List<String>> asyncGetExchangeContentFuture = CompletableFuture.supplyAsync(()->
                    asyncGetExchangeContent(titleVersionsDO.getCode()),taskExecutor);

            CompletableFuture.allOf(titleStemFuture, titleAnalysisFuture, titleOptionFuture, titleAnswerFuture, titleTagFuture,asyncGetRecommendStudyFuture,asyncGetExchangeContentFuture)
                    .thenRun(() -> {
                        resp.setTitleStemInfo(titleStemFuture.join());
                        resp.setAnalysisInfo(titleAnalysisFuture.join());
                        resp.setOptions(titleOptionFuture.join());
                        resp.setAnswers(titleAnswerFuture.join());
                        resp.setTagCodes(titleTagFuture.join().stream().map(TagInfo::getTagCode).collect(Collectors.toList()));
                        resp.setTagNames(titleTagFuture.join().stream().map(TagInfo::getTagName).collect(Collectors.toList()));
                        resp.setRecommendStudyReqs(asyncGetRecommendStudyFuture.join());
                        resp.setExchangeContentList(asyncGetExchangeContentFuture.join());
                    }).join();
        }
        redisCacheService.setKey(TitleConstant.TITLE_CACHE_TITLE_DTL + titleVersionCode,JSON.toJSONString(resp),60*60*24,String.class);
        return resp;
    }

    private List<String> asyncGetExchangeContent(String titleVersionsCode) {
        List<TitleExchangeDO> list = titleExchangeMapper.lambdaQuery()
                .select(TitleExchangeDO::getExchangeContent)
                .eq(TitleExchangeDO::getTitleVersionsCode, titleVersionsCode)
                .list();
        if(CollectionUtils.isEmpty(list)){
            return Collections.emptyList();
        }
        return list.stream().map(TitleExchangeDO::getExchangeContent).collect(Collectors.toList());

    }

    private List<RecommendStudyReq> asyncGetRecommendStudyTitle(TitleVersionsDO titleVersionsDO) {
        List<RecommendStudyDO> recommendStudyDOS = recommendStudyMapper.lambdaQuery()
                .eq(RecommendStudyDO::getPaperCode, titleVersionsDO.getTitleCode())
                .eq(RecommendStudyDO::getPaperVersionsCode, titleVersionsDO.getCode())
                .eq(RecommendStudyDO::getSite, TitleConstant.TITLE_BLANK_PAPER_RECOMMEND_STUDY_SITE_TITLE)
                .list();
        List<RecommendStudyReq> resp = new ArrayList<>();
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
            resp.addAll(recommendInfos);
        }
        return resp;
    }

    private TitleStemAndAnalysisInfo syncGetTitleAnalysis(String titleAnalysis,
                                       String titleCode, String versionCode, String relevanceCode) {
        TitleStemAndAnalysisInfo titleStemAndAnalysisInfo = new TitleStemAndAnalysisInfo();
        titleStemAndAnalysisInfo.setName(titleAnalysis);
        titleStemAndAnalysisInfo.setMaterials(getBanner(titleCode,versionCode,relevanceCode,TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_ANALYSIS));
        return titleStemAndAnalysisInfo;
    }

    private TitleStemAndAnalysisInfo syncGetTitleStem(String titleCode, String relevanceCode,TitleVersionsDO titleVersionsDO) {
        TitleStemAndAnalysisInfo titleStemAndAnalysisInfo = new TitleStemAndAnalysisInfo();
        titleStemAndAnalysisInfo.setName(titleVersionsDO.getTitleStemName());
        titleStemAndAnalysisInfo.setMaterials(getBanner(titleCode,titleVersionsDO.getCode(),relevanceCode,TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_STEM));
        if (TitleConstant.TITLE_BLANK_FILL_TYPE_EXCHANGE.equals(titleVersionsDO.getFillTitleType())){
            titleStemAndAnalysisInfo.setName(titleStemAndAnalysisInfo.getName().replace("{0}","【】"));
        }
        return titleStemAndAnalysisInfo;
    }

    public List<MaterialInfo> getBanner(String titleCode, String versionCode, String relevanceCode, String contentType) {

        List<TitleBannerDO> titleBannerDOS = titleBannerMapper.lambdaQuery().eq(TitleBannerDO::getTitleCode, titleCode)
                .eq(TitleBannerDO::getTitleVersionsCode, versionCode)
                .eq(TitleBannerDO::getRelevanceCode, relevanceCode)
                .eq(TitleBannerDO::getContentType, contentType).list();
        if (CollectionUtils.isEmpty(titleBannerDOS)){
            return Collections.emptyList();
        }
        return titleBannerDOS.stream().map(e->{
            return CopierCopyUtils.convertTo(e,MaterialInfo.class);
        }).sorted(Comparator.comparing(MaterialInfo::getMaterialSort)).collect(Collectors.toList());

    }

    public List<TagInfo> syncGetTitleTags(String titleVersionsCode) {
        //List<TitleTagDO> tagDOS = titleTagMapper.lambdaQuery().eq(TitleTagDO::getVersionsCode, titleVersionsCode).list();
        //if (CollectionUtils.isNotEmpty(tagDOS)) {
        //    List<String> tags = tagDOS.stream().map(TitleTagDO::getTag).collect(Collectors.toList());
        //    List<GetTagCategoryInfoByTagCategoryCodeResp> data = tagCategoryFeignApi.getTagCategoryInfoByTagCategoryCode(new CodeListEntity(tags)).data();
        //    Map<String, GetTagCategoryInfoByTagCategoryCodeResp> tagCategoryInfoMap = new HashMap<>();
        //    if (CollectionUtils.isNotEmpty(data)) {
        //        tagCategoryInfoMap = data.stream().collect(Collectors.toMap(GetTagCategoryInfoByTagCategoryCodeResp::getCode, v -> v, (o1, o2) -> o1));
        //    }
        //    Map<String, GetTagCategoryInfoByTagCategoryCodeResp> finalTagCategoryInfoMap = tagCategoryInfoMap;
        //    return tagDOS.stream().map(e -> {
        //        TagInfo tageInfo = new TagInfo();
        //        tageInfo.setTagCode(e.getTag());
        //        GetTagCategoryInfoByTagCategoryCodeResp tagCategoryCodeResp = finalTagCategoryInfoMap.get(e.getTag());
        //        if (!ObjectUtils.isEmpty(tagCategoryCodeResp)) {
        //            tageInfo.setTagName(tagCategoryCodeResp.getName());
        //        }
        //        return tageInfo;
        //    }).collect(Collectors.toList());
        //}
        return Collections.emptyList();
    }

    private List<AnswerInfo> syncGetTitleAnswers(String titleCode, String titleVersionsCode) {
        List<TitleAnswerDO> titleAnswerDOS = titleAnswerMapper.lambdaQuery().eq(TitleAnswerDO::getTitleVersionsCode, titleVersionsCode).list();
        if (CollectionUtils.isEmpty(titleAnswerDOS)) {
            return Collections.emptyList();
        }

        return titleAnswerDOS.stream()
                .map(e -> {
                    AnswerInfo answerInfo = new AnswerInfo();
                    answerInfo.setName(e.getAnswer());
                    if (!ObjectUtils.isEmpty(e.getAnswerSort())){
                        answerInfo.setAnswerSort(e.getAnswerSort());
                    }
                    return answerInfo;
                })
                .sorted(Comparator.comparing(AnswerInfo::getAnswerSort, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    private List<OptionsInfo> syncGetTitleOptions(String titleCode, String titleVersionsCode) {
        List<TitleOptionDO> titleOptionDOS = titleOptionMapper.lambdaQuery().eq(TitleOptionDO::getTitleVersionsCode, titleVersionsCode).list();
        if (CollectionUtils.isEmpty(titleOptionDOS)) {
            return Collections.emptyList();
        }

        List<String> relevanceCodes = titleOptionDOS.stream().map(TitleOptionDO::getCode).collect(Collectors.toList());
        Map<String, List<TitleBannerDO>> titleBannerDOMap = titleBannerMapper.lambdaQuery()
                .eq(TitleBannerDO::getTitleCode, titleCode)
                .eq(TitleBannerDO::getTitleVersionsCode, titleVersionsCode)
                .eq(TitleBannerDO::getContentType, TitleConstant.TITLE_BANK_BANNER_CONTENT_TYPE_OPTION)
                .in(TitleBannerDO::getRelevanceCode, relevanceCodes)
                .list()
                .stream()
                .collect(Collectors.groupingBy(TitleBannerDO::getRelevanceCode));

        return titleOptionDOS.stream()
                .map(titleOptionDO -> {
                    OptionsInfo optionsInfo = new OptionsInfo();
                    optionsInfo.setName(titleOptionDO.getOption());
                    optionsInfo.setOptionSort(titleOptionDO.getSort());
                    optionsInfo.setIsAnswer(titleOptionDO.getIsAnswer());
                    List<TitleBannerDO> titleBannerDOS = titleBannerDOMap.get(titleOptionDO.getCode());
                    if (titleBannerDOS != null) {
                        optionsInfo.setMaterials(titleBannerDOS.stream()
                                .map(titleBannerDO -> CopierCopyUtils.convertTo(titleBannerDO, MaterialInfo.class))
                                .sorted(Comparator.comparing(MaterialInfo::getMaterialSort))
                                .collect(Collectors.toList()));
                    }
                    return optionsInfo;
                })
                .sorted(Comparator.comparing(OptionsInfo::getOptionSort, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    public Boolean batchActionTag(BatchActionTagReq req,Long userId) {
        //题目当前版本的信息
        List<TitleDO> titleDOS = titleMapper.lambdaQuery().in(TitleDO::getCode, req.getTitleCodes()).list();
        if (ObjectUtils.isEmpty(titleDOS)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "题目不存在");
        }
        //移除原来标签
        LambdaQueryWrapper<TitleTagDO> titleWrapper = new LambdaQueryWrapper<>();
        titleWrapper.in(TitleTagDO::getVersionsCode, titleDOS.stream().map(TitleDO::getTitleVersionsCode).collect(Collectors.toList()));
        titleTagMapper.remove(titleWrapper, userId);

        List<TitleTagDO> titleTagDOS = req.getTag().stream()
                .flatMap(tagInfo -> titleDOS.stream()
                        .map(titleDO -> {
                            TitleTagDO titleTagDO = new TitleTagDO();
                            titleTagDO.setTag(tagInfo);
                            titleTagDO.setCode(CodeGenerator.TITLE_BANK_TITLE_TAG_CODE.getCode());
                            titleTagDO.setCreateTime(LocalDateTime.now());
                            titleTagDO.setCreateBy(userId);
                            titleTagDO.setTitleCode(titleDO.getCode());
                            titleTagDO.setVersionsCode(titleDO.getTitleVersionsCode());
                            return titleTagDO;
                        }))
                .collect(Collectors.toList());
        titleTagMapper.insertBatchSomeColumn(titleTagDOS);

        return Boolean.TRUE;
    }
    private List<String> validateTitleChoice(ImportAddTitleResp req) {
        List<String> errorList = new ArrayList<>();
        // 校验题干不能为空
        checkAndAddError(StringUtils.isBlank(req.getTitleStemName()), "title.blank.no.title.stem.name", errorList);
        // 校验答案不能为空
        checkAndAddError(CollectionUtils.isEmpty(req.getAnswers()), "title.blank.no.title.answer", errorList);
        //校验选项不能为空
        checkAndAddError(CollectionUtils.isEmpty(req.getOptions()), "title.blank.no.title.option", errorList);
        // 校验归属分组不能为空
        checkAndAddError(StringUtils.isBlank(req.getBelongGroupName()), "title.blank.no.title.belong.group", errorList);
        //矫正答案
        List<String> answerList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(req.getAnswers())) {
            String answer = req.getAnswers().get(0);
            if (answer.contains(".") || answer.contains("、")) {
                //去除答案包含的标点符号
                answer = req.getAnswers().get(0).replace(".", "").replace("、", "");
            }
            for (char c : answer.toCharArray()) {
                answerList.add(String.valueOf(c).toUpperCase());
            }
        }
        //单选仅能有一个答案
        if (TitleConstant.TITLE_TYPE_SINGLE_CHOICE.equals(req.getTitleType())&& answerList.size()>GlobalConstant.Number.ONE_INT){
            errorList.add(commonMessageResolver.message("single.choice.only.one"));
        }
        req.setAnswers(answerList);
        if (CollectionUtils.isNotEmpty(req.getOptions())){
            if(req.getOptions().size()<2){
                errorList.add(commonMessageResolver.message("title.blank.option.at.least.two"));
            }
            List<String> options = new ArrayList<>();
            for (int i = 0; i < req.getOptions().size(); i++) {
                char expectedChar = (char) ('A' + i);
                char currentChar = req.getOptions().get(i).getOption().toUpperCase().trim().charAt(0);
                if (currentChar < 'A' || currentChar > 'Z') {
                    errorList.add(commonMessageResolver.message("title.invalid.character.in.option"));
                } else if (currentChar != expectedChar) {
                    errorList.add(commonMessageResolver.message("title.blank.option.on.order"));
                }
                options.add(String.valueOf(currentChar));
                if (CollectionUtils.isNotEmpty(req.getAnswers())){
                    req.getOptions().get(i).setIsAnswer(req.getAnswers().contains(String.valueOf(currentChar).toUpperCase()) ?
                            CommonConstant.YES : CommonConstant.NO);
                }else {
                    req.getOptions().get(i).setIsAnswer(CommonConstant.NO);
                }
                req.getOptions().get(i).setOptionSort(i+1);
            }
            if (CollectionUtils.isNotEmpty(req.getAnswers())) {
                for (String answer : req.getAnswers()) {
                    if (!options.contains(answer.trim())) {
                        errorList.add(commonMessageResolver.message("title.blank.option.and.answer.no.fit"));
                    }
                }
            }
        }
        //归属分组
        if (StringUtils.isNotBlank(req.getBelongGroupName())) {
            checkBelongGroup(req.getBelongGroupName(), errorList, req);
        }
        return errorList.stream().distinct().collect(Collectors.toList());
    }

    /*
     * 校验归属分组是否正确
     */
    private void checkBelongGroup(String belongGroupName, List<String> errorList, ImportAddTitleResp req) {
        Map<String, String> allBelongGroup = getBelongGroupMap();

        if(allBelongGroup.containsKey(belongGroupName)){
            req.setBelongGroup(allBelongGroup.get(belongGroupName));
        }else {
            errorList.add(commonMessageResolver.message("title.blank.title.belong.group.error"));
        }
    }

    /**
     * 获取归属分组 name -> code。
     * 优先走字典树缓存；缓存为空时兜底查 sys_dict，并加短期缓存避免批量导入逐行查库。
     */
    private Map<String, String> getBelongGroupMap() {
        Map<String, String> allBelongGroup = systemCacheService.getChildDictNameCodeMap(TitleConstant.BELONG_GROUP_TYPE);
        if (MapUtils.isNotEmpty(allBelongGroup)) {
            return allBelongGroup;
        }

        String cacheKey = TitleConstant.BELONG_GROUP_TYPE;
        Object cached = redisCacheService.get("dict:fallback", cacheKey);
        if (cached instanceof Map) {
            Map<String, String> result = new LinkedHashMap<>();
            ((Map<?, ?>) cached).forEach((k, v) -> {
                if (k != null && v != null) {
                    result.put(String.valueOf(k), String.valueOf(v));
                }
            });
            if (MapUtils.isNotEmpty(result)) {
                return result;
            }
        }

        List<Map<String, Object>> dictList = titleMapper.getDictNameCodeByParentCode(TitleConstant.BELONG_GROUP_TYPE);
        Map<String, String> result = new LinkedHashMap<>();
        if (CollectionUtils.isNotEmpty(dictList)) {
            dictList.forEach(e -> {
                String name = e.get("name") == null ? null : String.valueOf(e.get("name"));
                String code = e.get("code") == null ? null : String.valueOf(e.get("code"));
                if (StringUtils.isNotBlank(name)) {
                    result.putIfAbsent(name, code);
                }
            });
        }
        if (MapUtils.isNotEmpty(result)) {
            redisCacheService.put("dict:fallback", cacheKey, result, Duration.ofMinutes(30));
        }
        return result;
    }

    private void checkAndAddError(boolean condition, String errorMsg, List<String> errorList) {
        if (condition) {
            errorList.add(commonMessageResolver.message(errorMsg));
        }
    }

    public BatchImportAddTitleResp batchImportAddTitle(List<BatchImportAddTitleReq> data) {
        BatchImportAddTitleResp resp = new BatchImportAddTitleResp();
        if (CollectionUtils.isEmpty(data)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "title.blank.no.data");
        }
        AtomicInteger atomicInteger = new AtomicInteger(1);
        resp.setImportAddTitleRespList(data.stream().map(e -> {
            int index = atomicInteger.getAndIncrement();
            ImportAddTitleResp importAddTitleResp = CopierCopyUtils.convertTo(e, ImportAddTitleResp.class);
            Map<String, String> titleTypeMap = new HashMap<>();
            titleTypeMap.put("单选题", TitleConstant.TITLE_TYPE_SINGLE_CHOICE);
            titleTypeMap.put("多选题", TitleConstant.TITLE_TYPE_MORE_CHOICE);
            titleTypeMap.put("判断题", TitleConstant.TITLE_TYPE_ESTIMATE);
            titleTypeMap.put("投票题", TitleConstant.TITLE_TYPE_VOTE);
            String titleType = titleTypeMap.get(e.getTitleTypeName());
            if (titleType == null) {
                throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "title.blank.no.title.type",index);
            }
            importAddTitleResp.setTitleType(titleType);
            if (!ObjectUtils.isEmpty(e.getAnswer())) {
                importAddTitleResp.setAnswers(Collections.singletonList(e.getAnswer()));
            }
            if (TitleConstant.TITLE_TYPE_FILL.equals(titleType)){
                //常规填空题
                importAddTitleResp.setFillTitleType(TitleConstant.TITLE_BLANK_FILL_TYPE_ORDINARY);
            }
            //处理选项
            if (CollectionUtils.isNotEmpty(e.getOptions())){
                importAddTitleResp.setOptions(e.getOptions().stream().map(o->{
                    AddOptionsInfo addOptionsInfo = new AddOptionsInfo();
                    addOptionsInfo.setOption(o);
                    return addOptionsInfo;
                }).collect(Collectors.toList()));
            }
            List<String> errorInfo = validateTitleByType(importAddTitleResp, titleType);
            importAddTitleResp.setErrorInfo(CollectionUtils.isNotEmpty(errorInfo)?errorInfo:Collections.emptyList());
            return importAddTitleResp;
        }).collect(Collectors.toList()));

        resp.setTitleNum(data.size());
        int totalErrorInfoCount = resp.getImportAddTitleRespList().stream()
                .mapToInt(importAddTitleRespList -> importAddTitleRespList.getErrorInfo().size())
                .sum();
        resp.setErrorNum(totalErrorInfoCount);

        return resp;
    }

    public void downloadTemplateUrl(BaseRequest req, HttpServletResponse response) {
        try (InputStream inputStream = new URL(properties.getDownloadTemplateUrl()).openStream()) {
            response.setContentType("application/vnd.ms-excel;charset=UTF-8");
            response.setCharacterEncoding(GlobalConstant.Sys.UTF8);
            String fileName = URLEncoder.encode("题库导入模版".concat(".xlsx"), GlobalConstant.Sys.UTF8);
            response.setHeader("Content-disposition", "attachment;filename=" + fileName);
            FileUtil.write(inputStream, response.getOutputStream());
        } catch (IOException e) {
            log.error("题库导入模版下载失败：{}" ,e.getMessage());
        }
    }

    public BatchImportAddTitleResp batchImportAddTitleDocx(BatchImportAddTitleByDocx req){
        log.info("批量导入新增题目(文档)，内容长度：{}", req == null || req.getContent() == null ? 0 : req.getContent().length());
        if (ObjectUtils.isEmpty(req.getContent())){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "title.blank.no.data");
        }
        BatchImportAddTitleResp resp = new BatchImportAddTitleResp();
        //获取参数
        List<BatchImportAddTitleDocxReq> docxData = getDocxData(req.getContent());
        if (CollectionUtils.isEmpty(docxData)){
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "title.blank.no.data");
        }
        resp.setImportAddTitleRespList(docxData.stream().map(this::processImportAddTitleResp).collect(Collectors.toList()));
        resp.setTitleNum(docxData.size());
        int totalErrorInfoCount = resp.getImportAddTitleRespList().stream()
                .mapToInt(importAddTitleRespList -> importAddTitleRespList.getErrorInfo().size())
                .sum();
        resp.setErrorNum(totalErrorInfoCount);
        return resp;
    }

    /**
     * 批量导入新增题目(Word文档文件)
     */
    public BatchImportAddTitleResp batchImportAddTitleWord(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "title.blank.no.data");
        }
        String originalFilename = file.getOriginalFilename();
        if (StringUtils.isBlank(originalFilename) || !originalFilename.toLowerCase().endsWith(".docx")) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "请上传docx格式的Word文档");
        }
        String content = extractDocxContent(file.getInputStream());
        BatchImportAddTitleByDocx req = new BatchImportAddTitleByDocx();
        req.setContent(content);
        return batchImportAddTitleDocx(req);
    }

    /**
     * 提取docx正文：普通文字原样保留；WMF/EMF公式转成PNG后以内联img写入原位置。
     */
    private String extractDocxContent(InputStream inputStream) throws IOException {
        StringBuilder content = new StringBuilder();
        Map<String, String> imageCache = new HashMap<>();
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String text = buildParagraphRichText(document, paragraph, imageCache);
                if (StringUtils.isBlank(text)) {
                    continue;
                }
                content.append(text.replace("\r\n", "\n").replace("\r", "\n")).append('\n');
            }
        }
        return content.toString();
    }

    /**
     * 按段落内XML节点顺序组装文本和公式图片
     */
    private String buildParagraphRichText(XWPFDocument document, XWPFParagraph paragraph, Map<String, String> imageCache) throws IOException {
        StringBuilder text = new StringBuilder();
        Node paragraphNode = paragraph.getCTP().getDomNode();
        if (paragraphNode == null) {
            return paragraph.getText();
        }
        appendNodeRichText(document, paragraphNode, text, imageCache, false);
        return text.toString();
    }

    private void appendNodeRichText(XWPFDocument document, Node node, StringBuilder text, Map<String, String> imageCache, boolean skipChildren) throws IOException {
        if (node.getNodeType() == Node.TEXT_NODE) {
            if (!skipChildren) {
                text.append(escapeHtml(node.getNodeValue()));
            }
            return;
        }
        if (node.getNodeType() != Node.ELEMENT_NODE) {
            return;
        }
        String name = node.getLocalName();
        if (StringUtils.isBlank(name)) {
            name = node.getNodeName();
            if (name.contains(":")) {
                name = name.substring(name.lastIndexOf(':') + 1);
            }
        }
        if ("pPr".equals(name) || "rPr".equals(name) || "sectPr".equals(name)) {
            return;
        }
        // w:t / m:t 普通文本
        if ("t".equals(name) || "delText".equals(name)) {
            String value = readNodeText(node);
            if (isUnderlinedBlankRun(node, value)) {
                text.append(repeatUnderline(value.length()));
            } else {
                text.append(escapeHtml(value));
            }
            return;
        }
        if ("br".equals(name) || "cr".equals(name)) {
            text.append('\n');
            return;
        }
        if ("tab".equals(name)) {
            if (isUnderlinedBlankRun(node, null)) {
                text.append(DOCX_BLANK_ANSWER_TEXT);
            } else {
                text.append(' ');
            }
            return;
        }
        // w:object / w:pict 中的 VML imagedata；w:drawing 中的 drawing blip
        if ("object".equals(name) || "pict".equals(name) || "drawing".equals(name)) {
            String imageHtml = buildObjectImageHtml(document, node, imageCache);
            if (StringUtils.isNotBlank(imageHtml)) {
                text.append(imageHtml);
                return;
            }
        }
        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            appendNodeRichText(document, children.item(i), text, imageCache, false);
        }
    }

    /**
     * 从 w:object / w:pict / w:drawing 节点里找到公式图片。
     * 预览阶段按内容 hash 上传到对象存储，返回正式短 URL，保证前端可直接打开。
     */
    private String buildObjectImageHtml(XWPFDocument document, Node node, Map<String, String> imageCache) throws IOException {
        Node imageNode = findNodeByName(node, "imagedata");
        if (imageNode == null) {
            imageNode = findNodeByName(node, "blip");
        }
        if (imageNode == null || !(imageNode instanceof Element)) {
            return null;
        }
        Element imageElement = (Element) imageNode;
        String relationId = imageElement.getAttributeNS("http://schemas.openxmlformats.org/officeDocument/2006/relationships", "id");
        if (StringUtils.isBlank(relationId)) {
            relationId = imageElement.getAttributeNS("http://schemas.openxmlformats.org/officeDocument/2006/relationships", "embed");
        }
        if (StringUtils.isBlank(relationId)) {
            relationId = imageElement.getAttribute("r:id");
        }
        if (StringUtils.isBlank(relationId)) {
            relationId = imageElement.getAttribute("r:embed");
        }
        if (StringUtils.isBlank(relationId)) {
            return null;
        }
        String imageUrl = imageCache.get(relationId);
        if (StringUtils.isBlank(imageUrl)) {
            org.apache.poi.ooxml.POIXMLDocumentPart relation = document.getRelationById(relationId);
            if (relation == null || relation.getPackagePart() == null) {
                return null;
            }
            byte[] imageBytes;
            try (InputStream imageStream = relation.getPackagePart().getInputStream()) {
                imageBytes = imageStream.readAllBytes();
            }
            byte[] pngBytes = convertFormulaImageToPng(imageBytes);
            // 按图片内容 hash 生成固定 key，重复导入只覆盖同一对象；直接返回正式 URL，前端可正常打开
            String hash = md5Hex(pngBytes);
            String objectKey = FilePathEnum.RICH_TEXT.getPath() + hash + ".png";
            StorageUploadResult uploadResult = fileStorageService.upload(objectKey, pngBytes);
            imageUrl = uploadResult == null ? null : uploadResult.getUrl();
            if (StringUtils.isBlank(imageUrl)) {
                throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "公式图片上传失败");
            }
            saveRichTextAsset(hash, objectKey, imageUrl, pngBytes.length, null, TitleConstant.RICH_TEXT_ASSET_STATUS_TEMP);
            imageCache.put(relationId, imageUrl);
        }
        return "<img src=\"" + imageUrl + "\" />";
    }

    /**
     * 判断当前文本/Tab 是否位于带下划线格式的 run 中，且内容本身为空白。
     * Word 题库模板常用“下划线 + 空格/Tab”表示填空线。
     * 空格按原数量转换，Tab 按固定长度转换。
     */
    private boolean isUnderlinedBlankRun(Node node, String value) {
        if (StringUtils.isNotBlank(value)) {
            return false;
        }
        Node current = node == null ? null : node.getParentNode();
        while (current != null) {
            if (current.getNodeType() == Node.ELEMENT_NODE) {
                String name = current.getLocalName();
                if (StringUtils.isBlank(name)) {
                    name = current.getNodeName();
                    if (name.contains(":")) {
                        name = name.substring(name.lastIndexOf(':') + 1);
                    }
                }
                if ("r".equals(name)) {
                    Node underline = findNodeByName(current, "u");
                    return underline != null;
                }
            }
            current = current.getParentNode();
        }
        return false;
    }

    private String repeatUnderline(int count) {
        if (count <= 0) {
            return DOCX_BLANK_ANSWER_TEXT;
        }
        StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append('_');
        }
        return builder.toString();
    }

    private String readNodeText(Node node) {
        if (node == null) {
            return "";
        }
        if (node.getNodeType() == Node.TEXT_NODE || node.getNodeType() == Node.CDATA_SECTION_NODE) {
            return node.getNodeValue() == null ? "" : node.getNodeValue();
        }
        StringBuilder text = new StringBuilder();
        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            text.append(readNodeText(children.item(i)));
        }
        return text.toString();
    }

    private Node findNodeByName(Node node, String localName) {
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            String name = node.getLocalName();
            if (StringUtils.isBlank(name)) {
                name = node.getNodeName();
                if (name.contains(":")) {
                    name = name.substring(name.lastIndexOf(':') + 1);
                }
            }
            if (localName.equals(name)) {
                return node;
            }
        }
        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node found = findNodeByName(children.item(i), localName);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private byte[] convertFormulaImageToPng(byte[] imageBytes) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));
        if (image != null) {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ImageIO.write(image, "png", output);
            return output.toByteArray();
        }
        // WPS/Word 老公式常见为 WMF/EMF，浏览器不能直接显示，统一渲染为 PNG。
        try {
            HwmfPicture picture = new HwmfPicture(new ByteArrayInputStream(imageBytes));
            return renderMetaPicture(picture.getBoundsInPoints(), picture.getBounds(), new HwmfDrawer(picture));
        } catch (Exception ignored) {
            // 继续尝试 EMF
        }
        try {
            HemfPicture picture = new HemfPicture(new ByteArrayInputStream(imageBytes));
            return renderMetaPicture(picture.getBoundsInPoints(), picture.getBounds(), new HemfDrawer(picture));
        } catch (Exception ignored) {
            // 下方统一抛错
        }
        throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "公式图片格式不支持转换");
    }

    private byte[] renderMetaPicture(Rectangle2D pointBounds, Rectangle2D rawBounds, MetaPictureDrawer drawer) throws IOException {
        if (pointBounds == null || pointBounds.getWidth() <= 0 || pointBounds.getHeight() <= 0) {
            throw new IOException("invalid formula bounds");
        }
        double scale = 4.0;
        int width = Math.max(1, (int) Math.ceil(pointBounds.getWidth() * scale));
        int height = Math.max(1, (int) Math.ceil(pointBounds.getHeight() * scale));
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            // 使用项目内置字体渲染 WMF/EMF，避免依赖 Windows/Linux 服务器本地字体
            graphics.setRenderingHint(Drawable.FONT_HANDLER, FormulaFontManager.getInstance());
            graphics.setColor(java.awt.Color.WHITE);
            graphics.fillRect(0, 0, width, height);
            drawer.draw(graphics, new Rectangle2D.Double(0, 0, width, height));
        } finally {
            graphics.dispose();
        }
        image = cropWhiteMargin(image);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        return output.toByteArray();
    }

    /**
     * 裁掉 WMF 公式画布四周的空白，避免 img 占位过大。
     */
    private BufferedImage cropWhiteMargin(BufferedImage image) {
        int minX = image.getWidth();
        int minY = image.getHeight();
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int rgb = image.getRGB(x, y) & 0xFFFFFF;
                int r = rgb >> 16 & 0xFF;
                int g = rgb >> 8 & 0xFF;
                int b = rgb & 0xFF;
                if (r < 245 || g < 245 || b < 245) {
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                    if (x > maxX) maxX = x;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (maxX < 0 || maxY < 0) {
            return image;
        }
        int padding = 8;
        int x = Math.max(0, minX - padding);
        int y = Math.max(0, minY - padding);
        int width = Math.min(image.getWidth() - x, maxX - minX + 1 + padding * 2);
        int height = Math.min(image.getHeight() - y, maxY - minY + 1 + padding * 2);
        return image.getSubimage(x, y, width, height);
    }

    private interface MetaPictureDrawer {
        void draw(Graphics2D graphics, Rectangle2D bounds);
    }

    private static class HwmfDrawer implements MetaPictureDrawer {
        private final HwmfPicture picture;

        HwmfDrawer(HwmfPicture picture) {
            this.picture = picture;
        }

        @Override
        public void draw(Graphics2D graphics, Rectangle2D bounds) {
            HwmfGraphicsState state = new HwmfGraphicsState();
            state.backup(graphics);
            try {
                Rectangle2D wmfBounds = picture.getBounds();
                Rectangle2D innerBounds = picture.getInnnerBounds();
                if (innerBounds == null) {
                    innerBounds = wmfBounds;
                }
                graphics.translate(bounds.getCenterX(), bounds.getCenterY());
                graphics.scale(bounds.getWidth() / innerBounds.getWidth(), bounds.getHeight() / innerBounds.getHeight());
                graphics.translate(-innerBounds.getCenterX(), -innerBounds.getCenterY());

                BracketAwareHwmfGraphics g = new BracketAwareHwmfGraphics(graphics, innerBounds);
                g.getProperties().setViewportOrg(innerBounds.getX(), innerBounds.getY());
                g.getProperties().setViewportExt(innerBounds.getWidth(), innerBounds.getHeight());
                for (HwmfRecord record : picture.getRecords()) {
                    record.draw(g);
                }
            } finally {
                state.restore(graphics);
            }
        }
    }

    private static class HemfDrawer implements MetaPictureDrawer {
        private final HemfPicture picture;

        HemfDrawer(HemfPicture picture) {
            this.picture = picture;
        }

        @Override
        public void draw(Graphics2D graphics, Rectangle2D bounds) {
            java.awt.Shape oldClip = graphics.getClip();
            java.awt.geom.AffineTransform oldTransform = graphics.getTransform();
            try {
                Rectangle2D emfBounds = picture.getHeader().getBoundsRectangle();
                graphics.translate(bounds.getCenterX(), bounds.getCenterY());
                graphics.scale(bounds.getWidth() / emfBounds.getWidth(), bounds.getHeight() / emfBounds.getHeight());
                graphics.translate(-emfBounds.getCenterX(), -emfBounds.getCenterY());

                BracketAwareHemfGraphics g = new BracketAwareHemfGraphics(graphics, emfBounds);
                g.getProperties().setWindowOrg(emfBounds.getX(), emfBounds.getY());
                g.getProperties().setWindowExt(emfBounds.getWidth(), emfBounds.getHeight());
                g.getProperties().setViewportOrg(emfBounds.getX(), emfBounds.getY());
                g.getProperties().setViewportExt(emfBounds.getWidth(), emfBounds.getHeight());
                for (HemfRecord record : picture.getRecords()) {
                    g.draw(record);
                }
            } finally {
                graphics.setTransform(oldTransform);
                graphics.setClip(oldClip);
            }
        }
    }

    private static class BracketAwareHwmfGraphics extends HwmfGraphics {
        BracketAwareHwmfGraphics(Graphics2D graphics, Rectangle2D bounds) {
            super(graphics, bounds);
        }

        @Override
        public void drawString(byte[] text, int length, java.awt.geom.Point2D reference,
                               java.awt.geom.Dimension2D scale, Rectangle2D clip,
                               HwmfText.WmfExtTextOutOptions opts, List<Integer> dx, boolean isUnicode) {
            if (useBracketFont(text, length, getProperties().getFont(), isUnicode)) {
                java.awt.geom.AffineTransform oldTransform = null;
                try {
                    FormulaFontManager.setBracketRunOverride();
                    // 括号替换字体比原 Symbol 字体宽，按原坐标绘制会压到后面的等号/字符。
                    // 仅对纯括号片段做水平压缩，高度和位置保持不变。
                    oldTransform = graphicsCtx.getTransform();
                    graphicsCtx.translate(reference.getX(), reference.getY());
                    graphicsCtx.scale(BRACKET_RUN_HORIZONTAL_SCALE, 1);
                    graphicsCtx.translate(-reference.getX(), -reference.getY());
                    super.drawString(text, length, reference, scale, clip, opts, dx, isUnicode);
                } finally {
                    FormulaFontManager.clearBracketRunOverride();
                    if (oldTransform != null) {
                        graphicsCtx.setTransform(oldTransform);
                    }
                }
                return;
            }
            super.drawString(text, length, reference, scale, clip, opts, dx, isUnicode);
        }
    }

    private static class BracketAwareHemfGraphics extends HemfGraphics {
        BracketAwareHemfGraphics(Graphics2D graphics, Rectangle2D bounds) {
            super(graphics, bounds);
        }

        @Override
        public void drawString(byte[] text, int length, java.awt.geom.Point2D reference,
                               java.awt.geom.Dimension2D scale, Rectangle2D clip,
                               HwmfText.WmfExtTextOutOptions opts, List<Integer> dx, boolean isUnicode) {
            if (useBracketFont(text, length, getProperties().getFont(), isUnicode)) {
                java.awt.geom.AffineTransform oldTransform = null;
                try {
                    FormulaFontManager.setBracketRunOverride();
                    // 括号替换字体比原 Symbol 字体宽，按原坐标绘制会压到后面的等号/字符。
                    // 仅对纯括号片段做水平压缩，高度和位置保持不变。
                    oldTransform = graphicsCtx.getTransform();
                    graphicsCtx.translate(reference.getX(), reference.getY());
                    graphicsCtx.scale(BRACKET_RUN_HORIZONTAL_SCALE, 1);
                    graphicsCtx.translate(-reference.getX(), -reference.getY());
                    super.drawString(text, length, reference, scale, clip, opts, dx, isUnicode);
                } finally {
                    FormulaFontManager.clearBracketRunOverride();
                    if (oldTransform != null) {
                        graphicsCtx.setTransform(oldTransform);
                    }
                }
                return;
            }
            super.drawString(text, length, reference, scale, clip, opts, dx, isUnicode);
        }
    }

    /**
     * 只对 Symbol 字体里的纯括号片段使用细体，避免方括号字形过粗。
     * 其它字符（积分、等号、希腊字母等）保持原逻辑不变。
     */
    private static boolean useBracketFont(byte[] text, int length, HwmfFont font, boolean isUnicode) {
        if (font == null || !FormulaFontManager.isSymbolFontInfo(font)) {
            return false;
        }
        String decoded = decodeFormulaText(text, length, font, isUnicode);
        return FormulaFontManager.isBracketOnly(decoded);
    }

    private static String decodeFormulaText(byte[] text, int length, HwmfFont font, boolean isUnicode) {
        java.nio.charset.Charset charset = isUnicode
                ? java.nio.charset.StandardCharsets.UTF_16LE
                : font.getCharset().getCharset();
        if (charset == null) {
            charset = LocaleUtil.CHARSET_1252;
        }
        int trimLen = 0;
        for (; trimLen < text.length; trimLen += 2) {
            if (trimLen == text.length - 1) {
                if (text[trimLen] != 0) {
                    trimLen++;
                }
                break;
            }
            if ((text[trimLen] == -1 && text[trimLen + 1] == -1)
                    || ((text[trimLen] & 0xE0) == 0 && text[trimLen + 1] == 0)) {
                break;
            }
        }
        String value = new String(text, 0, trimLen, charset);
        return value.substring(0, Math.min(value.length(), length));
    }

    private String md5Hex(byte[] content) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("MD5");
            byte[] hash = digest.digest(content);
            StringBuilder builder = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                builder.append(String.format("%02x", b & 0xFF));
            }
            return builder.toString();
        } catch (Exception e) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "公式图片指纹生成失败");
        }
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    /**
     * 添加题目：收集预览阶段的公式 data URI，并发上传后替换成正式 URL。
     */
    private void resolveBatchAddTitleFormulaImages(BatchAddTitleReq req, Long userId) {
        if (req == null || CollectionUtils.isEmpty(req.getAddTitleReqList())) {
            return;
        }
        Map<String, String> formulaImages = new HashMap<>();
        for (AddTitleReq addTitleReq : req.getAddTitleReqList()) {
            collectAddTitleFormulaImages(addTitleReq, formulaImages);
        }
        Map<String, String> formulaUrls = uploadFormulaImages(formulaImages, userId);
        for (AddTitleReq addTitleReq : req.getAddTitleReqList()) {
            replaceAddTitleFormulaImages(addTitleReq, formulaUrls);
        }
    }

    /**
     * 修改题目：收集预览阶段的公式 data URI，并发上传后替换成正式 URL。
     */
    private void resolveUpdateTitleFormulaImages(UpdateTitleReq req, Long userId) {
        if (req == null) {
            return;
        }
        Map<String, String> formulaImages = new HashMap<>();
        collectUpdateTitleFormulaImages(req, formulaImages);
        Map<String, String> formulaUrls = uploadFormulaImages(formulaImages, userId);
        replaceUpdateTitleFormulaImages(req, formulaUrls);
    }

    private void collectAddTitleFormulaImages(AddTitleReq req, Map<String, String> formulaImages) {
        if (req == null) {
            return;
        }
        if (req.getTitleStemInfo() != null) {
            collectFormulaImages(req.getTitleStemInfo().getName(), formulaImages);
        }
        if (req.getAnalysisInfo() != null) {
            collectFormulaImages(req.getAnalysisInfo().getName(), formulaImages);
        }
        collectFormulaImages(req.getKernelKeyword(), formulaImages);
        if (CollectionUtils.isNotEmpty(req.getOptions())) {
            req.getOptions().forEach(o -> collectFormulaImages(o.getName(), formulaImages));
        }
        if (CollectionUtils.isNotEmpty(req.getAnswers())) {
            req.getAnswers().forEach(a -> collectFormulaImages(a.getName(), formulaImages));
        }
        if (CollectionUtils.isNotEmpty(req.getExchangeContent())) {
            req.getExchangeContent().forEach(content -> collectFormulaImages(content, formulaImages));
        }
    }

    private void collectUpdateTitleFormulaImages(UpdateTitleReq req, Map<String, String> formulaImages) {
        if (req.getTitleStemInfo() != null) {
            collectFormulaImages(req.getTitleStemInfo().getName(), formulaImages);
        }
        if (req.getAnalysisInfo() != null) {
            collectFormulaImages(req.getAnalysisInfo().getName(), formulaImages);
        }
        collectFormulaImages(req.getKernelKeyword(), formulaImages);
        if (CollectionUtils.isNotEmpty(req.getOptions())) {
            req.getOptions().forEach(o -> collectFormulaImages(o.getName(), formulaImages));
        }
        if (CollectionUtils.isNotEmpty(req.getAnswers())) {
            req.getAnswers().forEach(a -> collectFormulaImages(a.getName(), formulaImages));
        }
        if (CollectionUtils.isNotEmpty(req.getExchangeContent())) {
            req.getExchangeContent().forEach(content -> collectFormulaImages(content, formulaImages));
        }
    }

    private void replaceAddTitleFormulaImages(AddTitleReq req, Map<String, String> formulaUrls) {
        if (req == null) {
            return;
        }
        if (req.getTitleStemInfo() != null) {
            req.getTitleStemInfo().setName(replaceFormulaDataUris(req.getTitleStemInfo().getName(), formulaUrls));
        }
        if (req.getAnalysisInfo() != null) {
            req.getAnalysisInfo().setName(replaceFormulaDataUris(req.getAnalysisInfo().getName(), formulaUrls));
        }
        req.setKernelKeyword(replaceFormulaDataUris(req.getKernelKeyword(), formulaUrls));
        if (CollectionUtils.isNotEmpty(req.getOptions())) {
            req.getOptions().forEach(o -> o.setName(replaceFormulaDataUris(o.getName(), formulaUrls)));
        }
        if (CollectionUtils.isNotEmpty(req.getAnswers())) {
            req.getAnswers().forEach(a -> a.setName(replaceFormulaDataUris(a.getName(), formulaUrls)));
        }
        if (CollectionUtils.isNotEmpty(req.getExchangeContent())) {
            for (int i = 0; i < req.getExchangeContent().size(); i++) {
                req.getExchangeContent().set(i, replaceFormulaDataUris(req.getExchangeContent().get(i), formulaUrls));
            }
        }
    }

    private void replaceUpdateTitleFormulaImages(UpdateTitleReq req, Map<String, String> formulaUrls) {
        if (req.getTitleStemInfo() != null) {
            req.getTitleStemInfo().setName(replaceFormulaDataUris(req.getTitleStemInfo().getName(), formulaUrls));
        }
        if (req.getAnalysisInfo() != null) {
            req.getAnalysisInfo().setName(replaceFormulaDataUris(req.getAnalysisInfo().getName(), formulaUrls));
        }
        req.setKernelKeyword(replaceFormulaDataUris(req.getKernelKeyword(), formulaUrls));
        if (CollectionUtils.isNotEmpty(req.getOptions())) {
            req.getOptions().forEach(o -> o.setName(replaceFormulaDataUris(o.getName(), formulaUrls)));
        }
        if (CollectionUtils.isNotEmpty(req.getAnswers())) {
            req.getAnswers().forEach(a -> a.setName(replaceFormulaDataUris(a.getName(), formulaUrls)));
        }
        if (CollectionUtils.isNotEmpty(req.getExchangeContent())) {
            for (int i = 0; i < req.getExchangeContent().size(); i++) {
                req.getExchangeContent().set(i, replaceFormulaDataUris(req.getExchangeContent().get(i), formulaUrls));
            }
        }
    }

    private void collectFormulaImages(String text, Map<String, String> formulaImages) {
        if (StringUtils.isBlank(text)) {
            return;
        }
        Matcher matcher = FORMULA_DATA_URI_PATTERN.matcher(text);
        while (matcher.find()) {
            String dataUri = matcher.group();
            byte[] bytes = decodeFormulaDataUri(dataUri);
            String hash = md5Hex(bytes);
            formulaImages.putIfAbsent(hash, dataUri);
        }
    }

    private String replaceFormulaDataUris(String text, Map<String, String> formulaUrls) {
        if (StringUtils.isBlank(text) || MapUtils.isEmpty(formulaUrls)) {
            return text;
        }
        Matcher matcher = FORMULA_DATA_URI_PATTERN.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String dataUri = matcher.group();
            String hash = md5Hex(decodeFormulaDataUri(dataUri));
            String url = formulaUrls.get(hash);
            if (StringUtils.isBlank(url)) {
                continue;
            }
            String img = "<img src=\"" + escapeHtml(url) + "\" />";
            matcher.appendReplacement(result, Matcher.quoteReplacement(img));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private Map<String, String> uploadFormulaImages(Map<String, String> formulaImages, Long userId) {
        if (MapUtils.isEmpty(formulaImages)) {
            return Collections.emptyMap();
        }
        List<CompletableFuture<Map.Entry<String, String>>> futures = new ArrayList<>();
        for (Map.Entry<String, String> entry : formulaImages.entrySet()) {
            String hash = entry.getKey();
            String dataUri = entry.getValue();
            futures.add(CompletableFuture.supplyAsync(() -> {
                byte[] pngBytes = decodeFormulaDataUri(dataUri);
                String key = FilePathEnum.RICH_TEXT.getPath() + hash + ".png";
                StorageUploadResult uploadResult = fileStorageService.upload(key, pngBytes);
                String url = uploadResult == null ? null : uploadResult.getUrl();
                if (StringUtils.isBlank(url)) {
                    throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "公式图片上传失败");
                }
                saveRichTextAsset(hash, key, url, pngBytes.length, userId, TitleConstant.RICH_TEXT_ASSET_STATUS_NORMAL);
                return new AbstractMap.SimpleEntry<>(hash, url);
            }, taskExecutor));
        }
        try {
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
            Map<String, String> result = new HashMap<>();
            for (CompletableFuture<Map.Entry<String, String>> future : futures) {
                Map.Entry<String, String> entry = future.join();
                result.put(entry.getKey(), entry.getValue());
            }
            return result;
        } catch (Exception e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            if (cause instanceof BizException) {
                throw (BizException) cause;
            }
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "公式图片上传失败");
        }
    }

    private byte[] decodeFormulaDataUri(String dataUri) {
        try {
            int commaIndex = dataUri.indexOf(',');
            if (commaIndex < 0) {
                throw new IllegalArgumentException("invalid data uri");
            }
            return Base64.getDecoder().decode(dataUri.substring(commaIndex + 1));
        } catch (Exception e) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "公式图片解析失败");
        }
    }

    /**
     * 保存或更新富文本图片资源。同一 hash 只保留一条有效记录。
     */
    private void saveRichTextAsset(String hash, String objectKey, String url, long fileSize, Long userId) {
        saveRichTextAsset(hash, objectKey, url, fileSize, userId, TitleConstant.RICH_TEXT_ASSET_STATUS_NORMAL);
    }

    /**
     * 保存或更新富文本图片资源。同一 hash 只保留一条有效记录。
     *
     * @param status 资源状态，Word 导入预览阶段为 TEMP，正式保存阶段为 NORMAL
     */
    private void saveRichTextAsset(String hash, String objectKey, String url, long fileSize, Long userId, String status) {
        if (StringUtils.isBlank(hash)) {
            return;
        }
        String targetStatus = StringUtils.isBlank(status)
                ? TitleConstant.RICH_TEXT_ASSET_STATUS_NORMAL : status;
        RichTextAssetDO asset = richTextAssetMapper.lambdaQuery()
                .eq(RichTextAssetDO::getFileHash, hash)
                .last("limit 1")
                .one();
        if (asset == null) {
            asset = new RichTextAssetDO();
            asset.setFileHash(hash);
            asset.setObjectKey(objectKey);
            asset.setUrl(url);
            asset.setMimeType("image/png");
            asset.setStatus(targetStatus);
            asset.setRefCount(0);
            asset.setFileSize(fileSize);
            asset.setCreateBy(userId);
            asset.setUpdateBy(userId);
            asset.setCreateTime(LocalDateTime.now());
            asset.setUpdateTime(LocalDateTime.now());
            try {
                richTextAssetMapper.save(asset);
            } catch (DuplicateKeyException ignored) {
                // 并发写入同一 hash 时，已有记录即可
            }
            return;
        }
        // 已经正式引用的资源不能被 Word 预览再次降级为 TEMP
        String finalStatus = asset.getRefCount() != null && asset.getRefCount() > 0
                ? TitleConstant.RICH_TEXT_ASSET_STATUS_NORMAL
                : targetStatus;
        richTextAssetMapper.lambdaUpdate()
                .eq(RichTextAssetDO::getId, asset.getId())
                .set(RichTextAssetDO::getObjectKey, objectKey)
                .set(RichTextAssetDO::getUrl, url)
                .set(RichTextAssetDO::getMimeType, "image/png")
                .set(RichTextAssetDO::getStatus, finalStatus)
                .set(RichTextAssetDO::getFileSize, fileSize)
                .set(RichTextAssetDO::getUpdateBy, userId)
                .set(RichTextAssetDO::getUpdateTime, LocalDateTime.now())
                .update();
    }

    /**
     * 批量新增时记录题干/版本/选项/答案/交换体的图片引用。
     */
    private void saveRichTextRefsForTitleBatch(List<TitleDO> titleList,
                                               List<TitleVersionsDO> titleVersionsList,
                                               List<TitleOptionDO> titleOptionDOS,
                                               List<TitleAnswerDO> titleAnswerDOS,
                                               List<TitleExchangeDO> titleExchangeDOS,
                                               Long userId) {
        if (CollectionUtils.isNotEmpty(titleList)) {
            titleList.forEach(t -> {
                saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_STEM, t.getCode(), "title_stem_name", t.getTitleStemName(), userId);
                saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_ANALYSIS, t.getCode(), "analysis", t.getAnalysis(), userId);
                saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_KERNEL_KEYWORD, t.getCode(), "kernel_keyword", t.getKernelKeyword(), userId);
            });
        }
        if (CollectionUtils.isNotEmpty(titleVersionsList)) {
            titleVersionsList.forEach(v -> {
                saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_STEM, v.getCode(), "title_stem_name", v.getTitleStemName(), userId);
                saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_ANALYSIS, v.getCode(), "analysis", v.getAnalysis(), userId);
                saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_KERNEL_KEYWORD, v.getCode(), "kernel_keyword", v.getKernelKeyword(), userId);
            });
        }
        if (CollectionUtils.isNotEmpty(titleOptionDOS)) {
            titleOptionDOS.forEach(o -> saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_OPTION,
                    o.getCode(), "option", o.getOption(), userId));
        }
        if (CollectionUtils.isNotEmpty(titleAnswerDOS)) {
            titleAnswerDOS.forEach(a -> saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_ANSWER,
                    a.getCode(), "answer", a.getAnswer(), userId));
        }
        if (CollectionUtils.isNotEmpty(titleExchangeDOS)) {
            titleExchangeDOS.forEach(e -> saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_EXCHANGE,
                    e.getCode(), "exchange_content", e.getExchangeContent(), userId));
        }
    }

    /**
     * 修改题目时记录新版题干/版本/选项/答案/交换体的图片引用。
     */
    private void saveRichTextRefsForTitleUpdate(UpdateTitleReq req,
                                                TitleVersionsDO titleVersionsDO,
                                                List<TitleOptionDO> titleOptionDOS,
                                                List<TitleAnswerDO> titleAnswerDOS,
                                                List<TitleExchangeDO> titleExchangeDOS,
                                                Long userId) {
        saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_STEM, req.getTitleCode(),
                "title_stem_name", req.getTitleStemInfo() == null ? null : req.getTitleStemInfo().getName(), userId);
        saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_ANALYSIS, req.getTitleCode(),
                "analysis", req.getAnalysisInfo() == null ? null : req.getAnalysisInfo().getName(), userId);
        saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_KERNEL_KEYWORD, req.getTitleCode(),
                "kernel_keyword", req.getKernelKeyword(), userId);

        if (titleVersionsDO != null) {
            saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_STEM, titleVersionsDO.getCode(),
                    "title_stem_name", titleVersionsDO.getTitleStemName(), userId);
            saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_ANALYSIS, titleVersionsDO.getCode(),
                    "analysis", titleVersionsDO.getAnalysis(), userId);
            saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_KERNEL_KEYWORD, titleVersionsDO.getCode(),
                    "kernel_keyword", titleVersionsDO.getKernelKeyword(), userId);
        }
        if (CollectionUtils.isNotEmpty(titleOptionDOS)) {
            titleOptionDOS.forEach(o -> saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_OPTION,
                    o.getCode(), "option", o.getOption(), userId));
        }
        if (CollectionUtils.isNotEmpty(titleAnswerDOS)) {
            titleAnswerDOS.forEach(a -> saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_ANSWER,
                    a.getCode(), "answer", a.getAnswer(), userId));
        }
        if (CollectionUtils.isNotEmpty(titleExchangeDOS)) {
            titleExchangeDOS.forEach(e -> saveRichTextRef(TitleConstant.RICH_TEXT_BIZ_TYPE_TITLE_EXCHANGE,
                    e.getCode(), "exchange_content", e.getExchangeContent(), userId));
        }
    }

    /**
     * 从富文本内容中提取 public/rich/{hash}.png，写入引用关系。
     */
    private void saveRichTextRef(String bizType, String bizCode, String fieldName, String text, Long userId) {
        if (StringUtils.isBlank(bizCode) || StringUtils.isBlank(text)) {
            return;
        }
        Set<String> hashes = new HashSet<>();
        Matcher matcher = RICH_TEXT_ASSET_HASH_PATTERN.matcher(text);
        while (matcher.find()) {
            hashes.add(matcher.group(1).toLowerCase());
        }
        for (String hash : hashes) {
            RichTextAssetDO asset = richTextAssetMapper.lambdaQuery()
                    .eq(RichTextAssetDO::getFileHash, hash)
                    .last("limit 1")
                    .one();
            if (asset == null) {
                continue;
            }
            RichTextAssetRefDO exist = richTextAssetRefMapper.lambdaQuery()
                    .eq(RichTextAssetRefDO::getAssetId, asset.getId())
                    .eq(RichTextAssetRefDO::getBizType, bizType)
                    .eq(RichTextAssetRefDO::getBizCode, bizCode)
                    .eq(RichTextAssetRefDO::getFieldName, fieldName)
                    .last("limit 1")
                    .one();
            if (exist != null) {
                promoteTempAsset(asset, userId);
                continue;
            }
            RichTextAssetRefDO ref = new RichTextAssetRefDO();
            ref.setAssetId(asset.getId());
            ref.setBizType(bizType);
            ref.setBizCode(bizCode);
            ref.setFieldName(fieldName);
            ref.setCreateBy(userId);
            ref.setUpdateBy(userId);
            ref.setCreateTime(LocalDateTime.now());
            ref.setUpdateTime(LocalDateTime.now());
            try {
                richTextAssetRefMapper.save(ref);
            } catch (DuplicateKeyException ignored) {
                continue;
            }
            richTextAssetMapper.lambdaUpdate()
                    .eq(RichTextAssetDO::getId, asset.getId())
                    .setSql("ref_count = COALESCE(ref_count, 0) + 1")
                    .set(RichTextAssetDO::getStatus, TitleConstant.RICH_TEXT_ASSET_STATUS_NORMAL)
                    .set(RichTextAssetDO::getLastRefTime, LocalDateTime.now())
                    .set(RichTextAssetDO::getUpdateBy, userId)
                    .set(RichTextAssetDO::getUpdateTime, LocalDateTime.now())
                    .update();
        }
    }

    private void promoteTempAsset(RichTextAssetDO asset, Long userId) {
        if (asset == null || !TitleConstant.RICH_TEXT_ASSET_STATUS_TEMP.equals(asset.getStatus())) {
            return;
        }
        richTextAssetMapper.lambdaUpdate()
                .eq(RichTextAssetDO::getId, asset.getId())
                .eq(RichTextAssetDO::getStatus, TitleConstant.RICH_TEXT_ASSET_STATUS_TEMP)
                .set(RichTextAssetDO::getStatus, TitleConstant.RICH_TEXT_ASSET_STATUS_NORMAL)
                .set(RichTextAssetDO::getUpdateBy, userId)
                .set(RichTextAssetDO::getUpdateTime, LocalDateTime.now())
                .update();
    }

    /**
     * 删除业务数据上的引用，并递减资源引用计数。
     */
    private void deleteRichTextRefsByBizCodes(Collection<String> bizCodes, Long userId) {
        if (CollectionUtils.isEmpty(bizCodes)) {
            return;
        }
        List<RichTextAssetRefDO> refs = richTextAssetRefMapper.lambdaQuery()
                .in(RichTextAssetRefDO::getBizCode, bizCodes)
                .list();
        if (CollectionUtils.isEmpty(refs)) {
            return;
        }
        Map<Long, Long> countByAsset = refs.stream()
                .filter(r -> r.getAssetId() != null)
                .collect(Collectors.groupingBy(RichTextAssetRefDO::getAssetId, Collectors.counting()));
        countByAsset.forEach((assetId, count) -> richTextAssetMapper.lambdaUpdate()
                .eq(RichTextAssetDO::getId, assetId)
                .setSql("ref_count = CASE WHEN COALESCE(ref_count, 0) >= " + count + " THEN ref_count - " + count + " ELSE 0 END")
                .set(RichTextAssetDO::getUpdateBy, userId)
                .set(RichTextAssetDO::getUpdateTime, LocalDateTime.now())
                .update());
        richTextAssetRefMapper.lambdaUpdate()
                .in(RichTextAssetRefDO::getId, refs.stream().map(RichTextAssetRefDO::getId).collect(Collectors.toList()))
                .set(RichTextAssetRefDO::getDeleted, 1)
                .set(RichTextAssetRefDO::getUpdateBy, userId)
                .set(RichTextAssetRefDO::getUpdateTime, LocalDateTime.now())
                .update();
    }

    private ImportAddTitleResp processImportAddTitleResp(BatchImportAddTitleDocxReq e) {
        //仅保留数字
        String index = splitTitleStemName(e.getTitleStemName());
        //仅保留题干，剔除其中数字
        e.setTitleStemName(e.getTitleStemName().replaceAll("题干+[(（]\\d+[)）][:：]", ""));

        ImportAddTitleResp importAddTitleResp = CopierCopyUtils.convertTo(e, ImportAddTitleResp.class);
        Map<String, String> titleTypeMap = new HashMap<>();
        titleTypeMap.put("单选题", TitleConstant.TITLE_TYPE_SINGLE_CHOICE);
        titleTypeMap.put("多选题", TitleConstant.TITLE_TYPE_MORE_CHOICE);
        titleTypeMap.put("判断题", TitleConstant.TITLE_TYPE_ESTIMATE);
        titleTypeMap.put("填空题", TitleConstant.TITLE_TYPE_FILL);
        titleTypeMap.put("问答题", TitleConstant.TITLE_TYPE_QUESTION_AND_ANSWER);
        titleTypeMap.put("投票题", TitleConstant.TITLE_TYPE_VOTE);
        titleTypeMap.put("问题", TitleConstant.TITLE_TYPE_QUESTION);
        String titleType = titleTypeMap.get(e.getTitleTypeName());
        if (titleType == null) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "title.blank.no.title.type",index);
        }
        importAddTitleResp.setTitleType(titleType);
        if (TitleConstant.TITLE_TYPE_FILL.equals(titleType)){
            //常规填空题
            importAddTitleResp.setFillTitleType(TitleConstant.TITLE_BLANK_FILL_TYPE_ORDINARY);
            //答案顺序
            importAddTitleResp.setAnswerIsFixation(e.getAnswerIsFixation()!=null&&"不固定".equals(e.getAnswerIsFixation())?
                    CommonConstant.NO:CommonConstant.YES);
        }
        List<String> errorInfo = validateTitleByType(importAddTitleResp, titleType);
        importAddTitleResp.setErrorInfo(CollectionUtils.isNotEmpty(errorInfo) ? errorInfo : Collections.emptyList());
        return importAddTitleResp;
    }

    private String splitTitleStemName(String titleStemName) {
        Pattern pattern = Pattern.compile("题干+[(（]\\d+[)）][:：]"); // 正则表达式匹配数字
        Matcher matcher = pattern.matcher(titleStemName);
        while (matcher.find()) {
            return matcher.group().replaceAll("题干","");
        }
        return null;
    }

    private List<String> validateTitleByType(ImportAddTitleResp importAddTitleResp, String titleType) {
        switch (titleType) {
            case TitleConstant.TITLE_TYPE_SINGLE_CHOICE:
            case TitleConstant.TITLE_TYPE_MORE_CHOICE:
                return validateTitleChoice(importAddTitleResp);     //单选题、多选题
            case TitleConstant.TITLE_TYPE_ESTIMATE:
                return validateTitleEstimate(importAddTitleResp);   //判断题
            case TitleConstant.TITLE_TYPE_FILL:
                return validateTitleFill(importAddTitleResp);       //填空题
            case TitleConstant.TITLE_TYPE_QUESTION_AND_ANSWER:
                return validateTitleAnswer(importAddTitleResp);     //问答题
            case TitleConstant.TITLE_TYPE_VOTE:
                return validateTitleVote(importAddTitleResp);     //投票题
            case TitleConstant.TITLE_TYPE_QUESTION:
                return validateTitleQuestion(importAddTitleResp);     //问题
            default:
                return Collections.emptyList();
        }
    }

    private List<String> validateTitleQuestion(ImportAddTitleResp req) {
        List<String> errorList = new ArrayList<>();
        // 校验题干不能为空
        checkAndAddError(StringUtils.isBlank(req.getTitleStemName()), "title.blank.no.title.stem.name", errorList);
        // 校验归属分组不能为空
        checkAndAddError(StringUtils.isBlank(req.getBelongGroupName()), "title.blank.no.title.belong.group", errorList);
        //归属分组
        if (StringUtils.isNotBlank(req.getBelongGroupName())) {
            checkBelongGroup(req.getBelongGroupName(), errorList, req);
        }
        return errorList;
    }

    private List<String> validateTitleVote(ImportAddTitleResp req) {
        List<String> errorList = new ArrayList<>();
        // 校验题干不能为空
        checkAndAddError(StringUtils.isBlank(req.getTitleStemName()), "title.blank.no.title.stem.name", errorList);
        //校验选项不能为空
        checkAndAddError(CollectionUtils.isEmpty(req.getOptions()), "title.blank.no.title.option", errorList);
        // 校验归属分组不能为空
        checkAndAddError(StringUtils.isBlank(req.getBelongGroupName()), "title.blank.no.title.belong.group", errorList);
        if (CollectionUtils.isNotEmpty(req.getOptions())){
            if(req.getOptions().size()<2){
                errorList.add(commonMessageResolver.message("title.blank.option.at.least.two"));
            }
            List<String> options = new ArrayList<>();
            for (int i = 0; i < req.getOptions().size(); i++) {
                char expectedChar = (char) ('A' + i);
                char currentChar = req.getOptions().get(i).getOption().toUpperCase().trim().charAt(0);
                if (currentChar < 'A' || currentChar > 'Z') {
                    errorList.add(commonMessageResolver.message("title.invalid.character.in.option"));
                } else if (currentChar != expectedChar) {
                    errorList.add(commonMessageResolver.message("title.blank.option.on.order"));
                }
                options.add(String.valueOf(currentChar));
                req.getOptions().get(i).setOptionSort(i+1);
            }
        }
        //归属分组
        if (StringUtils.isNotBlank(req.getBelongGroupName())) {
            checkBelongGroup(req.getBelongGroupName(), errorList, req);
        }
        return errorList;
    }

    private List<String> validateTitleAnswer(ImportAddTitleResp req) {
        List<String> errorList = new ArrayList<>();
        // 校验题干不能为空
        checkAndAddError(StringUtils.isBlank(req.getTitleStemName()), "title.blank.no.title.stem.name", errorList);
        // 校验答案不能为空
        checkAndAddError(CollectionUtils.isEmpty(req.getAnswers()), "title.blank.no.title.answer", errorList);
        // 核心关键词允许为空
        //checkAndAddError(StringUtils.isBlank(req.getKernelKeyword()), "title.blank.no.title.kernel.keyword", errorList);
        // 校验归属分组不能为空
        checkAndAddError(StringUtils.isBlank(req.getBelongGroupName()), "title.blank.no.title.belong.group", errorList);
        //归属分组
        if (StringUtils.isNotBlank(req.getBelongGroupName())) {
            checkBelongGroup(req.getBelongGroupName(), errorList, req);
        }
        return errorList;

    }

    private List<String> validateTitleFill(ImportAddTitleResp req) {
        List<String> errorList = new ArrayList<>();
        // 校验题干不能为空
        checkAndAddError(StringUtils.isBlank(req.getTitleStemName()), "title.blank.no.title.stem.name", errorList);
        // 校验答案不能为空
        checkAndAddError(CollectionUtils.isEmpty(req.getAnswers()), "title.blank.no.title.answer", errorList);
        // 校验归属分组不能为空
        checkAndAddError(StringUtils.isBlank(req.getBelongGroupName()), "title.blank.no.title.belong.group", errorList);
        if (TitleConstant.TITLE_BLANK_FILL_TYPE_EXCHANGE.equals(req.getFillTitleType())){
            if (req.getAnswers().size()!=GlobalConstant.Number.TWO_INT){
                errorList.add(commonMessageResolver.message("title.both.exchange.content.must.be.filled.in"));
            }
        }else {
            if (!ObjectUtils.isEmpty(req.getTitleStemName())){
                int count = req.getTitleStemName().replaceAll("[^(（]", "").length();
                List<String> answerList = Arrays.asList(req.getAnswers().get(0).split("、"));
                if (count!=answerList.size()){
                    errorList.add(commonMessageResolver.message("title.blank.answer.num.and.stem.name.no.fit"));
                }
            }
        }
        //归属分组
        if (StringUtils.isNotBlank(req.getBelongGroupName())) {
            checkBelongGroup(req.getBelongGroupName(), errorList, req);
        }
        return errorList;
    }

    private List<String> validateTitleEstimate(ImportAddTitleResp req) {
        List<String> errorList = new ArrayList<>();
        // 校验题干不能为空
        checkAndAddError(StringUtils.isBlank(req.getTitleStemName()), "title.blank.no.title.stem.name", errorList);
        // 校验答案不能为空
        checkAndAddError(CollectionUtils.isEmpty(req.getAnswers()), "title.blank.no.title.answer", errorList);
        // 校验归属分组不能为空
        checkAndAddError(StringUtils.isBlank(req.getBelongGroupName()), "title.blank.no.title.belong.group", errorList);
        if (CollectionUtils.isNotEmpty(req.getAnswers())) {
            if (!Arrays.asList("错误", "正确", "对", "错").contains(req.getAnswers().get(0))) {
                errorList.add(commonMessageResolver.message("title.invalid.character.in.option"));
            }
        }
        //归属分组
        if (StringUtils.isNotBlank(req.getBelongGroupName())) {
            checkBelongGroup(req.getBelongGroupName(), errorList, req);
        }
        return errorList;
    }

    private List<BatchImportAddTitleDocxReq> getDocxData(String content) {
        List<BatchImportAddTitleDocxReq> data = new ArrayList<>();
        List<String> resultList = extractAllTitle(content);
        if (CollectionUtils.isNotEmpty(resultList)) {
            for (String str : resultList) {
                BatchImportAddTitleDocxReq batchImportAddTitleDocxReq = new BatchImportAddTitleDocxReq();
                batchImportAddTitleDocxReq.setTitleTypeName(extractType(str));
                batchImportAddTitleDocxReq.setBelongGroupName(extractBelongGroup(str));
                batchImportAddTitleDocxReq.setTitleStemName(extractTitleStemName(str));
                batchImportAddTitleDocxReq.setAnalysis(extractAnalysis(str));
                batchImportAddTitleDocxReq.setKernelKeyword(extractKeywords(str));
                batchImportAddTitleDocxReq.setOptions(extractOptions(str));
                batchImportAddTitleDocxReq.setAnswers(extractAnswer(str, batchImportAddTitleDocxReq));
                batchImportAddTitleDocxReq.setAnswerIsFixation(extractIsFixation(str));
                String scoreStandard = extractScoreStandard(str);
                if (scoreStandard!=null&& !scoreStandard.isEmpty()){
                    batchImportAddTitleDocxReq.setScoreStandard(Integer.valueOf(scoreStandard));
                }
                data.add(batchImportAddTitleDocxReq);
            }
        }
        return data;
    }

    private String extractBelongGroup(String input) {
        Pattern pattern = Pattern.compile("\n归属分组[:：](.*?)(?=\n答案[:：]|\n题型[:：]|\n解析[:：]|\n选项[:：]|\n答案顺序[:：]|\n得分标准[:：]|\n核心关键词[:：]|$)",Pattern.DOTALL);
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            //去除所有换行符
            return matcher.group(1).trim().replaceAll("\n+", "");
        }
        return null;
    }

    private static List<String> extractAllTitle(String input) {
        //注：在整个文档前面加上换行符，使文档更方便处理
        input = "\n" + input;
        List<String> matches = new ArrayList<>();
        // 修改正则表达式以匹配题干内容
        Pattern pattern = Pattern.compile("\n题干+[(（]\\d+[)）][:：](.+?)(?=\n题干+[(（]\\d+[)）][:：]|$)", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(input);
        while (matcher.find()) {
            //将多个换行符仅留一个，防止因多个换行符引起文档混乱不易识别
            matches.add(matcher.group().replaceAll("\n+", "\n").trim());
        }
        return matches;
    }

    private static String extractTitleStemName(String input) {
        Pattern pattern = Pattern.compile("题干+[(（]\\d+[)）]+[:：](.+?)(?=\n题型[:：]|\n归属分组[:：]|\n答案[:：]|\n答案顺序[:：]|\n选项[:：]|\n解析[:：]|\n得分标准[:：]|\n核心关键词[:：]|$)",Pattern.DOTALL);
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            //去除所有换行符
            return matcher.group(0).trim().replaceAll("\n+", "");
        }
        return null;
    }
    private static String extractType(String input) {
        // 修改正则表达式以匹配2-3个字符且以'题'结尾的题型
        //Pattern pattern = Pattern.compile("\n题型[:：]\\s*(.{3})");
        Pattern pattern = Pattern.compile("\n题型[:：]\\s*(.{1,2}题)");
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }
    private static String extractIsFixation(String input) {
        // 修改正则表达式以去掉题型后的空格和换行符
        Pattern pattern = Pattern.compile("\n答案顺序[:：]\\s*(.+)");
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }
    private static String extractScoreStandard(String input) {
        Pattern pattern = Pattern.compile("\n得分标准[:：](.*?)(?=\n答案[:：]|\n题型[:：]|\n选项[:：]|\n答案顺序[:：]|\n核心关键词[:：]|\n解析[:：]|$)",Pattern.DOTALL);
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            String scoreStandard = matcher.group(1).trim();
            // 校验是否是正整数
            if (scoreStandard.matches("\\d+") && Integer.parseInt(scoreStandard) >= 0 && Integer.parseInt(scoreStandard)<=100) {
                return scoreStandard;
            }
        }
        return null;
    }
    private static List<String> extractAnswer(String input, BatchImportAddTitleDocxReq batchImportAddTitleDocxReq) {
        Pattern pattern = Pattern.compile("\n答案[:：](.*?)(?=\n选项[:：]|\n题型[:：]|\n归属分组[:：]|\n解析[:：]|\n答案顺序[:：]|\n得分标准[:：]|\n核心关键词[:：]|$)",Pattern.DOTALL);
        Matcher matcher = pattern.matcher(input);
        List<String> answerList = new ArrayList<>();

        while (matcher.find()) {
            String answerStr = matcher.group(1).trim();
            // 含公式图片时保留HTML标签中的空格，否则按原逻辑去除空格和换行符
            if (answerStr.contains("<img")) {
                answerStr = answerStr.replaceAll("[\\r\\n]+", "");
            } else {
                answerStr = answerStr.replaceAll("[\\s\\n]+", "");
            }
            answerList.add(answerStr);
        }
        return answerList;
    }

    private static List<AddOptionsInfo> extractOptions(String input) {
        List<AddOptionsInfo> optionsList = new ArrayList<>();
        Pattern pattern = Pattern.compile("\n选项[:：](.*?)(?=\n答案[:：]|\n题型[:：]|\n归属分组[:：]|\n解析[:：]|\n答案顺序[:：]|\n得分标准[:：]|\n核心关键词[:：]|$)", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            String group = matcher.group();
            Pattern patternOption = Pattern.compile("\n[A-Z][.、](.*?)(?=\n[A-Z][.、]|\n[a-z][.、]|$)|\n[a-z][.、](.*?)(?=\n[A-Z][.、]|\n[a-z][.、]|$)");
            Matcher matcherOption = patternOption.matcher(group);
            while (matcherOption.find()) {
                String option = matcherOption.group().trim();
                if (!option.isEmpty()) {
                    AddOptionsInfo addOptionsInfo = new AddOptionsInfo();
                    addOptionsInfo.setOption(option);
                    optionsList.add(addOptionsInfo);
                }
            }
        }
        return optionsList;
    }


    private static String extractAnalysis(String input) {
        Pattern pattern = Pattern.compile("\n解析[:：](.*?)(?=\n答案[:：]|\n题型[:：]|\n归属分组[:：]|\n选项[:：]|\n答案顺序[:：]|\n得分标准[:：]|\n核心关键词[:：]|$)",Pattern.DOTALL);
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            //去除所有换行符
            return matcher.group(1).trim().replaceAll("\n+", "");
        }
        return null;
    }

    private static String extractKeywords(String input) {
        Pattern pattern = Pattern.compile("\n核心关键词[:：](.*?)(?=\n答案[:：]|\n题型[:：]|\n归属分组[:：]|\n选项[:：]|\n答案顺序[:：]|\n得分标准[:：]|\n解析[:：]|$)",Pattern.DOTALL);
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    public void downloadTitleTemplateUrl(String url, HttpServletResponse response) {
        try (InputStream inputStream = new URL(url).openStream()) {
            response.setContentType("application/vnd.ms-excel;charset=UTF-8");
            response.setCharacterEncoding(GlobalConstant.Sys.UTF8);
            String fileName = URLEncoder.encode("下载答题模板地址".concat(".xlsx"), GlobalConstant.Sys.UTF8);
            response.setHeader("Content-disposition", "attachment;filename=" + fileName);
            FileUtil.write(inputStream, response.getOutputStream());
        } catch (IOException e) {
            log.error("下载答题模板地址失败：{}" ,e.getMessage());
        }
    }
    /**
     * @description: 解析Excel里面内容
     * @param file
     * @return List<ExcelData>
     * @author tdd
     * @date 2025/4/17 13:58
     **/
    public List<ExcelData> analysisExcel(MultipartFile file) throws IOException {
        List<ExcelData> resp = new ArrayList<>();

        try (InputStream fis = file.getInputStream(); XSSFWorkbook workbook = new XSSFWorkbook(fis)) {
            XSSFSheet sheet = workbook.getSheetAt(0);

            // 获取合并单元格的区域
            List<CellRangeAddress> mergedRegions = sheet.getMergedRegions();

            // 解析每一行
            for (Row row : sheet) {
                ExcelData excelData = new ExcelData();
                List<ExcelCell> rowCells = new ArrayList<>();

                for (Cell cell : row) {
                    ExcelCell excelCell = createExcelCell(cell,sheet,mergedRegions,row);
                    rowCells.add(excelCell);
                }
                excelData.setRow(row.getRowNum());
                excelData.setExcelCellList(rowCells);
                resp.add(excelData);
            }
        }

        return resp;
    }
    private ExcelCell createExcelCell(Cell cell,XSSFSheet sheet,List<CellRangeAddress> mergedRegions,Row row) {
        ExcelCell excelCell = new ExcelCell();
        excelCell.setContent(cell.toString());
        excelCell.setCell(getCellPosition(cell));
        excelCell.setFontName(getFontName(cell));
        excelCell.setFontSize(getFontSize(cell));
        excelCell.setFontFillColor(getCellBackgroundColor(cell));
        excelCell.setFontColor(getCellFontColor(cell));
        excelCell.setFontInfoList(getCellFontDetails(cell));
        excelCell.setCellType(String.valueOf(cell.getCellType()));
        excelCell.setDropdownValues(getDropdownValues(sheet,cell));
        excelCell.setBorderInfoList(getCellBorders(cell));
        excelCell.setRowHeight((double) row.getHeightInPoints());
        excelCell.setColumnWidth((double) (sheet.getColumnWidth(cell.getColumnIndex()) / 256f));
        excelCell.setIsMerged(CommonConstant.NO);//默认否
        if (cell.getCellComment() != null) {//批注
            excelCell.setComment(cell.getCellComment().getString().getString());
        }
        // 检查单元格是否在合并区域内
        for (CellRangeAddress range : mergedRegions) {
            if (range.isInRange(row.getRowNum(), cell.getColumnIndex())){
                // 获取合并的单元格的值
                Cell mergedCell = sheet.getRow(range.getFirstRow()).getCell(range.getFirstColumn());
                excelCell.setIsMerged(CommonConstant.YES); // 标记为合并单元格
                excelCell.setMergedValue(mergedCell.toString()); // 设置合并单元格的值
                // 获取合并单元格的位置
                String mergedCellPosition = String.format("从 [%s%d] 到 [%s%d]",
                        getColumnLetter(range.getFirstColumn()), range.getFirstRow() + 1,
                        getColumnLetter(range.getLastColumn()), range.getLastRow() + 1);
                excelCell.setMergedSite(mergedCellPosition);
            }
            break;
        }
        return excelCell;
    }
    //获取边框信息
    private static List<BorderInfo> getCellBorders(Cell cell) {
        List<BorderInfo> borderInfoList = new ArrayList<>();
        if (cell == null) return borderInfoList;

        CellStyle style = cell.getCellStyle();
        String[] borderPositions = {"top", "bottom", "left", "right"};
        String[] borderNames = {"上边框", "下边框", "左边框", "右边框"};
        BorderStyle[] borderStyles = {
                style.getBorderTopEnum(),
                style.getBorderBottomEnum(),
                style.getBorderLeftEnum(),
                style.getBorderRightEnum()
        };

        for (int i = 0; i < borderPositions.length; i++) {
            if (borderStyles[i] != BorderStyle.NONE) {
                BorderInfo borderInfo = new BorderInfo();
                borderInfo.setBorderSite(borderNames[i]);
                borderInfo.setBorderColor(getBorderColor(style, borderPositions[i]));
                borderInfo.setBorderStyle(String.valueOf(borderStyles[i]));
                borderInfoList.add(borderInfo);
            }
        }

        return borderInfoList;
    }
    private static String getBorderColor(CellStyle style, String position) {
        // 确保 style 是 XSSFCellStyle
        if (!(style instanceof XSSFCellStyle)) {
            return "黑色"; // 处理非XSSF样式，默认黑色
        }

        XSSFCellStyle xssfStyle = (XSSFCellStyle) style;
        XSSFColor color = null;
        switch (position) {
            case "top":
                color = xssfStyle.getTopBorderXSSFColor(); // 获取上边框颜色
                break;
            case "bottom":
                color = xssfStyle.getBottomBorderXSSFColor(); // 获取下边框颜色
                break;
            case "left":
                color = xssfStyle.getLeftBorderXSSFColor(); // 获取左边框颜色
                break;
            case "right":
                color = xssfStyle.getRightBorderXSSFColor(); // 获取右边框颜色
                break;
        }
        // 检查color是否为null并且颜色是否有效
        if (color != null && color.getARGBHex() != null) {
            String argbHex = color.getARGBHex();
            // 返回颜色的十六进制字符串，去掉前两个字符（透明度）
            return "#" + argbHex.substring(2);
        }

        return "黑色";
    }

    // 将列索引转换为Excel列字母（如 0 -> A, 1 -> B, 26 -> AA）
    private static String getColumnLetter(int columnIndex) {
        StringBuilder columnName = new StringBuilder();
        while (columnIndex >= 0) {
            columnName.insert(0, (char) ('A' + columnIndex % 26));
            columnIndex = (columnIndex / 26) - 1;
        }
        return columnName.toString();
    }

    private static String getCellBackgroundColor(Cell cell) {
        CellStyle style = cell.getCellStyle();
        // 获取底色
        Color color = style.getFillForegroundColorColor();

        // 如果color为null，可能是因为使用了索引颜色
        if (color == null) {
            short colorIndex = style.getFillForegroundColor();
            return String.valueOf(colorIndex);
        }

        // 判断颜色类型
        if (color instanceof XSSFColor) {
            byte[] rgba = ((XSSFColor) color).getRGB();
            return String.format("#%02X%02X%02X", rgba[0] & 0xFF, rgba[1] & 0xFF, rgba[2] & 0xFF);
        }
        return "#FFFFFF";//默认白色
    }


    //获取单元格位置
    private static String getCellPosition(Cell cell) {
        int rowIndex = cell.getRowIndex();
        int columnIndex = cell.getColumnIndex();

        // 将列索引转换为字母格式
        String columnLetter = CellReference.convertNumToColString(columnIndex);

        return columnLetter + (rowIndex + 1);
    }

    // 获取字体名称
    private static String getFontName(Cell cell) {
        if (cell == null) {
            return null;
        }

        // 获取单元格的样式
        CellStyle cellStyle = cell.getCellStyle();
        // 获取字体索引
        int fontIndex = cellStyle.getFontIndex();

        // 获取字体
        Font font = cell.getSheet().getWorkbook().getFontAt((short) fontIndex);

        return font.getFontName();
    }

    // 获取字体大小
    private static String getFontSize(Cell cell) {
        CellStyle style = cell.getCellStyle();
        Font font = cell.getSheet().getWorkbook().getFontAt(style.getFontIndex());
        return String.valueOf(font.getFontHeightInPoints());
    }
    private static String getCellFontColor(Cell cell) {
        CellStyle style = cell.getCellStyle();
        Font font = cell.getSheet().getWorkbook().getFontAt(style.getFontIndex());
        // 判断颜色类型（针对 .xlsx 格式）
        if (cell.getSheet() instanceof XSSFSheet) {
            // 使用 XSSFFont 获取字体颜色
            XSSFFont xssfFont = (XSSFFont) font;
            XSSFColor fontColor = xssfFont.getXSSFColor();
            if (fontColor != null) {
                byte[] rgba = fontColor.getRGB();
                if (rgba != null) {
                    return String.format("#%02X%02X%02X", rgba[0] & 0xFF, rgba[1] & 0xFF, rgba[2] & 0xFF);
                }
            }
        }

        // 如果是 HSSF 格式的文件（.xls），则通过 colorIndex 获取相应颜色
        if (cell.getSheet() instanceof HSSFSheet) {
            // 获取字体颜色的 colorIndex
            short colorIndex = font.getColor();
            if (colorIndex == 0) {
                return "#000000"; // 默认黑色
            }
            HSSFWorkbook workbook = (HSSFWorkbook) cell.getSheet().getWorkbook();
            HSSFPalette palette = workbook.getCustomPalette();
            HSSFColor color = palette.getColor(colorIndex);
            if (color != null) {
                return String.format("#%02X%02X%02X", color.getTriplet()[0], color.getTriplet()[1], color.getTriplet()[2]);
            }
        }
        // 默认返回黑色
        return "#000000";
    }

    // 校验单元格是否有下拉框并获取下拉框数据
    private static List<String> getDropdownValues(XSSFSheet sheet, Cell cell) {
        List<String> dropdownValues = new ArrayList<>();
        int rowIndex = cell.getRowIndex();
        int columnIndex = cell.getColumnIndex();

        // 遍历数据有效性
        for (int i = 0; i < sheet.getDataValidations().size(); i++) {
            DataValidation validation = sheet.getDataValidations().get(i);
            CellRangeAddressList regions = validation.getRegions();

            for (CellRangeAddress range : regions.getCellRangeAddresses()) {
                // 检查当前单元格是否在有效性范围内
                if (range.isInRange(rowIndex, columnIndex)) {
                    DataValidationConstraint constraint = validation.getValidationConstraint();
                    if (constraint.getValidationType() == DataValidationConstraint.ValidationType.LIST) {
                        String list = constraint.getFormula1();
                        String[] values = list.split(",");
                        dropdownValues.addAll(Arrays.asList(values));
                    }
                }
            }
        }
        return dropdownValues;
    }
    public static List<FontDtl> getCellFontDetails(Cell cell) {
        List<FontDtl> charAttributesList = new ArrayList<>();
        // 判断是否为 XSSF 格式（.xlsx）
        if (cell.getSheet() instanceof XSSFSheet) {
            XSSFSheet sheet = (XSSFSheet) cell.getSheet();
            RichTextString richText = cell.getRichStringCellValue();

            for (int i = 0; i < richText.length(); i++) {
                FontDtl dtl = new FontDtl();
                String character = richText.toString().substring(i, i + 1);
                XSSFFont font = sheet.getWorkbook().getFontAt((short) i);
                XSSFColor fontColor = font.getXSSFColor();
                String color = (fontColor != null) ? String.format("#%02X%02X%02X", fontColor.getRGB()[0] & 0xFF, fontColor.getRGB()[1] & 0xFF, fontColor.getRGB()[2] & 0xFF) : "#000000";
                dtl.setFontSize(String.valueOf(font.getFontHeightInPoints()));
                dtl.setFontColor(color);
                dtl.setFontName(font.getFontName());
                dtl.setFont(character);
                dtl.setIndex(i);
                // 获取加粗、倾斜、下划线的状态
                dtl.setIsBold(font.getBold()?CommonConstant.YES:CommonConstant.NO);
                dtl.setIsItalic(font.getItalic()?CommonConstant.YES:CommonConstant.NO);
                dtl.setIsUnderline(font.getUnderline() != -1?CommonConstant.YES:CommonConstant.NO);
                charAttributesList.add(dtl);
            }
        }

        // 如果是 HSSF 格式的文件（.xls）
        else if (cell.getSheet() instanceof HSSFSheet) {
            HSSFSheet sheet = (HSSFSheet) cell.getSheet();
            RichTextString richText = cell.getRichStringCellValue();

            for (int i = 0; i < richText.length(); i++) {
                FontDtl dtl = new FontDtl();
                String character = richText.toString().substring(i, i + 1);
                HSSFFont font = sheet.getWorkbook().getFontAt((short) i);
                short colorIndex = font.getColor();
                String color = "#000000"; // 默认黑色

                if (colorIndex != 0) {
                    HSSFPalette palette = sheet.getWorkbook().getCustomPalette();
                    HSSFColor colorObj = palette.getColor(colorIndex);
                    if (colorObj != null) {
                        color = String.format("#%02X%02X%02X", colorObj.getTriplet()[0], colorObj.getTriplet()[1], colorObj.getTriplet()[2]);
                    }
                }
                dtl.setFontSize(String.valueOf(font.getFontHeightInPoints()));
                dtl.setFontColor(color);
                dtl.setFontName(font.getFontName());
                dtl.setFont(character);
                dtl.setIndex(i);
                // 获取加粗、倾斜、下划线的状态
                dtl.setIsBold(font.getBold()?CommonConstant.YES:CommonConstant.NO);
                dtl.setIsItalic(font.getItalic()?CommonConstant.YES:CommonConstant.NO);
                dtl.setIsUnderline(font.getUnderline() != -1?CommonConstant.YES:CommonConstant.NO);
                charAttributesList.add(dtl);
            }
        }

        return charAttributesList;
    }
    public void downloadTemplateExchangeFillUrl(BaseRequest req, HttpServletResponse response) {
        try (InputStream inputStream = new URL(properties.getDownloadTemplateExchangeFillUrl()).openStream()) {
            response.setContentType("application/vnd.ms-excel;charset=UTF-8");
            response.setCharacterEncoding(GlobalConstant.Sys.UTF8);
            String fileName = URLEncoder.encode("批量导入交换填空题模板地址".concat(".xlsx"), GlobalConstant.Sys.UTF8);
            response.setHeader("Content-disposition", "attachment;filename=" + fileName);
            FileUtil.write(inputStream, response.getOutputStream());
        } catch (IOException e) {
            log.error("下载批量导入交换填空题模板地址失败：{}" ,e.getMessage());
        }
    }
    public BatchImportAddTitleResp batchImportExchangeTitle(List<BatchImportExchangeTitleReq> data) {
        BatchImportAddTitleResp resp = new BatchImportAddTitleResp();
        if (CollectionUtils.isEmpty(data)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "title.blank.no.data");
        }
        AtomicInteger atomicInteger = new AtomicInteger(1);
        resp.setImportAddTitleRespList(data.stream().map(e -> {
            int index = atomicInteger.getAndIncrement();
            ImportAddTitleResp importAddTitleResp = new ImportAddTitleResp();
            if (!"填空题".equals(e.getTitleType())) {
                throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "title.blank.no.title.type",index);
            }
            importAddTitleResp.setTitleTypeName("填空题");
            importAddTitleResp.setTitleType(TitleConstant.TITLE_TYPE_FILL);
            importAddTitleResp.setFillTitleType(TitleConstant.TITLE_BLANK_FILL_TYPE_EXCHANGE);
            importAddTitleResp.setBelongGroupName(e.getBelongGroup());
            //获取题干
            String titleStemName = getTitleStemName(e);
            importAddTitleResp.setTitleStemName(titleStemName);
            if (e.getScoreStandard()!=null){
                importAddTitleResp.setScoreStandard(Integer.valueOf(e.getScoreStandard()));
            }
            //获取答案
            List<String> answerList = getAnswerList(e);
            importAddTitleResp.setAnswers(answerList);
            importAddTitleResp.setAnalysis(e.getAnalysis());
            List<String> errorInfo = validateTitleByType(importAddTitleResp, TitleConstant.TITLE_TYPE_FILL);
            importAddTitleResp.setErrorInfo(CollectionUtils.isNotEmpty(errorInfo)?errorInfo:Collections.emptyList());
            return importAddTitleResp;
        }).collect(Collectors.toList()));
        resp.setTitleNum(data.size());
        int totalErrorInfoCount = resp.getImportAddTitleRespList().stream()
                .mapToInt(importAddTitleRespList -> importAddTitleRespList.getErrorInfo().size())
                .sum();
        resp.setErrorNum(totalErrorInfoCount);
        return resp;
    }

    private List<String> getAnswerList(BatchImportExchangeTitleReq e) {
        List<String> answerList  = new ArrayList<>();
        if (e.getContentOne() != null && !e.getContentOne().isEmpty()){
            answerList.add(e.getContentOne());
        }
        if (e.getContentTwo() != null && !e.getContentTwo().isEmpty()){
            answerList.add(e.getContentTwo());
        }
        return answerList;
    }

    private String getTitleStemName(BatchImportExchangeTitleReq e) {
        String titleStemName = null;
        if (e.getContentOne()!=null||e.getContentTwo()!=null){
            String prefix = e.getPrefix();
            String suffix = e.getSuffix();
            titleStemName = "{0}";

            if (prefix != null && !prefix.isEmpty()) {
                titleStemName = prefix + titleStemName;
            }
            if (suffix != null && !suffix.isEmpty()) {
                titleStemName = titleStemName + suffix;
            }
        }
        return titleStemName;
    }

    public void copyTitleTags(String targetVersionsCode,String newTargetVersionsCode, Long userId, String targetCode) {
        List<TitleTagDO> list = titleTagMapper.lambdaQuery().eq(TitleTagDO::getVersionsCode, targetVersionsCode).list();
        if (CollectionUtils.isNotEmpty(list)){
            List<TitleTagDO> tagDOS = list.stream().map(e -> {
                TitleTagDO titleTagDO = new TitleTagDO();
                titleTagDO.setTag(e.getTag());
                titleTagDO.setCreateBy(userId);
                titleTagDO.setCreateTime(LocalDateTime.now());
                titleTagDO.setVersionsCode(newTargetVersionsCode);
                titleTagDO.setTitleCode(targetCode);
                titleTagDO.setCode(CodeGenerator.TITLE_BANK_TITLE_TAG_CODE.getCode());
                return titleTagDO;
            }).collect(Collectors.toList());
            titleTagMapper.insertBatchSomeColumn(tagDOS);
        }
    }

    public Boolean batchUpdateTitleBelongGroup(BatchUpdateTitleBelongGroupReq req,Long userId) {
        if (CollectionUtils.isEmpty(req.getTitleCodes())){
            return false;
        }
        List<String> versionsCodeList = titleMapper.lambdaQuery()
                .select(TitleDO::getTitleVersionsCode)
                .in(TitleDO::getCode, req.getTitleCodes())
                .list()
                .stream()
                .filter(e -> e.getTitleVersionsCode() != null && !e.getTitleVersionsCode().isEmpty())
                .map(TitleDO::getTitleVersionsCode)
                .collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(versionsCodeList)){
            titleVersionsMapper.lambdaUpdate()
                    .set(TitleVersionsDO::getUpdateBy,userId)
                    .set(TitleVersionsDO::getBelongGroup, req.getBelongGroup())
                    .in(TitleVersionsDO::getCode, versionsCodeList)
                    .update();
        }
        return titleMapper.lambdaUpdate()
                .set(TitleDO::getUpdateBy,userId)
                .set(TitleDO::getBelongGroup, req.getBelongGroup())
                .in(TitleDO::getCode, req.getTitleCodes())
                .update();
    }

    private void addHeaderRow(List<List<String>> data) {
        List<String> header = Arrays.asList(
                "创建时间", "创建人", "最近修改时间", "最近修改人",
                "归属分组", "题目编码", "题型", "题干", "答案",
                "选项A", "选项B", "选项C", "选项D", "选项E",
                "选项F", "选项G", "选项H", "选项I", "选项J"
        );
        data.add(new ArrayList<>(header));
    }
    public List<List<String>> exportTitlePage(TitlePageReq req) {
        log.info("导出题目列表，请求参数：{}", JSON.toJSONString(req));

        req.setPageNum(1L);
        req.setPageSize(Long.MAX_VALUE);
        IPage<TitlePageResp> pageResult = titlePage(req);

        if (CollectionUtils.isEmpty(pageResult.getRecords())) {
            return Collections.emptyList();
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<List<String>> data = new ArrayList<>();
        addHeaderRow(data);
        //仅支持导出 单选、多选、判断、填空、投票
        List<String> titleTypeList = Arrays.asList(TitleConstant.TITLE_TYPE_SINGLE_CHOICE,
                TitleConstant.TITLE_TYPE_MORE_CHOICE,
                TitleConstant.TITLE_TYPE_ESTIMATE,
                TitleConstant.TITLE_TYPE_VOTE);
        pageResult.getRecords().stream()
                .filter(f->titleTypeList.contains(f.getTitleType()))
                .forEach(resp -> {
            List<String> rowData = buildDataRow(resp, formatter);
            data.add(rowData);
        });

        return data;
    }

    private List<String> buildDataRow(TitlePageResp resp, DateTimeFormatter formatter) {
        List<String> rowData = new ArrayList<>();

        rowData.add(formatDateTime(resp.getGmtCreate(), formatter));
        rowData.add(Optional.ofNullable(resp.getCreateBy()).orElse(""));
        rowData.add(formatDateTime(resp.getGmtModified(), formatter));
        rowData.add(Optional.ofNullable(resp.getUpdateBy()).orElse(""));
        rowData.add(Optional.ofNullable(systemCacheService.getDictNameByCode(resp.getBelongGroup())).orElse(""));
        rowData.add(Optional.ofNullable(resp.getTitleCode()).orElse(""));
        rowData.add(Optional.ofNullable(systemCacheService.getDictNameByCode(resp.getTitleType())).orElse(""));
        rowData.add(Optional.ofNullable(resp.getTitleStemInfo().getName()).orElse(""));
        //处理答案
        rowData.add(extractAnswer(resp.getTitleOptionInfos()));
        //处理选项
        addOptions(rowData, resp.getTitleOptionInfos());

        return rowData;
    }

    private String formatDateTime(LocalDateTime dateTime, DateTimeFormatter formatter) {
        return dateTime != null ? dateTime.format(formatter) : "";
    }

    private String extractAnswer(List<TitleOptionInfo> options) {
        if (CollectionUtils.isEmpty(options)) {
            return "";
        }

        List<String> answerList = options.stream()
                .filter(o -> CommonConstant.YES.equals(o.getIsAnswer()) && o.getSort() != null)
                .map(o -> String.valueOf((char) ('A' + o.getSort() - 1)))
                .collect(Collectors.toList());

        return CollectionUtils.isNotEmpty(answerList) ? String.join(",", answerList) : "";
    }

    private void addOptions(List<String> rowData, List<TitleOptionInfo> options) {
        if (CollectionUtils.isEmpty(options)) {
            return;
        }
        options.forEach(o -> rowData.add(o.getOptionName()));
    }

    public Boolean batchSynchronousUpdateTitleToSurveyVote(BatchSynchronousUpdateTitleReq req,Long userId) {
        TitleVersionsDO titleVersionsDO = titleVersionsMapper.lambdaQuery()
                .eq(TitleVersionsDO::getTitleCode, req.getTitleCode())
                .orderByDesc(TitleVersionsDO::getCreateTime)
                .last("limit 1")
                .one();
        if (ObjectUtils.isEmpty(titleVersionsDO)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "试题不存在");
        }
        //  查询每张调研问卷的参数
        List<SurveyVoteDO> surveyVoteDOS = surveyVoteMapper.lambdaQuery()
                .in(SurveyVoteDO::getCode, req.getPaperOrVoteCodes())
                .list();
        if (CollectionUtils.isEmpty(surveyVoteDOS)) {
            return Boolean.FALSE;
        }
        //调研问卷版本
        List<String> versionsCodes = surveyVoteDOS.stream().map(SurveyVoteDO::getSurveyVoteVersionsCode).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(versionsCodes)) {
            return Boolean.FALSE;
        }

        //调研问卷详情
        Map<String, List<SurveyVoteDtlDO>> surveyVoteDtlDOMap = surveyVoteDtlMapper.lambdaQuery()
                .in(SurveyVoteDtlDO::getSurveyVoteCode, req.getPaperOrVoteCodes())
                .in(SurveyVoteDtlDO::getSurveyVoteVersionsCode, versionsCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(SurveyVoteDtlDO::getSurveyVoteCode));
        //试卷标签
        Map<String, List<TitleTagDO>> titleTagDOMap = titleTagMapper.lambdaQuery()
                .in(TitleTagDO::getTitleCode, req.getPaperOrVoteCodes())
                .in(TitleTagDO::getVersionsCode, versionsCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TitleTagDO::getTitleCode));
        //页码
        Map<String, List<SurveyVotePageDO>> surveyVotePageDOMap = surveyVotePageMapper.lambdaQuery()
                .in(SurveyVotePageDO::getSurveyVoteCode, req.getPaperOrVoteCodes())
                .in(SurveyVotePageDO::getSurveyVoteVersionsCode, versionsCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(SurveyVotePageDO::getSurveyVoteCode));
        //矩阵
        Map<String, List<SurveyVoteMatrixDO>> surveyVoteMatrixDOMap = surveyVoteMatrixMapper.lambdaQuery()
                .in(SurveyVoteMatrixDO::getSurveyVoteCode, req.getPaperOrVoteCodes())
                .in(SurveyVoteMatrixDO::getSurveyVoteVersionsCode, versionsCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(SurveyVoteMatrixDO::getSurveyVoteCode));
        //选项设置
        Map<String, List<SurveyVoteDtlOptionDO>> surveyVoteDtlOptionDOMap = surveyVoteDtlOptionMapper.lambdaQuery()
                .in(SurveyVoteDtlOptionDO::getSurveyVoteCode, req.getPaperOrVoteCodes())
                .in(SurveyVoteDtlOptionDO::getSurveyVoteVersionsCode, versionsCodes)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(SurveyVoteDtlOptionDO::getSurveyVoteCode));
        //同步数据
        actionSurveyVoteData(surveyVoteDOS, userId, surveyVoteDtlDOMap, titleTagDOMap, req.getTitleCode(),
                titleVersionsDO, surveyVotePageDOMap, surveyVoteMatrixDOMap,surveyVoteDtlOptionDOMap);

        return Boolean.TRUE;
    }

    private void actionSurveyVoteData(List<SurveyVoteDO> surveyVoteDOS,
                                      Long userId, Map<String, List<SurveyVoteDtlDO>> surveyVoteDtlDOMap,
                                      Map<String, List<TitleTagDO>> titleTagDOMap,
                                      String titleCode, TitleVersionsDO titleVersionsDO,
                                      Map<String, List<SurveyVotePageDO>> surveyVotePageDOMap,
                                      Map<String, List<SurveyVoteMatrixDO>> surveyVoteMatrixDOMap,
                                      Map<String, List<SurveyVoteDtlOptionDO>> surveyVoteDtlOptionDOMap) {
        List<SurveyVoteVersionsDO> newSurveyVoteVersionsDOS = new ArrayList<>();
        List<VoteVersionsDO> newVoteVersionsDOS = new ArrayList<>();
        List<SurveyVoteDtlDO> newSurveyVoteDtlDOS = new ArrayList<>();
        List<TitleTagDO> newPaperTagDOS = new ArrayList<>();
        List<SurveyVoteDO> updateSurveyVoteDOS = new ArrayList<>();
        List<SurveyVotePageDO> newSurveyVotePageDOS = new ArrayList<>();
        List<SurveyVoteMatrixDO> newSurveyVoteMatrixDOS = new ArrayList<>();
        List<SurveyVoteDtlOptionDO> newSurveyVoteDtlOptionDOS = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(surveyVoteDOS)){
            surveyVoteDOS.forEach(p -> processSurveyVote(p, userId,surveyVoteDtlDOMap,titleTagDOMap,newSurveyVoteVersionsDOS,
                    newSurveyVoteDtlDOS,newPaperTagDOS,updateSurveyVoteDOS,titleCode,titleVersionsDO
                    ,newSurveyVotePageDOS,newSurveyVoteMatrixDOS,surveyVotePageDOMap,surveyVoteMatrixDOMap,
                    newSurveyVoteDtlOptionDOS,surveyVoteDtlOptionDOMap));
        }

        surveyVoteVersionsMapper.insertBatchSomeColumn(newSurveyVoteVersionsDOS);
        voteVersionsMapper.insertBatchSomeColumn(newVoteVersionsDOS);
        surveyVoteDtlMapper.insertBatchSomeColumn(newSurveyVoteDtlDOS);
        titleTagMapper.insertBatchSomeColumn(newPaperTagDOS);
        surveyVotePageMapper.insertBatchSomeColumn(newSurveyVotePageDOS);
        surveyVoteMatrixMapper.insertBatchSomeColumn(newSurveyVoteMatrixDOS);
        surveyVoteDtlOptionMapper.insertBatchSomeColumn(newSurveyVoteDtlOptionDOS);
        surveyVoteMapper.updateBatchById(updateSurveyVoteDOS);
    }

    private void processSurveyVote(SurveyVoteDO surveyVoteDO, Long userId,
                                   Map<String, List<SurveyVoteDtlDO>> surveyVoteDtlDOMap,
                                   Map<String, List<TitleTagDO>> titleTagDOMap,
                                   List<SurveyVoteVersionsDO> newSurveyVoteVersionsDOS,
                                   List<SurveyVoteDtlDO> newSurveyVoteDtlDOS,
                                   List<TitleTagDO> newPaperTagDOS,
                                   List<SurveyVoteDO> updateSurveyVoteDOS,
                                   String titleCode, TitleVersionsDO titleVersionsDO,
                                   List<SurveyVotePageDO> newSurveyVotePageDOS,
                                   List<SurveyVoteMatrixDO> newSurveyVoteMatrixDOS,
                                   Map<String, List<SurveyVotePageDO>> surveyVotePageDOMap,
                                   Map<String, List<SurveyVoteMatrixDO>> surveyVoteMatrixDOMap,
                                   List<SurveyVoteDtlOptionDO> newSurveyVoteDtlOptionDOS,
                                   Map<String, List<SurveyVoteDtlOptionDO>> surveyVoteDtlOptionDOMap) {
        SurveyVoteVersionsDO surveyVoteVersionsDO = CopierCopyUtils.convertTo(surveyVoteDO, SurveyVoteVersionsDO.class);
        surveyVoteVersionsDO.setSurveyVoteCode(surveyVoteDO.getCode());
        surveyVoteVersionsDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_VERSIONS_CODE.getCode());
        surveyVoteVersionsDO.setCreateBy(userId);
        surveyVoteVersionsDO.setCreateTime(LocalDateTime.now());
        newSurveyVoteVersionsDOS.add(surveyVoteVersionsDO);
        //处理页码
        Map<String, String> pageMap = processSurveyVotePage(surveyVoteDO, surveyVoteVersionsDO, userId, surveyVotePageDOMap, newSurveyVotePageDOS);
        //处理矩阵
        Map<String, String> matrixMap = processSurveyVoteMatrix(surveyVoteDO, surveyVoteVersionsDO, userId, surveyVoteMatrixDOMap, newSurveyVoteMatrixDOS,pageMap);
        //处理试卷详情
        processSurveyVoteDetails(surveyVoteDO.getCode(), surveyVoteVersionsDO.getCode(),userId, surveyVoteDtlDOMap,newSurveyVoteDtlDOS,titleCode,titleVersionsDO,pageMap,matrixMap);
        //处理标签
        processSurveyVoteTags(surveyVoteDO, surveyVoteVersionsDO, userId,titleTagDOMap,newPaperTagDOS);
        //处理选项
        processSurveyVoteOptions(surveyVoteDO, surveyVoteVersionsDO, userId,surveyVoteDtlOptionDOMap,newSurveyVoteDtlOptionDOS);
        //同步试卷版本号
        SurveyVoteDO updateSurveyVoteDO = new SurveyVoteDO();
        updateSurveyVoteDO.setUpdateBy(userId);
        updateSurveyVoteDO.setUpdateTime(LocalDateTime.now());
        updateSurveyVoteDO.setSurveyVoteVersionsCode(surveyVoteVersionsDO.getCode());
        updateSurveyVoteDO.setId(surveyVoteDO.getId());
        updateSurveyVoteDOS.add(updateSurveyVoteDO);


    }

    private void processSurveyVoteOptions(SurveyVoteDO surveyVoteDO, SurveyVoteVersionsDO surveyVoteVersionsDO,
                                          Long userId, Map<String, List<SurveyVoteDtlOptionDO>> surveyVoteDtlOptionDOMap,
                                          List<SurveyVoteDtlOptionDO> newSurveyVoteDtlOptionDOS) {
        List<SurveyVoteDtlOptionDO> surveyVoteDtlOptionDOS = surveyVoteDtlOptionDOMap.get(surveyVoteDO.getCode());
        if (CollectionUtils.isNotEmpty(surveyVoteDtlOptionDOS)) {
            newSurveyVoteDtlOptionDOS.addAll(surveyVoteDtlOptionDOS.stream().map(t -> {
                SurveyVoteDtlOptionDO surveyVoteDtlOptionDO = CopierCopyUtils.convertTo(t, SurveyVoteDtlOptionDO.class);
                surveyVoteDtlOptionDO.setSurveyVoteVersionsCode(surveyVoteVersionsDO.getCode());
                surveyVoteDtlOptionDO.setCreateBy(userId);
                surveyVoteDtlOptionDO.setCreateTime(LocalDateTime.now());
                surveyVoteDtlOptionDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_DTL_OPTION_CODE.getCode());
                return surveyVoteDtlOptionDO;
            }).collect(Collectors.toList()));
        }
    }

    private Map<String, String> processSurveyVoteMatrix(SurveyVoteDO surveyVoteDO, SurveyVoteVersionsDO surveyVoteVersionsDO,
                                         Long userId, Map<String, List<SurveyVoteMatrixDO>> surveyVoteMatrixDOMap,
                                         List<SurveyVoteMatrixDO> newSurveyVoteMatrixDOS, Map<String, String> pageMap) {
        Map<String, String> matrixMap = new HashMap<>();
        List<SurveyVoteMatrixDO> surveyVoteMatrixDOS = surveyVoteMatrixDOMap.get(surveyVoteDO.getCode());
        if (CollectionUtils.isNotEmpty(surveyVoteMatrixDOS)) {
            newSurveyVoteMatrixDOS.addAll(surveyVoteMatrixDOS.stream().map(t -> {
                SurveyVoteMatrixDO surveyVoteMatrixDO = CopierCopyUtils.convertTo(t, SurveyVoteMatrixDO.class);
                surveyVoteMatrixDO.setSurveyVoteVersionsCode(surveyVoteVersionsDO.getCode());
                surveyVoteMatrixDO.setCreateBy(userId);
                surveyVoteMatrixDO.setCreateTime(LocalDateTime.now());
                surveyVoteMatrixDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_MATRIX_CODE.getCode());
                if (MapUtils.isNotEmpty(pageMap)&&pageMap.containsKey(t.getBelongPageCode())){
                    surveyVoteMatrixDO.setBelongPageCode(pageMap.get(t.getBelongPageCode()));
                }
                matrixMap.put(t.getCode(),surveyVoteMatrixDO.getCode());
                return surveyVoteMatrixDO;
            }).collect(Collectors.toList()));
        }
        return matrixMap;
    }

    private Map<String, String> processSurveyVotePage(SurveyVoteDO surveyVoteDO, SurveyVoteVersionsDO surveyVoteVersionsDO,
                                       Long userId, Map<String, List<SurveyVotePageDO>> surveyVotePageDOMap,
                                       List<SurveyVotePageDO> newSurveyVotePageDOS) {
        Map<String, String> pageMap = new HashMap<>();
        List<SurveyVotePageDO> surveyVotePageDOS = surveyVotePageDOMap.get(surveyVoteDO.getCode());
        if (CollectionUtils.isNotEmpty(surveyVotePageDOS)) {
            newSurveyVotePageDOS.addAll(surveyVotePageDOS.stream().map(t -> {
                SurveyVotePageDO surveyVotePageDO = CopierCopyUtils.convertTo(t, SurveyVotePageDO.class);
                surveyVotePageDO.setSurveyVoteVersionsCode(surveyVoteVersionsDO.getCode());
                surveyVotePageDO.setCreateBy(userId);
                surveyVotePageDO.setCreateTime(LocalDateTime.now());
                surveyVotePageDO.setCode(CodeGenerator.TITLE_BANK_SURVEY_VOTE_PAGE_CODE.getCode());
                pageMap.put(t.getCode(),surveyVotePageDO.getCode());
                return surveyVotePageDO;
            }).collect(Collectors.toList()));
        }
        return pageMap;
    }

    private void processSurveyVoteTags(SurveyVoteDO surveyVoteDO,
                                       SurveyVoteVersionsDO surveyVoteVersionsDO,
                                       Long userId, Map<String, List<TitleTagDO>> titleTagDOMap,
                                       List<TitleTagDO> newPaperTagDOS) {
        List<TitleTagDO> surveyVoteTagDOS = titleTagDOMap.get(surveyVoteDO.getCode());
        if (CollectionUtils.isNotEmpty(surveyVoteTagDOS)) {
            newPaperTagDOS.addAll(surveyVoteTagDOS.stream().map(t -> {
                TitleTagDO titleTagDO = CopierCopyUtils.convertTo(t, TitleTagDO.class);
                titleTagDO.setVersionsCode(surveyVoteVersionsDO.getCode());
                titleTagDO.setCreateBy(userId);
                titleTagDO.setCreateTime(LocalDateTime.now());
                titleTagDO.setCode(CodeGenerator.TITLE_BANK_TITLE_TAG_CODE.getCode());
                return titleTagDO;
            }).collect(Collectors.toList()));
        }

    }

    private void processSurveyVoteDetails(String paperCode, String versionsCode,
                                          Long userId,
                                          Map<String, List<SurveyVoteDtlDO>> surveyVoteDtlDOMap,
                                          List<SurveyVoteDtlDO> newSurveyVoteDtlDOS,
                                          String titleCode,
                                          TitleVersionsDO titleVersionsDO,
                                          Map<String, String> pageMap,
                                          Map<String, String> matrixMap) {
        List<SurveyVoteDtlDO> surveyVoteDtlDOS = surveyVoteDtlDOMap.get(paperCode);
        if (CollectionUtils.isNotEmpty(surveyVoteDtlDOS)) {
            newSurveyVoteDtlDOS.addAll(surveyVoteDtlDOS.stream().map(o -> {
                SurveyVoteDtlDO surveyVoteDtlDO = CopierCopyUtils.convertTo(o, SurveyVoteDtlDO.class);
                if (titleCode.equals(o.getTitleCode())){
                    surveyVoteDtlDO.setTitleVersionsCode(titleVersionsDO.getCode());
                }
                surveyVoteDtlDO.setCode(CodeGenerator.TITLE_BANK_PAPER_DTL_CODE.getCode());
                surveyVoteDtlDO.setCreateTime(LocalDateTime.now());
                surveyVoteDtlDO.setCreateBy(userId);
                surveyVoteDtlDO.setSurveyVoteVersionsCode(versionsCode);
                if (MapUtils.isNotEmpty(pageMap)&&pageMap.containsKey(o.getBelongPageCode())){
                    surveyVoteDtlDO.setBelongPageCode(pageMap.get(o.getBelongPageCode()));
                }
                if (MapUtils.isNotEmpty(matrixMap)&&matrixMap.containsKey(o.getBelongMatrixCode())){
                    surveyVoteDtlDO.setBelongMatrixCode(matrixMap.get(o.getBelongMatrixCode()));
                }
                return surveyVoteDtlDO;
            }).collect(Collectors.toList()));
        }

    }
}

