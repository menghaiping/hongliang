package com.yoao.boot.utils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.concurrent.TimeUnit;
import com.yoao.boot.file.config.VideoCompressCfg;

/**
 * @Auther: admin
 * @Date: 2026/7/21 10:38
 * @Description: VideoUtil - 使用FFmpeg命令行实现视频截图
 */
public class VideoUtil {

    // FFmpeg命令超时时间（秒）
    private static final int FFMPEG_TIMEOUT_SECONDS = 30;

    // 临时文件前缀
    private static final String VIDEO_TEMP_PREFIX = "video_";
    private static final String THUMBNAIL_TEMP_PREFIX = "thumbnail_";

    /**
     * 从远程视频截取封面，返回图片字节数组
     * @param videoUrl 远程视频地址
     * @param timestampSeconds 截图时间点（秒）
     * @param format 输出图片格式（如："jpg"、"png"）
     * @return 图片字节数组
     */
    public static byte[] captureThumbnailAsBytes(String videoUrl, double timestampSeconds, String format)
            throws Exception {
        Path tempVideoFile = null;
        Path tempImageFile = null;

        try {
            // 1. 创建临时文件
            tempVideoFile = Files.createTempFile(VIDEO_TEMP_PREFIX, ".mp4");
            tempImageFile = Files.createTempFile(THUMBNAIL_TEMP_PREFIX, "." + format);

            // 2. 下载远程视频到临时文件
            downloadVideoToFile(videoUrl, tempVideoFile);

            // 3. 使用FFmpeg截图
            executeFFmpegCommand(tempVideoFile.toString(), tempImageFile.toString(), timestampSeconds);

            // 4. 读取图片文件为字节数组
            return Files.readAllBytes(tempImageFile);

        } finally {
            // 5. 清理临时文件
            deleteFileSafely(tempVideoFile);
            deleteFileSafely(tempImageFile);
        }
    }

    /**
     * 从远程视频截取封面，返回Base64编码字符串
     * @param videoUrl 远程视频地址
     * @param timestampSeconds 截图时间点（秒）
     * @param format 输出图片格式（如："jpg"、"png"）
     * @return Base64编码的图片字符串（包含data:image前缀）
     */
    public static String captureThumbnailAsBase64(String videoUrl, double timestampSeconds, String format)
            throws Exception {
        // 1. 先获取图片字节数组
        byte[] imageBytes = captureThumbnailAsBytes(videoUrl, timestampSeconds, format);

        // 2. 转换为Base64
        String base64Image = Base64.getEncoder().encodeToString(imageBytes);

        // 3. 添加data:image前缀（方便前端直接使用）
        return String.format("data:image/%s;base64,%s", format.toLowerCase(), base64Image);
    }

    /**
     * 压缩视频文件。使用 H.264 重新编码并缩放分辨率、降低码率，
     * 同时通过 {@code -movflags +faststart} 让视频支持边下边播。
     * 具体编码参数（CRF / preset / 宽度 / 音频码率 / 超时）由 {@link VideoCompressCfg} 提供。
     *
     * @param inputPath  原始视频路径
     * @param outputPath 压缩后视频输出路径
     * @param cfg        压缩配置（建议由 FileCfg.videoCompress() 热读取）
     */
    public static void compressVideo(String inputPath, String outputPath, VideoCompressCfg cfg) throws Exception {
        if (!isFFmpegAvailable()) {
            throw new RuntimeException("未检测到可用的 FFmpeg 环境，无法进行视频压缩");
        }

        // 只缩小不放大：源宽度超过上限才缩放，避免小分辨率视频被强制拉大导致体积不减反增
        String scaleFilter = "scale=min(iw\\," + cfg.getMaxWidth() + "):-2";
        String[] command = {
                "ffmpeg", "-y",
                "-i", inputPath,
                "-c:v", "libx264",
                "-crf", String.valueOf(cfg.getCrf()),
                "-preset", cfg.getPreset(),
                "-vf", scaleFilter,
                "-c:a", "aac",
                "-b:a", cfg.getAudioBitrate(),
                "-movflags", "+faststart",
                outputPath
        };

        int exitCode = runCommand(command, cfg.getTimeoutSeconds());
        if (exitCode != 0) {
            // 部分视频无音轨，去掉音频参数后重试
            String[] fallbackCommand = {
                    "ffmpeg", "-y",
                    "-i", inputPath,
                    "-c:v", "libx264",
                    "-crf", String.valueOf(cfg.getCrf()),
                    "-preset", cfg.getPreset(),
                    "-vf", scaleFilter,
                    "-an",
                    "-movflags", "+faststart",
                    outputPath
            };
            int fallbackExit = runCommand(fallbackCommand, cfg.getTimeoutSeconds());
            if (fallbackExit != 0) {
                throw new RuntimeException("FFmpeg 视频压缩失败，退出码: " + fallbackExit);
            }
        }
    }

    /**
     * 执行 FFmpeg 命令，返回退出码；超时会强制终止并抛出异常。
     */
    private static int runCommand(String[] command, int timeoutSeconds) throws Exception {
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();

        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }

        boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            throw new RuntimeException("FFmpeg 执行超时（" + timeoutSeconds + " 秒）");
        }

        int exitCode = process.exitValue();
        if (exitCode != 0) {
            System.err.println("FFmpeg 命令执行失败，退出码: " + exitCode + "\n输出: " + output);
        }
        return exitCode;
    }

    /**
     * 下载远程视频到本地文件
     */
    private static void downloadVideoToFile(String videoUrl, Path targetFile) throws Exception {
        URL url = new URL(videoUrl);
        URLConnection connection = url.openConnection();
        // 设置超时时间，防止网络问题导致卡死
        connection.setConnectTimeout(30000);
        connection.setReadTimeout(30000);
        // 设置请求头，模拟浏览器访问
        connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");

        try (InputStream inputStream = connection.getInputStream()) {
            Files.copy(inputStream, targetFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * 执行FFmpeg截图命令
     */
    private static void executeFFmpegCommand(String videoPath, String outputPath, double timestampSeconds)
            throws Exception {
        // 构建FFmpeg命令
        // -ss 指定时间点
        // -i 输入文件
        // -vframes 1 只截取一帧
        // -q:v 2 图片质量（1-31，数字越小质量越高）
        // -y 覆盖输出文件
        String[] command = {
                "ffmpeg",
                "-ss", String.valueOf(timestampSeconds),
                "-i", videoPath,
                "-vframes", "1",
                "-q:v", "2",
                "-y",
                outputPath
        };

        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();

        // 读取FFmpeg输出（用于调试）
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }

        // 等待进程完成，设置超时时间
        boolean finished = process.waitFor(FFMPEG_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        if (!finished) {
            process.destroyForcibly();
            throw new RuntimeException("FFmpeg执行超时（" + FFMPEG_TIMEOUT_SECONDS + "秒）");
        }

        int exitCode = process.exitValue();
        if (exitCode != 0) {
            throw new RuntimeException("FFmpeg执行失败，退出码: " + exitCode + "\n输出: " + output.toString());
        }
    }

    /**
     * 安全删除文件
     */
    private static void deleteFileSafely(Path file) {
        if (file != null) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException e) {
                // 忽略删除失败，可能文件已被删除或不存在
                System.err.println("删除临时文件失败: " + file + ", 错误: " + e.getMessage());
            }
        }
    }

    /**
     * 检查FFmpeg是否可用
     */
    public static boolean isFFmpegAvailable() {
        try {
            Process process = Runtime.getRuntime().exec(new String[]{"ffmpeg", "-version"});
            boolean success = process.waitFor(5, TimeUnit.SECONDS) && process.exitValue() == 0;
            if (success) {
                return true;
            }
            // 如果进程没有正常结束，强制销毁
            process.destroyForcibly();
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}