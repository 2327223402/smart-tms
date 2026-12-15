package com.zeroone.star.login.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.zeroone.star.login.service.IMenuService;
import com.zeroone.star.login.service.OauthService;
import com.zeroone.star.project.components.cache.UserInfoCache;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.constant.RedisConstant;
import com.zeroone.star.project.login.LoginApis;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.enums.ResultStatus;
import com.zeroone.star.project.vo.login.LoginVO;
import com.zeroone.star.project.vo.login.MenuTreeVO;
import com.zeroone.star.project.vo.login.PermissionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 描述：登录接口
 * </p>
 * @author 阿伟学长
 * @version 1.0.0
 */
@RestController
@Tag(name = "login", description = "登录接口")
public class LoginController implements LoginApis {
    @Resource
    UserHolder userHolder;
    @Resource
    IMenuService menuService;
    @Resource
    UserInfoCache userInfoCache;
    @Resource
    OauthService oauthService;

    @Operation(summary = "获取当前用户信息")
    @GetMapping("current-user")
    @Override
    public JsonVO<LoginVO> getCurrUser() {
        // 获取当前用户
        UserDTO currentUser = userHolder.getCurrentUser();
        if (currentUser == null || !StringUtils.hasText(currentUser.getId())) {
            return JsonVO.create(null, ResultStatus.UNAUTHORIZED);
        }
        // TODO:这里需要根据业务需求，重新实现
        LoginVO vo = new LoginVO();
        BeanUtil.copyProperties(currentUser, vo);
        // 权限数据在签发凭证时已写入用户信息缓存，这里直接取用，不再回查数据库
        vo.setPerms(listCachePerms(currentUser.getId()));
        return JsonVO.success(vo);
    }

    @Operation(summary = "刷新当前用户权限")
    @PutMapping("refresh-perms")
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

    /**
     * 从用户信息缓存中读取指定用户的权限列表
     * <br>
     * 缓存里取不到时（如凭证还没过期但缓存已过期）让认证服务重新加载一次并回传，避开前端按钮凭空全部消失
     * @param userId 用户编号
     * @return 权限列表，刷新后仍取不到则返回空列表
     */
    private List<PermissionVO> listCachePerms(String userId) {
        String permsJson = userInfoCache.getCurrentUserInfoFromCache(RedisConstant.USER_INFO_PERMS_FIELD);
        if (!StringUtils.hasText(permsJson)) {
            // 缓存未命中，让认证服务重新查库写缓存并把权限列表带回来
            permsJson = oauthService.reloadUserPermsCache(userId);
        }
        if (!StringUtils.hasText(permsJson)) {
            return new ArrayList<>();
        }
        return JSONUtil.toList(permsJson, PermissionVO.class);
    }

    @Operation(summary = "获取当前用户菜单")
    @GetMapping("get-menus")
    @Override
    public JsonVO<List<MenuTreeVO>> getMenus() {
        // 1 获取当前用户
        UserDTO currentUser = userHolder.getCurrentUser();
        if (currentUser == null || !StringUtils.hasText(currentUser.getId())) {
            return JsonVO.create(null, ResultStatus.UNAUTHORIZED);
        }
        // TODO:未实现根据实际数据库设计业务逻辑，下面逻辑属于示例逻辑
        // 2 获取当前用户拥有的菜单
        List<MenuTreeVO> menus = menuService.listMenuByRoleName(currentUser.getRoles());
        return JsonVO.success(menus);
    }
}
