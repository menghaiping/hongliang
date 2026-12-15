package com.yoao.plugin.hl.service.reading;

import com.alibaba.fastjson.JSONObject;

import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Map;
import java.util.TreeMap;

/**
 * @Auther: admin
 * @Date: 2026/9/1 22:13
 * @Description: RemoteAsrClient - 音频ASR识别服务客户端
 */
public class RemoteAsrClient {


    /**
     * 调用ASR服务解析音频
     * @param audioUrl 音频文件URL
     * @return 解析后的文本，失败抛出异常
     */
    public static JSONObject callAsr(String audioUrl, String asrUrl, String signKey) {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(30))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();

            // 1. 获取远程音频流
            HttpRequest downloadRequest = HttpRequest.newBuilder()
                    .uri(URI.create(audioUrl))
                    .timeout(Duration.ofMinutes(3))
                    .GET()
                    .build();

            HttpResponse<InputStream> downloadResponse = client.send(
                    downloadRequest,
                    HttpResponse.BodyHandlers.ofInputStream()
            );

            if (downloadResponse.statusCode() < 200
                    || downloadResponse.statusCode() >= 300) {
                downloadResponse.body().close();
                throw new IllegalStateException(
                        "下载音频失败，HTTP状态码：" + downloadResponse.statusCode()
                );
            }

            String contentType = downloadResponse.headers()
                    .firstValue("Content-Type")
                    .map(value -> value.split(";")[0].trim())
                    .orElse("audio/mpeg");

            String filename = getFilename(audioUrl);
            String timestamp = String.valueOf(System.currentTimeMillis());

            Map<String, String> signParams = new TreeMap<>();
            signParams.put("timestamp", timestamp);
            String signature = generateSign(signParams, signKey);

            String requestUrl = asrUrl
                    + "?timestamp=" + encode(timestamp)
                    + "&signature=" + encode(signature);

            // 2. 将远程响应流直接转发给音频识别接口
            try (InputStream audioStream = downloadResponse.body()) {
                // 先将音频流读入字节数组，避免InputStream只能读取一次的问题
                byte[] audioBytes = audioStream.readAllBytes();

                HttpRequest asrRequest = HttpRequest.newBuilder()
                        .uri(URI.create(requestUrl))
                        .timeout(Duration.ofMinutes(15))
                        .header("Content-Type", contentType)
                        .header("X-Audio-Filename", filename)
                        .POST(HttpRequest.BodyPublishers.ofByteArray(audioBytes))
                        .build();

                HttpResponse<String> asrResponse = client.send(
                        asrRequest,
                        HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
                );

                if (asrResponse.statusCode() != 200) {
                    throw new IllegalStateException("ASR服务返回错误，HTTP状态码：" + asrResponse.statusCode());
                }

                return JSONObject.parseObject(asrResponse.body());
            }
        } catch (Exception e) {
            throw new RuntimeException("调用ASR服务失败: " + e.getMessage(), e);
        }
    }

    private static String getFilename(String url) {
        String path = URI.create(url).getPath();
        int index = path.lastIndexOf('/');
        String filename = index >= 0 ? path.substring(index + 1) : path;
        return filename.isBlank() ? "audio.mp3" : filename;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String generateSign(Map<String, String> params, String signKey)
            throws Exception {
        TreeMap<String, String> sorted = new TreeMap<>(params);
        sorted.remove("signature");

        StringBuilder content = new StringBuilder();
        for (Map.Entry<String, String> entry : sorted.entrySet()) {
            if (!content.isEmpty()) {
                content.append("&");
            }
            content.append(entry.getKey())
                    .append("=")
                    .append(entry.getValue());
        }
        content.append("&key=").append(signKey);

        byte[] digest = MessageDigest.getInstance("MD5").digest(
                content.toString().getBytes(StandardCharsets.UTF_8)
        );

        StringBuilder hex = new StringBuilder();
        for (byte value : digest) {
            hex.append(String.format("%02x", value & 0xff));
        }
        return hex.toString();
    }


    private static final String REMOTE_AUDIO_URL =
            "https://f-test.youao.com/seeyou/public/system/common/20261029/374031574364196864.mp3";

    private static final String ASR_URL =
            "http://10.110.1.16:5000/discern_auto";

    private static final String SIGN_KEY = "2025@dnyh6688";

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        // 1. 获取远程音频流
        HttpRequest downloadRequest = HttpRequest.newBuilder()
                .uri(URI.create(REMOTE_AUDIO_URL))
                .timeout(Duration.ofMinutes(3))
                .GET()
                .build();

        HttpResponse<InputStream> downloadResponse = client.send(
                downloadRequest,
                HttpResponse.BodyHandlers.ofInputStream()
        );

        if (downloadResponse.statusCode() < 200
                || downloadResponse.statusCode() >= 300) {
            downloadResponse.body().close();
            throw new IllegalStateException(
                    "下载音频失败，HTTP状态码：" + downloadResponse.statusCode()
            );
        }

        String contentType = downloadResponse.headers()
                .firstValue("Content-Type")
                .map(value -> value.split(";")[0].trim())
                .orElse("audio/mpeg");

        String filename = getFilename(REMOTE_AUDIO_URL);
        String timestamp = String.valueOf(System.currentTimeMillis());

        Map<String, String> signParams = new TreeMap<>();
        signParams.put("timestamp", timestamp);
        String signature = generateSign(signParams, SIGN_KEY);

        String requestUrl = ASR_URL
                + "?timestamp=" + encode(timestamp)
                + "&signature=" + encode(signature);

        // 2. 将远程响应流直接转发给音频识别接口
        try (InputStream audioStream = downloadResponse.body()) {
            // 先将音频流读入字节数组，避免InputStream只能读取一次的问题
            byte[] audioBytes = audioStream.readAllBytes();
            System.out.println("音频数据大小: " + audioBytes.length + " bytes");
            System.out.println("准备连接ASR服务: " + requestUrl);

            HttpRequest asrRequest = HttpRequest.newBuilder()
                    .uri(URI.create(requestUrl))
                    .timeout(Duration.ofMinutes(15))
                    .header("Content-Type", contentType)
                    .header("X-Audio-Filename", filename)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(audioBytes))
                    .build();

            try {
                HttpResponse<String> asrResponse = client.send(
                        asrRequest,
                        HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
                );

                System.out.println("HTTP Status: " + asrResponse.statusCode());
                System.out.println("原始响应-Response-body: " + asrResponse.body());

                JSONObject json = JSONObject.parseObject(asrResponse.body());
                System.out.println("Response-json: " + json);

                // 检查返回码
                Integer code = json.getInteger("code");
                if (code == null || code != 0) {
                    System.err.println("ASR服务返回错误，code: " + code);
                    return;
                }

                // 从 data 数组中获取第一个元素的 text 字段
                com.alibaba.fastjson.JSONArray dataArray = json.getJSONArray("data");
                if (dataArray == null || dataArray.isEmpty()) {
                    System.err.println("data 数组为空");
                    return;
                }

                JSONObject firstItem = dataArray.getJSONObject(0);
                String japaneseText = firstItem.getString("text");

                System.out.println("识别内容: " + japaneseText);
            } catch (java.net.ConnectException e) {
                System.err.println("无法连接到ASR服务: " + requestUrl);
                System.err.println("请检查:");
                System.err.println("1. 服务是否启动: http://10.110.1.16:5101");
                System.err.println("2. 网络是否可达（ping 10.110.1.16）");
                System.err.println("3. 端口5101是否开放");
                throw e;
            }
        }
    }


}
