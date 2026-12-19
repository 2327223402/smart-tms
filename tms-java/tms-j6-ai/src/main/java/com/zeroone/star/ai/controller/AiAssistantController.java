package com.zeroone.star.ai.controller;

import com.zeroone.star.ai.agent.AiAgent;
import com.zeroone.star.ai.agent.DataAgent;
import com.zeroone.star.ai.agent.GeneralAgent;
import com.zeroone.star.ai.agent.RouterAgent;
import com.zeroone.star.project.vo.JsonVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 描述：AI助手控制器，仅负责参数接收与响应封装，智能体的创建与调用统一由 agent 包承
 载
 * < p>
 * <p>版权：&copy;01星球< p>
 * <p>地址：01星球总部< p>
 * @author 阿伟学长
 * @version 1.0.0
 */
@RestController
@Tag(name = "AiAssistant", description = "AI助手控制器")
@Slf4j
public class AiAssistantController {
 private final RouterAgent routerAgent;
 private final DataAgent dataAgent;
 private final GeneralAgent generalAgent;

 public AiAssistantController(RouterAgent routerAgent,
                              DataAgent dataAgent,
                              GeneralAgent generalAgent) {
  this.routerAgent = routerAgent;
  this.dataAgent = dataAgent;
  this.generalAgent = generalAgent;
 }

 @GetMapping("/tools")
 @Operation(summary = "聚合的MCP工具列表")
 public List<Map<String, String>> listTools() {
  return dataAgent.listTools();
 }

 /**
  * 智能体选项，用于 /agents 接口向前端下发可选的智能体信息
  */
 public record AgentOption(
         @Schema(description = "智能体唯一标识")
         String id,
         @Schema(description = "智能体显示名称")
         String name,
         @Schema(description = "智能体接口地址")
         String url,
         @Schema(description = "智能体图标")
         String icon,
         @Schema(description = "可选描述")
         String desc
 ) {}

 @GetMapping("/agents")
 @Operation(summary = "测试智能体列表")
 public JsonVO<List<AgentOption>> listAgents() {
  return JsonVO.success(List.of(
          new AgentOption("smart", "智能路由", "/ai/smart",
                  "🤖", "由大模型识别意图，自动委派给合适的智能体"),
          new AgentOption("general", "通用助手", "/ai/chat","🤖", "通用问答与日常协助"),
          new AgentOption("data", "数据管理", "/ai/data",
                  "📦", "通过调用MCP聚合工具，管理示例数据"),
          new AgentOption("map", "地图服务", "/ai/map",
                  "🗺️", "地理编码、周边搜索与路线规划")
  ));
 }

    /**
     * 智能体调用统一入口：记录请求与响应日志，并把框架异常收敛为稳定文案
     * @param agent 目标智能体
     * @param message 用户消息
     * @param userId 用户标识
     * @return 统一响应体，应答为空或调用异常时返回失败文案
     */
    private JsonVO<String> invoke(AiAgent agent, String message, String userId) {
        log.info("收到用户 {} 消息：{}", userId, message);
        try {
            String answer = agent.call(message, userId);
            if (answer == null || answer.isBlank()) {
                return JsonVO.fail("智能体未返回有效应答");
            }
            log.info("AI 响应：\n{}", answer);
            return JsonVO.success(answer);
        } catch (Exception e) {
            // 异常细节只进日志，避免框架内部报错直接暴露给前端
            log.error("智能体调用失败：{}", e.getMessage(), e);
            return JsonVO.fail("智能体调用失败");
        }
    }

    /**
     * 智能路由助手，由大模型识别意图并委派子智能体
     * @param message 用户消息
     * @param userId 用户标识，为空时按匿名一次性会话处理
     * @return 统一响应体
     */
    @PostMapping("/smart")
    @Operation(summary = "智能路由助手")
    public JsonVO<String> smartAssistant(
            String message, @RequestParam(required = false) String userId) {
        return invoke(routerAgent, message, userId);
    }

    /**
     * 通用聊天助手
     * @param message 用户消息
     * @param userId 用户标识，为空时按匿名一次性会话处理
     * @return 统一响应体
     */
    @PostMapping("/chat")
    @Operation(summary = "通用聊天助手")
    public JsonVO<String> generalAssistant(
            String message, @RequestParam(required = false) String userId) {
        // 交由通用问答智能体应答，同一 userId 保留多轮上下文
        return invoke(generalAgent, message, userId);
    }
    /**
     * 数据管理助手
     * @param message 用户消息
     * @param userId 用户标识，为空时按匿名一次性会话处理
     * @return 统一响应体
     */
    @PostMapping("/data")
    @Operation(summary = "数据管理助手")
    public JsonVO<String> dataManagementAssistant(
            String message, @RequestParam(required = false) String userId) {
        return invoke(dataAgent, message, userId);
    }
}