package com.zeroone.star.ai.agent;

import com.alibaba.cloud.ai.graph.agent.Agent;
import org.jspecify.annotations.Nullable;

/**
 * <p>
 * 描述：业务智能体统一的契约，所有智能体均通过 call 方法对外提供调用入口
 * </p>
 *
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 等待幸福
 * @version 1.0.0
 */
public interface AiAgent {

    /**
     * 获取底层框架智能体实例，供路由、编排等场景将其注册为子智能体
     *
     * @return 框架智能体实例
     */
    Agent agent();

    /**
     * 直接调用智能体获取应答文本，调用过程中的框架异常不做拦截，由调用方统一处理
     *
     * @param message 用户消息
     * @param userId  用户标识，用作会话线程ID；为空时按匿名一次性会话处理，不保留上下文
     * @return 智能体应答文本，无法提取应答时返回null
     */
    @Nullable
    String call(String message, String userId);
}
