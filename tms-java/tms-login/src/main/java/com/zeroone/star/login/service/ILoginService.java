package com.zeroone.star.login.service;

import com.zeroone.star.project.dto.login.LoginDTO;
import com.zeroone.star.project.dto.login.Oauth2TokenDTO;
import com.zeroone.star.project.dto.login.RefreshTokenDTO;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.login.LoginEnterpriseVO;
import com.zeroone.star.project.vo.login.LoginVO;
import com.zeroone.star.project.vo.login.MenuTreeVO;
import com.zeroone.star.project.vo.login.PermissionVO;

import java.util.List;

/**
 * 管理端登录业务服务。
 */
public interface ILoginService {
    /**
     * 根据企业名称获取登录页企业信息
     *
     * @param enterpriseName 企业名称
     * @return 企业公开展示信息
     */
    JsonVO<LoginEnterpriseVO> getLoginEnterprise(String enterpriseName);

    /**
     * 账号密码登录
     *
     * @param dto 登录数据
     * @return OAuth2 访问令牌
     */
    JsonVO<Oauth2TokenDTO> authLogin(LoginDTO dto);

    /**
     * 获取当前登录用户信息
     *
     * @return 当前用户信息
     */
    JsonVO<LoginVO> getCurrUser();

    /**
     * 刷新当前用户权限缓存
     *
     * @return 最新权限列表
     */
    JsonVO<List<PermissionVO>> refreshPerms();

    /**
     * 刷新访问令牌
     *
     * @param refreshTokenDTO 刷新令牌数据
     * @return 新的访问令牌
     */
    JsonVO<Oauth2TokenDTO> refreshToken(RefreshTokenDTO refreshTokenDTO);

    /**
     * 获取当前用户菜单
     *
     * @return 菜单树
     */
    JsonVO<List<MenuTreeVO>> getMenus();

    /**
     * 退出登录
     *
     * @return 退出结果
     */
    JsonVO<String> logout();
}