package com.zeroone.star.oauth2.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroone.star.oauth2.entity.Permission;
import com.zeroone.star.oauth2.entity.Role;
import com.zeroone.star.oauth2.mapper.PermissionMapper;
import com.zeroone.star.oauth2.service.IPermissionService;
import com.zeroone.star.oauth2.service.IUserService;
import com.zeroone.star.project.constant.RedisConstant;
import com.zeroone.star.project.vo.login.PermissionVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 权限资源 服务实现类
 * </p>
 * @author 阿伟
 */
@Slf4j
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements IPermissionService {

    /**
     * 空权限列表的JSON串，统一用它表示“没有权限”
     */
    private static final String EMPTY_PERMS_JSON = "[]";
    /**
     * 权限刷新闸门的key前缀，用于限制同一个用户反复触发重查
     */
    private static final String RELOAD_GATE_PREFIX = "auth:perms:gate:";
    /**
     * 同一个用户两次真正重查之间的最小间隔
     */
    private static final Duration RELOAD_GATE_INTERVAL = Duration.ofSeconds(3);

    @Resource
    RedisTemplate<String, Object> redisTemplate;
    @Resource
    IUserService userService;

    @Override
    public List<String> listAllUrl() {
        QueryWrapper<Permission> wrapper = new QueryWrapper<>();
        wrapper.select("distinct url");
        wrapper.isNotNull("url");
        wrapper.eq("is_enable", 1);
        return baseMapper.selectList(wrapper).stream()
                .map(Permission::getUrl)
                .collect(Collectors.toList());
    }

    @Override
    public List<Role> listRoleByPermissionUrl(String url) {
        return baseMapper.selectByPath(url);
    }

    @Override
    public List<PermissionVO> listByUserId(Integer userId) {
        return baseMapper.selectByUserId(userId).stream().map(permission -> {
            PermissionVO vo = new PermissionVO();
            vo.setCode(permission.getCode());
            vo.setName(permission.getName());
            vo.setMenuId(permission.getMenuId());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public String reloadUserPermsCache(Integer userId) {
        // 用户编号为空时不处理，避免算出错误的缓存key
        if (userId == null) {
            return EMPTY_PERMS_JSON;
        }
        String cacheUserId = String.valueOf(userId);
        // 同一个用户在闸门间隔内只真正重查一次，避开缓存未命中时被反复触发查库
        Boolean gateOpen = redisTemplate.opsForValue().setIfAbsent(RELOAD_GATE_PREFIX + userId, "1", RELOAD_GATE_INTERVAL);
        if (!Boolean.TRUE.equals(gateOpen)) {
            String cached = readUserPermsCache(cacheUserId);
            // 闸门没开说明刚刚已经刷过，回读不到就当成没权限，不要再查库
            return StringUtils.hasText(cached) ? cached : EMPTY_PERMS_JSON;
        }
        try {
            List<PermissionVO> perms = listByUserId(userId);
            String permsJson = JSONUtil.toJsonStr(perms);
            // 权限为空时先确认用户真的存在，不给不存在的编号往缓存里塞垃圾key
            if (perms.isEmpty() && userService.getById(userId) == null) {
                log.warn("用户不存在，不写入权限缓存，userId={}", userId);
                return EMPTY_PERMS_JSON;
            }
            writeUserPermsCache(cacheUserId, permsJson);
            return permsJson;
        } catch (Exception e) {
            // 查库或写缓存失败时不能向上抛，否则调用方拿不到明确的失败结果，这里把原因记到后端日志
            log.error("刷新用户权限缓存失败，userId={}", userId, e);
            return EMPTY_PERMS_JSON;
        }
    }

    /**
     * 将指定用户的权限列表写入用户信息缓存
     * <br>
     * 签发凭证时请求还没有凭证信息，拿不到登录态，所以不能走依赖当前用户的 UserInfoCache，
     * 这里按同样的缓存约定（key前缀 + 字段名 + 有效期）直接写入
     * @param userId    用户编号
     * @param permsJson 权限列表的JSON串
     */
    private void writeUserPermsCache(String userId, String permsJson) {
        String cacheKey = RedisConstant.USER_INFO_PREFIX + userId;
        Map<String, String> cacheData = new HashMap<>(1);
        cacheData.put(RedisConstant.USER_INFO_PERMS_FIELD, permsJson);
        redisTemplate.opsForHash().putAll(cacheKey, cacheData);
        redisTemplate.expire(cacheKey, Duration.ofSeconds(RedisConstant.USER_INFO_TTL_SECONDS));
    }

    /**
     * 读取用户信息缓存中已有的权限JSON串
     * @param userId 用户编号
     * @return 权限JSON串，缓存不存在则返回null
     */
    private String readUserPermsCache(String userId) {
        Object value = redisTemplate.opsForHash().get(RedisConstant.USER_INFO_PREFIX + userId, RedisConstant.USER_INFO_PERMS_FIELD);
        return value == null ? null : String.valueOf(value);
    }
}
