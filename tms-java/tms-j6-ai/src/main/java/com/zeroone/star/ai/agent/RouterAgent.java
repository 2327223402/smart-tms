package com.zeroone.star.ai.agent;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.Agent;
import com.alibaba.cloud.ai.graph.agent.flow.agent.LlmRoutingAgent;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <p>
 * 描述：智能路由智能体，由大模型识别用户输入意图后委派给对应的子智能体执行
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 等待幸福
 * @version 1.0.0
 */
@Slf4j
@Component
public class RouterAgent extends BaseAiAgent {

    /**
     * 路由合并节点 RoutingMergeNode 的输出键
     */
    private static final String MERGED_RESULT_KEY = "merged_result";

    /**
     * RoutingMergeNode 未取得任何子智能体结果时写入的占位句
     */
    private static final String MERGED_EMPTY_RESULT = "No results found from any knowledge source.";

    /**
     * 待尝试的子智能体输出键，按业务优先级排序
     * 此处在子类自身的初始化块中引用兄弟类常量，基类初始化已完成，不会形成循环初始化
     */
    private static final String[] SUB_AGENT_KEYS = {DataAgent.OUTPUT_KEY, GeneralAgent.OUTPUT_KEY};

    private final LlmRoutingAgent routingAgent;
    private final GeneralAgent generalAgent;
    private final DataAgent dataAgent;

    /**
     * 构建智能路由智能体
     * 注意：此处不设置 systemPrompt，否则框架不会自动拼接子智能体的 name/description 清单，导致路由无法匹配智能体名称
     * @param chatModel 大模型
     * @param generalAgent 通用问答智能体
     * @param dataAgent 数据管理智能体
     */
    public RouterAgent(ChatModel chatModel,
                       GeneralAgent generalAgent,
                       DataAgent dataAgent) {
        this.generalAgent = generalAgent;
        this.dataAgent = dataAgent;
        routingAgent = LlmRoutingAgent.builder()
                .name("intent_routing_agent")
                .description("多智能体路由中枢，根据用户输入识别意图并委派给合适的智能体")
                .model(chatModel)
                .subAgents(List.of(generalAgent.agent(), dataAgent.agent()))
                .fallbackAgent(GeneralAgent.NAME)
                // 复用基类保存器，以便统一回收匿名会话的检查点
                .saver(saver)
                .build();
    }

    @Override
    public Agent agent() { return routingAgent; }

    @Nullable
    @Override
    public String call(String message, String userId) {
        OverAllState state;
        try {
            state = run(routingAgent, message, userId);
        } catch (Exception e) {
            // 框架 1.1.2.x 并未消费 fallbackAgent 配置，路由失败时在业务层降级到通用助手
            log.error("智能路由失败，降级为通用助手应答：{}", e.getMessage(), e);
            return generalAgent.call(message, userId);
        }
        // 路由图必定经过 RoutingMergeNode，优先取合并结果；
        // 若子智能体结果均未被收集，框架会写入固定占位句，此时视为无效结果继续回落
        String merged = state == null ? "" : toText(state.value(MERGED_RESULT_KEY).orElse(null), MERGED_RESULT_KEY);
        if (!merged.isEmpty() && !MERGED_EMPTY_RESULT.equals(merged)) {
            return merged;
        }
        return extractAnswer(state, SUB_AGENT_KEYS);
    }

    /**
     * 一并回收子智能体在各自保存器中留下的匿名会话检查点
     * <p>框架以实例相等判定子图是否复用父图保存器（ReactAgent#getSubGraphRunnableConfig）。
     * 各智能体的保存器实例不同，子图会以父线程标识写入自身保存器，
     * 仅回收路由图自有的保存器会使子智能体的记录永久留在内存中</p>
     *
     * @param config 待回收的运行配置
     */
    @Override
    protected void releaseEphemeral(RunnableConfig config) {
        super.releaseEphemeral(config);
        generalAgent.releaseEphemeral(config);
        dataAgent.releaseEphemeral(config);
    }
}