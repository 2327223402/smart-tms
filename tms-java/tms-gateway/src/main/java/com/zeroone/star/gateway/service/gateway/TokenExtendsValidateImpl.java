package com.zeroone.star.gateway.service.gateway;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.zeroone.cloud.starter.gateway.service.TokenExtendsValidate;
import com.zeroone.star.project.constant.RedisConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * <p>
 * 描述：这里实现注销凭证校验处理
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 阿伟学长
 * @version 1.0.0
 */
@Slf4j
@Service
public class TokenExtendsValidateImpl implements TokenExtendsValidate {
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public boolean isLogout(String token) {
        // 1. 令牌索引不存在，说明已注销或已过期
        if (!redisTemplate.hasKey(RedisConstant.ACCESS_TOKEN_PREFIX + token)) {
            return true;
        }
        // 2. 改密之前签发的旧访问令牌一律视为已失效
        return isIssuedBeforePasswordChange(token);
    }

    /**
     * 拒绝改密前签发的旧访问令牌：取 JWT 的 iat 与 Redis 中记录的改密时间比较
     */
    private boolean isIssuedBeforePasswordChange(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length < 2) {
                return false;
            }
            String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            JSONObject payload = JSONUtil.parseObj(payloadJson);
            Object userId = payload.get("id");
            Object userType = payload.get("userType");
            Object issuedAt = payload.get("iat");
            if (userId == null || userType == null || issuedAt == null) {
                return false;
            }
            Object invalidBefore = redisTemplate.opsForValue().get(
                    RedisConstant.PASSWORD_CHANGED_AT_PREFIX + userType + ":" + userId);
            if (invalidBefore == null || !StringUtils.hasText(invalidBefore.toString())) {
                return false;
            }
            String threshold = invalidBefore.toString().replace("\"", "");
            return Long.parseLong(issuedAt.toString()) < Long.parseLong(threshold);
        } catch (RuntimeException e) {
            log.warn("校验改密后旧令牌失败，按无效凭证处理: {}", e.getMessage());
            return true;
        }
    }
}