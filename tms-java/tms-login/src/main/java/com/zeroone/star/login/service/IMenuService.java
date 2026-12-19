package com.zeroone.star.login.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroone.star.login.entity.Menu;
import com.zeroone.star.project.vo.login.MenuTreeVO;

import java.util.List;

/**
 * <p>
 * 菜单 服务类
 * </p>
 * @author 阿伟
 */
public interface IMenuService extends IService<Menu> {
    /**
     * 通过角色编码获取菜单资源
     * @param roleCodes 角色编码列表
     * @param enterpriseId 企业编号
     * @return 返回菜单列表
     */
    List<MenuTreeVO> listMenuByRoleCodes(List<String> roleCodes, Long enterpriseId);
}