package com.zeroone.star.login.service.impl;

import com.zeroone.star.login.service.OauthService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * <p>
 * 描述：授权服务降级实现
 * </p>
 * @author 阿伟学长
 * @version 1.0.0
 */
@AllArgsConstructor
@Slf4j
public class OauthServiceImpl implements OauthService {
    private Throwable throwable;

    /**
     * 通用错误处理
     * @return 错误信息
     */
    private Map<String, Object> commonError() {
        if (throwable.getMessage() != null) {
            return Map.of(OauthService.ERROR_KEY, throwable.getMessage());
        } else {
            return Map.of(OauthService.ERROR_KEY, throwable.getClass().toGenericString());
        }
    }

    @Override
    public Map<String, Object> postAccessToken(Map<String, String> parameters) {
        return commonError();
    }

    @Override
    public Map<String, Object> revokeToken(Map<String, String> parameters) {
        return commonError();
    }

    @Override
    public String reloadUserPermsCache(String userId) {
        log.warn("OauthServiceImpl.reloadUserPermsCache(userId={}) called, failed exception is {}", userId, throwable.getMessage());
        // 降级时不返回权限数据（返回null），由调用方按刷新失败处理；这里不能返回 "[]"，否则会被当成“该用户没权限”
        return null;
    }
}
