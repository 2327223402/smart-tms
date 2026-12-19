package com.zeroone.star.oauth2.controller;

import com.zeroone.star.oauth2.service.IPermissionService;
import com.zeroone.star.oauth2.service.impl.oauth2.ResourcesServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 描述：资源缓存操作接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 阿伟学长
 * @version 1.0.0
 */
@RequestMapping("/open/resources/cache")
@RestController
public class ResourcesCacheController {
    @Resource
    ResourcesServiceImpl resourcesService;
    @Resource
    IPermissionService permissionService;

    /**
     * 重新加载接口资源缓存
     * @return 提示信息
     */
    @PutMapping("reload")
    public String reloadCache() {
        resourcesService.loadData(true);
        return "重新加载完成";
    }

    /**
     * 刷新指定用户的权限缓存
     * <br>
     * 直接回传刷新后的权限列表JSON，让调用方不用再读一次缓存，也没必要为其包业务状态码
     * @param userId 用户编号
     * @return 权限列表的JSON串
     */
    @PutMapping("perms")
    public String reloadUserPerms(@RequestParam("userId") Long userId) {
        return permissionService.reloadUserPermsCache(userId);
    }
}
