package com.zeroone.star.project.components.user;

import cn.hutool.core.convert.Convert;
import cn.hutool.json.JSONObject;
import com.zeroone.star.project.components.jwt.JwtComponent;
import jakarta.annotation.Nullable;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;


/**
 * <p>
 * 描述：获取登录用户信息
 * </p>
 * 使用此组件时，请确保以下几点：
 * <ul>
 * <li>确保注入JwtComponent组件</li>
 * </ul>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 阿伟学长
 * @version 1.0.0
 */
@Slf4j
@Component
public class UserHolder {
    @Resource
    JwtComponent jwtComponent;

    /**
     * 从 Authorization 凭证中获取用户信息。
     *
     * <p>网关注入的 {@code user} 头只能作为网关内部传递信息，不能作为身份凭证。
     * 下游统一重新验签 JWT，避免通过直连服务伪造用户头绕过认证。</p>
     *
     * @return 用户信息
     */
    @Nullable
    public UserDTO getCurrentUser() {
        // 从当前 Web 请求中获取用户信息；非 Web 线程直接返回 null。
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        String token = request.getHeader("Authorization");
        if (!StringUtils.hasText(token)) {
            return null;
        }

        JSONObject userJsonObject;
        try {
            String payload = jwtComponent.defaultRsaVerify(stripBearerPrefix(token));
            userJsonObject = new JSONObject(payload);
        } catch (Exception e) {
            log.info("JWT解析失败：{}", e.getMessage());
            return null;
        }

//         HARD_CODE 在没有办法使用token时候可以修改这里的代码伪造用户信息，注意伪造用户代码不要提交到仓库中
//        userJsonObject = new JSONObject();
//        userJsonObject.putOnce("id", 1);
//        userJsonObject.putOnce("sub", "王麻子");
//        ArrayList<Object> roles = new ArrayList<>();
//        roles.add("ROLE_ADMIN");
//        userJsonObject.putOnce("roles", roles);
//        userJsonObject.putOnce("enterpriseId", 1);
//        userJsonObject.putOnce("userType", 1);
//        userJsonObject.putOnce("userTypeDesc", "员工");

        // FIXME: 如果要扩展用户信息，需要修改这里的代码
        return UserDTO.builder()
                .id(Convert.toStr(userJsonObject.get("id")))
                .username(userJsonObject.getStr("sub"))
                .isEnabled(Convert.toByte(1))
                .actualName(userJsonObject.getStr("actualName"))
                .gender(Convert.toInt(userJsonObject.get("gender")))
                .phone(userJsonObject.getStr("phone"))
                .roles(Convert.toList(String.class, userJsonObject.get("roles")))
                .enterpriseId(Convert.toLong(userJsonObject.get("enterpriseId")))
                .enterpriseName(userJsonObject.getStr("enterpriseName"))
                .userType(Convert.toInt(userJsonObject.get("userType")))
                .userTypeDesc(userJsonObject.getStr("userTypeDesc"))
                .build();
    }

    /**
     * 从请求头中获取当前请求的token
     * @return 没有获取到返回null
     */
    public String getCurrentToken() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        String token = request.getHeader("Authorization");
        return StringUtils.hasText(token) ? stripBearerPrefix(token) : null;
    }

    /**
     * 获取当前登录用户所属企业编号。
     *
     * @return 企业编号；未登录或令牌中缺少企业信息时返回 null
     */
    public Long getCurrentEnterpriseId() {
        UserDTO user = getCurrentUser();
        return user == null ? null : user.getEnterpriseId();
    }

    private String stripBearerPrefix(String token) {
        String value = token.trim();
        if (value.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return value.substring(7).trim();
        }
        return value;
    }
}
