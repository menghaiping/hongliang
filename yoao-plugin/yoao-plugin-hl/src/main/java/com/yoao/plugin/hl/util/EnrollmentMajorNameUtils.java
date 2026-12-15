package com.yoao.plugin.hl.util;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

/**
 * <p>
 * 本科专业名归一工具
 * </p>
 * <p>
 * 源 PDF 拆行会把「计算机 科学与技术」带进来（半角/全角空格、零宽字符），
 * 而热度计数与回显都以专业名为键，同一个专业必须归一到同一个键上，否则会裂成多条热度行。
 * </p>
 *
 * @author system
 * @since 2026-11-02
 */
public final class EnrollmentMajorNameUtils {

    /**
     * 归一用：半角/全角空格与零宽字符
     */
    private static final Pattern MAJOR_NAME_NOISE =
            Pattern.compile("[ \\t\u3000\\u200b\\u200c\\u200d\\u200e\\u200f\ufeff]");

    /**
     * 省控线别名括注：「计算机科学与技术（含计算机应用工程）」里那一段
     */
    private static final Pattern ALIAS_SUFFIX =
            Pattern.compile("[（(]\\s*含\\s*([^）)]*)[）)]");

    /**
     * 计划类型后缀：「（退役士兵）」「（建档立卡）」等
     */
    private static final Pattern PLAN_TYPE_SUFFIX =
            Pattern.compile("[（(][^）)]*(退役|退伍|建档|立卡)[^）)]*[）)]");

    /**
     * 学制后缀：「（3年制）」「（三年学制）」等，学制不属于专业名
     */
    private static final Pattern DURATION_SUFFIX =
            Pattern.compile("[（(]\\s*[0-9一二三四五六七八九十]+\\s*年(制|学制)[）)]");

    private EnrollmentMajorNameUtils() {
    }

    /**
     * 专业名归一：去掉半角/全角空格与零宽字符，让「计算机 科学与技术」与「计算机科学与技术」落到同一个键
     *
     * @param majorName 专业名称
     * @return 归一后的名称，入参为空时返回空串
     */
    public static String normalize(String majorName) {
        if (StringUtils.isBlank(majorName)) {
            return "";
        }
        return MAJOR_NAME_NOISE.matcher(majorName).replaceAll("");
    }

    /**
     * 专业名归一为「计数键」：剥计划类型后缀、学制后缀、省控线别名括注，再去空格与零宽字符。
     * <p>
     * 全站「该专业已被 N 人查询过」类计数必须用同一个键，否则同一个专业会在明细表里裂成多行：
     * 「计算机科学与技术（建档立卡）」「计算机科学与技术（3年制）」要归到与
     * 「计算机科学与技术」同一行。
     *
     * @param majorName 专业名称
     * @return 计数键，入参为空时返回空串
     */
    public static String toMajorKey(String majorName) {
        if (StringUtils.isBlank(majorName)) {
            return "";
        }
        String name = PLAN_TYPE_SUFFIX.matcher(majorName).replaceAll("");
        name = DURATION_SUFFIX.matcher(name).replaceAll("");
        name = ALIAS_SUFFIX.matcher(name).replaceAll("");
        return normalize(name);
    }
}
