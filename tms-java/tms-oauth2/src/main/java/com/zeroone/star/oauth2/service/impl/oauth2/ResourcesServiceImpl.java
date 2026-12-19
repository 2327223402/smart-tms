package com.zeroone.star.oauth2.service.impl.oauth2;

import com.zeroone.star.project.constant.RedisConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 描述：资源与角色缓存初始化服务
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 阿伟学长
 * @version 1.0.0
 */
@Service
@Slf4j
public class ResourcesServiceImpl {
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 加载资源与角色缓存
     * @param isClearCacheBeforeLoad 加载前是否清除缓存
     */
    public void loadData(boolean isClearCacheBeforeLoad) {
        if (isClearCacheBeforeLoad) {
            redisTemplate.delete(RedisConstant.RESOURCE_ROLES_MAP);
        }
        // 当前权威表结构没有“接口 URL -> 角色”的数据源。登录入口走白名单、登录态接口走内部路径，
        // 不再用不存在的 permission.url 在启动阶段装配资源缓存；业务接口鉴权映射后续统一设计。
        log.info("接口 URL 资源角色缓存未配置，当前仅清理缓存");
    }
}
