package com.yoao.plugin.hl.service.title;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.common.CodeGenerator;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.volcengine.model.video_aiot.response.IDResponse;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.entity.BaseEntity;
import com.yoao.boot.excel.util.ListUtil;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.constant.TitleConstant;
import com.yoao.plugin.hl.dto.title.dto.*;
import com.yoao.plugin.hl.dto.title.req.*;
import com.yoao.plugin.hl.entity.title.QuestionTrackingDO;
import com.yoao.plugin.hl.entity.title.QuestionTrackingDtlDO;
import com.yoao.plugin.hl.entity.title.TitleBlankRelevanceCourseDO;
import com.yoao.plugin.hl.mapper.title.*;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.vo.title.*;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static com.yoao.boot.utils.TxtSimi.cosineSimilarity;
import static com.yoao.boot.utils.TxtSimi.getWordFrequency;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2024-04-02 10:14
 **/
@Service
@Slf4j
public class QuestionTrackingService {
    @Autowired
    private QuestionTrackingMapper questionTrackingMapper;
    @Autowired
    private QuestionTrackingDtlMapper questionTrackingDtlMapper;
    @Autowired
    private SystemCacheService systemCacheService;
    @Autowired
    @Qualifier("taskExecutor")
    private Executor taskExecutor;
    //@Autowired
    //private OnlineStudyFeignApi onlineStudyFeignApi;
    @Autowired
    private TitleBlankRelevanceCourseMapper titleBlankRelevanceCourseManager;
    @Autowired
    @Lazy
    private PaperService paperService;
    @Autowired
    private TitleMapper titleMapper;

    public String addQuestionTracking(AddQuestionTrackingReq req,Long userId) {
        //创建问题跟踪
        QuestionTrackingDO questionTrackingDO = new QuestionTrackingDO();
        questionTrackingDO.setCode(CodeGenerator.TITLE_BANK_QUESTION_TRACKING_CODE.getCode());
        questionTrackingDO.setCreateBy(userId);
        questionTrackingDO.setCreateTime(LocalDateTime.now());
        questionTrackingDO.setStatus(TitleConstant.QUESTION_TRACKING_STATUS_NOT_START);
        questionTrackingDO.setCustomerCode(req.getCustomerCode());
        questionTrackingDO.setCustomerUserId(userId);
        questionTrackingDO.setRemark(req.getRemark());
        if (req.getShareCustomerCode() != null) {
            questionTrackingDO.setShareCustomerCode(req.getShareCustomerCode());
        }
        if (req.getShareCustomerUserId() != null) {
            questionTrackingDO.setShareCustomerUserId(req.getShareCustomerUserId());
        }
        questionTrackingDO.setEntranceSource(req.getEntranceSource());
        if (req.getEntranceCode() != null) {
            questionTrackingDO.setEntranceCode(req.getEntranceCode());
        }
        //完善信息（仅获取从当前跟踪添加的信息）
//        String remark = perfectCustomerInfo(req.getCustomerCode());
        if (StringUtils.isNotBlank(req.getRemark())){
            questionTrackingDO.setRemark(req.getRemark());
        }
        questionTrackingMapper.save(questionTrackingDO);
        //创建问题
        addQuestion(req.getAddTrackingQuestions(), questionTrackingDO.getCode(), userId);
        if (ObjectUtils.isNotEmpty(req.getEntranceCode())){
            //异步创建关联信息
            CompletableFuture.runAsync(() -> addRelevanceInfo(req.getEntranceCode(), req.getEntranceSource(), questionTrackingDO.getCode(), userId), taskExecutor);
        }
        //推送消息(推送给客户的共创归属，只推给销售人员)
        CompletableFuture.runAsync(()->sendQuestionTrackingMessage(req,questionTrackingDO.getCode()),taskExecutor);
        return questionTrackingDO.getCode();
    }


    private void sendQuestionTrackingMessage(AddQuestionTrackingReq req, String questionTrackingCode) {
        //SendVoteOrPaperMessageReq sendVoteOrPaperMessageReq = new SendVoteOrPaperMessageReq();
        //sendVoteOrPaperMessageReq.setCustomerCode(req.getCustomerCode());
        //sendVoteOrPaperMessageReq.setRelationCode(questionTrackingCode);
        //sendVoteOrPaperMessageReq.setMessageTemplateEnum(MessageTemplateEnum.CUSTOMER_COMMIT_QUESTION_MESSAGE);
        //if (req.getEntranceCode()!=null){
        //    Map<String, RelevanceInfo> relevanceInfoMap = paperService.getRelevanceInfoByEntranceCode(Collections.singletonList(req.getEntranceCode()));
        //    if (relevanceInfoMap.containsKey(req.getEntranceCode())){
        //        sendVoteOrPaperMessageReq.setLiveOrCourseName(relevanceInfoMap.get(req.getEntranceCode()).getRelevanceName());
        //    }
        //}
        //paperService.sendVoteOrPaperMessage(sendVoteOrPaperMessageReq);
    }


    private void addRelevanceInfo(String entranceCode,String entranceSource, String questionTrackingCode, Long userId) {
        TitleBlankRelevanceCourseDO titleBlankRelevanceCourseDO = new TitleBlankRelevanceCourseDO();
        titleBlankRelevanceCourseDO.setCreateBy(userId);
        titleBlankRelevanceCourseDO.setUpdateTime(LocalDateTime.now());
        titleBlankRelevanceCourseDO.setCode(CodeGenerator.TITLE_BANK_PLAN_TASK_RELEVANCE_COURSE_CODE.getCode());
        titleBlankRelevanceCourseDO.setRelevanceCode(questionTrackingCode);
        titleBlankRelevanceCourseDO.setRelevanceProductCode(entranceCode);
        titleBlankRelevanceCourseDO.setProductType(entranceSource);
        titleBlankRelevanceCourseDO.setBelongModule(TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_QUESTION_TRACKING);
        titleBlankRelevanceCourseManager.save(titleBlankRelevanceCourseDO);
    }

    public Boolean updateQuestionTracking(UpdateQuestionTrackingReq req, Long userId) {
        QuestionTrackingDO questionTrackingDO = questionTrackingMapper.lambdaQuery().eq(QuestionTrackingDO::getCode, req.getQuestionTrackingCode()).one();
        if (ObjectUtils.isEmpty(questionTrackingDO)){
            return Boolean.FALSE;
        }
        List<QuestionTrackingDtlDO> questionTrackingDtlDOS = questionTrackingDtlMapper.lambdaQuery()
                .eq(QuestionTrackingDtlDO::getQuestionTrackingCode, req.getQuestionTrackingCode()).list();

        if (CollectionUtils.isEmpty(questionTrackingDtlDOS)) {
            return Boolean.FALSE;
        }

        List<String> existCodes = questionTrackingDtlDOS.stream()
                .map(QuestionTrackingDtlDO::getCode).collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(req.getAddTrackingQuestions())) {
            // 筛选出需要更新的问题
            List<AddTrackingQuestion> updateTrackingDtl = req.getAddTrackingQuestions().stream()
                    .filter(f -> !ObjectUtils.isEmpty(f.getQuestionTrackingDtlCode())).collect(Collectors.toList());

            if (CollectionUtils.isNotEmpty(updateTrackingDtl)) {
                updateQuestion(questionTrackingDtlDOS, updateTrackingDtl, userId, req.getQuestionTrackingCode());
            }
            // 筛选出需要删除的追踪代码
            List<String> deleteCodes = req.getAddTrackingQuestions().stream()
                    .filter(f -> !ObjectUtils.isEmpty(f.getQuestionTrackingDtlCode()))
                    .map(AddTrackingQuestion::getQuestionTrackingDtlCode).collect(Collectors.toList());

            // 清除数据
            List<String> codesToRemove = CollectionUtils.isEmpty(deleteCodes) ? existCodes
                    : existCodes.stream().filter(f -> !deleteCodes.contains(f)).collect(Collectors.toList());

            if (!codesToRemove.isEmpty()) {
                LambdaUpdateWrapper<QuestionTrackingDtlDO> queryWrapper = new LambdaUpdateWrapper<>();
                queryWrapper.in(QuestionTrackingDtlDO::getCode, codesToRemove);
                questionTrackingDtlMapper.remove(queryWrapper, userId);
            }

            // 筛选出需要添加的新追踪问题
            List<AddTrackingQuestion> addTrackingDtl = req.getAddTrackingQuestions().stream()
                    .filter(f -> ObjectUtils.isEmpty(f.getQuestionTrackingDtlCode())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(addTrackingDtl)) {
                // 创建问题
                addQuestion(addTrackingDtl, req.getQuestionTrackingCode(), userId);
            }
        } else {
            // 清除所有数据
            List<String> codes = questionTrackingDtlDOS.stream()
                    .map(QuestionTrackingDtlDO::getCode).collect(Collectors.toList());
            LambdaUpdateWrapper<QuestionTrackingDtlDO> queryWrapper = new LambdaUpdateWrapper<>();
            queryWrapper.in(QuestionTrackingDtlDO::getCode, codes);
            questionTrackingDtlMapper.remove(queryWrapper, userId);
        }
        //更新学员问题跟踪状态
        updateQuestionTrackingStatus(req.getQuestionTrackingCode(), userId);

        //同步数据
//        syncData(req.getQuestionTrackingCode(),req.getOrderDtlLessonCode(), questionTrackingDO.getCustomerCode(), questionTrackingDO.getCustomerUserId());

        return Boolean.TRUE;
    }

    private void updateQuestion(List<QuestionTrackingDtlDO> questionTrackingDtlDOS,List<AddTrackingQuestion> updateTrackingDtl, Long userId, String questionTrackingCode) {
        if (CollectionUtils.isNotEmpty(updateTrackingDtl)) {
            Map<String, AddTrackingQuestion> updateQuestionMap = updateTrackingDtl.stream().collect(Collectors.toMap(AddTrackingQuestion::getQuestionTrackingDtlCode, v -> v, (v1, v2) -> v1));
            List<String> deleteData = new ArrayList<>();
            List<QuestionTrackingDtlDO> trackingDtlDOS = questionTrackingDtlDOS.stream().map(e -> {
                QuestionTrackingDtlDO questionTrackingDtlDO = new QuestionTrackingDtlDO();
                if (updateQuestionMap.containsKey(e.getCode())) {
                    questionTrackingDtlDO.setSort(updateQuestionMap.get(e.getCode()).getSort());
                    questionTrackingDtlDO.setQuestionName(updateQuestionMap.get(e.getCode()).getQuestionName());
                } else {
                    deleteData.add(e.getCode());
                }
                questionTrackingDtlDO.setUpdateTime(LocalDateTime.now());
                questionTrackingDtlDO.setUpdateBy(userId);
                questionTrackingDtlDO.setId(e.getId());
                return questionTrackingDtlDO;
            }).collect(Collectors.toList());
            questionTrackingDtlMapper.updateBatchById(trackingDtlDOS);
            if (CollectionUtils.isNotEmpty(deleteData)){
                LambdaUpdateWrapper<QuestionTrackingDtlDO> queryWrapper = new LambdaUpdateWrapper<>();
                queryWrapper.in(QuestionTrackingDtlDO::getCode,deleteData);
                questionTrackingDtlMapper.remove(queryWrapper,userId);
            }
        }
    }

    private void addQuestion(List<AddTrackingQuestion> questionInfos, String questionTrackingCode, Long userId) {
        if (CollectionUtils.isNotEmpty(questionInfos)) {
            List<QuestionTrackingDtlDO> questionTrackingDtlDOS = questionInfos.stream().map(e -> {
                QuestionTrackingDtlDO questionTrackingDtlDO = new QuestionTrackingDtlDO();
                questionTrackingDtlDO.setCode(CodeGenerator.TITLE_BANK_QUESTION_TRACKING_DTL_CODE.getCode());
                questionTrackingDtlDO.setCreateBy(userId);
                questionTrackingDtlDO.setCreateTime(LocalDateTime.now());
                questionTrackingDtlDO.setQuestionName(e.getQuestionName());
                questionTrackingDtlDO.setStatus(CommonConstant.NO);
                questionTrackingDtlDO.setSort(e.getSort());
                questionTrackingDtlDO.setQuestionTrackingCode(questionTrackingCode);
                return questionTrackingDtlDO;
            }).collect(Collectors.toList());
            questionTrackingDtlMapper.insertBatchSomeColumn(questionTrackingDtlDOS);
        }
    }

    public QuestionTrackingDetailResp questionTrackingDetail(QuestionTrackingDetailReq req) {
        QuestionTrackingDetailResp resp = new QuestionTrackingDetailResp();
        QuestionTrackingDO questionTrackingDO = questionTrackingMapper.lambdaQuery().eq(QuestionTrackingDO::getCode, req.getQuestionTrackingCode()).one();
        if (questionTrackingDO != null) {
            resp.setSubmitTime(questionTrackingDO.getCreateTime());
            List<GetCustomerKeyInfoFeignResp> keyInfoFeignResps = titleMapper.getCustomerInfo(Collections.singletonList(questionTrackingDO.getCustomerCode()));
            if (CollectionUtils.isNotEmpty(keyInfoFeignResps)) {
                resp.setQuestionTrackingName(keyInfoFeignResps.get(0).getCustomerName() + "的问卷跟踪情况");
            }
        }
        List<QuestionTrackingDtlDO> questionTrackingDtlDOS = questionTrackingDtlMapper.lambdaQuery()
                .eq(QuestionTrackingDtlDO::getQuestionTrackingCode, req.getQuestionTrackingCode()).list();
        List<String> flagCustomerCodes = questionTrackingDtlDOS.stream().map(QuestionTrackingDtlDO::getFlagCustomerCode).collect(Collectors.toList());
        Map<String, String> flagNameMap = getFlagNameMap(flagCustomerCodes);
        if (CollectionUtils.isNotEmpty(questionTrackingDtlDOS)) {

            List<QuestionInfo> questionInfoList = questionTrackingDtlDOS.stream()
                    .map(e -> {
                        QuestionInfo questionInfo = CopierCopyUtils.convertTo(e, QuestionInfo.class);
                        if (flagNameMap.containsKey(e.getFlagCustomerCode())) {
                            String flagName = flagNameMap.get(e.getFlagCustomerCode());
                            if (ObjectUtils.isNotEmpty(flagName)) {
                                questionInfo.setFlagCustomerName(flagName);
                            }
                        }
                        return questionInfo;
                    }).sorted(Comparator.comparing(QuestionInfo::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
                    .collect(Collectors.toList());

            resp.setQuestionInfos(questionInfoList);

            resp.setSchedule(questionTrackingDtlDOS.stream().filter(f->CommonConstant.YES.equals(f.getStatus())).count() + "/" + questionTrackingDtlDOS.size());
        }
        return resp;
    }
    public boolean updateQuestionStatus(UpdateQuestionStatusReq req, Long userId) {
        if (CommonConstant.NO.equals(req.getStatus())) {
            updateQuestionTrackingDtlForNoStatus(req, userId);
        } else if (CommonConstant.YES.equals(req.getStatus())) {
            updateQuestionTrackingDtlForYesStatus(req, userId);
        }
        //更新学员问题跟踪状态
        updateQuestionTrackingStatus(req.getQuestionTrackingCode(), userId);
        return Boolean.TRUE;
    }

    private void updateQuestionTrackingStatus(String questionTrackingCode, Long userId) {
        List<QuestionTrackingDtlDO> trackingDtlDOS = questionTrackingDtlMapper.lambdaQuery()
                .eq(QuestionTrackingDtlDO::getQuestionTrackingCode, questionTrackingCode).list();

        if (CollectionUtils.isNotEmpty(trackingDtlDOS)) {
            int count = (int) trackingDtlDOS.stream().filter(f -> f.getStatus().equals(CommonConstant.YES)).count();
            String status;
            if (count == GlobalConstant.Number.ZERO_INT) {
                status = TitleConstant.QUESTION_TRACKING_STATUS_NOT_START;
            } else if (count == trackingDtlDOS.size()) {
                status = TitleConstant.QUESTION_TRACKING_STATUS_END;
            } else {
                status = TitleConstant.QUESTION_TRACKING_STATUS_GOING;
            }

            // 更新问题追踪状态
            questionTrackingMapper.lambdaUpdate()
                    .set(QuestionTrackingDO::getUpdateBy, userId)
                    .set(QuestionTrackingDO::getUpdateTime, LocalDateTime.now())
                    .set(QuestionTrackingDO::getStatus, status)
                    .eq(QuestionTrackingDO::getCode, questionTrackingCode)
                    .update();
        }
    }


    private void updateQuestionTrackingDtlForNoStatus(UpdateQuestionStatusReq req, Long userId) {
        questionTrackingDtlMapper.lambdaUpdate()
                .set(QuestionTrackingDtlDO::getStatus, req.getStatus())
                .set(QuestionTrackingDtlDO::getFlagCustomerCode, null)
                .set(QuestionTrackingDtlDO::getFlagCustomerUserId, null)
                .set(QuestionTrackingDtlDO::getFlagTime, null)
                .set(QuestionTrackingDtlDO::getRemark, null)
                .set(QuestionTrackingDtlDO::getUpdateBy, userId)
                .set(QuestionTrackingDtlDO::getUpdateTime, LocalDateTime.now())
                .eq(QuestionTrackingDtlDO::getQuestionTrackingCode, req.getQuestionTrackingCode())
                .eq(QuestionTrackingDtlDO::getSort, req.getSort())
                .update();
    }

    private void updateQuestionTrackingDtlForYesStatus(UpdateQuestionStatusReq req, Long userId) {
        questionTrackingDtlMapper.lambdaUpdate()
                .set(QuestionTrackingDtlDO::getStatus, req.getStatus())
                .set(QuestionTrackingDtlDO::getFlagCustomerCode, req.getCustomerCode())
                .set(QuestionTrackingDtlDO::getFlagCustomerUserId, userId)
                .set(QuestionTrackingDtlDO::getFlagTime, LocalDateTime.now())
                .set(QuestionTrackingDtlDO::getRemark, req.getRemark())
                .set(QuestionTrackingDtlDO::getUpdateBy, userId)
                .set(QuestionTrackingDtlDO::getUpdateTime, LocalDateTime.now())
                .eq(QuestionTrackingDtlDO::getQuestionTrackingCode, req.getQuestionTrackingCode())
                .eq(QuestionTrackingDtlDO::getSort, req.getSort())
                .update();
    }

    public IPage<QuestionTrackingPageResp> questionTrackingPage(QuestionTrackingPageReq req) {
        IPage<QuestionTrackingPageDTO> page = getQuestionTrackingPageDTO(req);

        if (CollectionUtils.isEmpty(page.getRecords())){
            return new Page<>();
        }
        List<String> customerCodes = page.getRecords().stream().map(QuestionTrackingPageDTO::getCustomerCode).collect(Collectors.toList());
        List<String> shareCustomerCodes = page.getRecords().stream().map(QuestionTrackingPageDTO::getShareCustomerCode).collect(Collectors.toList());

        List<GetCustomerKeyInfoFeignResp> customerKeyInfos = titleMapper.getCustomerInfo(customerCodes);
        Map<String, GetCustomerKeyInfoFeignResp> customerMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(customerKeyInfos)) {
            customerMap = customerKeyInfos.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (k1, k2) -> k1));
        }
        Map<String, GetCustomerKeyInfoFeignResp> finalCustomerMap = customerMap;
        //获取标记人名称
        Map<String, String> flagNameMap = getFlagNameMap(shareCustomerCodes);
        //关联直播
        Map<String, String> liveSceneNameMap = getLiveSceneNameMap(page.getRecords());
        //关联线下课期
        Map<String, String> offlineLessonNameMap = getOfflineLessonNameMap(page.getRecords());
        return page.convert(e -> {
            QuestionTrackingPageResp resp = CopierCopyUtils.convertTo(e, QuestionTrackingPageResp.class);
            if (finalCustomerMap.containsKey(e.getCustomerCode())) {
                GetCustomerKeyInfoFeignResp customerUserInfo = finalCustomerMap.get(e.getCustomerCode());
                resp.setName(customerUserInfo.getCustomerName());
                resp.setMobile(customerUserInfo.getPhone());
            }
            String flagName = flagNameMap.get(e.getShareCustomerCode());
            if (ObjectUtils.isNotEmpty(flagName)){
                resp.setShareName(flagName);
            }
            //关联直播
            if (e.getEntranceCode() != null && liveSceneNameMap.containsKey(e.getEntranceCode())){
                String liveSceneName = liveSceneNameMap.get(e.getEntranceCode());
                if (ObjectUtils.isNotEmpty(liveSceneName)){
                    resp.setRelevanceLiveSceneName(liveSceneName);
                }
            }
            //关联线下课期
            if (e.getEntranceCode() != null && offlineLessonNameMap.containsKey(e.getEntranceCode())){
                String offlineLessonName = offlineLessonNameMap.get(e.getEntranceCode());
                if (ObjectUtils.isNotEmpty(offlineLessonName)){
                    resp.setRelevanceOfflineLessonName(offlineLessonName);
                }
            }
            return resp;
        });
    }

    private IPage<QuestionTrackingPageDTO> getQuestionTrackingPageDTO(QuestionTrackingPageReq req) {
        //时间戳转换
        req.setGmtCreateBegin(DateUtil.timestampToLocalDateTime(req.getGmtCreateBeginLong()));
        req.setGmtCreateEnd(DateUtil.timestampToLocalDateTime(req.getGmtCreateEndLong()));
        req.setGmtModifiedBegin(DateUtil.timestampToLocalDateTime(req.getGmtModifiedBeginLong()));
        req.setGmtModifiedEnd(DateUtil.timestampToLocalDateTime(req.getGmtModifiedEndLong()));

        IPage<QuestionTrackingPageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(QuestionTrackingPageReq.class, "qt.create_time");
        //根据客户名称查询客户customerCode
        if (StringUtils.isNotBlank(req.getShareCustomerName())) {
            List<String> shareCustomerCodes = titleMapper.getCustomerCodeListByName(req.getShareCustomerName());
            if (CollectionUtils.isEmpty(shareCustomerCodes)) {
                return new Page<>();
            }
            params.put("shareCustomerCodes", shareCustomerCodes);
        }
        return questionTrackingMapper.questionTrackingPage(page,params);
    }

    private Map<String, String> getOfflineLessonNameMap(List<QuestionTrackingPageDTO> questionTrackingPageDTOS) {
        Map<String, String> respMap = new HashMap<>();
        //List<String> lessonCodes = questionTrackingPageDTOS.stream().filter(f -> TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON.equals(f.getEntranceSource()))
        //        .map(QuestionTrackingPageDTO::getEntranceCode).distinct().collect(Collectors.toList());
        //if (CollectionUtils.isEmpty(lessonCodes)){
        //    return new HashMap<>();
        //}
        ////假设100一批次
        //int batchSize = 100;
        //
        //// 分批处理逻辑
        //List<List<String>> batches = IntStream.range(0, (lessonCodes.size() + batchSize - 1) / batchSize)
        //        .mapToObj(i -> {
        //            int start = i * batchSize;
        //            int end = Math.min(lessonCodes.size(), (i + 1) * batchSize);
        //            return new ArrayList<>(lessonCodes).subList(start, end);
        //        })
        //        .collect(Collectors.toList());
        //
        //for (List<String> batch : batches) {
        //    Map<String, String> batchResult = null;
        //    try {
        //      List<ListLessonConfigurationInfoByCodeListResp> lessonConfigurationInfoByCodeListResps =
        //                offLineLessonFeignApi.listLessonConfigurationInfoByCodeList(new CodeListEntity(batch)).data();
        //
        //        if (lessonConfigurationInfoByCodeListResps!=null){
        //            batchResult = lessonConfigurationInfoByCodeListResps.stream()
        //                    .collect(Collectors.toMap(ListLessonConfigurationInfoByCodeListResp::getLessonCode,
        //                            ListLessonConfigurationInfoByCodeListResp::getLessonName,(v1,v2)->v1));
        //
        //        }
        //    } catch (Exception e) {
        //        log.error("获取线下课期信息失败，批次大小: {},{}", batch.size(), e);
        //
        //    }
        //    // 合并批次结果到总结果集
        //    if (batchResult != null) {
        //        respMap.putAll(batchResult);
        //    }
        //}

        return respMap;
    }

    private Map<String, String> getLiveSceneNameMap(List<QuestionTrackingPageDTO> questionTrackingPageDTOS) {
        //List<String> liveSceneCodes = questionTrackingPageDTOS.stream().filter(f -> TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_LIVE.equals(f.getEntranceSource()))
        //        .map(QuestionTrackingPageDTO::getEntranceCode).distinct().collect(Collectors.toList());
        //
        //List<GetSceneInfoBySceneCodesResp> sceneInfoBySceneCodesResps = liveSceneFeignApi.getSceneInfoBySceneCodes(new CodeListEntity(liveSceneCodes)).data();
        //if (CollectionUtils.isEmpty(sceneInfoBySceneCodesResps)) {
        //    return new HashMap<>();
        //}
        //
        //return sceneInfoBySceneCodesResps.stream()
        //        .collect(Collectors.toMap(GetSceneInfoBySceneCodesResp::getCode,GetSceneInfoBySceneCodesResp::getSceneName,(v1,v2)->v1));
        return new HashMap<>();
    }

    public Map<String, String> getFlagNameMap(List<String> customerCodes) {
        Map<String, String> customerNameMap = new HashMap<>();
        //List<String> employeeCustomerCodes = new ArrayList<>();
        //List<ListEmployeeByCustomerCodesResp> employeeInfo = employeeFeignApi.listEmployeeByCustomerCodes(new CodeListEntity(customerCodes)).data();
        //if (CollectionUtils.isNotEmpty(employeeInfo)) {
        //    //公司员工
        //    employeeInfo.forEach(employee -> {
        //        String flagName = employee.getName() + "(" + employee.getJobNumber() + ")";
        //        customerNameMap.put(employee.getCustomerCode(), flagName);
        //    });
        //    employeeCustomerCodes.addAll(employeeInfo.stream().map(ListEmployeeByCustomerCodesResp::getCustomerCode).collect(Collectors.toList()));
        //}
        //List<String> filteredShareCustomerCodes = customerCodes.stream()
        //        .filter(code -> !employeeCustomerCodes.contains(code))
        //        .collect(Collectors.toList());
        //if (CollectionUtils.isNotEmpty(filteredShareCustomerCodes)) {
        //    //非公司员工
        //    List<GetCustomerKeyInfoFeignResp> customerKeyInfoFeignResps = titleMapper.getCustomerInfo(filteredShareCustomerCodes);
        //    if (CollectionUtils.isNotEmpty(customerKeyInfoFeignResps)) {
        //        customerKeyInfoFeignResps.forEach(e -> {
        //            customerNameMap.put(e.getCustomerCode(), e.getCustomerName());
        //        });
        //    }
        //}
        return customerNameMap;
    }


    public UaQuestionTrackingDetailResp uaQuestionTrackingDetail(UaQuestionTrackingDetailReq req, String CustomerCode) {
        UaQuestionTrackingDetailResp resp = new UaQuestionTrackingDetailResp();
        List<QuestionTrackingDtlDO> questionTrackingDtlDOS = questionTrackingDtlMapper.lambdaQuery().
                eq(QuestionTrackingDtlDO::getQuestionTrackingCode, req.getQuestionTrackingCode()).list();
        if (CollectionUtils.isNotEmpty(questionTrackingDtlDOS)){
            //排序:
            //——上方展示未解决问题，按照题目序号，正序排序
            //——下方展示已解决问题，按照解决时间，倒序排序

            // 未已解决
            List<UaQuestionInfo> unresolvedQuestions = questionTrackingDtlDOS.stream()
                    .filter(e ->e.getStatus()!=null && e.getStatus().equals(CommonConstant.NO))
                    .sorted(Comparator.comparing(QuestionTrackingDtlDO::getSort,Comparator.nullsLast(Comparator.naturalOrder())))
                    .map(e -> {
                        UaQuestionInfo uaQuestionInfo = CopierCopyUtils.convertTo(e, UaQuestionInfo.class);
                        uaQuestionInfo.setQuestionTrackingDtlCode(e.getCode());
                        return uaQuestionInfo;
                    }).collect(Collectors.toList());
            //已解决
            List<UaQuestionInfo> resolvedQuestions = questionTrackingDtlDOS.stream()
                    .filter(e ->e.getStatus()!=null && e.getStatus().equals(CommonConstant.YES))
                    .sorted(Comparator.comparing(QuestionTrackingDtlDO::getFlagTime, Comparator.nullsLast(Comparator.reverseOrder())))
                    .map(e -> {
                        UaQuestionInfo uaQuestionInfo = CopierCopyUtils.convertTo(e, UaQuestionInfo.class);
                        uaQuestionInfo.setQuestionTrackingDtlCode(e.getCode());
                        return uaQuestionInfo;
                    })
                    .collect(Collectors.toList());
            List<UaQuestionInfo> uaQuestionInfoList = new ArrayList<>();
            uaQuestionInfoList.addAll(unresolvedQuestions);
            uaQuestionInfoList.addAll(resolvedQuestions);

            resp.setUaQuestionInfos(uaQuestionInfoList);
            resp.setSchedule(resolvedQuestions.size() + "/" + questionTrackingDtlDOS.size());
        }
        //登录人是否是本人
        QuestionTrackingDO questionTrackingDO = questionTrackingMapper.lambdaQuery()
                .select(QuestionTrackingDO::getCustomerCode)
                .eq(QuestionTrackingDO::getCode, req.getQuestionTrackingCode()).one();
        resp.setIsOneself(!ObjectUtils.isEmpty(questionTrackingDO)&&questionTrackingDO.getCustomerCode().equals(CustomerCode)?
                CommonConstant.YES:CommonConstant.NO);
        return resp;
    }

    public Boolean timedUpdateQuestionStatus(BaseRequest req, Long userId) {
        List<QuestionTrackingDO> questionTrackingDOS = questionTrackingMapper.lambdaQuery().list();
        if (CollectionUtils.isEmpty(questionTrackingDOS)) {
            return Boolean.FALSE;
        }

        Map<String, List<QuestionTrackingDtlDO>> questionTrackingDtlDOMap = questionTrackingDtlMapper.lambdaQuery().list()
                .stream().filter(Objects::nonNull).collect(Collectors.groupingBy(QuestionTrackingDtlDO::getQuestionTrackingCode));
        LinkedList<QuestionTrackingDO> addQuestionTrackingDOS = new LinkedList<>();

        questionTrackingDOS.forEach(e -> {
            List<QuestionTrackingDtlDO> questionTrackingDtlDOS = questionTrackingDtlDOMap.get(e.getCode());
            if (CollectionUtils.isNotEmpty(questionTrackingDtlDOS)) {
                long endNum = questionTrackingDtlDOS.stream().filter(f -> CommonConstant.YES.equals(f.getStatus())).count();
                QuestionTrackingDO questionTrackingDO = new QuestionTrackingDO();
                questionTrackingDO.setUpdateBy(userId);
                questionTrackingDO.setCreateTime(LocalDateTime.now());
                questionTrackingDO.setId(e.getId());
                if (endNum != 0 && endNum < questionTrackingDtlDOS.size()) {
                    questionTrackingDO.setStatus(TitleConstant.QUESTION_TRACKING_STATUS_GOING);
                } else if (endNum == questionTrackingDtlDOS.size()) {
                    questionTrackingDO.setStatus(TitleConstant.QUESTION_TRACKING_STATUS_END);
                }
                addQuestionTrackingDOS.add(questionTrackingDO);
            }
        });
        return questionTrackingMapper.updateBatchById(addQuestionTrackingDOS)>0;
    }

    public List<QuestionTrackingPageListResp> questionTrackingPageList(QuestionTrackingPageListReq req, String customerCode) {
        IPage<QuestionTrackingPageListDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(QuestionTrackingPageListReq.class, "qt.create_time");
        List<String> allCustomerCodes = actionParameterData(req, customerCode);
        if (CollectionUtils.isEmpty(allCustomerCodes)){
            return Collections.emptyList();
        }
        params.put("customerCodes", allCustomerCodes);
        page =  questionTrackingMapper.questionTrackingPageList(page,params);
        if (CollectionUtils.isEmpty(page.getRecords())){
            return Collections.emptyList();
        }
        List<String> entranceCodes =
                page.getRecords().stream().map(QuestionTrackingPageListDTO::getEntranceCode).collect(Collectors.toList());
        //获取关联课程/关联直播场次信息
        Map<String, RelevanceInfo> relevanceInfoMap = paperService.getRelevanceInfoByEntranceCode(entranceCodes);
        allCustomerCodes = page.getRecords().stream().map(QuestionTrackingPageListDTO::getCustomerCode).collect(Collectors.toList());
        List<GetCustomerKeyInfoFeignResp> customerKeyInfos = titleMapper.getCustomerInfo(allCustomerCodes);
        Map<String, GetCustomerKeyInfoFeignResp> customerMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(customerKeyInfos)) {
            customerMap = customerKeyInfos.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (o1, o2) -> o1));
        }
        Map<String, GetCustomerKeyInfoFeignResp> finalCustomerMap = customerMap;
        return page.convert(e -> {
                    QuestionTrackingPageListResp resp = CopierCopyUtils.convertTo(e, QuestionTrackingPageListResp.class);
                    if (relevanceInfoMap.containsKey(e.getEntranceCode())){
                       RelevanceInfo relevanceInfo = relevanceInfoMap.get(e.getEntranceCode());
                        if (ObjectUtils.isNotEmpty(relevanceInfo)) {
                            CopierCopyUtils.convertTo(relevanceInfo,resp);
                        }
                    }
                    GetCustomerKeyInfoFeignResp customerKeyInfoFeignResp = finalCustomerMap.get(e.getCustomerCode());
                    if (ObjectUtils.isNotEmpty(customerKeyInfoFeignResp)) {
                        resp.setMobile(customerKeyInfoFeignResp.getPhone());
                        resp.setCustomerName(customerKeyInfoFeignResp.getCustomerName());
                        resp.setCustomerCode(e.getCustomerCode());
                    }
                    resp.setStatusName(systemCacheService.getDictNameByCode(e.getStatus()));
                    return resp;
                }).getRecords();
    }

    private List<String> actionParameterData(QuestionTrackingPageListReq req, String customerCode) {
        List<String> allCustomerCodes = new ArrayList<>();
        if ("1".equals(req.getShowType())) {
            //EmployeeEntity employee = employeeCacheClient.getEmployeeByCustomerCode(customerCode);
            //if (Objects.nonNull(employee.getCode())) {
            //    //每个业务员只能看到自己归属客户、自己抓潜客户提交的问题跟踪数据
            //    Set<String> customerCodes = customerBelongMapper.lambdaQuery()
            //            .eq(CustomerBelongDO::getBelongEmployeeCode, employee.getCode())
            //            .eq(CustomerBelongDO::getMerchantCode,DICT_MERCHANT_GC)
            //            .list()
            //            .stream()
            //            .filter(Objects::nonNull)
            //            .map(CustomerBelongDO::getCustomerCode)
            //            .collect(Collectors.toSet());
            //    if (CollectionUtils.isNotEmpty(customerCodes)) {
            //        allCustomerCodes.addAll(customerCodes);
            //    }
            //}
        }
        if("2".equals(req.getShowType())){
            //我邀请的
            List<String> customerCodes = getMyInviteCustomer(customerCode);
            //GetCustomerBelongTypeReq getCustomerBelongTypeReq = new GetCustomerBelongTypeReq();
            //getCustomerBelongTypeReq.setMerchantCode(DICT_MERCHANT_GC);
            //getCustomerBelongTypeReq.setCustomerCodes(String.join(COMMA, customerCodes));
            //List<GetCustomerBelongResp> customerBelongResps = customerBelongFeignApi.getCustomerBelong(getCustomerBelongTypeReq).data();
            //if (CollectionUtils.isNotEmpty(customerBelongResps)) {
            //    Set<String> unlockCustomerCodes = customerBelongResps.stream().filter(f -> f.getBelongLockStatus().equals(DictEntityConstant.HOME_LOCK_TYPE_UNLOCK))
            //            .map(GetCustomerBelongResp::getCustomerCode).collect(Collectors.toSet());
            //    allCustomerCodes.addAll(unlockCustomerCodes);
            //}
                allCustomerCodes.addAll(customerCodes);
        }
        if (ObjectUtils.isNotEmpty(req.getCustomerName())) {
            List<String> customerCodesByName = titleMapper.getCustomerCodeListByName(req.getCustomerName());
            if (CollectionUtils.isEmpty(customerCodesByName)) {
                return Collections.emptyList();
            }
            allCustomerCodes = ListUtil.listCommon(allCustomerCodes, customerCodesByName);
        }
        return allCustomerCodes;
    }

    private List<String> getMyInviteCustomer(String customerCode) {
        return questionTrackingMapper.lambdaQuery()
                .eq(QuestionTrackingDO::getShareCustomerCode,customerCode)
                .list()
                .stream()
                .filter(Objects::nonNull)
                .map(QuestionTrackingDO::getCustomerCode)
                .collect(Collectors.toList());
    }

    private Map<String, List<RelevanceInfo>> getRelevanceInfo(List<String> relevanceCodes) {
        if (CollectionUtils.isEmpty(relevanceCodes)){
            return new HashMap<>();
        }
        Map<String, List<RelevanceInfo>> groupedMap= new ConcurrentHashMap<>();
        List<TitleBlankRelevanceCourseDO> blankRelevanceCourseDOS =
                titleBlankRelevanceCourseManager.lambdaQuery()
                        .eq(TitleBlankRelevanceCourseDO::getBelongModule,TitleConstant.TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_QUESTION_TRACKING)
                        .in(TitleBlankRelevanceCourseDO::getRelevanceCode, relevanceCodes).list();
        if (CollectionUtils.isEmpty(blankRelevanceCourseDOS)){
            return new HashMap<>();
        }
        Map<String, List<TitleBlankRelevanceCourseDO>> listMap =
                blankRelevanceCourseDOS.stream().collect(Collectors.groupingByConcurrent(TitleBlankRelevanceCourseDO::getRelevanceCode));

        listMap.keySet().parallelStream().forEachOrdered(s -> {
            List<String> codes = listMap.get(s).stream().map(TitleBlankRelevanceCourseDO::getRelevanceProductCode).collect(Collectors.toList());
            List<RelevanceInfo> relevanceInfos = new ArrayList<>();
            relevanceInfos.addAll(getOnlineCourseName(codes));
            relevanceInfos.addAll(getLiveSceneName(codes));
            relevanceInfos.addAll(getOfflineCourseName(codes));
            groupedMap.put(s, relevanceInfos);
        });

        return groupedMap;
    }

    public List<RelevanceInfo> getOnlineCourseName(List<String> onlineCourseCodes) {
        //GetOrderStudyDetailReq studyDetailReq = new GetOrderStudyDetailReq();
        //studyDetailReq.setStudyCodes(onlineCourseCodes);
        //studyDetailReq.setIsFilterOffStatus(Boolean.FALSE);//所有状态的线上课程
        //List<GetOrderStudyDetailResp> onlineStudyListResps = onlineStudyFeignApi.getStudyDetail(studyDetailReq).data();
        //if (CollectionUtils.isNotEmpty(onlineStudyListResps)){
        //    return onlineStudyListResps.stream()
        //            .filter(Objects::nonNull)
        //            .map(e -> {
        //                RelevanceInfo relevanceInfo = new RelevanceInfo();
        //                relevanceInfo.setRelevanceName(e.getTitle());
        //                relevanceInfo.setRelevanceProductCode(e.getCode());
        //                relevanceInfo.setRelevanceType(TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_ONLINE);
        //                relevanceInfo.setStudyType(e.getStudyType());
        //                return relevanceInfo;
        //            }).collect(Collectors.toList());
        //}
        return Collections.emptyList();
    }

    public List<RelevanceInfo> getLiveSceneName(List<String> liveSceneCodes) {
        //List<GetSceneInfoBySceneCodesResp> liveSceneResps = liveSceneFeignApi.getSceneInfoBySceneCodes(new CodeListEntity(liveSceneCodes)).data();
        //if (CollectionUtils.isNotEmpty(liveSceneResps)){
        //    return liveSceneResps.stream()
        //            .filter(Objects::nonNull)
        //            .map(e -> {
        //                RelevanceInfo relevanceInfo = new RelevanceInfo();
        //                relevanceInfo.setRelevanceName(e.getSceneName());
        //                relevanceInfo.setRelevanceProductCode(e.getCode());
        //                relevanceInfo.setRelevanceType(TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_LIVE);
        //                return relevanceInfo;
        //            }).collect(Collectors.toList());
        //}
        return Collections.emptyList();
    }

    public List<RelevanceInfo> getOfflineCourseName(List<String> offlineCourses) {
        //List<ListOfflineCourseByCodesResp> course = offlineCourseFeignApi.listOfflineCourseByCodes(new CodeListEntity(offlineCourses)).data();
        //if (CollectionUtils.isNotEmpty(course)){
        //    return course.stream()
        //            .filter(Objects::nonNull)
        //            .map(e -> {
        //                RelevanceInfo relevanceInfo = new RelevanceInfo();
        //                relevanceInfo.setRelevanceName(e.getCourseName());
        //                relevanceInfo.setRelevanceCode(e.getCode());
        //                relevanceInfo.setRelevanceType(TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE);
        //                return relevanceInfo;
        //            }).collect(Collectors.toList());
        //}
        return Collections.emptyList();
    }

    public List<RelevanceInfo> getOfflineLessonName(List<String> offlineLessonCodes) {
        //List<ListLessonBasicInfoByCodeListResp> course = offLineLessonFeignApi.listLessonBasicInfoByCodeList(new CodeListEntity(offlineLessonCodes)).data();
        //if (CollectionUtils.isNotEmpty(course)){
        //    return course.stream()
        //            .filter(Objects::nonNull)
        //            .map(e -> {
        //                RelevanceInfo relevanceInfo = new RelevanceInfo();
        //                relevanceInfo.setRelevanceName(e.getLessonName());
        //                relevanceInfo.setRelevanceProductCode(e.getLessonCode());
        //                relevanceInfo.setRelevanceType(TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON);
        //                return relevanceInfo;
        //            }).collect(Collectors.toList());
        //}
        return Collections.emptyList();
    }
    public List<MyTestQuestionTrackingListResp> myTestQuestionTrackingList(MyTestQuestionTrackingListReq req) {

        IPage<MyTestQuestionTrackingListDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(VoteRecordReq.class, "t.create_time");
        page =  questionTrackingMapper.myTestQuestionTrackingList(page,params);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return Collections.emptyList();
        }

        List<String> relevanceProductCode = page.getRecords().stream().map(MyTestQuestionTrackingListDTO::getRelevanceProductCode).collect(Collectors.toList());
        Map<String, RelevanceInfo> relevanceInfoMap = paperService.getRelevanceInfoByEntranceCode(relevanceProductCode);
        return page.convert(e->{
            MyTestQuestionTrackingListResp resp = CopierCopyUtils.convertTo(e, MyTestQuestionTrackingListResp.class);
            if (relevanceInfoMap.containsKey(e.getRelevanceProductCode())){
                RelevanceInfo relevanceInfo = relevanceInfoMap.get(e.getRelevanceProductCode());
                if (!ObjectUtils.isEmpty(relevanceInfo)){
                    resp.setRelevanceProductName(relevanceInfo.getRelevanceName());
                }
            }
            resp.setRelevanceProductType(systemCacheService.getDictNameByCode(e.getProductType()));
            return resp;
        }).getRecords();
    }


    public List<ExportQuestionTrackingCustomerDimensionality> exportQuestionTrackingCustomerDimensionalityList(QuestionTrackingPageReq req) {
        List<QuestionTrackingPageResp> records = questionTrackingList(req);
        if (CollectionUtils.isEmpty(records)){
            return Collections.emptyList();
        }
        return records.stream().map(e->{
            ExportQuestionTrackingCustomerDimensionality resp = CopierCopyUtils.convertTo(e, ExportQuestionTrackingCustomerDimensionality.class);
            resp.setSubmitTime(e.getSubmitTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            resp.setGmtModified(e.getGmtModified().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            resp.setStatus(systemCacheService.getDictNameByCode(e.getStatus()));
            resp.setMobile(e.getMobile());
            return resp;
        }).collect(Collectors.toList());
    }

    private List<QuestionTrackingPageResp> questionTrackingList(QuestionTrackingPageReq req) {
        List<QuestionTrackingPageDTO> questionTrackingPageDTOList = getQuestionTrackingListDTO(req);

        if (CollectionUtils.isEmpty(questionTrackingPageDTOList)){
            return Collections.emptyList();
        }
        List<String> customerCodes = questionTrackingPageDTOList.stream().map(QuestionTrackingPageDTO::getCustomerCode).collect(Collectors.toList());
        List<String> shareCustomerCodes = questionTrackingPageDTOList.stream().map(QuestionTrackingPageDTO::getShareCustomerCode).collect(Collectors.toList());

        List<GetCustomerKeyInfoFeignResp> customerKeyInfos = titleMapper.getCustomerInfo(customerCodes);
        Map<String, GetCustomerKeyInfoFeignResp> customerMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(customerKeyInfos)) {
            customerMap = customerKeyInfos.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (k1, k2) -> k1));
        }

        Map<String, GetCustomerKeyInfoFeignResp> finalCustomerMap = customerMap;
        //获取标记人名称
        Map<String, String> flagNameMap = getFlagNameMap(shareCustomerCodes);
        //关联直播
        Map<String, String> liveSceneNameMap = getLiveSceneNameMap(questionTrackingPageDTOList);
        //关联线下课期
        Map<String, String> offlineLessonNameMap = getOfflineLessonNameMap(questionTrackingPageDTOList);

        return questionTrackingPageDTOList.stream().map(e->{
            QuestionTrackingPageResp resp = CopierCopyUtils.convertTo(e, QuestionTrackingPageResp.class);
            if (finalCustomerMap.containsKey(e.getCustomerCode())) {
                GetCustomerKeyInfoFeignResp customerUserInfo = finalCustomerMap.get(e.getCustomerCode());
                resp.setName(customerUserInfo.getCustomerName());
                resp.setMobile(customerUserInfo.getPhone());
            }
            String flagName = flagNameMap.get(e.getShareCustomerCode());
            if (ObjectUtils.isNotEmpty(flagName)){
                resp.setShareName(flagName);
            }
            //关联直播
            if (e.getEntranceCode() !=null &&MapUtils.isNotEmpty(liveSceneNameMap) &&liveSceneNameMap.containsKey(e.getEntranceCode())){
                String liveSceneName = liveSceneNameMap.get(e.getEntranceCode());
                if (ObjectUtils.isNotEmpty(liveSceneName)){
                    resp.setRelevanceLiveSceneName(liveSceneName);
                }
            }
            //关联线下课期
            if (MapUtils.isNotEmpty(offlineLessonNameMap)){
                if (e.getEntranceCode()!=null&&offlineLessonNameMap.containsKey(e.getEntranceCode())){
                    String offlineLessonName = offlineLessonNameMap.get(e.getEntranceCode());
                    if (ObjectUtils.isNotEmpty(offlineLessonName)){
                        resp.setRelevanceOfflineLessonName(offlineLessonName);
                    }
                }
            }
            return resp;
        }).collect(Collectors.toList());
    }


    private List<QuestionTrackingPageDTO> getQuestionTrackingListDTO(QuestionTrackingPageReq req) {
        //时间戳转换
        req.setGmtCreateBegin(DateUtil.timestampToLocalDateTime(req.getGmtCreateBeginLong()));
        req.setGmtCreateEnd(DateUtil.timestampToLocalDateTime(req.getGmtCreateEndLong()));
        req.setGmtModifiedBegin(DateUtil.timestampToLocalDateTime(req.getGmtModifiedBeginLong()));
        req.setGmtModifiedEnd(DateUtil.timestampToLocalDateTime(req.getGmtModifiedEndLong()));

        Map<String, Object> params = req.toBeanMap(QuestionTrackingPageReq.class, "qt.create_time");
        //根据客户名称查询客户customerCode
        if (StringUtils.isNotBlank(req.getShareCustomerName())) {
            List<String> shareCustomerCodes = titleMapper.getCustomerCodeListByName(req.getShareCustomerName());
            if (CollectionUtils.isEmpty(shareCustomerCodes)) {
                return Collections.emptyList();
            }
            params.put("shareCustomerCodes", shareCustomerCodes);
        }
        return questionTrackingMapper.questionTrackingList(params);
    }
    public List<ExportQuestionTrackingQuestionDimensionalityListResp> exportQuestionTrackingQuestionDimensionalityList(QuestionTrackingPageReq req) {
        List<QuestionTrackingPageResp> records = questionTrackingList(req);
        if (CollectionUtils.isEmpty(records)){
            return Collections.emptyList();
        }
        Map<String, Object> params = req.toBeanMap(QuestionTrackingPageReq.class);
        params.put("questionTrackingCodes",records.stream().map(QuestionTrackingPageResp::getQuestionTrackingCode).collect(Collectors.toList()));
        List<ExportQuestionTrackingQuestionDimensionalityListDTO> questionDimensionalityTestDTOS = questionTrackingMapper.exportQuestionTrackingQuestionDimensionalityTest(params);
        if (CollectionUtils.isEmpty(questionDimensionalityTestDTOS)){
            return Collections.emptyList();
        }
        //获取标记人姓名
        Map<String, String> flagNameMap = getFlagNameMap(questionDimensionalityTestDTOS.stream().map(ExportQuestionTrackingQuestionDimensionalityListDTO::getFlagCustomerCode).collect(Collectors.toList()));
        //返回参数转换
        Map<String, QuestionTrackingPageResp> pageRespMap = records.stream().collect(Collectors.toMap(QuestionTrackingPageResp::getQuestionTrackingCode, v -> v, (v1, v2) -> v1));
        //组装返回参数
        return questionDimensionalityTestDTOS.stream().map(e->{
            ExportQuestionTrackingQuestionDimensionalityListResp resp = CopierCopyUtils.convertTo(e, ExportQuestionTrackingQuestionDimensionalityListResp.class);
            QuestionTrackingPageResp questionTrackingPageResp = pageRespMap.get(e.getQuestionTrackingCode());
            if (ObjectUtils.isNotEmpty(questionTrackingPageResp)) {
                resp.setName(questionTrackingPageResp.getName());
                resp.setMobile(questionTrackingPageResp.getMobile());
                resp.setRelevanceLiveSceneName(questionTrackingPageResp.getRelevanceLiveSceneName());
                resp.setRelevanceOfflineLessonName(questionTrackingPageResp.getRelevanceOfflineLessonName());
            }
            String flagCustomerName = flagNameMap.get(e.getFlagCustomerCode());
            if(ObjectUtils.isNotEmpty(flagCustomerName)){
                resp.setFlagCustomerName(flagCustomerName);
            }
            if (e.getFlagTime()!=null){
                resp.setFlagTime(e.getFlagTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }
            resp.setStatusName(CommonConstant.YES.equals(e.getStatus()) ? "已解决" : "未解决");
            return resp;
        }).collect(Collectors.toList());

    }


    public Boolean deleteMyTestQuestionTrackingList(IDResponse req) {
        return questionTrackingMapper.lambdaUpdate()
                .set(QuestionTrackingDO::getDeleted,1)
                .eq(QuestionTrackingDO::getId, req.getId())
                .update();
    }

    public String isHaveQuestionTracking(IsHaveQuestionTracking req) {
        QuestionTrackingDO questionTrackingDO = questionTrackingMapper.lambdaQuery()
                .eq(QuestionTrackingDO::getCustomerCode, req.getCustomerCode())
                .eq(QuestionTrackingDO::getEntranceCode, req.getLessonCode())
                .one();
        if (ObjectUtils.isEmpty(questionTrackingDO)){
            return null;
        }
        return questionTrackingDO.getCode();
    }

    public CheckCustomerIsHaveQuestionTrackingResp checkCustomerIsHaveQuestionTracking(CheckCustomerIsHaveQuestionTrackingReq req) {
        CheckCustomerIsHaveQuestionTrackingResp resp = new CheckCustomerIsHaveQuestionTrackingResp();
        LambdaQueryWrapper<QuestionTrackingDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(QuestionTrackingDO::getCustomerCode, req.getCustomerCode());
        if (req.getEntranceCode()!=null){
            queryWrapper.eq(QuestionTrackingDO::getEntranceCode, req.getEntranceCode());
        }else {
            queryWrapper.eq(QuestionTrackingDO::getEntranceSource, TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO);
        }
        QuestionTrackingDO trackingDO = questionTrackingMapper.getOne(queryWrapper);
        if (!ObjectUtils.isEmpty(trackingDO)){
            resp.setIsHaveQuestionTracking(CommonConstant.YES);
            resp.setQuestionTrackingCode(trackingDO.getCode());
        }else {
            resp.setIsHaveQuestionTracking(CommonConstant.NO);
        }
        return resp;
    }

    public Boolean lessonNoSubmitTrackingPush(BaseRequest req) {
        //List<GetAnswerTrackingLessonResp> trackingLessonResps = offLineLessonFeignApi.getAnswerTrackingLesson(new CodeEntity("1")).data();
        //if (CollectionUtils.isEmpty(trackingLessonResps)){
        //    return Boolean.FALSE;
        //}
        ////需要发送消息的客户
        //Map<String, List<String>> questionTrackingMap = getNeedSendMessageCustomerCodes(trackingLessonResps);
        //List<SendVoteOrPaperMessageReq> reqList = new ArrayList<>();
        //trackingLessonResps.forEach(e->{
        //    if (CollectionUtils.isEmpty(e.getCustomerCodes())) {
        //        return;
        //    }
        //    SendVoteOrPaperMessageReq sendVoteOrPaperMessageReq = new SendVoteOrPaperMessageReq();
        //    if (questionTrackingMap.containsKey(e.getLessonCode())) {
        //        //需要发送消息的客户
        //        List<String> questionCustomerCodes = questionTrackingMap.get(e.getLessonCode());
        //        if (CollectionUtils.isNotEmpty(questionCustomerCodes)) {
        //            List<String> needCustomerCodes = e.getCustomerCodes().stream().filter(f -> !questionCustomerCodes.contains(f)).collect(Collectors.toList());
        //            sendVoteOrPaperMessageReq.setCustomerCodeList(needCustomerCodes);
        //        }
        //    } else {
        //        sendVoteOrPaperMessageReq.setCustomerCodeList(e.getCustomerCodes());
        //    }
        //    sendVoteOrPaperMessageReq.setRelationCode(e.getLessonCode());
        //    sendVoteOrPaperMessageReq.setLiveOrCourseName(e.getLessonName());
        //    sendVoteOrPaperMessageReq.setEntranceCode(e.getLessonCode());
        //    sendVoteOrPaperMessageReq.setEntranceSource(TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON);
        //    sendVoteOrPaperMessageReq.setMessageTemplateEnum(MessageTemplateEnum.CUSTOMER_LESSON_NOT_COMMIT_QUESTION_MESSAGE);
        //    reqList.add(sendVoteOrPaperMessageReq);
        //});
        //return paperService.sendVoteOrPaperMessage(reqList);
        return Boolean.TRUE;
    }


    public Boolean lessonSubmitTrackingPush(BaseRequest req) {
        //List<GetAnswerTrackingLessonResp> trackingLessonResps = offLineLessonFeignApi.getAnswerTrackingLesson(new CodeEntity("2")).data();
        //if (CollectionUtils.isEmpty(trackingLessonResps)) {
        //    return Boolean.FALSE;
        //}
        //Map<String, GetAnswerTrackingLessonResp> lessonRespMap = trackingLessonResps.stream().collect(Collectors.toMap(GetAnswerTrackingLessonResp::getLessonCode, v -> v, (v1, v2) -> v1));
        //
        ////需要发送消息的客户
        //List<String> lessonCodes = trackingLessonResps.stream().map(GetAnswerTrackingLessonResp::getLessonCode).collect(Collectors.toList());
        //List<QuestionTrackingDO> questionTrackingDOS = questionTrackingMapper.lambdaQuery()
        //        .in(QuestionTrackingDO::getEntranceCode, lessonCodes)
        //        .list();
        //if (CollectionUtils.isEmpty(questionTrackingDOS)) {
        //    return Boolean.FALSE;
        //}
        //List<SendVoteOrPaperMessageReq> sendVoteOrPaperMessageReqs = questionTrackingDOS.stream().map(e -> {
        //    SendVoteOrPaperMessageReq sendVoteOrPaperMessageReq = new SendVoteOrPaperMessageReq();
        //    sendVoteOrPaperMessageReq.setCustomerCode(e.getCustomerCode());
        //    sendVoteOrPaperMessageReq.setRelationCode(e.getCode());
        //    sendVoteOrPaperMessageReq.setMessageTemplateEnum(MessageTemplateEnum.CUSTOMER_LESSON_COMMIT_QUESTION_MESSAGE);
        //    if (lessonRespMap.containsKey(e.getEntranceCode())) {
        //        String lessonName = lessonRespMap.get(e.getEntranceCode()).getLessonName();
        //        if (lessonName != null) {
        //            sendVoteOrPaperMessageReq.setLiveOrCourseName(lessonName);
        //        }
        //    }
        //    return sendVoteOrPaperMessageReq;
        //}).collect(Collectors.toList());
        //return paperService.sendVoteOrPaperMessage(sendVoteOrPaperMessageReqs);
        return Boolean.TRUE;
    }

    public List<GetQuestionTrackingPageByLessonCodeResp> getQuestionTrackingPageByLessonCode(String lessonCode) {

        List<QuestionTrackingDO> questionTrackingDOS = questionTrackingMapper.lambdaQuery()
                .eq(QuestionTrackingDO::getEntranceCode, lessonCode)
                .eq(QuestionTrackingDO::getEntranceSource, TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON)
                .list();
        if (CollectionUtils.isEmpty(questionTrackingDOS)){
            return Collections.emptyList();
        }
        List<String> customerCodes = questionTrackingDOS.stream().map(QuestionTrackingDO::getCustomerCode).collect(Collectors.toList());
        List<String> questionTrackingCodes = questionTrackingDOS.stream().map(QuestionTrackingDO::getCode).collect(Collectors.toList());
        Map<String, List<QuestionTrackingDtlDO>> questionTrackingMap = questionTrackingDtlMapper.lambdaQuery()
                .in(QuestionTrackingDtlDO::getQuestionTrackingCode, questionTrackingCodes).list()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(QuestionTrackingDtlDO::getQuestionTrackingCode));
        Map<String, String> customerMap = titleMapper.getCustomerInfo(customerCodes)
                .stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, GetCustomerKeyInfoFeignResp::getCustomerName, (v1, v2) -> v1));
        return questionTrackingDOS.stream().map(e->{
            GetQuestionTrackingPageByLessonCodeResp resp = new GetQuestionTrackingPageByLessonCodeResp();
            if (customerMap.containsKey(e.getCustomerCode())){
                resp.setCustomerName(customerMap.get(e.getCustomerCode()));
            }
            if (questionTrackingMap.containsKey(e.getCode())){
                List<QuestionTrackingDtlDO> questionNameList = questionTrackingMap.get(e.getCode());
                if (CollectionUtils.isNotEmpty(questionNameList)){
                    resp.setQuestionNameList(questionNameList.stream().map(o-> CopierCopyUtils.convertTo(o,QuestionTrackingDtl.class))
                            .sorted(Comparator.comparing(QuestionTrackingDtl::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
                            .collect(Collectors.toList()));
                }
            }
            resp.setSubmitTime(e.getCreateTime());
            return resp;
        }).sorted(Comparator.comparing(GetQuestionTrackingPageByLessonCodeResp::getSubmitTime,Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collect(Collectors.toList());
    }

    public List<CheckQuestionTrackingDetailUerLecturerResp> checkQuestionTrackingDetailUerLecturer(CheckQuestionTrackingDetailUerLecturerReq req) {
        List<String> customerCodes = new ArrayList<>();
        if (req.getCustomerName()!=null){
            customerCodes = titleMapper.getCustomerCodeListByName(req.getCustomerName());
            if (CollectionUtils.isEmpty(customerCodes)){
                return Collections.emptyList();
            }
        }
        IPage<CheckQuestionTrackingDetailUerLecturerDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(CheckQuestionTrackingDetailUerLecturerReq.class);
        params.put("customerCodes",customerCodes);
        page = questionTrackingMapper.checkQuestionTrackingDetailUerLecturer(page,params);
        if (CollectionUtils.isEmpty(page.getRecords())){
            return Collections.emptyList();
        }
        //获取客户信息
        Map<String, GetCustomerKeyInfoFeignResp> customerInfoMap = new HashMap<>();
        customerCodes = page.getRecords().stream().map(CheckQuestionTrackingDetailUerLecturerDTO::getCustomerCode).collect(Collectors.toList());
        List<GetCustomerKeyInfoFeignResp> data = titleMapper.getCustomerInfo(customerCodes);
        if (CollectionUtils.isNotEmpty(data)){
            customerInfoMap = data.stream().collect(Collectors.toMap(GetCustomerKeyInfoFeignResp::getCustomerCode, v -> v, (k1, k2) -> k2));
        }
        Map<String, GetCustomerKeyInfoFeignResp> finalCustomerInfoMap = customerInfoMap;
        return page.convert(e -> {
            CheckQuestionTrackingDetailUerLecturerResp resp = CopierCopyUtils.convertTo(e, CheckQuestionTrackingDetailUerLecturerResp.class);
            resp.setStatusName(systemCacheService.getDictNameByCode(resp.getStatus()));
            if (MapUtils.isNotEmpty(finalCustomerInfoMap) && finalCustomerInfoMap.containsKey(e.getCustomerCode())) {
                GetCustomerKeyInfoFeignResp customerKeyInfoFeignResp = finalCustomerInfoMap.get(e.getCustomerCode());
                if (customerKeyInfoFeignResp != null) {
                    resp.setCustomerName(customerKeyInfoFeignResp.getCustomerName());
                }
            }
            if (CollectionUtils.isNotEmpty(e.getSubQuestionTrackingInfoDTOList())) {
                resp.setUaQuestionInfos(e.getSubQuestionTrackingInfoDTOList().stream().map(o -> CopierCopyUtils.convertTo(o, UaQuestionInfo.class))
                        .sorted(Comparator.comparing(UaQuestionInfo::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
                        .collect(Collectors.toList()));
                //进度
                long solveCount = e.getSubQuestionTrackingInfoDTOList().stream().filter(f -> CommonConstant.YES.equals(f.getStatus())).count();
                resp.setSchedule(solveCount + "/" + e.getSubQuestionTrackingInfoDTOList().size());
            }
            return resp;
        }).getRecords();
    }

    public GetCustomerTrackingBoardDataResp getCustomerTrackingBoardData(String lessonCode) {
        GetCustomerTrackingBoardDataResp resp = new GetCustomerTrackingBoardDataResp();
        List<QuestionTrackingDO> questionTrackingDOS = questionTrackingMapper.lambdaQuery()
                .select(QuestionTrackingDO::getCode)
                .eq(QuestionTrackingDO::getEntranceSource, TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON)
                .eq(QuestionTrackingDO::getEntranceCode, lessonCode)
                .list();
        if (CollectionUtils.isNotEmpty(questionTrackingDOS)) {
            resp.setSubmitCustomerNum(questionTrackingDOS.size());
            List<String> questionTrackingCodes = questionTrackingDOS.stream().map(QuestionTrackingDO::getCode).collect(Collectors.toList());
            List<QuestionTrackingDtlDO> questionTrackingDtlDOS = questionTrackingDtlMapper.lambdaQuery()
                    .in(QuestionTrackingDtlDO::getQuestionTrackingCode, questionTrackingCodes)
                    .list();
            if (CollectionUtils.isNotEmpty(questionTrackingCodes)) {
                resp.setSubmitQuestionTrackingNum(questionTrackingDtlDOS.size());
                resp.setResolvedNum((int) questionTrackingDtlDOS.stream().filter(f -> CommonConstant.YES.equals(f.getStatus())).count());
                resp.setUnResolvedNum((int) questionTrackingDtlDOS.stream().filter(f -> CommonConstant.NO.equals(f.getStatus())).count());
            }
        }
        return resp;
    }

    public GetCustomerTrackingTopAndTermsResp getCateQuestionTrackingByLessonCode(String lessonCode) {

        List<GetQuestionTrackingTopDTO> qtds = questionTrackingMapper.getCustomerTrackingTop(lessonCode);
        List<GetCustomerTrackingTopResp> gcttrList = CopierCopyUtils.convertTo(qtds, GetCustomerTrackingTopResp.class);
        GetCustomerTrackingTopAndTermsResp gcttatr = new GetCustomerTrackingTopAndTermsResp();

        for (GetCustomerTrackingTopResp qtd : gcttrList) {
            Map<String, Integer> wordMap = getWordFrequency(qtd.getQuestionName());
            qtd.setTermsMap(wordMap);

            for(String term : wordMap.keySet()){
                gcttatr.getTermsMap().put(term, wordMap.getOrDefault(term, 0) + gcttatr.getTermsMap().getOrDefault(term, 0));
            }
        }

        // 计算两两相似度
        Set<String> tmpSet = new HashSet<>();
        for (int i = 0; i < gcttrList.size(); i++) {
            GetCustomerTrackingTopResp gcttr = gcttrList.get(i);
            if(tmpSet.contains(gcttr.getQuestionName()))
                continue;
            for (int j = i + 1; j < gcttrList.size(); j++) {
                GetCustomerTrackingTopResp childGqttd = gcttrList.get(j);
                double similarity = cosineSimilarity(gcttr.getTermsMap(), childGqttd.getTermsMap());

                if(similarity > 0.40) {
                    if(gcttr.getChildrenList() == null)
                        gcttr.setChildrenList(new ArrayList<>());
                    gcttr.getChildrenList().add(childGqttd);
                    tmpSet.add(childGqttd.getQuestionName());
//                    System.out.println(similarity);
                }
            }
        }

        Collections.sort(gcttrList);
        if(gcttrList.size() > 10)
            gcttrList = gcttrList.subList(0, 10);

        gcttatr.setGetCustomerTrackingTopResps(gcttrList);

        return gcttatr;

    }

    public List<String> getCustomerAllQuestionByCourseCode(String courseCode,String customerCode) {
        //List<String> lessonCodes = offLineLessonFeignApi.getLessonByCourseCode(new CodeEntity(courseCode)).data();
        //if (CollectionUtils.isEmpty(lessonCodes)){
        //    return Collections.emptyList();
        //}
        //return questionTrackingMapper.getCustomerAllQuestionByCourseCode(lessonCodes,customerCode);
        return Collections.emptyList();
    }

    public Boolean appHomePageFillQuestion(AppHomePageFillQuestionReq req,Long userId) {
        //查看此客户此课期下是否有问题跟踪
        QuestionTrackingDO questionTrackingDO = questionTrackingMapper.lambdaQuery()
                .select(QuestionTrackingDO::getCode)
                .eq(QuestionTrackingDO::getCustomerCode, req.getCustomerCode())
                .eq(QuestionTrackingDO::getEntranceCode, req.getLessonCode())
                .one();
        if (ObjectUtils.isEmpty(questionTrackingDO)){
            //新建
            AddQuestionTrackingReq addQuestionTrackingReq = new AddQuestionTrackingReq();
            addQuestionTrackingReq.setCustomerCode(req.getCustomerCode());
            addQuestionTrackingReq.setCustomerUserId(userId);
            addQuestionTrackingReq.setEntranceSource(TitleConstant.EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON);
            addQuestionTrackingReq.setEntranceCode(req.getLessonCode());
            List<AddTrackingQuestion> questions = new ArrayList<>();
            AddTrackingQuestion question = new AddTrackingQuestion();
            question.setQuestionName(req.getQuestionName());
            question.setSort(1);
            questions.add(question);
            addQuestionTrackingReq.setAddTrackingQuestions(questions);
            addQuestionTracking(addQuestionTrackingReq, userId);
        }else {
            //修改
            QuestionTrackingDtlDO trackingDtlDO = questionTrackingDtlMapper.lambdaQuery()
                    .select(QuestionTrackingDtlDO::getSort)
                    .eq(QuestionTrackingDtlDO::getQuestionTrackingCode, questionTrackingDO.getCode())
                    .orderByDesc(QuestionTrackingDtlDO::getSort)
                    .one();
            QuestionTrackingDtlDO questionTrackingDtlDO = new QuestionTrackingDtlDO();
            questionTrackingDtlDO.setCode(CodeGenerator.TITLE_BANK_QUESTION_TRACKING_DTL_CODE.getCode());
            questionTrackingDtlDO.setCreateBy(userId);
            questionTrackingDtlDO.setCreateTime(LocalDateTime.now());
            questionTrackingDtlDO.setQuestionName(req.getQuestionName());
            questionTrackingDtlDO.setStatus(CommonConstant.NO);
            questionTrackingDtlDO.setSort(!ObjectUtils.isEmpty(trackingDtlDO)&&!ObjectUtils.isEmpty(trackingDtlDO.getSort())?
                    trackingDtlDO.getSort()+1:1);
            questionTrackingDtlDO.setQuestionTrackingCode(questionTrackingDO.getCode());
            questionTrackingDtlMapper.save(questionTrackingDtlDO);
            //更新学员问题跟踪状态
            updateQuestionTrackingStatus(questionTrackingDO.getCode(), userId);
        }
        return Boolean.TRUE;
    }
}
