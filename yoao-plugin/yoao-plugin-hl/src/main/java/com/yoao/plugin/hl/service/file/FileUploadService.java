package com.yoao.plugin.hl.service.file;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yoao.boot.common.SnowflakeIdGenerator;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.exception.ErrorCodeEnum;
import com.yoao.boot.file.config.FileCfg;
import com.yoao.boot.file.config.VideoCompressCfg;
import com.yoao.boot.storage.FileStorageService;
import com.yoao.boot.storage.StorageUploadResult;
import com.yoao.boot.utils.DateUtil;
import com.yoao.boot.utils.VideoUtil;
import com.yoao.plugin.hl.constant.FilePathEnum;
import com.yoao.plugin.hl.dto.file.GetFirstVideoImgReq;
import com.yoao.plugin.hl.dto.file.UploadByStreamReq;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author tdd
 * @data 2026/9/20 17:02
 */
@Service
@Slf4j
public class FileUploadService {

    private static final List<String> VIDEO_EXTENSIONS = Arrays.asList(
            ".mp4", ".mov", ".avi", ".mkv", ".flv", ".wmv", ".webm", ".ts", ".m4v", ".3gp");

    /**
     * 媒体文件头读取长度
     */
    private static final int MEDIA_HEADER_LENGTH = 16;

    /**
     * ffprobe 识别超时时间（秒）
     */
    private static final long MEDIA_PROBE_TIMEOUT_SECONDS = 15L;

    /**
     * 获取音视频时长时 ffprobe 的超时时间（秒）
     */
    private static final long VIDEO_PROBE_TIMEOUT_SECONDS = 30L;

    /**
     * 获取 m3u8 播放列表时的 HTTP 超时时间（秒）
     */
    private static final long HTTP_TIMEOUT_SECONDS = 30L;

    /**
     * 合法的绝对地址，如 https://xxx
     */
    private static final Pattern ABSOLUTE_URL_PATTERN = Pattern.compile("^[a-zA-Z][a-zA-Z0-9+.\\-]*://");

    /**
     * 百分号转义，如 %2F / %3A
     */
    private static final Pattern PERCENT_ESCAPE_PATTERN = Pattern.compile("%[0-9a-fA-F]{2}");

    private static final List<String> IMAGE_FORMATS = Arrays.asList(
            "image2", "image2pipe", "gif", "apng", "ico", "svg");

    private static final List<String> MP4_MAJOR_BRANDS = Arrays.asList(
            "mp41", "mp42", "isom", "iso2", "iso3", "iso4", "iso5", "iso6", "iso7",
            "iso8", "iso9", "avc1", "hvc1", "hev1");

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private SnowflakeIdGenerator snowflakeIdGenerator;

    @Autowired
    private FileCfg fileCfg;

    // @Autowired
    // private Environment environment;

    /**
     * 上传并压缩文件流程：
     * 1. 将上传的文件压缩（视频走 FFmpeg 压缩，非视频直接上传）
     * 2. 将压缩后的文件上传到对象存储
     * 3. 返回压缩后文件的访问 URL
     */
    public String uploadAndCompressFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException("error.plugin.hl.file.required");
        }

        String originalFilename = file.getOriginalFilename();
        String dateDir = DateUtil.format(LocalDateTime.now(), DateUtil.YYYYMMDD);
        if (!isVideo(file)) {
            log.warn("上传文件非视频类型，跳过压缩直接上传：{}", originalFilename);
            StorageUploadResult result = fileStorageService.uploadAutoKey(dateDir, file);
            return result.getUrl();
        }

        Path inputTemp = null;
        Path outputTemp = null;
        try {
            // 1. 写入原始文件到临时目录
            inputTemp = Files.createTempFile("compress_src_", extractExtension(originalFilename));
            file.transferTo(inputTemp.toFile());

            // 2. 压缩文件（参数从热刷新配置读取）
            VideoCompressCfg compressCfg = fileCfg.videoCompress();
            outputTemp = Files.createTempFile("compress_out_", ".mp4");
            VideoUtil.compressVideo(inputTemp.toString(), outputTemp.toString(), compressCfg);

            // 3. 读取压缩后文件并上传到对象存储
            byte[] compressedBytes = Files.readAllBytes(outputTemp);
            long originalSize = file.getSize();
            long compressedSize = compressedBytes.length;
            double rate = originalSize > 0 ? (1 - (double) compressedSize / originalSize) * 100 : 0;
            log.info("视频压缩完成：{}，原始大小 {} 字节，压缩后 {} 字节，压缩率 {}%",
                    originalFilename, originalSize, compressedSize,
                    String.format(Locale.ROOT, "%.2f", rate));

            String fileName = snowflakeIdGenerator.nextId() + ".mp4";
            String key = dateDir + "/" + fileName;
            StorageUploadResult result = fileStorageService.upload(key, compressedBytes);
            return result.getUrl();
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("视频压缩并上传失败：{}", e.getMessage(), e);
            throw new BizException("error.plugin.hl.file.compress-failed", e.getMessage());
        } finally {
            deleteQuietly(inputTemp);
            deleteQuietly(outputTemp);
        }
    }

    /**
     * 文件上传ByStream：
     * 1. 校验文件内容（视频只允许 MP4，音频只允许 MP3 / M4A(AAC)，非媒体文件放行）
     * 2. 按 目录CODE + 日期 生成对象存储 key 并上传原始文件流
     * 3. 返回文件访问 URL
     *
     * @param file 上传的文件
     * @param req  {@link UploadByStreamReq}
     * @return 文件访问地址
     */
    public String uploadByStream(MultipartFile file, UploadByStreamReq req) {
        this.validateMediaFile(file);
        if (req == null || req.getFileCode() == null) {
            throw new BizException(ErrorCodeEnum.PARAM_ERROR_CODE.code(), "error.plugin.hl.file.file-code-required");
        }
        FilePathEnum fileCode = req.getFileCode();
        String dateDir = DateUtil.format(LocalDateTime.now(), DateUtil.YYYYMMDD);
        String suffix = this.extractExtension(file.getOriginalFilename());
        // 对象存储 key 必须使用 '/', 不能用 File.separator(Windows 下为 '\')
        String key = fileCode.getPath() + dateDir + "/" + snowflakeIdGenerator.nextId() + suffix;
        Path temp = null;
        Path compressed = null;
        try {
            temp = Files.createTempFile("upload-", suffix.isEmpty() ? ".tmp" : suffix);
            file.transferTo(temp.toFile());
            Path toUpload = temp;
            // 浏览器仅支持 H.264 视频编码；非 H.264（如 iPhone 默认的 HEVC/H.265）直接上传会导致
            // 播放时只有声音没有画面，因此自动转码为 H.264 再上传；已是 H.264 则原样上传。
            // 转码失败时降级为原样上传，保证上传链路不中断
            String videoCodec = this.probeVideoCodec(temp.toFile());
            if (videoCodec != null && !"h264".equals(videoCodec)) {
                try {
                    compressed = Files.createTempFile("upload-compressed-", ".mp4");
                    VideoUtil.compressVideo(temp.toString(), compressed.toString(), fileCfg.videoCompress());
                    toUpload = compressed;
                } catch (Exception ce) {
                    log.warn("视频转码失败，降级为原样上传：key={}, ex={}", key, ce.getMessage());
                    deleteQuietly(compressed);
                    compressed = null;
                }
            }
            byte[] data = Files.readAllBytes(toUpload);
            StorageUploadResult result = fileStorageService.upload(key, data);
            log.info("文件流上传完成：key={}, url={}, transcoded={}", key,
                    result == null ? null : result.getUrl(), toUpload != temp);
            return result.getUrl();
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("文件流上传失败：{}", e.getMessage(), e);
            throw new BizException("error.plugin.hl.file.upload-failed", e.getMessage());
        } finally {
            deleteQuietly(temp);
            deleteQuietly(compressed);
        }
    }

    /**
     * 探测视频轨编码名称（如 h264 / hevc / vp9 / av1）。
     * 注意：
     * 1. 图片文件会被 ffprobe 识别出 mjpeg/png 等视频流，图片格式一律返回 null；
     * 2. MP3 等音频文件的内嵌封面（attached_pic）也会被识别为视频流，非 MP4 家族容器一律返回 null；
     * 3. 本接口校验规则为"视频仅允许 MP4"，因此只对 MP4 家族容器做编码探测。
     * 运行环境需要安装 ffprobe 并加入 PATH。
     *
     * @param file 待探测文件
     * @return 视频轨编码名；非 MP4 家族容器、无视频轨或探测失败返回 null
     */
    private String probeVideoCodec(File file) {
        Process process = null;
        try {
            process = new ProcessBuilder("ffprobe", "-v", "error",
                    "-select_streams", "v:0",
                    "-show_entries", "format=format_name:stream=codec_name:stream_disposition=attached_pic",
                    "-of", "json",
                    file.getAbsolutePath())
                    .redirectErrorStream(true).start();
            if (!process.waitFor(MEDIA_PROBE_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return null;
            }
            String output = new String(readAll(process.getInputStream()), StandardCharsets.UTF_8).trim();
            if (output.isEmpty()) {
                return null;
            }
            JSONObject result = JSON.parseObject(output);
            if (result == null) {
                return null;
            }
            JSONObject format = result.getJSONObject("format");
            String formatName = format == null ? null : format.getString("format_name");
            // 只对 MP4 家族容器（mp4/m4a/mov 等）做视频编码探测；
            // MP3 内嵌封面、静态图片等非视频容器不参与视频转码
            if (formatName == null || !isMp4FamilyFormat(formatName)) {
                return null;
            }
            JSONArray streams = result.getJSONArray("streams");
            if (streams == null || streams.isEmpty()) {
                return null;
            }
            JSONObject stream = streams.getJSONObject(0);
            JSONObject disposition = stream.getJSONObject("disposition");
            if (disposition != null && disposition.getIntValue("attached_pic") == 1) {
                // 内嵌封面图不是正片视频轨
                return null;
            }
            return stream.getString("codec_name");
        } catch (Exception e) {
            log.warn("探测视频编码失败：{}", e.getMessage());
            return null;
        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }

    /**
     * 根据文件内容自动识别媒体类型，视频只允许 MP4，音频只允许 MP3 / M4A(AAC)，非媒体文件放行。
     * 仅校验、不上传；运行环境需要安装 ffprobe 并加入 PATH。
     *
     * @param file 待校验文件
     */
    public void validateMediaFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException("error.plugin.hl.file.required");
        }

        File source = null;
        File probeOutput = null;
        Process process = null;
        try (InputStream inputStream = file.getInputStream()) {
            // 使用无扩展名的临时文件，避免文件名影响探测结果
            source = File.createTempFile("media-validation-", ".bin");
            Files.copy(inputStream, source.toPath(), StandardCopyOption.REPLACE_EXISTING);
            probeOutput = File.createTempFile("media-probe-", ".json");
            process = new ProcessBuilder("ffprobe", "-v", "quiet", "-protocol_whitelist", "file",
                    "-show_entries", "format=format_name:stream=codec_type,codec_name:stream_disposition=attached_pic",
                    "-of", "json", source.getAbsolutePath())
                    .redirectErrorStream(true).redirectOutput(probeOutput).start();
            if (!process.waitFor(MEDIA_PROBE_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                throw new BizException(ErrorCodeEnum.PARAM_ERROR_CODE.code(), "error.plugin.hl.file.media-probe-timeout");
            }
            JSONObject result = JSON.parseObject(new String(Files.readAllBytes(probeOutput.toPath()), StandardCharsets.UTF_8));
            JSONArray streams = result == null ? null : result.getJSONArray("streams");
            JSONObject format = result == null ? null : result.getJSONObject("format");
            String formatName = format == null ? "" : format.getString("format_name");
            if (formatName == null) {
                formatName = "";
            }
            if (streams == null || streams.isEmpty()) {
                if (!formatName.isEmpty() && !this.isImageFormat(formatName)) {
                    throw new BizException(ErrorCodeEnum.PARAM_ERROR_CODE.code(), "error.plugin.hl.file.media-no-stream");
                }
                return;
            }
            boolean video = false;
            boolean audio = false;
            boolean audioMp3 = false;
            boolean audioM4a = false;
            for (int i = 0; i < streams.size(); i++) {
                JSONObject stream = streams.getJSONObject(i);
                String codecType = stream.getString("codec_type");
                JSONObject disposition = stream.getJSONObject("disposition");
                if ("video".equals(codecType)
                        && (disposition == null || disposition.getIntValue("attached_pic") == 0)) {
                    video = true;
                } else if ("audio".equals(codecType)) {
                    audio = true;
                    String codecName = stream.getString("codec_name");
                    if ("mp3".equals(codecName) && "mp3".equals(formatName)) {
                        audioMp3 = true;
                    }
                    if ("aac".equals(codecName) && isMp4FamilyFormat(formatName)) {
                        audioM4a = true;
                    }
                }
            }
            // ffprobe 也会把静态图片识别为 video 流，图片不属于本方法限制的音视频
            if (!audio && this.isImageFormat(formatName)) {
                return;
            }
            if (!video && !audio) {
                return;
            }
            if (process.exitValue() != 0) {
                throw new BizException(ErrorCodeEnum.PARAM_ERROR_CODE.code(), "error.plugin.hl.file.media-unknown-format");
            }
            if (video) {
                byte[] header = new byte[MEDIA_HEADER_LENGTH];
                int length;
                try (DataInputStream sourceStream = new DataInputStream(new FileInputStream(source))) {
                    length = (int) Math.min(source.length(), header.length);
                    sourceStream.readFully(header, 0, length);
                }
                if (!Arrays.asList(formatName.split(",")).contains("mp4") || !isMp4Header(header, length)) {
                    throw new BizException(ErrorCodeEnum.PARAM_ERROR_CODE.code(), "error.plugin.hl.file.media-video-mp4-only");
                }
            } else if (!audioMp3 && !audioM4a) {
                throw new BizException(ErrorCodeEnum.PARAM_ERROR_CODE.code(), "error.plugin.hl.file.media-audio-mp3-only");
            }
        } catch (BizException e) {
            throw e;
        } catch (IOException e) {
            throw new BizException(ErrorCodeEnum.PARAM_ERROR_CODE.code(), "error.plugin.hl.file.media-read-failed");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException(ErrorCodeEnum.PARAM_ERROR_CODE.code(), "error.plugin.hl.file.media-probe-interrupted");
        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }
            if (source != null && source.exists() && !source.delete()) {
                log.warn("无法删除媒体校验临时文件: {}", source);
            }
            if (probeOutput != null && probeOutput.exists() && !probeOutput.delete()) {
                log.warn("无法删除媒体识别临时文件: {}", probeOutput);
            }
        }
    }

    /**
     * 获取音视频时长（秒）。
     * <p>
     * m3u8 走播放列表分片时长累加，其余格式调用 ffprobe 解析容器时长；
     * 运行环境需要安装 ffprobe 并加入 PATH。
     *
     * @param fileUrl 音视频地址
     * @return 时长（秒）
     */
    public Long getVideoTime(String fileUrl) {
        if (fileUrl == null || fileUrl.trim().isEmpty()) {
            throw new BizException(ErrorCodeEnum.PARAM_ERROR_CODE.code(), "error.plugin.hl.file.video-url-required");
        }
        String realUrl = this.normalizeVideoUrl(fileUrl);
        log.info("获取音视频时长：fileUrl={}, realUrl={}", fileUrl, realUrl);
        if (realUrl.contains(".m3u8")) {
            return this.getM3u8VideoTime(realUrl);
        }
        return this.probeDuration(realUrl);
    }

    /**
     * 规范化音视频地址。
     * <p>
     * 部分调用方会对 videoUrl 参数重复 URL 编码（如 https%3A%2F%2Fr.yoao.com%2Fxxx.mp4）。
     * 这里在「不是合法绝对地址 + 仍含百分号转义」时补一次解码，最多解码两轮，不会误伤正常 URL。
     *
     * @param url 音视频地址
     * @return 规范化后的地址
     */
    private String normalizeVideoUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return url;
        }
        String result = url.trim();
        for (int i = 0; i < 2; i++) {
            if (ABSOLUTE_URL_PATTERN.matcher(result).find()
                    || !PERCENT_ESCAPE_PATTERN.matcher(result).find()) {
                break;
            }
            try {
                String decoded = URLDecoder.decode(result, StandardCharsets.UTF_8.name());
                if (decoded.equals(result)) {
                    break;
                }
                result = decoded;
            } catch (Exception e) {
                log.warn("音视频地址解码失败：url={}, ex={}", url, e.getMessage());
                break;
            }
        }
        return result;
    }

    /**
     * 调用 ffprobe 解析音视频容器时长（秒）。
     */
    private Long probeDuration(String url) {
        Process process = null;
        try {
            // if (environment.acceptsProfiles(Profiles.of(GlobalConstant.Env.TEST))) {
            //     // 测试环境通过内网地址访问媒体文件，避免域名回环，保留原路径和查询参数。
            //     url = url.replaceFirst("(?i)^https?://[^/?#]+", "http://10.110.0.174:1000");
            // }
            process = new ProcessBuilder("ffprobe", "-v", "error",
                    "-show_entries", "format=duration",
                    "-of", "default=noprint_wrappers=1:nokey=1",
                    url)
                    .redirectErrorStream(true)
                    .start();
            if (!process.waitFor(VIDEO_PROBE_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new BizException("error.plugin.hl.file.get-video-time-failed", "ffprobe 执行超时");
            }
            String output;
            try (InputStream inputStream = process.getInputStream()) {
                output = new String(readAll(inputStream), StandardCharsets.UTF_8);
            }
            if (process.exitValue() != 0 || output == null || output.trim().isEmpty()) {
                throw new BizException("error.plugin.hl.file.get-video-time-failed", output);
            }
            // 多节目流可能输出多行，取最后一行的数值
            String[] lines = output.trim().split("\\s+");
            String value = lines[lines.length - 1].trim();
            double seconds = Double.parseDouble(value);
            if (seconds <= 0) {
                throw new BizException("error.plugin.hl.file.get-video-time-failed", output);
            }
            return Math.round(seconds);
        } catch (BizException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException("error.plugin.hl.file.get-video-time-failed", "ffprobe 执行被中断");
        } catch (Exception e) {
            log.error("获取音视频时长失败：url={}, ex={}", url, e.getMessage(), e);
            throw new BizException("error.plugin.hl.file.get-video-time-failed", e.getMessage());
        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }

    /**
     * 获取 m3u8 播放列表时长：累加每个分片的 #EXTINF 时长。
     */
    private Long getM3u8VideoTime(String url) {
        double duration = 0.0;
        try {
            URL target = new URL(url);
            URLConnection connection = target.openConnection();
            connection.setConnectTimeout((int) TimeUnit.SECONDS.toMillis(HTTP_TIMEOUT_SECONDS));
            connection.setReadTimeout((int) TimeUnit.SECONDS.toMillis(HTTP_TIMEOUT_SECONDS));
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    // #EXTINF: 后的内容就是每一个分片的时长，单位为秒
                    if (line.contains("#EXTINF:")) {
                        int start = line.indexOf("#EXTINF:") + "#EXTINF:".length();
                        int end = line.indexOf(',', start);
                        if (end < 0) {
                            end = line.length();
                        }
                        duration += Double.parseDouble(line.substring(start, end).trim());
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取 m3u8 时长失败：url={}, ex={}", url, e.getMessage(), e);
            throw new BizException("error.plugin.hl.file.get-m3u8-time-failed", e.getMessage());
        }
        return Math.round(duration);
    }

    private static byte[] readAll(InputStream inputStream) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            out.write(buffer, 0, len);
        }
        return out.toByteArray();
    }

    private boolean isImageFormat(String formatName) {
        return formatName != null
                && (formatName.endsWith("_pipe") || IMAGE_FORMATS.contains(formatName));
    }

    private static boolean isMp4Header(byte[] header, int length) {
        if (length < 12 || header[4] != 'f' || header[5] != 't' || header[6] != 'y' || header[7] != 'p') {
            return false;
        }
        String majorBrand = new String(header, 8, 4, StandardCharsets.US_ASCII);
        return MP4_MAJOR_BRANDS.contains(majorBrand);
    }

    /**
     * 判断 ffprobe 返回的 format_name 是否属于 MP4 系容器（可承载 AAC 音频，如 m4a）。
     */
    private static boolean isMp4FamilyFormat(String formatName) {
        if (formatName == null) {
            return false;
        }
        for (String name : formatName.split(",")) {
            if ("mp4".equals(name) || "m4a".equals(name) || "mov".equals(name)
                    || "3gp".equals(name) || "3g2".equals(name) || "mj2".equals(name)) {
                return true;
            }
        }
        return false;
    }

    private boolean isVideo(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType != null && contentType.toLowerCase(Locale.ROOT).startsWith("video/")) {
            return true;
        }
        String name = file.getOriginalFilename();
        if (name != null) {
            String lower = name.toLowerCase(Locale.ROOT);
            for (String ext : VIDEO_EXTENSIONS) {
                if (lower.endsWith(ext)) {
                    return true;
                }
            }
        }
        return false;
    }

    private String extractExtension(String fileName) {
        if (fileName == null) {
            return ".tmp";
        }
        int idx = fileName.lastIndexOf('.');
        if (idx < 0 || idx == fileName.length() - 1) {
            return ".tmp";
        }
        return fileName.substring(idx);
    }

    private void deleteQuietly(Path path) {
        if (path != null) {
            try {
                Files.deleteIfExists(path);
            } catch (Exception e) {
                log.warn("删除临时文件失败: {}", path);
            }
        }
    }

    /**
     * 截取视频指定时间图片（视频封面）。
     * <p>
     * 兼容 zhenghe-bmp 的 /file/getFirstVideoImg：用 ffmpeg 截取视频帧，
     * 再上传到对象存储并返回访问 URL；非视频地址直接返回原地址。
     * 运行环境需要安装 ffmpeg 并加入 PATH。
     *
     * @param req {@link GetFirstVideoImgReq}
     * @return 封面图片访问地址
     */
    public String getFirstVideoImg(GetFirstVideoImgReq req) {
        if (req == null || req.getVideoUrl() == null || req.getVideoUrl().trim().isEmpty()) {
            throw new BizException(ErrorCodeEnum.PARAM_ERROR_CODE.code(), "error.plugin.hl.file.video-url-required");
        }
        try {
            String videoUrl = req.getVideoUrl();
            // if (environment.acceptsProfiles(Profiles.of(GlobalConstant.Env.TEST))) {
            //     // 测试环境通过内网地址访问媒体文件，避免域名回环，保留原路径和查询参数。
            //     videoUrl = videoUrl.replaceFirst("(?i)^https?://[^/?#]+", "http://10.110.0.174:1000");
            // }
            // 判断是不是视频，非视频直接返回原地址
            File file = new File(videoUrl);
            String reg = "(mp4|flv|avi|rm|rmvb|wmv)";
            Pattern p = Pattern.compile(reg);
            if (!p.matcher(file.getName()).find()) {
                return videoUrl;
            }

            // 截图时间点（单位：秒），不传默认截取第一帧
            double timestampSeconds = req.getScreenShotStartDateLong() != null
                    ? req.getScreenShotStartDateLong() : 0D;

            // 截图并上传到对象存储
            byte[] imgBytes = VideoUtil.captureThumbnailAsBytes(videoUrl, timestampSeconds, "jpg");
            String dateDir = DateUtil.format(LocalDateTime.now(), DateUtil.YYYYMMDD);
            String key = FilePathEnum.PIC.getPath() + "firstVideoImg/" + dateDir + "/"
                    + snowflakeIdGenerator.nextId() + ".jpg";
            StorageUploadResult result = fileStorageService.upload(key, imgBytes);
            log.info("视频封面截图上传完成：key={}, url={}", key, result == null ? null : result.getUrl());
            if (result == null || result.getUrl() == null) {
                throw new BizException("error.plugin.hl.file.get-video-img-failed", "upload result is empty");
            }
            return result.getUrl();
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取视频封面图片失败：videoUrl={}, ex={}", req.getVideoUrl(), e.getMessage(), e);
            throw new BizException("error.plugin.hl.file.get-video-img-failed", e.getMessage());
        }
    }
}
