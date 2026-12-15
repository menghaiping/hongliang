package com.yoao.boot.poster.utils;

import lombok.extern.slf4j.Slf4j;

import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 通过字体资源文件创建字体
 * </p >
 *
 * @author shangtj
 * @since 2021-05-14 17:01
 */
@Slf4j
public enum FontByResourcesEnum {

    /**
     *
     */
    instance;

    /**
     * 使用演示
     * PING_FANG_BOLD_BOLD_LIST.get(5) 就是获取大小为 5 的Font粗体对象
     */
    public static final List<Font> PING_FANG_BOLD_BOLD = new ArrayList<>();
    public static final List<Font> PING_FANG_BOLD_PLAIN = new ArrayList<>();

    public static final List<Font> PING_FANG_MEDIUM_BOLD = new ArrayList<>();
    public static final List<Font> PING_FANG_MEDIUM_PLAIN = new ArrayList<>();

    public static final List<Font> SONG_TI_BOLD = new ArrayList<>();
    public static final List<Font> SONG_TI_PLAIN = new ArrayList<>();


    static {
        try {
            InputStream pingFangBoldFile = FontByResourcesEnum.class.getClassLoader()
                    .getResourceAsStream("font/PingFangBold.ttf");
            InputStream pingFangMediumFile = FontByResourcesEnum.class.getClassLoader()
                    .getResourceAsStream("font/PingFangMedium.ttf");
            InputStream simSunFile = FontByResourcesEnum.class.getClassLoader()
                    .getResourceAsStream("font/Songti.ttc");
            // 粗体苹方字
            Font createPingFangBold = Font.createFont(Font.TRUETYPE_FONT, pingFangBoldFile);
            createListRes(PING_FANG_BOLD_BOLD, Font.BOLD, createPingFangBold);
            createListRes(PING_FANG_BOLD_PLAIN, Font.PLAIN, createPingFangBold);

            Font createPintFangMedium = Font.createFont(Font.TRUETYPE_FONT, pingFangMediumFile);
            createListRes(PING_FANG_MEDIUM_BOLD, Font.BOLD, createPintFangMedium);
            createListRes(PING_FANG_MEDIUM_PLAIN, Font.PLAIN, createPintFangMedium);

            Font createSongTi = Font.createFont(Font.TRUETYPE_FONT, simSunFile);
            createListRes(SONG_TI_BOLD, Font.BOLD, createSongTi);
            createListRes(SONG_TI_PLAIN, Font.PLAIN, createSongTi);

            pingFangBoldFile.close();
            pingFangMediumFile.close();
            simSunFile.close();
        } catch (IOException | FontFormatException e) {
            log.error("关闭文件流失败，异常原因:{}", e);
        }
    }

    /**
     * 通过循环 创建 0 - 100 大小的字体文件 一般足够项目使用
     * @author shangtj
     * @date 2021/5/14 17:10
     * @param res
     * @param style
     * @param createFont
     * @return
     */
    public static void createListRes(List<Font> res, int style, Font createFont) {
        try {
            for (int i = 0; i <= 100; i++) {
                res.add(createFont.deriveFont(style, i));
            }
        } catch (Exception e) {
            log.error("创建字体失败，异常原因:{}", e);
        }
    }

}
