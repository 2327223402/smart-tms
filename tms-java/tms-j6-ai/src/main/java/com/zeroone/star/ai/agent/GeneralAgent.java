package com.zeroone.star.ai.agent;

import com.alibaba.cloud.ai.graph.agent.Agent;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;

/**
 * <p>
 * 描述：通用问答智能体，不挂载任何工具，负责问候、闲聊与通用问答，
 * 同时作为路由失败时的降级应答方
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 等待幸福
 * @version 1.0.0
 */
@Component
public class GeneralAgent extends BaseAiAgent {

    /**
     * 框架内智能体名称，路由结果与该名称精确匹配，也用作降级兜底方
     */
    public static final String NAME = "general_assistant";

    /**
     * 输出键，路由场景下必须显式指定，否则 RoutingMergeNode 不会收集其结果
     */
    public static final String OUTPUT_KEY = "general_answer";

    private final ReactAgent reactAgent;

/**
 * 构建通用问答智能体
 *
 * @param chatModel 大模型
 */

public GeneralAgent(ChatModel chatModel) {
    reactAgent = ReactAgent.builder()
            .name(NAME)
            .description("通用问答智能体。处理打招呼、闲聊、常识问答、文本写作等通用请求；当用户意图不明确、无法判断属于数据管理还是地图查询时，将作为兜底应答方")
            .model(chatModel)
            .systemPrompt("""
                        你是一个有温度的通用助手，请直接回答用户的问题。
                        """)
            .outputKey(OUTPUT_KEY)
            // 复用基类保存器，以便统一回收匿名会话的检查点
            .saver(saver)
            .build();
}

    @Override
    public Agent agent() { return reactAgent; }

    @Nullable
    @Override
    public String call(String message, String userId) {
        return extractAnswer(run(reactAgent, message, userId), OUTPUT_KEY);
    }
}