package com.yoao.boot.file.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.lang.Nullable;
import org.springframework.util.StringUtils;

/**
 * 对象存储 Content-Type / Content-Disposition 解析工具。
 * <p>
 * 上传时若把文件写成 {@code application/octet-stream} 等通用二进制类型，
 * 浏览器访问 URL 时无法识别文件类型，会直接触发下载而不是在线预览。
 * 因此这里统一做两件事：
 * <ol>
 *     <li>上传方声明的 Content-Type 为通用二进制时，改用对象 key 的后缀重新推断；</li>
 *     <li>统一写入 {@code Content-Disposition: inline}，保证浏览器优先在线打开。</li>
 * </ol>
 */
public final class ContentTypeResolver {

    /**
     * 浏览器优先在线打开的响应头取值。
     */
    public static final String CONTENT_DISPOSITION_INLINE = "inline";

    /**
     * 通用二进制类型：浏览器遇到这些类型一律当作附件下载，需要按后缀纠正。
     */
    private static final String[] GENERIC_BINARY_TYPES = {
            "application/octet-stream",
            "binary/octet-stream",
            "application/binary",
            "application/x-download",
            "application/x-msdownload",
            "application/x-unknown-content-type",
            "unknown"
    };

    private static final Map<String, String> MIME_TYPES = buildMimeTypes();

    private ContentTypeResolver() {
    }

    /**
     * 解析最终写入对象存储的 Content-Type。
     * <p>
     * 优先使用上传方声明的类型；当声明类型缺失或是通用二进制类型时，回退用 key 后缀推断。
     * 仍无法识别时返回 null，交由存储端默认处理。
     *
     * @param declaredContentType 上传方声明的 Content-Type（可为 null）
     * @param key                 对象 key（一般带文件后缀）
     * @return 最终 Content-Type，可能为 null
     */
    @Nullable
    public static String resolve(@Nullable String declaredContentType, @Nullable String key) {
        if (StringUtils.hasText(declaredContentType)) {
            String normalized = declaredContentType.trim().toLowerCase(Locale.ROOT);
            int separator = normalized.indexOf(';');
            if (separator >= 0) {
                normalized = normalized.substring(0, separator).trim();
            }
            if (!isGenericBinary(normalized)) {
                return normalized;
            }
        }
        return detectByKey(key);
    }

    /**
     * 仅依据对象 key 的后缀推断 Content-Type，无法识别时返回 null。
     */
    @Nullable
    public static String detectByKey(@Nullable String key) {
        if (!StringUtils.hasText(key)) {
            return null;
        }
        int index = key.lastIndexOf('.');
        if (index < 0 || index == key.length() - 1) {
            return null;
        }
        return MIME_TYPES.get(key.substring(index).toLowerCase(Locale.ROOT));
    }

    private static boolean isGenericBinary(String contentType) {
        for (String generic : GENERIC_BINARY_TYPES) {
            if (generic.equals(contentType)) {
                return true;
            }
        }
        return false;
    }

    private static Map<String, String> buildMimeTypes() {
        Map<String, String> map = new HashMap<>();

        // 图片
        map.put(".jpg", "image/jpeg");
        map.put(".jpeg", "image/jpeg");
        map.put(".jpe", "image/jpeg");
        map.put(".png", "image/png");
        map.put(".gif", "image/gif");
        map.put(".bmp", "image/bmp");
        map.put(".webp", "image/webp");
        map.put(".ico", "image/x-icon");
        map.put(".svg", "image/svg+xml");
        map.put(".heic", "image/heic");
        map.put(".tif", "image/tiff");
        map.put(".tiff", "image/tiff");

        // 音视频
        map.put(".mp4", "video/mp4");
        map.put(".m4v", "video/x-m4v");
        map.put(".webm", "video/webm");
        map.put(".mov", "video/quicktime");
        map.put(".avi", "video/x-msvideo");
        map.put(".mkv", "video/x-matroska");
        map.put(".flv", "video/x-flv");
        map.put(".wmv", "video/x-ms-wmv");
        map.put(".ts", "video/mp2t");
        map.put(".3gp", "video/3gpp");
        map.put(".mp3", "audio/mpeg");
        map.put(".m4a", "audio/mp4");
        map.put(".aac", "audio/aac");
        map.put(".wav", "audio/wav");
        map.put(".ogg", "audio/ogg");
        map.put(".oga", "audio/ogg");
        map.put(".flac", "audio/flac");
        map.put(".amr", "audio/amr");

        // 文档 / 压缩包
        map.put(".pdf", "application/pdf");
        map.put(".txt", "text/plain");
        map.put(".csv", "text/csv");
        map.put(".json", "application/json");
        map.put(".xml", "application/xml");
        map.put(".doc", "application/msword");
        map.put(".docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        map.put(".xls", "application/vnd.ms-excel");
        map.put(".xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        map.put(".ppt", "application/vnd.ms-powerpoint");
        map.put(".pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation");
        map.put(".zip", "application/zip");
        map.put(".rar", "application/x-rar-compressed");
        map.put(".7z", "application/x-7z-compressed");

        return Collections.unmodifiableMap(map);
    }
}
