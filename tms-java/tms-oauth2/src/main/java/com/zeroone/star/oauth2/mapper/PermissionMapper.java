package com.zeroone.star.oauth2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroone.star.oauth2.entity.Permission;
import com.zeroone.star.oauth2.entity.Role;

import java.util.List;

/**
 * <p>
 * 权限资源 Mapper 接口
 * </p>
 * @author 阿伟
 */
public interface PermissionMapper extends BaseMapper<Permission> {
    /**
     * 通过资源路径获取拥有该权限的角色
     * @param url 资源路径
     * @return 角色列表
     */
    List<Role> selectByPath(String url);

    /**
     * 通过用户编号获取该用户可用的权限资源
     * @param userId 用户编号
     * @return 权限列表
     */
    List<Permission> selectByUserId(Integer userId);
}
