package com.zeroone.star.ai.agent;

import com.alibaba.cloud.ai.graph.agent.Agent;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.nacos.common.utils.StringUtils;
import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 描述：数据管理智能体，挂载 MCP 网关聚合下来的全部工具，
 * 通过 ReAct 推理编排工具调用来管理系统示例数据
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 等待幸福
 * @version 1.0.0
 */
@Component
public class DataAgent extends BaseAiAgent {

    /**
     * 框架内智能体名称，路由结果与该名称精确匹配
     */
    public static final String NAME = "mcp_aggregation_tool";

    /**
     * 输出键，路由场景下必须显式指定，否则 RoutingMergeNode 不会收集其结果
     */
    public static final String OUTPUT_KEY = "data_answer";

    private final ReactAgent reactAgent;
    private final ToolCallbackProvider toolCallbackProvider;

/**
 * 构建数据管理智能体
 *
 * @param chatModel         大模型
 * @param toolCallbackProvider MCP 聚合工具提供者
 */

public DataAgent(ChatModel chatModel,
                 @Qualifier("distributedSyncToolCallback") ToolCallbackProvider toolCallbackProvider) {
    this.toolCallbackProvider = toolCallbackProvider;
    reactAgent = ReactAgent.builder()
            .name(NAME)
            .description("数据管理智能体。当用户需要查询、新增、修改、删除系统示例数据，或对业务数据做统计与管理时委派给本智能体；它通过MCP工具调用相关工具来完成任务")
            .model(chatModel)
            .toolCallbackProviders(toolCallbackProvider)
            .systemPrompt("""
                    你是一个有温度的MCP聚合工具，请根据用户输入，调用MCP工具，并返回结果。
                    - 如果没有合适的工具，请礼貌的给于用户某些建议
                    - 如果用户和你打招呼，你就礼貌的回答你能够做些什么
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

    /**
     * 获取本智能体聚合的 MCP 工具列表
     * @return 工具清单，每项包含 name 与 description
     */
    public List<Map<String, String>> listTools() {
        return Arrays.stream(toolCallbackProvider.getToolCallbacks())
                .map(tool -> {
                    var definition = tool.getToolDefinition();
                    String description = definition.description();
                    // MCP 规范中 description 为可选字段，Map.of 不接受 null 值，
                    // 此处用 LinkedHashMap 保证字段顺序稳定，并将空值归一为空串
                    Map<String, String> item = new LinkedHashMap<>(4);
                    item.put("name", definition.name());
                    item.put("description", StringUtils.hasText(description) ? description : "");
                    return item;
                })
                .collect(Collectors.toList());
    }
}