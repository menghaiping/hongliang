package com.yoao.boot.poster.utils;

import com.alibaba.fastjson.JSONObject;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.poster.common.PosterCommonConstant;
import com.yoao.boot.poster.vo.CreatePosterDataReq;
import com.yoao.boot.poster.vo.CreatePosterReq;
import com.yoao.boot.poster.vo.CreatePosterResp;
import com.yoao.boot.poster.vo.CreatePosterTextInfoReq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Component
public class PosterUtil {

    private static Environment environment;

    @Autowired
    public void setEnvironment(Environment environment) {
        PosterUtil.environment = environment;
    }

    private static final Duration IMAGE_CONNECT_TIMEOUT = Duration.ofSeconds(5);

    private static final Duration IMAGE_REQUEST_TIMEOUT = Duration.ofSeconds(10);

    private static final int MAX_REMOTE_IMAGE_BYTES = 10 * 1024 * 1024;

    private static final HttpClient IMAGE_HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(IMAGE_CONNECT_TIMEOUT)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    /**
     * 苹方 粗体
     */
    public static final String PING_FANG_BOLD_BOLD = "PING_FANG_BOLD_BOLD";

    /**
     * 苹方 中体
     */
    public static final String PING_FANG_BOLD_PLAIN = "PING_FANG_BOLD_PLAIN";

    /**
     * 苹方中体 粗体
     */
    public static final String PING_FANG_MEDIUM_BOLD = "PING_FANG_MEDIUM_BOLD";

    /**
     * 苹方中体 中体
     */
    public static final String PING_FANG_MEDIUM_PLAIN = "PING_FANG_MEDIUM_PLAIN";

    /**
     * 宋体 粗体
     */
    public static final String SONG_TI_BOLD = "SONG_TI_BOLD";

    /**
     * 宋体 中体
     */
    public static final String SONG_TI_PLAIN = "SONG_TI_PLAIN";


    /**
     * 方形图片转换成圆形图片
     *
     * @param image
     * @return {@link BufferedImage}
     * @author shangtj
     * @date 2021/6/7 11:02
     */
    public static BufferedImage transferRoundImage(BufferedImage image) {
        BufferedImage resultImg = new BufferedImage(image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resultImg.createGraphics();
        Ellipse2D.Double shape = new Ellipse2D.Double(0, 0, image.getWidth(), image.getHeight());
        // 使用 setRenderingHint 设置抗锯齿
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        resultImg = g.getDeviceConfiguration().createCompatibleImage(image.getWidth(), image.getHeight(),
                Transparency.TRANSLUCENT);
        g = resultImg.createGraphics();
        // 使用 setRenderingHint 设置抗锯齿
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setClip(shape);
        g.drawImage(image, 0, 0, null);
        g.dispose();
        return resultImg;
    }

    /**
     * 图片设置圆角
     *
     * @param srcImage 源图片
     * @param radius   圆角半径
     * @param border   边框宽度（0 表示无边框）
     * @param padding  内边距
     * @param width    目标宽度（null 使用源图宽度）
     * @param height   目标高度（null 使用源图高度）
     * @return 圆角处理后的图片
     */
    public static BufferedImage setRadius(BufferedImage srcImage, int radius, int border, int padding, Integer width, Integer height) {
        int targetWidth = width == null ? srcImage.getWidth() : width;
        int targetHeight = height == null ? srcImage.getHeight() : height;
        int canvasWidth = targetWidth + padding * 2;
        int canvasHeight = targetHeight + padding * 2;

        BufferedImage image = new BufferedImage(canvasWidth, canvasHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gs = image.createGraphics();
        try {
            gs.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            gs.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            // 先按圆角路径裁剪画布，保证圆角外的区域透明
            gs.setComposite(AlphaComposite.Src);
            gs.fill(new RoundRectangle2D.Float(0, 0, canvasWidth, canvasHeight, radius, radius));
            gs.setComposite(AlphaComposite.SrcAtop);
            // 按目标尺寸缩放绘制，居中（考虑 padding）
            gs.drawImage(srcImage, padding, padding, targetWidth, targetHeight, null);
            if (border != 0) {
                gs.setColor(Color.GRAY);
                gs.setStroke(new BasicStroke(border));
                gs.drawRoundRect(padding, padding, targetWidth, targetHeight, radius, radius);
            }
        } finally {
            gs.dispose();
        }
        return image;
    }

    /**
     * 指定x,y坐标绘制文字并返回绘制完的x坐标,不换行
     *
     * @param font
     * @param color
     * @param text
     * @param x
     * @param y
     * @param g
     * @return {@link int}
     * @author shangtj
     * @date 2021/5/17 19:46
     */
    public static int writeTextReturnX(Font font, String color, String text, int x, int y, Graphics2D g) {
        g.setFont(font);
        g.setColor(Color.decode(color));
        g.drawString(text, x, getYByFont(font, y));
        return x + getFontWidth(g, font, text);
    }

    /**
     * 生成二维码,直接返回图片流
     *
     * @param params
     * @param url
     * @param width
     * @param height
     * @return {@link BufferedImage}
     * @author shangtj
     * @date 2021/5/17 17:42
     */
    public static BufferedImage generateTwoDimensionCode(final Map<String, Object> params, final String url, final int width, final int height) {
        String content = null;
        if (params != null && !params.isEmpty()) {
            if (params != null && !params.isEmpty()) {
                final JSONObject json = new JSONObject();
                final Iterator<String> iter = params.keySet().iterator();
                while (iter.hasNext()) {
                    final String key = iter.next();
                    json.put(key, params.get(key));
                }
                content = json.toString();
            }
        } else if (StringUtils.hasText(url)) {
            content = url;
        }

        /* 1. 计算“内部二维码”区域尺寸 ******************************/
        int whiteSize = 3;
        if (width < 145) {
            whiteSize = 0;
        } else if (width < 150) {
            whiteSize = 1;
        } else if (width < 200) {
            whiteSize = 2;
        }
        int innerW = width - 2 * whiteSize;
        int innerH = height - 2 * whiteSize;
        if (innerW <= 0 || innerH <= 0) {
            throw new IllegalArgumentException("marginPx 太大！");
        }

        /* 2. 放大 N 倍先生成超大纯数据区 ****************************/
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
//        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
//        hints.put(EncodeHintType.MARGIN, 0);           // 不要白边
        BitMatrix bitMatrix = null;
        try {
            bitMatrix = new MultiFormatWriter()
                    .encode(content, BarcodeFormat.QR_CODE,
                            innerW * 2, innerH * 2, hints);
        } catch (WriterException e) {
            throw new RuntimeException(e);
        }

        /* 3. BitMatrix → BufferedImage（超大黑白图）***************/
        bitMatrix = deleteWhite(bitMatrix);
        int bigW = bitMatrix.getWidth();
        int bigH = bitMatrix.getHeight();
        BufferedImage bigImg = new BufferedImage(bigW, bigH, BufferedImage.TYPE_BYTE_BINARY);
        for (int y = 0; y < bigH; y++) {
            for (int x = 0; x < bigW; x++) {
                bigImg.setRGB(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
            }
        }

        /* 4. 高质量缩小到 innerW×innerH ****************************/
        Image tmp = bigImg.getScaledInstance(innerW, innerH, Image.SCALE_SMOOTH);
        BufferedImage small = new BufferedImage(innerW, innerH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = small.createGraphics();
        g2d.drawImage(tmp, 0, 0, null);   // 先画到缓存图，保证真正完成缩放
        g2d.dispose();

        /* 5. 创建最终白色画布，居中贴上缩小后的图 ******************/
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = output.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);                    // 整图铺白
        g.drawImage(small, whiteSize, whiteSize, null);    // 居中贴码
        g.dispose();
        return output;
    }


    /**
     * 获取对应字体的文字的纵坐标
     * 传入的纵坐标加文字基线高度
     *
     * @param font
     * @param y
     * @return {@link int}
     * @author shangtj
     * @date 2021/5/17 10:37
     */
    public static int getYByFont(Font font, int y) {
        FontRenderContext frc = new FontRenderContext(null, true, true);
        Rectangle2D bounds = font.getStringBounds("Ag", frc);
        return y + (int) Math.round(bounds.getHeight() - bounds.getMaxY());
    }

    /**
     * 获取对应字体的文字的宽度
     *
     * @param g
     * @param font
     * @return {@link int}
     * @author shangtj
     * @date 2021/5/17 9:57
     */
    public static int getFontWidth(Graphics2D g, Font font, String text) {
        FontRenderContext frc = g.getFontRenderContext();
        Rectangle2D bounds = font.getStringBounds(text, frc);
        return (int) Math.round(bounds.getWidth());
    }


    /**
     * 去除二维码白边
     *
     * @param matrix
     * @return {@link BitMatrix}
     * @author shangtj
     * @date 2021/5/17 17:42
     */
    public static BitMatrix deleteWhite(BitMatrix matrix) {
        int[] rec = matrix.getEnclosingRectangle();
        int resWidth = rec[2] + 1 + 10;
        int resHeight = rec[3] + 1 + 10;
        BitMatrix resMatrix = new BitMatrix(resWidth, resHeight);
        resMatrix.clear();
        for (int i = 0; i < resWidth; i++) {
            for (int j = 0; j < resHeight; j++) {
                if (matrix.get(i + rec[0] - 5, j + rec[1] - 5)) {
                    resMatrix.set(i, j);
                }
            }
        }
        return resMatrix;
    }


    public static CreatePosterResp createPoster(CreatePosterReq req) {
        List<CreatePosterDataReq> data = req.getData();
        if (CollectionUtils.isEmpty(data)) {
            throw new BizException("海报参数不能为空！");
        }
        Map<String, List<CreatePosterDataReq>> reqMap = buildPosterDataMap(data);

        try (ByteArrayOutputStream imgOut = new ByteArrayOutputStream()) {
            BufferedImage bi = createPosterImage(req, reqMap);
            ImageIO.write(bi, "jpg", imgOut);
            String base64 = Base64.getEncoder().encodeToString(imgOut.toByteArray());
            String fileName = System.currentTimeMillis() + ".jpg";
            return new CreatePosterResp(base64, fileName);
        } catch (Exception e) {
            log.error("海报生成失败", e);
            throw new BizException("海报生成失败：" + e.getMessage(), e);
        }
    }

    private static Map<String, List<CreatePosterDataReq>> buildPosterDataMap(List<CreatePosterDataReq> data) {
        return data.stream()
                .collect(Collectors.groupingBy(CreatePosterDataReq::getType));
    }

    private static BufferedImage createPosterImage(CreatePosterReq req, Map<String, List<CreatePosterDataReq>> reqMap) throws Exception {
        BufferedImage bi = new BufferedImage(req.getWidth(), req.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = bi.createGraphics();

        try {
            setupGraphics(g, req.getWidth(), req.getHeight());

            // 绘制背景模板
            drawBackground(g, reqMap.get(PosterCommonConstant.POSTER_TYPE_BACKGROUND));

            // 绘制图片
            drawImage(g, reqMap.get(PosterCommonConstant.POSTER_TYPE_IMAGE));

            // 绘制圆形头像
            drawHeadImage(g, reqMap.get(PosterCommonConstant.POSTER_TYPE_HEAD));

            // 绘制圆角图片
            drawRadiusImage(g, reqMap.get(PosterCommonConstant.POSTER_TYPE_RADIUS));

            // 绘制文字
            drawText(g, reqMap.get(PosterCommonConstant.POSTER_TYPE_TEXT));

            // 绘制二维码
            drawQrCode(g, reqMap.get(PosterCommonConstant.POSTER_TYPE_QRCODE));

            return bi;
        } finally {
            g.dispose();
        }
    }

    private static void setupGraphics(Graphics2D g, int width, int height) {
        g.setBackground(Color.WHITE);
        g.clearRect(0, 0, width, height);

        // 开启抗锯齿，消除边缘锯齿
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 文本抗锯齿 - 使用LCD模式获得最佳文本清晰度
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        // LCD文本对比度 - 设置为180以获得更清晰的文字（默认140）
        g.setRenderingHint(RenderingHints.KEY_TEXT_LCD_CONTRAST, 180);

        // 图像插值算法 - 使用最高质量的双三次插值
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        // 颜色渲染质量 - 高质量
        g.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);

        // 整体渲染质量 - 高质量
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Alpha混合质量 - 高质量
        g.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);

        // 分数度量 - 开启以获得更精确的文本定位
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        // 描边控制 - 规范化
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_NORMALIZE);

        // Dithering - 禁用以获得更清晰的图像
        g.setRenderingHint(RenderingHints.KEY_DITHERING, RenderingHints.VALUE_DITHER_DISABLE);
    }


    private static void drawBackground(Graphics2D g, List<CreatePosterDataReq> backgroundReqs) throws Exception {
        if (CollectionUtils.isEmpty(backgroundReqs)) {
            return;
        }
        for (CreatePosterDataReq backgroundReq : backgroundReqs) {
            if (!StringUtils.hasText(backgroundReq.getContent())) {
                continue;
            }
            BufferedImage backgroundImg = readRemoteImage(backgroundReq.getContent());
            g.drawImage(backgroundImg, backgroundReq.getX(), backgroundReq.getY(), null);
        }
    }

    private static void drawHeadImage(Graphics2D g, List<CreatePosterDataReq> headReqs) throws Exception {
        if (CollectionUtils.isEmpty(headReqs)) {
            return;
        }
        for (CreatePosterDataReq headReq : headReqs) {
            if (!StringUtils.hasText(headReq.getContent())) {
                continue;
            }
            BufferedImage headImage = readRemoteImage(headReq.getContent());
            headImage = PosterUtil.transferRoundImage(headImage);
            g.drawImage(headImage, headReq.getX(), headReq.getY(), headReq.getWidth(), headReq.getHeight(), null);
        }
    }

    private static void drawImage(Graphics2D g, List<CreatePosterDataReq> imageReqs) throws Exception {
        if (CollectionUtils.isEmpty(imageReqs)) {
            return;
        }
        for (CreatePosterDataReq imageReq : imageReqs) {
            if (!StringUtils.hasText(imageReq.getContent())) {
                continue;
            }
            BufferedImage headImage = readRemoteImage(imageReq.getContent());
            g.drawImage(headImage, imageReq.getX(), imageReq.getY(), imageReq.getWidth(), imageReq.getHeight(), null);
        }
    }

    private static void drawRadiusImage(Graphics2D g, List<CreatePosterDataReq> radiusReqs) throws Exception {
        if (CollectionUtils.isEmpty(radiusReqs)) {
            return;
        }
        for (CreatePosterDataReq radiusReq : radiusReqs) {
            if (!StringUtils.hasText(radiusReq.getContent())) {
                continue;
            }
            BufferedImage srcImage = readRemoteImage(radiusReq.getContent());
            int radius = radiusReq.getRadius() == null ? 0 : radiusReq.getRadius();
            int border = radiusReq.getBorder() == null ? 0 : radiusReq.getBorder();
            int padding = radiusReq.getPadding() == null ? 0 : radiusReq.getPadding();
            BufferedImage radiusImage = setRadius(srcImage, radius, border, padding, radiusReq.getWidth(), radiusReq.getHeight());
            g.drawImage(radiusImage, radiusReq.getX(), radiusReq.getY(), null);
        }
    }

    private static BufferedImage readRemoteImage(String imageUrl) throws IOException {
        ImageIO.setUseCache(false);
        imageUrl = resolveImageUrl(imageUrl);
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(imageUrl))
                    .timeout(IMAGE_REQUEST_TIMEOUT)
                    .header("User-Agent", "yoao-poster/1.0")
                    .GET()
                    .build();
            HttpResponse<byte[]> response = IMAGE_HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IOException("图片下载失败，HTTP状态码：" + response.statusCode() + "，url：" + imageUrl);
            }
            byte[] imageBytes = response.body();
            if (imageBytes.length > MAX_REMOTE_IMAGE_BYTES) {
                throw new IOException("图片过大：" + imageBytes.length + " bytes，url：" + imageUrl);
            }
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));
            if (image == null) {
                throw new IOException("无法解析图片：" + imageUrl);
            }
            return image;
        } catch (IllegalArgumentException e) {
            throw new IOException("图片地址不合法：" + imageUrl, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("图片读取被中断：" + imageUrl, e);
        } catch (IOException e) {
            throw new IOException("图片下载失败（连接超时或网络异常），url：" + imageUrl, e);
        }
    }

    /**
     * 测试环境将图片域名替换为内网地址，避免域名回环，保留原路径和查询参数。
     */
    private static String resolveImageUrl(String imageUrl) {
        // if (isTestEnv()) {
        //     return imageUrl.replaceFirst("(?i)^https?://[^/?#]+", "http://10.110.0.174:1000");
        // }
        return imageUrl;
    }

    private static boolean isTestEnv() {
        // return environment != null && environment.acceptsProfiles(Profiles.of(GlobalConstant.Env.TEST));
        return false;
    }

    /**
     * 计算文字的像素宽度
     *
     * @param text     文字内容
     * @param fontType 字体类型
     * @param fontSize 字体大小
     * @return 文字宽度（像素）
     */
    public static int calculateTextWidth(String text, String fontType, int fontSize) {
        if (!StringUtils.hasText(text)) {
            return 0;
        }
        // 创建字体
        Font font = PosterUtil.getFontBySize(fontType, fontSize);

        // 创建一个临时 BufferedImage 来获取 FontRenderContext
        BufferedImage tempImg = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = tempImg.createGraphics();
        try {
            FontRenderContext frc = g2d.getFontRenderContext();
            Rectangle2D bounds = font.getStringBounds(text, frc);
            return (int) Math.round(bounds.getWidth());
        } finally {
            g2d.dispose();
        }
    }


    /**
     * 绘制文字，支持根据指定宽度自动换行
     * 高度不足时垂直居中
     * 高度超出时截断并在末尾用省略号替代
     */
    private static void drawText(Graphics2D g, List<CreatePosterDataReq> textReqs) {
        if (CollectionUtils.isEmpty(textReqs)) {
            return;
        }
        for (CreatePosterDataReq textReq : textReqs) {
            if (!StringUtils.hasText(textReq.getContent())) {
                continue;
            }
            // 创建字体
            CreatePosterTextInfoReq textInfo = textReq.getTextInfo();
            Integer fontSize = textInfo.getFontSize();
            Font font = PosterUtil.getFontBySize(textInfo.getFontType(), fontSize);
            g.setFont(font);
            g.setColor(Color.decode(textInfo.getFontColor()));

            int startX = textReq.getX();
            int startY = textReq.getY();
            Integer maxWidth = textReq.getWidth();
            Integer maxHeight = textReq.getHeight();

            // 如果没有指定宽度，按单行绘制（原有逻辑）
            if (maxWidth == null || maxWidth <= 0) {
                g.drawString(textReq.getContent(), startX, getYByFont(font, startY));
                continue;
            }

            int lineHeight = (int) (fontSize * 1.4);

            // 按宽度换行，得到每行文字列表
            List<String> lines = wrapTextByWidth(g, font, textReq.getContent(), maxWidth);

            // 根据高度处理截断或居中
            if (maxHeight != null && maxHeight > 0) {
                int maxLines = maxHeight / lineHeight;
                if (maxLines <= 0) {
                    maxLines = 1; // 至少保留一行
                }

                if (lines.size() > maxLines) {
                    // 超出高度：截断并追加省略号
                    lines = lines.subList(0, maxLines);
                    // 最后一行追加省略号，确保不超出宽度
                    String lastLine = lines.get(maxLines - 1);
                    String ellipsis = "...";
                    float ellipsisWidth = (float) font.getStringBounds(ellipsis,
                            g.getFontRenderContext()).getWidth();
                    lastLine = truncateLineToFit(g, font, lastLine, maxWidth - (int) ellipsisWidth);
                    lines.set(maxLines - 1, lastLine + ellipsis);
                } else {
                    // 高度不足：垂直居中
                    int totalTextHeight = lines.size() * lineHeight;
                    int offset = (maxHeight - totalTextHeight) / 2;
                    startY = startY + offset;
                }
            }

            // 逐行绘制
            int currentY = startY;
            for (String line : lines) {
                g.drawString(line, startX, getYByFont(font, currentY));
                currentY += lineHeight;
            }
        }
    }

    /**
     * 按指定宽度将文字换行，返回每行文字列表
     */
    private static List<String> wrapTextByWidth(Graphics2D g, Font font, String text, int maxWidth) {
        FontRenderContext frc = g.getFontRenderContext();
        List<String> lines = new ArrayList<>();
        StringBuilder currentLine = new StringBuilder();
        float currentLineWidth = 0;

        for (int i = 0; i < text.length(); i++) {
            String ch = text.substring(i, i + 1);
            float charWidth = (float) font.getStringBounds(ch, frc).getWidth();

            // 遇到换行符，强制换行
            if ("\n".equals(ch)) {
                lines.add(currentLine.toString());
                currentLine = new StringBuilder();
                currentLineWidth = 0;
                continue;
            }

            // 超出宽度，先保存当前行，再换行
            if (currentLineWidth + charWidth > maxWidth && currentLine.length() > 0) {
                lines.add(currentLine.toString());
                currentLine = new StringBuilder();
                currentLineWidth = 0;
            }

            currentLine.append(ch);
            currentLineWidth += charWidth;
        }

        // 最后不足一行的内容也要保存
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }

        return lines;
    }

    /**
     * 截断文字使其加上省略号后不超过指定宽度
     */
    private static String truncateLineToFit(Graphics2D g, Font font, String line, int availableWidth) {
        if (availableWidth <= 0) {
            return "";
        }
        FontRenderContext frc = g.getFontRenderContext();
        StringBuilder sb = new StringBuilder();
        float currentWidth = 0;
        for (int i = 0; i < line.length(); i++) {
            String ch = line.substring(i, i + 1);
            float charWidth = (float) font.getStringBounds(ch, frc).getWidth();
            if (currentWidth + charWidth > availableWidth) {
                break;
            }
            sb.append(ch);
            currentWidth += charWidth;
        }
        return sb.toString();
    }



    private static void drawQrCode(Graphics2D g, List<CreatePosterDataReq> qrcodeReqs) {
        if (CollectionUtils.isEmpty(qrcodeReqs)) {
            return;
        }
        for (CreatePosterDataReq qrcodeReq : qrcodeReqs) {
            if (!StringUtils.hasText(qrcodeReq.getContent())) {
                continue;
            }
            BufferedImage bufferedImage = PosterUtil.generateTwoDimensionCode(null, qrcodeReq.getContent(), qrcodeReq.getWidth(), qrcodeReq.getHeight());
            g.drawImage(bufferedImage, qrcodeReq.getX(), qrcodeReq.getY(), null);
        }
    }

    /**
     * 获取指定大小的字体
     * @author shangtj
     * @date 2021/5/14 17:55
     * @param font 字体
     * @param size 大小
     * @return {@link Font}
     */
    public static Font getFontBySize(String font, int size) {
        if (PING_FANG_BOLD_BOLD.equals(font)) {
            return FontByResourcesEnum.PING_FANG_BOLD_BOLD.get(size);
        } else if (PING_FANG_BOLD_PLAIN.equals(font)) {
            return FontByResourcesEnum.PING_FANG_BOLD_PLAIN.get(size);
        } else if (PING_FANG_MEDIUM_BOLD.equals(font)) {
            return FontByResourcesEnum.PING_FANG_MEDIUM_BOLD.get(size);
        } else if (PING_FANG_MEDIUM_PLAIN.equals(font)) {
            return FontByResourcesEnum.PING_FANG_MEDIUM_PLAIN.get(size);
        }else if (SONG_TI_BOLD.equals(font)) {
            return FontByResourcesEnum.SONG_TI_BOLD.get(size);
        }else if (SONG_TI_PLAIN.equals(font)) {
            return FontByResourcesEnum.SONG_TI_PLAIN.get(size);
        }else {
            return FontByResourcesEnum.PING_FANG_BOLD_PLAIN.get(size);
        }
    }
}
