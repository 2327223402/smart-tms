package com.zeroone.star.oauth2.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroone.star.oauth2.entity.Permission;
import com.zeroone.star.oauth2.entity.Role;
import com.zeroone.star.project.vo.login.PermissionVO;

import java.util.List;

/**
 * <p>
 * 权限资源 服务类
 * </p>
 * @author 阿伟
 */
public interface IPermissionService extends IService<Permission> {
    /**
     * 获取所有启用中的权限资源路径
     * @return 资源路径列表
     */
    List<String> listAllUrl();

    /**
     * 获取指定资源路径有访问权限的角色
     * @param url 资源路径
     * @return 角色列表
     */
    List<Role> listRoleByPermissionUrl(String url);

    /**
     * 获取指定用户可用的权限资源
     * @param userId 用户编号
     * @return 权限列表，含权限编码、按钮名称与归属菜单
     */
    List<PermissionVO> listByUserId(Integer userId);

    /**
     * 重新加载指定用户的权限并写入用户信息缓存
     * <br>
     * 同一个用户在刷新间隔内只会真正重查一次数据库，重复调用直接回读现有缓存
     * @param userId 用户编号
     * @return 刷新后的权限列表JSON串，没拿到权限时返回空数组的JSON串
     */
    String reloadUserPermsCache(Integer userId);
}
