package com.zeroone.star.oauth2.service.impl.oauth2;

import com.zeroone.cloud.oauth2.entity.SecurityUser;
import com.zeroone.cloud.starter.oauth2.service.TokenGranterStrategy;
import com.zeroone.cloud.starter.oauth2.service.grant.AbstractCustomAuthenticationConverter;
import com.zeroone.cloud.starter.oauth2.service.grant.AbstractCustomAuthenticationProvider;
import com.zeroone.cloud.starter.oauth2.service.grant.CustomGrantAuthenticationToken;
import com.zeroone.star.oauth2.config.Oauth2Properties;
import com.zeroone.star.oauth2.entity.User;
import com.zeroone.star.oauth2.service.EnterpriseAccessService;
import jakarta.annotation.Resource;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * PC 管理端账号密码授权策略。
 *
 * <p>登录服务先校验图形验证码，再以 password grant 调用 OAuth2 服务完成员工认证。</p>
 */
@Component
public class PasswordTokenGranterStrategy implements TokenGranterStrategy {

    private static final String GRANT_TYPE = "password";
    private static final String BCRYPT_PREFIX = "{bcrypt}";

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Resource
    private LoadUserDetailServiceImpl loadUserDetailService;

    @Resource
    private Oauth2Properties oauth2Properties;

    @Resource
    private EnterpriseAccessService enterpriseAccessService;

    @Override
    public String getGrantType() {
        return GRANT_TYPE;
    }

    @Override
    public AuthenticationConverter getConverter() {
        return new AbstractCustomAuthenticationConverter<CustomGrantAuthenticationToken>(GRANT_TYPE) {
            @Override
            protected CustomGrantAuthenticationToken createAuthentication(Authentication clientPrincipal,
                                                                          Map<String, Object> parameters) {
                return new CustomGrantAuthenticationToken(GRANT_TYPE, clientPrincipal, parameters);
            }
        };
    }

    @Override
    public AuthenticationProvider getProvider(OAuth2AuthorizationService authorizationService,
                                              OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator) {
        return new AbstractCustomAuthenticationProvider(authorizationService, tokenGenerator) {
            @Override
            protected Authentication authenticateUser(CustomGrantAuthenticationToken authentication,
                                                      RegisteredClient registeredClient) {
                String username = value(authentication, "username");
                String password = value(authentication, "password");
                if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
                    throw invalidGrant("账号和密码不能为空");
                }
                String enterpriseId = value(authentication, "enterprise_id");
                if (!StringUtils.hasText(enterpriseId)) {
                    throw invalidGrant("企业ID不能为空");
                }
                Long enterpriseIdValue;
                try {
                    enterpriseIdValue = Long.valueOf(enterpriseId);
                } catch (NumberFormatException exception) {
                    throw invalidGrant("企业ID格式错误");
                }
                if (enterpriseAccessService.getActiveEnterprise(enterpriseIdValue) == null) {
                    throw invalidGrant("企业不存在或不可用");
                }

                SecurityUser user = loadUserDetailService.loadUserDetail(
                        username, oauth2Properties.getMgrId(), enterpriseIdValue);
                if (user == null || !passwordEncoder.matches(password, withoutPrefix(user.getPassword()))) {
                    throw invalidGrant("账号或密码错误");
                }

                if (user.getExtendsObject() instanceof User employee
                        && !enterpriseId.equals(String.valueOf(employee.getEnterpriseId()))) {
                    throw invalidGrant("账号不属于当前企业");
                }

                return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
            }
        };
    }

    private String value(CustomGrantAuthenticationToken authentication, String key) {
        Object value = authentication.getAdditionalParameters().get(key);
        return value == null ? null : value.toString();
    }

    private String withoutPrefix(String password) {
        if (password == null) {
            return "";
        }
        return password.startsWith(BCRYPT_PREFIX)
                ? password.substring(BCRYPT_PREFIX.length())
                : password;
    }

    private OAuth2AuthenticationException invalidGrant(String description) {
        return new OAuth2AuthenticationException(
                new OAuth2Error(OAuth2ErrorCodes.INVALID_GRANT, description, null));
    }
}
