package com.zeroone.star.project.components.cache;

import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.constant.RedisConstant;
import jakarta.annotation.Nullable;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * 描述：用户信息缓存组件，使用Redis存储用户信息
 * <br>
 * 如果有缓存当前用户信息需求，使用此组件完成数据的存取，组件会使用当前登录用户信息来计算缓存key
 * </p>
 * 使用此组件时，请确保以下几点：
 * <ul>
 * <li>确保应用中导入Redis相关依赖</li>
 * <li>确保注入RedisTemplate配置</li>
 * <li>确保注入UserHolder组件</li>
 * </ul>
 * 使用此组件的场景：
 * <ul>
 * <li>存储数据通常在登录成功后调用</li>
 * <li>获取数据通常在业务接口中调用</li>
 * <li>删除数据通常在用户登出后调用</li>
 * </ul>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 阿伟学长
 * @version 1.0.0
 */
@Component
public class UserInfoCache {
    @Resource
    UserHolder userHolder;
    @Resource
    RedisTemplate<String, Object> redisTemplate;

    /**
     * 构建缓存key
     * @return 缓存key
     */
    private String buildCacheKey() {
        // 获取当前登录用户信息
        UserDTO currentUser = userHolder.getCurrentUser();
        if (currentUser == null || !StringUtils.hasText(currentUser.getId())) {
            System.err.println("无法获取当前用户ID");
            return null;
        }
        // 构建缓存key，格式为 USER_INFO_PREFIX:userId
        return RedisConstant.USER_INFO_PREFIX + currentUser.getId();
    }

    /**
     * 将当前用户信息存储到缓存中
     * @param userInfo 用户信息
     * @param ttl      缓存有效期，单位秒
     */
    public void setCurrentUserInfoCache(Map<String, String> userInfo, long ttl) {
        // 构建缓存key
        String cacheKey = buildCacheKey();
        if (cacheKey == null) {
            return;
        }
        // 将用户信息存储到缓存中
        redisTemplate.opsForHash().putAll(cacheKey, userInfo);
        redisTemplate.expire(cacheKey, Duration.ofSeconds(ttl));
    }

    /**
     * 从缓存中删除当前用户信息
     */
    public void remCurrentUserInfoCache() {
        // 构建缓存key
        String cacheKey = buildCacheKey();
        if (cacheKey == null) {
            return;
        }

        // 从缓存中删除用户信息
        redisTemplate.delete(cacheKey);
    }

    /**
     * 从缓存中获取当前用户信息
     * @return 用户信息字典
     */
    @Nullable
    public Map<String, String> getCurrentUserInfoFromCache() {
        // 构建缓存key
        String cacheKey = buildCacheKey();
        if (cacheKey == null) {
            return null;
        }

        // 从缓存中获取用户信息
        Map<Object, Object> raw;
        try {
            raw = redisTemplate.boundHashOps(cacheKey).entries();
        } catch (Exception e) {
            System.err.println("获取当前用户信息缓存失败, key=" + cacheKey + ", " + e.getMessage());
            return null;
        }
        if (raw == null || raw.isEmpty()) {
            System.err.println("当前用户信息缓存不存在, key=" + cacheKey);
            return null;
        }

        // 按需转换类型
        Map<String, String> result = new HashMap<>(raw.size());
        raw.forEach((k, v) -> result.put(String.valueOf(k), String.valueOf(v)));
        return result;
    }

    /**
     * 从缓存中获取当前用户信息的指定字段值
     * @param field 字段名
     * @return 字段值
     */
    @Nullable
    public String getCurrentUserInfoFromCache(String field) {
        // 构建缓存key
        String cacheKey = buildCacheKey();
        if (cacheKey == null) {
            return null;
        }

        // 获取缓存中的字段值
        Object result = redisTemplate.opsForHash().get(cacheKey, field);
        if (result == null) {
            System.err.println("当前用户信息缓存不存在, key=" + cacheKey + ", field=" + field);
            return null;
        }
        return String.valueOf(result);
    }
}
