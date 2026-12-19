package com.zeroone.star.project.constant;

/**
 * <p>
 * 描述：Redis相关常量
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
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
     * 用户最近一次改密时间的key前缀；网关据此拒绝改密前签发的旧访问令牌
     */
    String PASSWORD_CHANGED_AT_PREFIX = "auth:pwd:changed:";
    /**
     * 登录图形验证码已预校验标记的key前缀
     */
    String LOGIN_CAPTCHA_VERIFIED_PREFIX = "tms:login:captcha:verified:";
    /**
     * 司机短信验证码已签发标记的key前缀，格式为 enterpriseId:telephone
     */
    String DRIVER_SMS_ISSUED_PREFIX = "tms:login:driver:sms:issued:";
    /**
     * 司机短信验证码发送冷却key前缀，格式为 enterpriseId:telephone
     */
    String DRIVER_SMS_COOLDOWN_PREFIX = "tms:login:driver:sms:cooldown:";
    /**
     * 司机短信验证码有效期，单位秒
     */
    long DRIVER_SMS_CODE_TTL_SECONDS = 300L;
    /**
     * 司机短信验证码允许再次发送的间隔，单位秒
     */
    long DRIVER_SMS_RESEND_INTERVAL_SECONDS = 60L;
    /**
     * 用户登录信息缓存中权限列表的字段名
     */
    String USER_INFO_PERMS_FIELD = "perms";
    /**
     * 用户登录信息缓存的有效期，单位秒，需与凭证的 access-token-time-to-live 保持一致
     */
    long USER_INFO_TTL_SECONDS = 36000L;
}
