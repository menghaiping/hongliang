package com.yoao.plugin.hl.service.reading;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;

/**
 * @Auther: admin
 * @Date: 2026/9/4
 * @Description: RemoteSensitiveWordsClient - 日语敏感词检测服务客户端
 * 对应接口：POST http://10.110.1.16:5000/check_sensitive_words
 * 签名规则：MD5("text=" + text + "&key=" + signKey)
 */
public class RemoteSensitiveWordsClient {

    /**
     * 敏感词检测服务地址
     */
    private static final String SENSITIVE_WORDS_URL =
            "http://10.110.1.16:5000/check_sensitive_words";
    /**
     * 签名 key
     */
    private static final String SIGN_KEY = "2025@dnyh6688";

    /**
     * 调用敏感词检测服务（内部捕获异常，不向上抛出）
     *
     * @param text    待检测文本
     * @param url     服务地址
     * @param signKey 签名key
     * @return 服务端响应JSON；调用失败时返回含 code=-1 与错误信息的JSON
     */
    public static JSONObject checkSensitiveWords(String text, String url, String signKey) {
        try {
            // 生成签名并组装请求体
            String signature = generateSign(text, signKey);

            JSONObject body = new JSONObject();
            body.put("text", text);
            body.put("signature", signature);

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(30))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofMinutes(1))
//                    .header("Authorization", "bearer " + token)
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toJSONString(), StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
            );

            if (response.statusCode() != 200) {
                throw new IllegalStateException("敏感词检测服务返回错误，HTTP状态码："
                        + response.statusCode() + ", body=" + response.body());
            }

            return JSON.parseObject(response.body());
        } catch (Exception e) {
            // 调用失败时打印堆栈并返回错误结果，避免异常向上抛出
            JSONObject error = new JSONObject();
            error.put("code", -1);
            error.put("msg", "调用敏感词检测服务异常: "
                    + (e.getMessage() != null ? e.getMessage() : e.toString()));
            return error;
        }
    }

    /**
     * 生成签名：MD5("text=" + text + "&key=" + signKey)
     */
    private static String generateSign(String text, String signKey) throws Exception {
        String content = "text=" + text + "&key=" + signKey;
        byte[] digest = MessageDigest.getInstance("MD5")
                .digest(content.getBytes(StandardCharsets.UTF_8));

        StringBuilder hex = new StringBuilder();
        for (byte value : digest) {
            hex.append(String.format("%02x", value & 0xff));
        }
        return hex.toString();
    }

    public static void main(String[] args) {
        try {
            // 与示例 curl 中相同的待检测文本
            String text = "草你妈靖国神社これはテストです。敏感词检测服务のテスト用の文章です。";

            // 校验签名与示例 curl 是否一致（d73bbba4f48dc3263c4c858f252761b8）
            String signature = generateSign(text, SIGN_KEY);
            System.out.println("请求签名 signature: " + signature);
            System.out.println("请求文本长度: " + text.length());

            JSONObject result = checkSensitiveWords(text, SENSITIVE_WORDS_URL, SIGN_KEY);
            System.out.println("敏感词检测结果: " + result);
        } catch (Exception e) {
            // main 兜底捕获，避免异常直接向上抛出导致程序中断
            e.printStackTrace();
        }
    }
}
