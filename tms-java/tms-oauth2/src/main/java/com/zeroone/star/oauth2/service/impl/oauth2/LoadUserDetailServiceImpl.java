package com.zeroone.star.oauth2.service.impl.oauth2;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zeroone.cloud.oauth2.entity.SecurityUser;
import com.zeroone.cloud.starter.oauth2.service.LoadUserDetailService;
import com.zeroone.star.oauth2.config.Oauth2Properties;
import com.zeroone.star.oauth2.entity.Role;
import com.zeroone.star.oauth2.entity.User;
import com.zeroone.star.oauth2.service.IRoleService;
import com.zeroone.star.oauth2.service.IUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 描述：加载用户信息服务实现
 * </p>
 * @author 阿伟学长
 * @version 1.0.0
 */
@Slf4j
@Service
public class LoadUserDetailServiceImpl implements LoadUserDetailService {

    @Resource
    Oauth2Properties properties;

    @Override
    public SecurityUser loadUserDetail(String username, String clientId) throws UsernameNotFoundException {
        if (properties.getMgrId().equals(clientId)) {
            return loadUserDetailForMgr(username);
        } else if (properties.getUserId().equals(clientId)) {
            return loadUserDetailForUser(username);
        }
        // 前端只能看到通用提示（UsernameNotFoundException 会被 Spring 归一化成 BadCredentials），
        // 所以这里把具体原因记到后端日志，便于排查 client_id 配置错误
        log.warn("登录客户端ID错误，clientId={}", clientId);
        throw new UsernameNotFoundException("登录客户端ID错误");
    }

    @Resource
    IUserService userService;
    @Resource
    IRoleService roleService;

    private SecurityUser loadUserDetailForMgr(String username) throws UsernameNotFoundException {
        // TODO：通过用户名查询用户,需要根据你的数据库设计来修改代码
        // 1 通过用户名查找用户对象
        User user = new User();
        user.setUsername(username);
        user = userService.getOne(new QueryWrapper<>(user));
        if (user == null) {
            throw new UsernameNotFoundException("用户名或密码错误");
        }
        // 账号状态为 0（禁用）时不允许登录
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new DisabledException("账号已禁用");
        }
        // 设置密码加密方式
        user.setPassword("{bcrypt}" + user.getPassword());
        // TODO：通过用户编号查询角色,需要根据你的数据库设计来修改代码
        // 2 通过用户ID获取角色列表
        List<Role> roles = roleService.listRoleByUserId(user.getId());
        // 3 构建权限角色对象
        return SecurityUser.create(user, user.getUsername(), user.getPassword(), roles.stream().map(Role::getKeyword).collect(Collectors.toList()));
    }

    private SecurityUser loadUserDetailForUser(String username) throws UsernameNotFoundException {
        // TODO：用户端查找用户尚未实现
        log.warn("用户端登录请求尚未实现，username={}", username);
        throw new UsernameNotFoundException("用户端查找用户尚未实现");
    }
}
