package com.zeroone.star.oauth2.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroone.star.oauth2.entity.Role;

import java.util.List;

/**
 * <p>
 * 角色表 服务类
 * </p>
 * @author 阿伟
 */
public interface IRoleService extends IService<Role> {
    /**
     * 通过用户编号获取角色列表
     * @param userId 用户编号
     * @return 角色列表
     */
    List<Role> listRoleByUserId(Long userId);

    /**
     * 获取指定企业下的全部角色
     * @param enterpriseId 企业编号
     * @return 角色列表
     */
    List<Role> listByEnterpriseId(Long enterpriseId);
}
