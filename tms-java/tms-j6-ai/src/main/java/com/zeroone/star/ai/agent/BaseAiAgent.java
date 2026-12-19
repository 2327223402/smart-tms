package com.zeroone.star.ai.agent;

import com.alibaba.cloud.ai.graph.agent.Agent;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.flow.node.RoutingMergeNode;
import com.alibaba.cloud.ai.graph.checkpoint.savers.MemorySaver;
import lombok.SneakyThrows;
import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.messages.AssistantMessage;

import java.util.List;
import java.util.UUID;

/**
 * <p>
 * 描述：智能体基类，统一会话线程构建、智能体调用、匿名会话回收与应答文本提取
 * </p>
 *
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 等待幸福
 * @version 1.0.0
 */
public abstract class BaseAiAgent implements AiAgent {

    /**
     * 匿名请求的一次性会话线程前缀
     */
    private static final String EPHEMERAL_PREFIX = "anonymous-";

    /**
     * 会话检查点保存器，子类构建智能体时复用同一实例，以便统一回收匿名会话
     */
    protected final MemorySaver saver = new MemorySaver();

    /**
     * 构建运行配置
     *
     * <p>传入 userId 时按其隔离多轮上下文；未传入时分配一次性线程标识，
     * 因为框架在缺少线程标识时会把请求统一归入 $default 线程，导致匿名请求共享记忆</p>
     *
     * @param userId 用户标识，可为空
     * @return 运行配置对象
     */

    private RunnableConfig config(String userId) {
        String threadId = userId == null || userId.isBlank()
                ? EPHEMERAL_PREFIX + UUID.randomUUID()
                : userId;
        return RunnableConfig.builder()
                .threadId(threadId)
                .build();
    }

    /**
     * 执行智能体调用，并在匿名会话结束后回收其检查点
     * <p>是否是一次性会话直接由入参判定，不从 threadId 字符串反推，避免真实 userId
     * 碰巧以前缀开头时被误回收</p>
     *
     * @param agent   待执行的框架智能体
     * @param message 用户消息
     * @param userId  用户标识，为空表示匿名
     * @return 执行后的整体状态，未产生状态时返回null
     */

    @SneakyThrows
    @Nullable
    protected OverAllState run(Agent agent, String message, String userId) {
        boolean ephemeral = userId == null || userId.isBlank();
        RunnableConfig config = config(userId);
        try {
            return agent.invoke(message, config).orElse(null);
        } finally {
            // 一次性线程用后即弃，避免检查点在内存中无限累积
            if (ephemeral) {
                releaseEphemeral(config);
            }
        }
    }

    /**
     * 回收匿名会话在本智能体检查点保存器中留下的状态
     * <p>路由场景下子智能体会以父线程标识写入各自的保存器，需由 RouterAgent 覆写本方法一并回收</p>
     *
     * @param config 待回收的运行配置
     */
    protected void releaseEphemeral(RunnableConfig config) {
        try {
            saver.release(config);
        } catch (Exception ignored) {
            // 回收属于收尾清理，异常无需上抛
        }
    }

    /**
     * 从智能体执行状态中提取应答文本
     * 取值优先级：指定的输出键 > messages中最后一条助手消息
     * <p>输出键由调用方传入，基类不引用任何子类，避免超类静态初始化反向依赖子类；
     * 路由合并结果 merged_result 属于路由图专属语义，由 RouterAgent 自行处理</p>
     *
     * @param state      智能体执行后的整体状态，为空表示执行未产生状态
     * @param outputKeys 待尝试的输出键，按传入顺序取值
     * @return 应答文本，无法提取时返回null
     */

    @Nullable
    protected String extractAnswer(@Nullable OverAllState state, String... outputKeys) {
        if (state == null) {
            return null;
        }
        for (String key : outputKeys) {
            String answer = toText(state.value(key).orElse(null), key);
            if (!answer.isEmpty()) {
                return answer;
            }
        }
        Object messages = state.value("messages").orElse(null);
        if (!(messages instanceof List<?> list) || list.isEmpty()) {
            return null;
        }
        // 从后往前取最后一条有效的助手消息
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i) instanceof AssistantMessage assistant && assistant.getText() != null
                    && !assistant.getText().isBlank()) {
                return assistant.getText();
            }
        }
        return null;
    }

    /**
     * 将状态原始值规范为文本
     * <p>状态值类型并不统一：本地 ReactAgent 的输出键内是 AssistantMessage，路由图内子智能体的键内是
     * GraphResponse，仅少数键是 String，故不能直接按 String 取值。此处复用框架 RoutingMergeNode
     * 的取值语义（Message 取 getText、GraphResponse 逐层拆到指定输出键、其余回退到 toString）</p>
     *
     * @param value 状态值，可能为 null
     * @param key   对应的状态键，供 GraphResponse 内 Map 结构取值守
     * @return 文本内容，值为空时返回空串
     */
    protected static String toText(@Nullable Object value, String key) {
        return value == null ? "" : RoutingMergeNode.extractText(value, key);
    }
}