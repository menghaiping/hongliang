package com.yoao.boot.utils;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;
import java.util.Objects;
import java.util.function.UnaryOperator;

/**
 * @Auther: admin
 * @Date: 2026/7/1 09:31
 * @Description: DateUtil
 */
public class DateUtil {

    // ==================== 常量 ====================
    public static final String PATTERN_DATE = "yyyy-MM-dd";
    public static final String YYYYMMDD = "yyyyMMdd";
    public static final String PATTERN_TIME = "HH:mm:ss";
    public static final String PATTERN_DATETIME = "yyyy-MM-dd HH:mm:ss";
    public static final String PATTERN_DATETIME_MS = "yyyy-MM-dd HH:mm:ss.SSS";
    public static final String PATTERN_ISO = "yyyy-MM-dd'T'HH:mm:ss";
    public static final String SHORT_DATE = "yyMMdd";
    public static final DateTimeFormatter FORMATTER_DATE = DateTimeFormatter.ofPattern(PATTERN_DATE);
    public static final DateTimeFormatter FORMATTER_TIME = DateTimeFormatter.ofPattern(PATTERN_TIME);
    public static final DateTimeFormatter FORMATTER_DATETIME = DateTimeFormatter.ofPattern(PATTERN_DATETIME);
    public static final DateTimeFormatter FORMATTER_DATETIME_MS = DateTimeFormatter.ofPattern(PATTERN_DATETIME_MS);
    public static final DateTimeFormatter FORMATTER_ISO = DateTimeFormatter.ofPattern(PATTERN_ISO);
    public static final String START_TIME = "00:00:00";
    public static final String END_TIME = "23:59:59";
    private DateUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // ==================== 当前时间 ====================
    public static LocalDate currentDate() {
        return LocalDate.now();
    }

    public static LocalTime currentTime() {
        return LocalTime.now();
    }

    public static LocalDateTime currentDateTime() {
        return LocalDateTime.now();
    }

    public static Instant currentInstant() {
        return Instant.now();
    }

    // ==================== Date <-> LocalDateTime 互转 ====================
    public static LocalDateTime toLocalDateTime(Date date) {
        Objects.requireNonNull(date, "date must not be null");
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    public static LocalDate toLocalDate(Date date) {
        return toLocalDateTime(date).toLocalDate();
    }

    public static LocalTime toLocalTime(Date date) {
        return toLocalDateTime(date).toLocalTime();
    }

    public static Date toDate(LocalDateTime localDateTime) {
        Objects.requireNonNull(localDateTime, "localDateTime must not be null");
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    public static Date toDate(LocalDate localDate) {
        return toDate(localDate.atStartOfDay());
    }

    // ==================== 格式化 ====================
    public static String format(LocalDateTime dateTime, String pattern) {
        return dateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

    public static String format(LocalDateTime dateTime, DateTimeFormatter formatter) {
        return dateTime.format(formatter);
    }

    public static String formatDate(LocalDateTime dateTime) {
        return format(dateTime, FORMATTER_DATE);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return format(dateTime, FORMATTER_DATETIME);
    }

    public static String formatDateTimeMs(LocalDateTime dateTime) {
        return format(dateTime, FORMATTER_DATETIME_MS);
    }

    // ==================== 解析 ====================
    public static LocalDateTime parse(String text, String pattern) {
        return LocalDateTime.parse(text, DateTimeFormatter.ofPattern(pattern));
    }

    public static LocalDateTime parse(String text, DateTimeFormatter formatter) {
        return LocalDateTime.parse(text, formatter);
    }

    public static LocalDateTime parseDateTime(String text) {
        return parse(text, FORMATTER_DATETIME);
    }

    public static LocalDate parseDate(String text) {
        return LocalDate.parse(text, FORMATTER_DATE);
    }

    public static LocalTime parseTime(String text) {
        return LocalTime.parse(text, FORMATTER_TIME);
    }

    // ==================== 日期加减 ====================
    public static LocalDateTime plusYears(LocalDateTime dateTime, long years) {
        return dateTime.plusYears(years);
    }

    public static LocalDateTime plusMonths(LocalDateTime dateTime, long months) {
        return dateTime.plusMonths(months);
    }

    public static LocalDateTime plusDays(LocalDateTime dateTime, long days) {
        return dateTime.plusDays(days);
    }

    public static LocalDateTime plusHours(LocalDateTime dateTime, long hours) {
        return dateTime.plusHours(hours);
    }

    public static LocalDateTime plusMinutes(LocalDateTime dateTime, long minutes) {
        return dateTime.plusMinutes(minutes);
    }

    public static LocalDateTime plusSeconds(LocalDateTime dateTime, long seconds) {
        return dateTime.plusSeconds(seconds);
    }

    public static LocalDateTime minusYears(LocalDateTime dateTime, long years) {
        return dateTime.minusYears(years);
    }

    public static LocalDateTime minusMonths(LocalDateTime dateTime, long months) {
        return dateTime.minusMonths(months);
    }

    public static LocalDateTime minusDays(LocalDateTime dateTime, long days) {
        return dateTime.minusDays(days);
    }

    public static LocalDateTime minusHours(LocalDateTime dateTime, long hours) {
        return dateTime.minusHours(hours);
    }

    public static LocalDateTime minusMinutes(LocalDateTime dateTime, long minutes) {
        return dateTime.minusMinutes(minutes);
    }

    public static LocalDateTime minusSeconds(LocalDateTime dateTime, long seconds) {
        return dateTime.minusSeconds(seconds);
    }

    // ==================== 时间差计算 ====================
    public static long betweenYears(LocalDateTime start, LocalDateTime end) {
        return ChronoUnit.YEARS.between(start, end);
    }

    public static long betweenMonths(LocalDateTime start, LocalDateTime end) {
        return ChronoUnit.MONTHS.between(start, end);
    }

    public static long betweenDays(LocalDateTime start, LocalDateTime end) {
        return ChronoUnit.DAYS.between(start, end);
    }

    public static long betweenHours(LocalDateTime start, LocalDateTime end) {
        return ChronoUnit.HOURS.between(start, end);
    }

    public static long betweenMinutes(LocalDateTime start, LocalDateTime end) {
        return ChronoUnit.MINUTES.between(start, end);
    }

    public static long betweenSeconds(LocalDateTime start, LocalDateTime end) {
        return ChronoUnit.SECONDS.between(start, end);
    }

    // ==================== 判断 ====================
    public static boolean isAfter(LocalDateTime dateTime, LocalDateTime other) {
        return dateTime.isAfter(other);
    }

    public static boolean isBefore(LocalDateTime dateTime, LocalDateTime other) {
        return dateTime.isBefore(other);
    }

    public static boolean isEqual(LocalDateTime dateTime, LocalDateTime other) {
        return dateTime.isEqual(other);
    }

    public static boolean isBetween(LocalDateTime dateTime, LocalDateTime start, LocalDateTime end) {
        return (dateTime.isAfter(start) || dateTime.isEqual(start)) &&
                (dateTime.isBefore(end) || dateTime.isEqual(end));
    }

    // ==================== 获取特殊时间 ====================
    public static LocalDateTime startOfDay(LocalDateTime dateTime) {
        if(Objects.isNull(dateTime)){
            return null;
        }
        return dateTime.toLocalDate().atStartOfDay();
    }

    public static LocalDateTime endOfDay(LocalDateTime dateTime) {
        if(Objects.isNull(dateTime)){
            return null;
        }
        return dateTime.toLocalDate().atTime(LocalTime.MAX);
    }

    public static LocalDateTime firstDayOfMonth(LocalDateTime dateTime) {
        return dateTime.with(TemporalAdjusters.firstDayOfMonth());
    }

    public static LocalDateTime lastDayOfMonth(LocalDateTime dateTime) {
        return dateTime.with(TemporalAdjusters.lastDayOfMonth());
    }

    public static LocalDateTime firstDayOfYear(LocalDateTime dateTime) {
        return dateTime.with(TemporalAdjusters.firstDayOfYear());
    }

    public static LocalDateTime lastDayOfYear(LocalDateTime dateTime) {
        return dateTime.with(TemporalAdjusters.lastDayOfYear());
    }

    public static LocalDateTime firstDayOfNextMonth(LocalDateTime dateTime) {
        return dateTime.with(TemporalAdjusters.firstDayOfNextMonth());
    }

    public static LocalDateTime firstDayOfNextYear(LocalDateTime dateTime) {
        return dateTime.with(TemporalAdjusters.firstDayOfNextYear());
    }

    // 本周第一天（周一）
    public static LocalDateTime firstDayOfWeek(LocalDateTime dateTime) {
        return dateTime.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    // 本周最后一天（周日）
    public static LocalDateTime lastDayOfWeek(LocalDateTime dateTime) {
        return dateTime.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
    }

    // ==================== 时间戳 ====================
    public static long toEpochMilli(LocalDateTime dateTime) {
        return dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    public static LocalDateTime fromEpochMilli(long epochMilli) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.systemDefault());
    }

    // ==================== 便捷构造 ====================
    public static LocalDateTime of(int year, int month, int day, int hour, int minute, int second) {
        return LocalDateTime.of(year, month, day, hour, minute, second);
    }

    public static LocalDateTime ofDate(int year, int month, int day) {
        return LocalDateTime.of(year, month, day, 0, 0, 0);
    }

    // ==================== 带时区转换 ====================
    public static LocalDateTime toTimeZone(LocalDateTime dateTime, ZoneId fromZone, ZoneId toZone) {
        return dateTime.atZone(fromZone).withZoneSameInstant(toZone).toLocalDateTime();
    }

    public static LocalDateTime toSystemZone(LocalDateTime dateTime, ZoneId fromZone) {
        return toTimeZone(dateTime, fromZone, ZoneId.systemDefault());
    }

    /**
     * 时间戳转 LocalDateTime
     *
     * @param timestamp 毫秒时间戳
     * @return {@link LocalDateTime}
     */
    public static LocalDateTime timestampToLocalDateTime(Long timestamp) {
        if (null == timestamp) {
            return null;
        }
        return Instant
                .ofEpochMilli(timestamp)
                .atZone(ZoneOffset.ofHours(8))
                .toLocalDateTime().withNano(0);
    }

    /**
     * LocalDateTime 转时间戳
     *
     * @param localDateTime {@link LocalDateTime}
     * @return {@link Long}
     */
    public static Long localDateTimeToTimestamp(LocalDateTime localDateTime) {
        if (null == localDateTime) {
            return null;
        }
        return localDateTime.toInstant(ZoneOffset.of("+8")).toEpochMilli();
    }

    public static String localDateTimeToString(LocalDateTime localDateTime) {
        return localDateToString(localDateTime, PATTERN_DATETIME);
    }

    public static String localDateToString(LocalDateTime localDateTime,String pattern) {
        if (null == localDateTime || null==pattern) {
            return null;
        }
        return  DateTimeFormatter.ofPattern(pattern).format(localDateTime);
    }

    /**
     * 时间戳转 LocalDate
     *
     * @param timestamp 毫秒时间戳
     * @return {@link LocalDate}
     */
    public static LocalDate timestampToLocalDate(Long timestamp) {
        if (null == timestamp) {
            return null;
        }
        return Instant
                .ofEpochMilli(timestamp)
                .atZone(ZoneOffset.ofHours(8))
                .toLocalDate();
    }

    public static LocalDateTime dateToLocalDateTime(Date date) {
        return Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
    /**
     * 获取当天的00:00
     * @author zjl
     * @date 2021/7/8 18:31
     * @param currentTime
     * @return {@link LocalDateTime}
     */
    public static LocalDateTime getFirstTimeOfDay(LocalDateTime currentTime){
        String currentTimeStr = String.format("%s %s", DateUtil.localDateToString(currentTime, DateUtil.PATTERN_DATE), DateUtil.START_TIME);
        return timeStrToLocalDateTime(currentTimeStr);
    }
    public static LocalDateTime getFirstTimeOfDay(String currentTime){
        String currentTimeStr = String.format("%s %s", currentTime, DateUtil.START_TIME);
        return timeStrToLocalDateTime(currentTimeStr);
    }
    /**
     * 将年月日时分秒字符串转成LocalDateTime
     * @param time
     * @return
     */
    public static LocalDateTime timeStrToLocalDateTime(String time) {
        return LocalDateTime.parse(time, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    /**
     * 获取当天的23:59
     * @author zjl
     * @date 2021/7/8 18:32
     * @param currentTime
     * @return {@link LocalDateTime}
     */
    public static LocalDateTime getLastTimeOfDay(LocalDateTime currentTime){
        String currentTimeStr = String.format("%s %s", DateUtil.localDateToString(currentTime, DateUtil.PATTERN_DATE), DateUtil.END_TIME);
        return timeStrToLocalDateTime(currentTimeStr);
    }
    public static LocalDateTime getLastTimeOfDay(String currentTime){
        String currentTimeStr = String.format("%s %s", currentTime, DateUtil.END_TIME);
        return timeStrToLocalDateTime(currentTimeStr);
    }
    public static LocalDateTime timestampSecondToLocalDateTime(Long timestamp) {
        if (null == timestamp) {
            return null;
        }
        if (timestamp.toString().length() == 13) {
            return timestampToLocalDateTime(timestamp);
        }
        return Instant
                .ofEpochSecond(timestamp)
                .atZone(ZoneOffset.ofHours(8))
                .toLocalDateTime().withNano(0);
    }

    public static boolean isWithinPeriod(LocalDateTime nowDate, LocalDateTime startDate, LocalDateTime endDate) {
        if (nowDate == null || startDate == null || endDate == null) {
            return false;
        }
        if(nowDate.isAfter(startDate) && nowDate.isBefore(endDate)){
            return true;
        }else if(nowDate.compareTo(startDate) == 0 || nowDate.compareTo(endDate) == 0){
            return true;
        }else{
            return false;
        }
    }
}
