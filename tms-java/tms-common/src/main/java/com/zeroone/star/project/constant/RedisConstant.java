package com.zeroone.star.project.constant;

/**
 * <p>
 * 描述：Redis相关常量
 * </p>
 * @author 阿伟学长
 * @version 1.0.0
 */
public interface RedisConstant {
    /**
     * 角色资源映射Map的key
     */
    String RESOURCE_ROLES_MAP = "auth:res:roles";
    /**
     * 访问凭证的key前缀
     */
    String ACCESS_TOKEN_PREFIX = "auth:at:";
    /**
     * 刷新凭证的key前缀
     */
    String REFRESH_TOKEN_PREFIX = "auth:rt:";
    /**
     * 用户登录信息的key前缀
     */
    String USER_INFO_PREFIX = "auth:u:";
    /**
     * 用户登录信息缓存中权限列表的字段名
     */
    String USER_INFO_PERMS_FIELD = "perms";
    /**
     * 用户登录信息缓存的有效期，单位秒，需与凭证的 access-token-time-to-live 保持一致
     */
    long USER_INFO_TTL_SECONDS = 36000L;
}
