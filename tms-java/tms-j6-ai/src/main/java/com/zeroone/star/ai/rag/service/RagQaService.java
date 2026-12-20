package com.zeroone.star.ai.rag.service;

import com.zeroone.star.ai.config.TmsAiProperties;
import com.zeroone.star.ai.rag.client.RagModelClient;
import com.zeroone.star.ai.rag.client.DashVectorClient;
import com.zeroone.star.ai.rag.client.VectorHit;
import com.zeroone.star.ai.rag.model.RagAnswerVO;
import com.zeroone.star.ai.rag.model.RagReferenceVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 描述：RAG 问答服务：Spring AI 问题向量化 → DashVector 相似度检索 → 拼接参考资料 → Spring AI 生成带引用的回答
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Slf4j
@Service
public class RagQaService {

    private static final String SYSTEM_PROMPT = """
            你是智运运输管理系统（TMS）的智能知识库问答助手。请严格依据给出的参考资料回答用户问题：
            1. 只使用参考资料中的信息作答，禁止凭空编造；
            2. 涉及字段、状态值、流程规则时，以参考资料为准；
            3. 回答中的关键结论后面用 [资料1]、[资料2] 这样的标记注明引用来源；
            4. 如果参考资料不足以回答问题，请明确说明“知识库中没有找到足够的信息”，并给出可行建议；
            5. 使用简体中文，条理清晰、简明扼要地作答。
            """;

    private static final String EMPTY_ANSWER = "知识库中暂未检索到与该问题相关的内容，暂时无法回答，请尝试换个问法或先重建知识库索引。";

    private final TmsAiProperties properties;
    private final RagModelClient ragModelClient;
    private final DashVectorClient dashVectorClient;

    public RagQaService(TmsAiProperties properties,
                        RagModelClient ragModelClient,
                        DashVectorClient dashVectorClient) {
        this.properties = properties;
        this.ragModelClient = ragModelClient;
        this.dashVectorClient = dashVectorClient;
    }

    /**
     * 检索增强问答
     *
     * @param question 用户问题
     * @param topK     召回切片数量，为空时使用配置默认值
     * @return 带引用的回答
     */
    public RagAnswerVO ask(String question, Integer topK) {
        if (!StringUtils.hasText(question)) {
            throw new IllegalArgumentException("问题不能为空");
        }
        int k = (topK == null || topK <= 0) ? properties.getRag().getTopK() : Math.min(topK, 10);

        // 1. 问题向量化（text_type=query）
        List<float[]> queryVectors = ragModelClient.embed(List.of(question.trim()), "query");
        // 2. DashVector 相似度检索
        List<VectorHit> hits = dashVectorClient.query(queryVectors.get(0), k);

        // 3. 组装参考资料与引用列表
        StringBuilder context = new StringBuilder();
        List<RagReferenceVO> references = new ArrayList<>();
        int index = 1;
        for (VectorHit hit : hits) {
            if (!StringUtils.hasText(hit.content())) {
                continue;
            }
            String title = StringUtils.hasText(hit.title()) ? hit.title() : hit.source();
            context.append("[资料").append(index).append("] 标题：").append(title)
                    .append("（来源：").append(hit.source()).append("）\n")
                    .append(hit.content()).append("\n\n");
            references.add(new RagReferenceVO(index, title, hit.source(), hit.content(), hit.score()));
            index++;
        }
        if (references.isEmpty()) {
            return new RagAnswerVO(EMPTY_ANSWER, List.of());
        }

        // 4. 调用大模型基于参考资料生成回答
        String userPrompt = "参考资料：\n" + context + "用户问题：" + question.trim();
        String answer = ragModelClient.chat(SYSTEM_PROMPT, userPrompt);
        log.info("RAG 问答完成：问题=「{}」，召回 {} 条参考资料", question.trim(), references.size());
        return new RagAnswerVO(answer, references);
    }
}