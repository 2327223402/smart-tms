package com.zeroone.star.oauth2.service.impl.oauth2;

import com.zeroone.star.oauth2.entity.Role;
import com.zeroone.star.oauth2.service.IPermissionService;
import com.zeroone.star.project.constant.RedisConstant;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * <p>
 * 描述：资源与角色缓存初始化服务
 * </p>
 * @author 阿伟学长
 * @version 1.0.0
 */
@Service
public class ResourcesServiceImpl {
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private IPermissionService permissionService;

    /**
     * 加载资源与角色缓存
     * @param isClearCacheBeforeLoad 加载前是否清除缓存
     */
    public void loadData(boolean isClearCacheBeforeLoad) {
        // 清除缓存
        if (isClearCacheBeforeLoad) {
            redisTemplate.delete(RedisConstant.RESOURCE_ROLES_MAP);
        }

        // TODO：缓存权限资源逻辑,需要根据自己数据库设计来初始化--start
        // 定义缓存map
        Map<String, List<String>> resourceRolesMap = new TreeMap<>();
        // 1 获取所有权限资源路径
        List<String> urls = permissionService.listAllUrl();
        urls.forEach(url -> {
            // 2 获取资源路径对应的角色
            List<Role> rolesPermission = permissionService.listRoleByPermissionUrl(url);
            List<String> roles = new ArrayList<>();
            rolesPermission.forEach(role -> roles.add(role.getKeyword()));
            resourceRolesMap.put(url, roles);
        });
        // TODO：缓存权限资源逻辑,需要根据自己数据库设计来初始化--end

        // 将资源缓存到redis
        redisTemplate.opsForHash().putAll(RedisConstant.RESOURCE_ROLES_MAP, resourceRolesMap);
    }

    @PostConstruct
    public void init() {
        loadData(false);
    }
}
