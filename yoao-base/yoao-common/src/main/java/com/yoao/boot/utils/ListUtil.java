package com.yoao.boot.utils;


import com.yoao.boot.constant.GlobalConstant;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;


/**
 * @author: wu
 * @create: 2020-10-26 14:03
 */
public class ListUtil {

    /**
     * 求差
     * 移除原集合包含的目标集合数据，返回新集合
     *
     * @param source      原集合
     * @param destination 目标集合
     * @return {@link List<T>}
     * @author wu
     * @date 2020/10/26 14:16
     */
    public static <T> List<T> listDifference(List<T> source, List<T> destination) {
        if (ObjectUtils.isEmpty(source) || ObjectUtils.isEmpty(destination)) {
            return source;
        }
        Set<T> destinationSet = new HashSet<>(destination);
        return source.stream().filter(item -> !destinationSet.contains(item))
                .collect(Collectors.toList());
    }

    /**
     * 求交
     * 返回原集合与目标集合共有的数据集合
     *
     * @param source
     * @param destination
     * @return {@link List<T>}
     * @author wu
     * @date 2020/10/26 14:18
     */
    public static <T> List<T> listCommon(List<T> source, List<T> destination) {
        if (ObjectUtils.isEmpty(source) || ObjectUtils.isEmpty(destination)) {
            return Collections.emptyList();
        }
        Set<T> destinationSet = new HashSet<>(destination);
        return source.stream().filter(destinationSet::contains)
                .collect(Collectors.toList());
    }

    /**
     * 解析字符串到List
     *
     * @param source
     * @return {@link List<String>}
     * @author wu
     * @date 2021/3/3 10:38
     */
    public static List<String> convertToList(String source) {
        if (StringUtils.isEmpty(source)) {
            return Collections.emptyList();
        }
        return Arrays.asList(source.split(","));
    }

    /**
     * 解析字符串到List
     *
     * @param source
     * @return {@link List< Long>}
     * @author wu
     * @date 2021/3/3 10:38
     */
    public static List<Long> convertToLong(String source) {
        if (StringUtils.isEmpty(source)) {
            return Collections.emptyList();
        }
        return Arrays.stream(source.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());

    }


    /**
     * List转为String ，拼接
     *
     * @param source
     * @return {@link String}
     * @author wu
     * @date 2021/3/31 10:56
     */
    public static String convertToString(Collection<String> source) {
        if (CollectionUtils.isEmpty(source)) {
            return "";
        }
        StringJoiner joiner = new StringJoiner(GlobalConstant.Symbol.COMMA);
        source.forEach(joiner::add);
        return joiner.toString();
    }

    public static String convertToString(Collection<String> source, String joint) {
        if (CollectionUtils.isEmpty(source)) {
            return "";
        }
        StringJoiner joiner = new StringJoiner(joint);
        source.forEach(joiner::add);
        return joiner.toString();
    }

    /**
     * List<byte[]>转成List<String>
     *
     * @param byteList
     * @return {@link List<String>}
     * @author Cilen.Xu
     * @date 2021/4/12 14:03
     */
    public static List<String> convertToListString(List<byte[]> byteList) {
        List<String> listString = new ArrayList<>();
        if (!ObjectUtils.isEmpty(byteList)) {
            for (byte[] bArr : byteList) {
                listString.add(new String(bArr));
            }
        }
        return listString;
    }

    /**
     * 多个list取交集
     * @author xl
     * @date 2021/4/27 16:33
     * @param elementLists
     * @return {@link List<>}
     */
    /**
     * 根据key先去重函数
     *
     * @param keyExtractor
     * @param <T>
     * @return
     */
    public static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Map<Object, Boolean> seen = new ConcurrentHashMap<>(16);
        return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }

    /**
     * 判断2个List是否有交集
     *
     * @param source
     * @param destination
     * @return
     * @author YHB
     * @date 2021/12/6 17:20
     **/
    public static boolean hasCommon(List<String> source, List<String> destination) {
        if (CollectionUtils.isEmpty(source) || CollectionUtils.isEmpty(destination)) {
            return false;
        }
        for (String s : source) {
            if (destination.contains(s)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 数组转list
     *
     * @param array
     * @param <E>
     * @return
     * @author zt
     */
    public static <E> List<E> transferArrayToList(E[] array) {
        List<E> transferedList = new ArrayList<>();
        Arrays.stream(array).forEach(arr -> transferedList.add(arr));
        return transferedList;
    }


    /**
     * 计算每个list的起始长度
     *
     * @param dataNum
     * @param threadNum
     * @return
     */
    public static List<Map<String, Integer>> getSplitPram(int dataNum, int threadNum) {
        int dataSize = 0;
        Map<String, Integer> subPram = new HashMap<String, Integer>();
        List<Map<String, Integer>> list = new ArrayList<Map<String, Integer>>(threadNum);
        if (dataNum <= threadNum) {
            dataSize = dataNum;
            threadNum = 1;
        } else {
            dataSize = dataNum / threadNum;
        }

        for (int i = 1; i <= threadNum; i++) {
            subPram = new HashMap<String, Integer>();
            subPram.put("startIndex", (i - 1) * dataSize);
            subPram.put("endIndex", i == threadNum ? dataNum : (i * dataSize));
            list.add(subPram);
        }
        return list;
    }

    /**
     * 将数组分解成多个List（根据下表截取）
     *
     * @param list
     * @param num
     * @param <T>
     * @return
     */
    public static <T> List<List<T>> dismemberList(List<T> list, Integer num) {
        List<List<T>> lists = new ArrayList<>();
        int size = list.size();
        int remainder = size >> num;
        int i1 = (size - remainder) / num;
        if (list.size() < num) {
            lists.add(list);
            return lists;
        }
        for (int i = 0; i < i1; i++) {
            lists.add(list.subList(i == 0 ? 0 : (num * i), num * (i + 1)));
        }
        // 剩下的几位余数
        if (remainder != 0) {
            lists.add(list.subList(size - remainder, size));
        }
        return lists;

    }


    /**
     * 判断集合对象里面的某一个字段值是都都相等
     *
     * @param list
     * @param propertyExtractor
     * @return {@link boolean}
     * @author CYS
     * @date 2026/1/9 21:20
     */
    public static <T> boolean allSameProperty(List<T> list, Function<T, ?> propertyExtractor) {
        if (list == null || list.isEmpty()) {
            return true;
        }
        Object firstValue = propertyExtractor.apply(list.get(0));

        return list.stream().allMatch(item -> Objects.equals(firstValue, propertyExtractor.apply(item)));
    }


    /**
     * 获取list<integer> 和最大数字一起连续自增数字的数量
     * @param numbers
     * @return {@link int}
     * @author CYS
     * @date 2026/1/28 10:43
     */
}
