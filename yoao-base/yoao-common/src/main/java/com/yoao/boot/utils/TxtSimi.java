package com.yoao.boot.utils;
import com.hankcs.hanlp.HanLP;
import com.hankcs.hanlp.seg.common.Term;
import java.util.*;

public class TxtSimi {

    // 中文停用词表（示例）
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "的", "了", "和", "是", "在", "我", "有", "就", "不", "人", "都", "也", "而", "与"
    ));

    // 中文分词并过滤停用词
    public static List<String> segmentAndFilter(String text) {
        List<Term> termList = HanLP.segment(text);
        List<String> words = new ArrayList<>();
        for (Term term : termList) {
            String word = term.word.trim();
            if (!word.isEmpty() && !STOP_WORDS.contains(word)) {
                words.add(word);
            }
        }
        return words;
    }

    // 生成词频向量
    public static Map<String, Integer> getWordFrequency(String text) {
        List<String> words = segmentAndFilter(text);
        Map<String, Integer> tf = new HashMap<>();
        for (String word : words) {
            if(word.length() > 1)
                tf.put(word, tf.getOrDefault(word, 0) + 1);
        }
        return tf;
    }

    // 计算余弦相似度（支持不同长度向量）
    public static double cosineSimilarity(Map<String, Integer> vec1, Map<String, Integer> vec2) {
        Set<String> allWords = new HashSet<>();
        allWords.addAll(vec1.keySet());
        allWords.addAll(vec2.keySet());

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (String word : allWords) {
            int v1 = vec1.getOrDefault(word, 0);
            int v2 = vec2.getOrDefault(word, 0);
            dotProduct += v1 * v2;
            norm1 += Math.pow(v1, 2);
            norm2 += Math.pow(v2, 2);
        }

        return (norm1 == 0 || norm2 == 0) ? 0 : dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}
