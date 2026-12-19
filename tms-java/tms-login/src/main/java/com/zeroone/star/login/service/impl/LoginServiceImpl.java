package com.zeroone.star.login.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroone.star.login.entity.enterprise.Enterprise;
import com.zeroone.star.login.mapper.EnterpriseMapper;
import com.zeroone.star.login.service.ILoginService;
import com.zeroone.star.login.service.IMenuService;
import com.zeroone.star.login.service.OauthService;
import com.zeroone.star.project.components.cache.UserInfoCache;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.constant.RedisConstant;
import com.zeroone.star.project.dto.login.LoginDTO;
import com.zeroone.star.project.dto.login.Oauth2TokenDTO;
import com.zeroone.star.project.dto.login.RefreshTokenDTO;
import com.zeroone.star.project.enums.ResultStatus;
import com.zeroone.star.project.enums.login.LoginUserType;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.login.LoginEnterpriseVO;
import com.zeroone.star.project.vo.login.LoginVO;
import com.zeroone.star.project.vo.login.MenuTreeVO;
import com.zeroone.star.project.vo.login.PermissionVO;
import feign.FeignException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 管理端登录业务服务实现。
 *
 * <p>负责登录页企业信息、PC 账号认证、当前用户、权限刷新、令牌刷新、菜单和退出登录。</p>
 */
@Service
@Slf4j
public class LoginServiceImpl implements ILoginService {

    private static final String BEARER_PREFIX = "Bearer ";

    @Resource
    private UserHolder userHolder;

    @Resource
    private IMenuService menuService;

    @Resource
    private UserInfoCache userInfoCache;

    @Resource
    private OauthService oauthService;

    @Resource
    private EnterpriseMapper enterpriseMapper;

    /** PC 后端专用机密客户端，与 tms-oauth2 中 pc-client 的注册保持一致 */
    @Value("${zo.oauth2.pc-id:tms-pc}")
    private String pcClientId;

    @Value("${zo.oauth2.pc-secret:tms-pc-local-secret}")
    private String pcClientSecret;

    @Override
    public JsonVO<LoginEnterpriseVO> getLoginEnterprise(String enterpriseName) {
        if (!StringUtils.hasText(enterpriseName)) {
            return JsonVO.create(null, ResultStatus.PARAMS_INVALID.getCode(), "企业名称不能为空");
        }
        List<Enterprise> enterprises = enterpriseMapper.selectList(new LambdaQueryWrapper<Enterprise>()
                .eq(Enterprise::getEnterpriseName, enterpriseName.trim())
                .eq(Enterprise::getDisabledFlag, 0)
                .eq(Enterprise::getDeletedFlag, 0)
                .orderByAsc(Enterprise::getEnterpriseId));
        if (enterprises.isEmpty()) {
            return JsonVO.create(null, ResultStatus.PARAMS_INVALID.getCode(), "未找到对应的企业信息");
        }
        if (enterprises.size() > 1) {
            log.warn("企业名称存在重复记录，enterpriseName={}, count={}", enterpriseName, enterprises.size());
            return JsonVO.create(null, ResultStatus.PARAMS_INVALID.getCode(), "企业名称存在重复，请联系管理员");
        }
        LoginEnterpriseVO vo = new LoginEnterpriseVO();
        BeanUtil.copyProperties(enterprises.get(0), vo);
        return JsonVO.success(vo);
    }

    @Override
    public JsonVO<Oauth2TokenDTO> authLogin(LoginDTO dto) {
        if (dto == null) {
            return JsonVO.create(null, ResultStatus.PARAMS_INVALID.getCode(), "登录信息不能为空");
        }
        if (!StringUtils.hasText(dto.getUsername()) || !StringUtils.hasText(dto.getPassword())) {
            return JsonVO.create(null, ResultStatus.PARAMS_INVALID.getCode(), "登录账号和密码不能为空");
        }
        if (dto.getEnterpriseId() == null) {
            return JsonVO.create(null, ResultStatus.PARAMS_INVALID.getCode(), "企业ID不能为空");
        }

        // 登录服务负责请求转发，真正的账号密码校验由认证服务中的 password 授权策略完成
        MultiValueMap<String, String> parameters = new LinkedMultiValueMap<>();
        parameters.add("grant_type", "password");
        parameters.add("client_id", pcClientId);
        parameters.add("client_secret", pcClientSecret);
        parameters.add("username", dto.getUsername());
        parameters.add("password", dto.getPassword());
        parameters.add("enterprise_id", String.valueOf(dto.getEnterpriseId()));

        Map<String, Object> response;
        try {
            response = oauthService.postAccessToken(parameters);
        } catch (FeignException exception) {
            // 账号密码错误、企业不存在等场景 OAuth2 服务会返回 400 invalid_grant，应提示账号问题而不是服务不可用
            log.warn("OAuth2 登录被拒绝: status={}, {}", exception.status(), safeMessage(exception));
            if (exception.status() == 400 || exception.status() == 401) {
                return JsonVO.create(null, ResultStatus.UNAUTHORIZED.getCode(), "登录失败，请检查企业、账号和密码");
            }
            return JsonVO.create(null, ResultStatus.SERVER_BUSY.getCode(), "认证服务暂不可用");
        } catch (Exception exception) {
            log.warn("调用 OAuth2 登录接口失败: {}", safeMessage(exception));
            return JsonVO.create(null, ResultStatus.SERVER_BUSY.getCode(), "认证服务暂不可用");
        }

        if (response == null) {
            return JsonVO.create(null, ResultStatus.SERVER_BUSY.getCode(), "认证服务未返回结果");
        }
        if (response.containsKey(OauthService.ERROR_KEY)) {
            log.warn("OAuth2 登录失败: {}", response);
            return JsonVO.create(null, ResultStatus.UNAUTHORIZED.getCode(), "登录失败，请检查企业、账号和密码");
        }

        Oauth2TokenDTO token = toTokenDTO(response);
        if (!StringUtils.hasText(token.getToken())) {
            return JsonVO.create(null, ResultStatus.SERVER_BUSY.getCode(), "认证服务未返回访问令牌");
        }
        return JsonVO.success(token);
    }

    @Override
    public JsonVO<LoginVO> getCurrUser() {
        UserDTO currentUser = userHolder.getCurrentUser();
        if (currentUser == null || !StringUtils.hasText(currentUser.getId())) {
            return JsonVO.create(null, ResultStatus.UNAUTHORIZED);
        }
        LoginVO vo = new LoginVO();
        BeanUtil.copyProperties(currentUser, vo, "userType");
        LoginUserType userType = Integer.valueOf(2).equals(currentUser.getUserType())
                ? LoginUserType.DRIVER
                : LoginUserType.EMPLOYEE;
        vo.setUserType(userType);
        vo.setPerms(userType == LoginUserType.EMPLOYEE
                ? listCachePerms(currentUser.getId())
                : new ArrayList<>());
        return JsonVO.success(vo);
    }

    @Override
    public JsonVO<List<PermissionVO>> refreshPerms() {
        UserDTO currentUser = userHolder.getCurrentUser();
        if (currentUser == null || !StringUtils.hasText(currentUser.getId())) {
            return JsonVO.create(null, ResultStatus.UNAUTHORIZED);
        }
        // 通知认证服务重新加载该用户权限并刷新缓存，认证服务会回传最新权限，直接下发给前端不用再读一次缓存
        String permsJson = oauthService.reloadUserPermsCache(currentUser.getId());
        if (!StringUtils.hasText(permsJson)) {
            return JsonVO.fail("权限刷新失败");
        }
        return JsonVO.success(JSONUtil.toList(permsJson, PermissionVO.class));
    }

    @Override
    public JsonVO<Oauth2TokenDTO> refreshToken(RefreshTokenDTO refreshTokenDTO) {
        if (refreshTokenDTO == null || !StringUtils.hasText(refreshTokenDTO.getRefreshToken())) {
            return JsonVO.create(null, ResultStatus.PARAMS_INVALID.getCode(), "刷新令牌不能为空");
        }
        MultiValueMap<String, String> parameters = new LinkedMultiValueMap<>();
        parameters.add("grant_type", "refresh_token");
        parameters.add("client_id", pcClientId);
        parameters.add("client_secret", pcClientSecret);
        parameters.add("refresh_token", refreshTokenDTO.getRefreshToken());

        Map<String, Object> response;
        try {
            response = oauthService.postAccessToken(parameters);
        } catch (FeignException exception) {
            log.warn("OAuth2 刷新令牌被拒绝: status={}, {}", exception.status(), safeMessage(exception));
            if (exception.status() == 400 || exception.status() == 401) {
                return JsonVO.create(null, ResultStatus.UNAUTHORIZED.getCode(), "刷新令牌无效或已过期，请重新登录");
            }
            return JsonVO.create(null, ResultStatus.SERVER_BUSY.getCode(), "认证服务暂不可用");
        } catch (Exception exception) {
            log.warn("调用 OAuth2 刷新令牌接口失败: {}", safeMessage(exception));
            return JsonVO.create(null, ResultStatus.SERVER_BUSY.getCode(), "认证服务暂不可用");
        }
        if (response == null) {
            return JsonVO.create(null, ResultStatus.SERVER_BUSY.getCode(), "认证服务未返回结果");
        }
        if (response.containsKey(OauthService.ERROR_KEY)) {
            return JsonVO.create(null, ResultStatus.UNAUTHORIZED.getCode(), "刷新令牌无效或已过期，请重新登录");
        }
        Oauth2TokenDTO token = toTokenDTO(response);
        if (!StringUtils.hasText(token.getToken())) {
            return JsonVO.create(null, ResultStatus.SERVER_BUSY.getCode(), "认证服务未返回访问令牌");
        }
        return JsonVO.success(token);
    }

    @Override
    public JsonVO<List<MenuTreeVO>> getMenus() {
        UserDTO currentUser = userHolder.getCurrentUser();
        if (currentUser == null || !StringUtils.hasText(currentUser.getId())) {
            return JsonVO.create(null, ResultStatus.UNAUTHORIZED);
        }
        if (currentUser.getEnterpriseId() == null) {
            return JsonVO.create(null, ResultStatus.UNAUTHORIZED.getCode(), "当前凭证缺少企业信息");
        }
        List<MenuTreeVO> menus = menuService.listMenuByRoleCodes(
                currentUser.getRoles(), currentUser.getEnterpriseId());
        return JsonVO.success(menus);
    }

    @Override
    public JsonVO<String> logout() {
        String token = userHolder.getCurrentToken();
        if (!StringUtils.hasText(token)) {
            return JsonVO.create(null, ResultStatus.UNAUTHORIZED);
        }
        // 1. 调用认证服务撤销当前访问令牌：认证服务会把授权记录失效，并删除 Redis 中的令牌索引，
        //    网关的 TokenExtendsValidateImpl.isLogout 依据 auth:at:<token> 是否存在判断凭证是否已注销
        try {
            MultiValueMap<String, String> parameters = new LinkedMultiValueMap<>();
            parameters.add("token", token);
            parameters.add("client_id", pcClientId);
            parameters.add("client_secret", pcClientSecret);
            Map<String, Object> result = oauthService.revokeToken(parameters);
            if (result != null && result.containsKey(OauthService.ERROR_KEY)) {
                log.warn("OAuth2 撤销令牌失败: {}", result);
                return JsonVO.create(null, ResultStatus.SERVER_BUSY.getCode(), "退出失败，请稍后重试");
            }
        } catch (Exception exception) {
            log.warn("调用 OAuth2 撤销接口失败: {}", safeMessage(exception));
            return JsonVO.create(null, ResultStatus.SERVER_BUSY.getCode(), "退出失败，请稍后重试");
        }
        // 2. 清理该用户的权限缓存（best-effort：令牌已撤销，即使缓存清理失败用户也无法继续访问）
        try {
            userInfoCache.remCurrentUserInfoCache();
        } catch (Exception exception) {
            log.warn("清理用户权限缓存失败: {}", safeMessage(exception));
        }
        return JsonVO.success("退出成功");
    }

    private Oauth2TokenDTO toTokenDTO(Map<String, Object> response) {
        Oauth2TokenDTO token = new Oauth2TokenDTO();
        token.setToken(stringValue(response, "access_token"));
        token.setRefreshToken(stringValue(response, "refresh_token"));
        token.setTokenHead(BEARER_PREFIX);
        Object expiresIn = response.get("expires_in");
        if (expiresIn instanceof Number number) {
            token.setExpiresIn(number.intValue());
        } else if (expiresIn != null) {
            try {
                token.setExpiresIn(Integer.valueOf(expiresIn.toString()));
            } catch (NumberFormatException ignored) {
                // 非数字有效期的兼容处理：令牌本身仍可返回，不因展示字段缺失阻断登录
            }
        }
        return token;
    }

    private String stringValue(Map<String, Object> response, String key) {
        Object value = response.get(key);
        return value == null ? null : value.toString();
    }

    private String safeMessage(Exception exception) {
        return StringUtils.hasText(exception.getMessage()) ? exception.getMessage() : exception.getClass().getSimpleName();
    }

    /**
     * 从用户信息缓存中读取权限列表；缓存未命中时让认证服务重新查库写缓存并回传，避免前端按钮凭空消失
     *
     * @param userId 用户编号
     * @return 权限列表，刷新后仍取不到则返回空列表
     */
    private List<PermissionVO> listCachePerms(String userId) {
        String permsJson = userInfoCache.getCurrentUserInfoFromCache(RedisConstant.USER_INFO_PERMS_FIELD);
        if (!StringUtils.hasText(permsJson)) {
            permsJson = oauthService.reloadUserPermsCache(userId);
        }
        if (!StringUtils.hasText(permsJson)) {
            return new ArrayList<>();
        }
        return JSONUtil.toList(permsJson, PermissionVO.class);
    }
}