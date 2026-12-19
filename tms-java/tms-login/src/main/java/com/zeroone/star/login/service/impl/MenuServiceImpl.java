package com.zeroone.star.login.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroone.star.login.entity.Menu;
import com.zeroone.star.login.mapper.MenuMapper;
import com.zeroone.star.login.service.IMenuService;
import com.zeroone.star.project.utils.tree.TreeNode;
import com.zeroone.star.project.utils.tree.TreeNodeMapper;
import com.zeroone.star.project.utils.tree.TreeUtils;
import com.zeroone.star.project.vo.login.MenuTreeVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 描述：定义一个Menu数据到MenuTreeNode的属性映射配器
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 阿伟学长
 * @version 1.0.0
 */
class MenuTreeNodeMapper implements TreeNodeMapper<Menu> {
    @Override
    public TreeNode objectMapper(Menu menu) {
        MenuTreeVO treeNode = new MenuTreeVO();
        // 首先设置TreeNode计算层数使用属性
        treeNode.setTnId(menu.getMenuId().toString());
        if (menu.getParentId() == null || menu.getParentId() == 0L) {
            treeNode.setTnPid(null);
        } else {
            treeNode.setTnPid(menu.getParentId().toString());
        }
        // 设置扩展属性
        treeNode.setId(menu.getMenuId());
        treeNode.setIcon(menu.getIcon());
        treeNode.setText(menu.getMenuName());
        treeNode.setHref(menu.getPath());
        treeNode.setComponent(menu.getComponent());
        treeNode.setMenuType(menu.getMenuType());
        treeNode.setPid(menu.getParentId());
        treeNode.setPerms(menu.getPerms());
        treeNode.setPermsIdentifier(menu.getPermsIdentifier());
        treeNode.setPlatformFlag(menu.getPlatformFlag());
        treeNode.setSort(menu.getSort());
        treeNode.setVisibleFlag(menu.getVisibleFlag());
        return treeNode;
    }
}

/**
 * <p>
 * 菜单 服务实现类
 * </p>
 * @author 阿伟
 */
@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements IMenuService {

    @Override
    public List<MenuTreeVO> listMenuByRoleCodes(List<String> roleCodes, Long enterpriseId) {
        //1 角色编码列表为空直接返回，避免拼出 IN () 的非法 SQL
        if (roleCodes == null || roleCodes.isEmpty() || enterpriseId == null) {
            return new ArrayList<>();
        }
        //2 一次查询取出所有角色菜单的并集，重复菜单由 SQL 的 DISTINCT 去重
        List<Menu> menus = baseMapper.selectByRoleCodes(roleCodes, enterpriseId);
        //3 转换树形结构并返回
        return TreeUtils.listToTree(menus, new MenuTreeNodeMapper());
    }
}