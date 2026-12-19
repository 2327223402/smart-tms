package com.zeroone.star.ai.rag.service;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 描述：文本切片器，按「段落优先 + 句子兜底」的规则切分知识库正文，相邻切片保留一定重叠
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Component
public class TextChunker {

    /**
     * 判断切片结束位置时，优先查找的断句符（按优先级从高到低）
     */
    private static final String[] BOUNDARIES = {"\n\n", "\n", "。", "；", "！", "？", ". "};

    /**
     * 切分文本
     *
     * @param text      原文
     * @param chunkSize 单个切片最大字符数
     * @param overlap   相邻切片重叠字符数
     * @return 切片列表（保持原文顺序）
     */
    public List<String> split(String text, int chunkSize, int overlap) {
        List<String> chunks = new ArrayList<>();
        if (text == null) {
            return chunks;
        }
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n').trim();
        if (normalized.isEmpty()) {
            return chunks;
        }
        int size = Math.max(chunkSize, 100);
        int stepOverlap = Math.min(Math.max(overlap, 0), size / 2);
        int length = normalized.length();
        if (length <= size) {
            chunks.add(normalized);
            return chunks;
        }

        int start = 0;
        while (start < length) {
            int end = Math.min(start + size, length);
            if (end < length) {
                int cut = findBoundary(normalized, start, end);
                if (cut > start + size / 2) {
                    end = cut;
                }
            }
            String chunk = normalized.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }
            if (end >= length) {
                break;
            }
            int nextStart = end - stepOverlap;
            start = Math.max(nextStart, start + 1);
        }
        return chunks;
    }

    /**
     * 在 [start, end] 区间内从后往前寻找最合适的断句位置
     *
     * @return 断句位置（含该位置字符），未找到时返回 -1
     */
    private int findBoundary(String text, int start, int end) {
        for (String boundary : BOUNDARIES) {
            int idx = text.lastIndexOf(boundary, end - 1);
            if (idx >= start) {
                return idx + boundary.length();
            }
        }
        return -1;
    }
}