package com.zeroone.star.login.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroone.star.login.entity.Menu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 菜单 Mapper 接口
 * </p>
 * @author 阿伟
 */
public interface MenuMapper extends BaseMapper<Menu> {
    /**
     * 通过角色名列表获取这些角色菜单的并集
     * @param roleNames 角色名列表
     * @return 返回菜单列表
     */
    List<Menu> selectByRoleNames(@Param("roleNames") List<String> roleNames);
}
