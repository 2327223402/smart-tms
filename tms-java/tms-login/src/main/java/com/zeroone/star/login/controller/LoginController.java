package com.zeroone.star.login.controller;

import com.zeroone.star.login.service.ILoginService;
import com.zeroone.star.project.dto.login.LoginDTO;
import com.zeroone.star.project.dto.login.Oauth2TokenDTO;
import com.zeroone.star.project.dto.login.RefreshTokenDTO;
import com.zeroone.star.project.login.LoginApis;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.login.LoginEnterpriseVO;
import com.zeroone.star.project.vo.login.LoginVO;
import com.zeroone.star.project.vo.login.MenuTreeVO;
import com.zeroone.star.project.vo.login.PermissionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 描述：登录接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 阿伟学长
 * @version 1.0.0
 */
@RestController
@Tag(name = "login", description = "登录接口")
public class LoginController implements LoginApis {

    @Resource
    private ILoginService loginService;

    @Operation(summary = "获取企业信息")
    @GetMapping("enterprise")
    @Override
    public JsonVO<LoginEnterpriseVO> getLoginEnterprise(@RequestParam("enterpriseName") String enterpriseName) {
        return loginService.getLoginEnterprise(enterpriseName);
    }

    @Operation(summary = "账号登录")
    @PostMapping("auth-login")
    @Override
    public JsonVO<Oauth2TokenDTO> authLogin(@RequestBody LoginDTO dto) {
        return loginService.authLogin(dto);
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("current-user")
    @Override
    public JsonVO<LoginVO> getCurrUser() {
        return loginService.getCurrUser();
    }

    @Operation(summary = "刷新当前用户权限")
    @PutMapping("refresh-perms")
    @Override
    public JsonVO<List<PermissionVO>> refreshPerms() {
        return loginService.refreshPerms();
    }

    @Operation(summary = "刷新访问令牌")
    @PostMapping("refresh-token")
    @Override
    public JsonVO<Oauth2TokenDTO> refreshToken(@RequestBody RefreshTokenDTO refreshTokenDTO) {
        return loginService.refreshToken(refreshTokenDTO);
    }

    @Operation(summary = "获取当前用户菜单")
    @GetMapping("get-menus")
    @Override
    public JsonVO<List<MenuTreeVO>> getMenus() {
        return loginService.getMenus();
    }

    @Operation(summary = "退出登录")
    @PostMapping("logout")
    @Override
    public JsonVO<String> logout() {
        return loginService.logout();
    }
}