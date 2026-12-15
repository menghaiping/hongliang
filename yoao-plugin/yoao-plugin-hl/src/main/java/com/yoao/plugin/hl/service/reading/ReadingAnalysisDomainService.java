package com.yoao.plugin.hl.service.reading;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.utils.Signature;
import com.yoao.boot.utils.WebUtils;
import com.yoao.plugin.hl.config.AudioProperties;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.entity.reading.Reading;
import com.yoao.plugin.hl.entity.reading.ReadingAnalysis;
import com.yoao.plugin.hl.mapper.reading.ReadingAnalysisMapper;
import com.yoao.plugin.hl.vo.reading.AnalysisResultView;
import com.yoao.plugin.hl.vo.reading.AudioAnalysisView;
import com.yoao.plugin.hl.vo.reading.CheckReadingView;
import com.yoao.plugin.hl.vo.reading.SensitiveResultView;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.core.env.Environment;
// import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @ClassName ReadingAnalysisDomainService
 * @Author CYS
 * @Date 2026/8/31 14:46
 * @Description
 **/
@Slf4j
@Service
public class ReadingAnalysisDomainService {

    @Autowired
    private AudioProperties audioProperties;

    @Autowired
    private ReadingAnalysisMapper readingAnalysisMapper;

    // @Autowired
    // private Environment environment;


    public CheckReadingView checkSensitiveWords(Reading entity) {
        //中文音频解析
//        AnalysisResultView analysisResultView = analysisAudio(entity.getCode(), entity.getReadFilePath(), entity.getManuscriptContent());
        //通用音频解析
        AnalysisResultView analysisResultView = commonAnalysisAudio(entity.getCode(), entity.getReadFilePath());

        CheckReadingView checkReadingView = new CheckReadingView();
        BeanUtils.copyProperties(analysisResultView, checkReadingView);
        // 识别到文本内容才进行敏感词检测
        String result = analysisResultView.getResult();
        if (StringUtils.isNotBlank(result)) {
            checkReadingView.setSensitiveResult(
                    //调用敏感词检测接口
                    detectSensitiveWords(result, entity.getCode())
            );
        }
        return checkReadingView;
    }

    /**
     * 通用音频解析
     *
     * @param readingCode  朗读编码
     * @param readFilePath 音频文件路径
     * @return 解析结果
     */
    private AnalysisResultView commonAnalysisAudio(String readingCode, String readFilePath) {
        // 测试环境通过内网地址访问音频文件，避免域名回环，保留原路径和查询参数。
        // if (environment.acceptsProfiles(Profiles.of(GlobalConstant.Env.TEST))) {
        //     readFilePath = readFilePath.replaceFirst("(?i)^https?://[^/?#]+", "http://10.110.0.174:1000");
        // }
        log.info("开始音频解析，readingCode={}, url={}", readingCode, readFilePath);

        long startTime = System.currentTimeMillis();
        JSONObject jsonObject = null;
        String resultText = "";
        boolean isSuccess = false;
        String failReason = null;

        try {
            // 调用远程ASR服务
            jsonObject = callAsrService(readFilePath);
            resultText = extractAndNormalizeText(jsonObject);
            isSuccess = true;

        } catch (Exception e) {
            failReason = "调用ASR服务异常：" + e.getMessage();
            log.error("音频解析异常，readingCode={}, 异常：{}", readingCode, e.getMessage(), e);
        } finally {
            // 统一保存解析数据（成功或失败都保存）
            saveCommonAnalysisData(readingCode, readFilePath, jsonObject, resultText, isSuccess, failReason);

            long costTime = System.currentTimeMillis() - startTime;
            log.info("音频解析完成，readingCode={}, 耗时={}ms, 成功={}", readingCode, costTime, isSuccess);
        }

        return new AnalysisResultView(isSuccess, resultText);
    }

    /**
     * 调用ASR服务
     */
    private JSONObject callAsrService(String audioUrl) {
        JSONObject jsonObject = RemoteAsrClient.callAsr(
                audioUrl,
                audioProperties.getJapaneseDiscernUrl(),
                audioProperties.getJapaneseSignKey()
        );

        if (jsonObject == null) {
            throw new IllegalStateException("ASR服务返回结果为空");
        }

        // 检查返回码和消息
        Integer code = jsonObject.getInteger("code");
        String msg = jsonObject.getString("msg");
        if (GlobalConstant.Number.ZERO_INT != code || !"ok".equals(msg)) {
            throw new IllegalStateException("ASR服务返回错误，code: " + code + ", msg: " + msg);
        }

        return jsonObject;
    }

    /**
     * 提取解析文本
     * data 不存在/为空，或首个元素缺失 text 时，返回空字符串
     */
    private String extractAndNormalizeText(JSONObject jsonObject) {
        JSONArray dataArray = jsonObject.getJSONArray("data");
        if (CollectionUtils.isEmpty(dataArray)) {
            return "";
        }

        JSONObject firstItem = dataArray.getJSONObject(0);
        if (firstItem == null) {
            return "";
        }

        return StringUtils.defaultString(firstItem.getString("text"));
    }

    /**
     * 解析音频（中文）
     *
     * @return
     */
    public AnalysisResultView analysisAudio(String readingCode, String url, String content) {
        log.info("解析音频请求参数：url={}, readingCode={}", url, readingCode);

        // 构建请求参数
        Map<String, Object> paramMap = buildRequestParam(url, content);

        // 调用音频解析接口
        JSONObject jsonObject = callAudioAnalysisApi(paramMap);
        boolean isSuccess = jsonObject != null;
        String failReason = null;

        // 解析返回结果
        List<AudioAnalysisView> audioAnalysisList = parseAudioAnalysisResult(jsonObject);
        if (jsonObject != null) {
            Integer code = jsonObject.getInteger("code");
            String msg = jsonObject.getString("msg");
            if (GlobalConstant.Number.ZERO_INT != code || !"ok".equals(msg)) {
                failReason = "接口返回异常：code=" + code + ", msg=" + msg;
            }
        } else {
            failReason = "调用音频解析接口失败";
        }

        // 拼接解析文本
        String resultText = buildResultText(audioAnalysisList);

        // 保存解析数据
        saveAnalysisData(readingCode, paramMap, jsonObject, resultText, isSuccess, failReason);

        return new AnalysisResultView(isSuccess, resultText);
    }

    /**
     * 构建请求参数
     */
    private Map<String, Object> buildRequestParam(String url, String content) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("url", url);
        paramMap.put("model", audioProperties.getModel());
        paramMap.put("language", null);
        paramMap.put("response_format", audioProperties.getResponseFormat());
        paramMap.put("manuscript_content", content);
        String signature = Signature.sign(paramMap, audioProperties.getSignKey(), Signature.MD5_KEY);
        paramMap.put("signature", signature);
        return paramMap;
    }

    /**
     * 调用音频解析接口
     */
    private JSONObject callAudioAnalysisApi(Map<String, Object> paramMap) {
        long startTime = System.currentTimeMillis();
        try {
            log.info("调用解析音频请求参数：param={}, discernUrl={}",
                    JSONObject.toJSONString(paramMap), audioProperties.getDiscernUrl());
            // 超时时间：连接超时和读取超时均为5分钟
            int timeoutMs = 5 * 60 * 1000;
            String response = WebUtils.doPost(audioProperties.getDiscernUrl(), paramMap, timeoutMs, timeoutMs);
            long costTime = System.currentTimeMillis() - startTime;
            log.info("调用解析音频成功，耗时：{}ms", costTime);
            return JSONObject.parseObject(response);
        } catch (IOException e) {
            long costTime = System.currentTimeMillis() - startTime;
            log.error("调用解析音频失败，耗时：{}ms，异常：{}", costTime, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 解析音频分析结果
     */
    private List<AudioAnalysisView> parseAudioAnalysisResult(JSONObject jsonObject) {
        if (jsonObject == null) {
            return Lists.newArrayList();
        }

        Integer code = jsonObject.getInteger("code");
        String msg = jsonObject.getString("msg");

        if (GlobalConstant.Number.ZERO_INT != code || !"ok".equals(msg)) {
            log.warn("音频解析接口返回异常：code={}, msg={}", code, msg);
            return Lists.newArrayList();
        }

        JSONArray audioJsonArray = jsonObject.getJSONArray("data");
        if (CollectionUtils.isEmpty(audioJsonArray)) {
            log.warn("音频解析接口返回data为空或空数组");
            return Lists.newArrayList();
        }

        // 检查是否为空对象数组 [{}] 或 [{}, {}, ...]
        boolean allEmpty = true;
        for (int i = 0; i < audioJsonArray.size(); i++) {
            JSONObject item = audioJsonArray.getJSONObject(i);
            // 只要有一个非空对象，就不是全部为空
            if (item != null && !item.isEmpty()) {
                allEmpty = false;
                break;
            }
        }

        if (allEmpty) {
            log.warn("音频解析接口返回空对象数组，size={}", audioJsonArray.size());
            return Lists.newArrayList();
        }

        log.info("调用解析音频成功，返回数据条数：{}", audioJsonArray.size());
        return audioJsonArray.toJavaList(AudioAnalysisView.class);
    }

    /**
     * 检测敏感词
     * <p>
     * 调用远程敏感词检测服务，解析响应：sensitive==true 时返回命中原因 reason；
     * 并将本次检测结果（请求文本 + 服务端响应JSON）写入 t_reading_analysis，
     * analysis_type 固定为 {@link CommonConstant#DICT_AUDIO_ANALYSIS_TYPE_SPEECH_RECOGNITION}。
     * </p>
     *
     * @param text        待检测文本
     * @param readingCode 朗读编码（用于关联 t_reading_analysis.analysis_type=SPEECH_RECOGNITION 记录）
     * @return 敏感词检测结果；命中时 sensitive=true 且 reason 为命中说明，未命中/调用失败时 sensitive=false
     */
    private SensitiveResultView detectSensitiveWords(String text, String readingCode) {
        if (StringUtils.isBlank(text)) {
            return new SensitiveResultView(false, null);
        }

        // 1. 调用敏感词检测接口（内部已 try-catch，失败返回 {"code":-1,...}）
        JSONObject jsonObject = RemoteSensitiveWordsClient.checkSensitiveWords(
                text,
                audioProperties.getSensitiveWordsUrl(),
                audioProperties.getSensitiveWordsSignKey()
        );

        // 2. 解析响应：{code, msg, data:{reason, words, categories, sensitive}}
        Integer code = jsonObject != null ? jsonObject.getInteger("code") : null;
        String msg = jsonObject != null ? jsonObject.getString("msg") : null;
        boolean isSuccess = code != null && code == 0 && "ok".equals(msg);

        String reason = null;
        boolean sensitive = false;
        if (jsonObject != null) {
            JSONObject data = jsonObject.getJSONObject("data");
            if (data != null) {
                reason = data.getString("reason");
                sensitive = Boolean.TRUE.equals(data.getBoolean("sensitive"));
            }
        }

        // 3. 统一保存检测结果到 t_reading_analysis（成功/失败都保存）
        String failReason = null;
        if (!isSuccess) {
            failReason = "敏感词检测服务返回异常，code=" + code + ", msg=" + msg;
        }
        saveSensitiveWordsAnalysisData(readingCode, text, jsonObject,
                isSuccess, failReason, sensitive, reason);

        log.info("敏感词检测完成，readingCode={}, isSuccess={}, sensitive={}, reason={}",
                readingCode, isSuccess, sensitive, reason);

        // 4. 命中敏感词时返回 true + reason，否则返回 false
        return new SensitiveResultView(sensitive, reason);
    }

    /**
     * 保存敏感词检测结果
     *
     * @param readingCode  朗读编码
     * @param text         请求文本（写入 request_param）
     * @param responseJson 敏感词服务返回的完整JSON（写入 analysis_param）
     * @param isSuccess    调用是否成功（code=0 且 msg=ok）
     * @param failReason   失败原因；成功时为 null
     * @param sensitive    是否命中敏感词
     * @param reason       服务端 reason 文本（命中时写入 text_content）
     */
    private void saveSensitiveWordsAnalysisData(String readingCode, String text,
                                                JSONObject responseJson, boolean isSuccess,
                                                String failReason, boolean sensitive,
                                                String reason) {
        ReadingAnalysis readingAnalysis = new ReadingAnalysis();
        readingAnalysis.setCode(CodeGenerator.READING_ANALYSIS_CODE.getCode());
        readingAnalysis.setReadingCode(readingCode);
        // 请求参数：待检测原文文本
        readingAnalysis.setRequestParam(text);
        // 敏感词服务返回的完整响应JSON
        readingAnalysis.setAnalysisParam(responseJson != null ? responseJson.toJSONString() : null);
        // 命中敏感词时将 reason 写入 text_content（便于后续追溯）
        readingAnalysis.setTextContent(sensitive ? reason : null);
        readingAnalysis.setIsSuccess(isSuccess ? CommonConstant.YES : CommonConstant.NO);
        readingAnalysis.setFailReason(failReason);
        readingAnalysis.setAnalysisType(CommonConstant.DICT_AUDIO_ANALYSIS_TYPE_SPEECH_RECOGNITION);
        readingAnalysisMapper.insert(readingAnalysis);

        log.info("保存敏感词检测结果成功，readingCode={}, isSuccess={}, sensitive={}",
                readingCode, isSuccess, sensitive);
    }

    /**
     * 拼接解析文本
     */
    private String buildResultText(List<AudioAnalysisView> audioAnalysisList) {
        if (CollectionUtils.isEmpty(audioAnalysisList)) {
            return "";
        }

        return audioAnalysisList.stream()
                .sorted(Comparator.comparing(AudioAnalysisView::getLine))
                .map(AudioAnalysisView::getText)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining());
    }

    /**
     * 保存解析数据
     */
    private void saveAnalysisData(String readingCode, Map<String, Object> paramMap,
                                  JSONObject jsonObject, String resultText,
                                  boolean isSuccess, String failReason) {
        ReadingAnalysis readingAnalysis = new ReadingAnalysis();
        readingAnalysis.setCode(CodeGenerator.READING_ANALYSIS_CODE.getCode());
        readingAnalysis.setReadingCode(readingCode);
        readingAnalysis.setRequestParam(JSON.toJSONString(paramMap));
        readingAnalysis.setAnalysisParam(jsonObject != null ? jsonObject.toJSONString() : null);
        readingAnalysis.setTextContent(resultText);
        readingAnalysis.setIsSuccess(isSuccess ? CommonConstant.YES : CommonConstant.NO);
        readingAnalysis.setFailReason(failReason);
        readingAnalysis.setAnalysisType(CommonConstant.DICT_AUDIO_ANALYSIS_TYPE_TEXT_RECOGNITION);
        readingAnalysisMapper.insert(readingAnalysis);
    }

    /**
     * 保存通用音频解析数据
     */
    private void saveCommonAnalysisData(String readingCode, String audioUrl,
                                        JSONObject responseJson, String resultText,
                                        boolean isSuccess, String failReason) {
        ReadingAnalysis readingAnalysis = new ReadingAnalysis();
        readingAnalysis.setCode(CodeGenerator.READING_ANALYSIS_CODE.getCode());
        readingAnalysis.setReadingCode(readingCode);
        // 音频解析的请求参数（包含音频URL）
        readingAnalysis.setRequestParam(audioUrl);
        // ASR服务返回的响应JSON
        readingAnalysis.setAnalysisParam(responseJson != null ? responseJson.toJSONString() : null);
        readingAnalysis.setTextContent(resultText);
        readingAnalysis.setIsSuccess(isSuccess ? CommonConstant.YES : CommonConstant.NO);
        readingAnalysis.setFailReason(failReason);
        readingAnalysis.setAnalysisType(CommonConstant.DICT_AUDIO_ANALYSIS_TYPE_TEXT_RECOGNITION);
        readingAnalysisMapper.insert(readingAnalysis);

        log.info("保存音频解析数据成功，readingCode={}, isSuccess={}", readingCode, isSuccess);
    }
}
