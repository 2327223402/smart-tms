package com.zeroone.star.oauth2.service.impl.oauth2;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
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
        return loadUserDetail(username, clientId, null);
    }

    /**
     * 按企业和用户名加载员工，避免不同企业同名账号被错误匹配。
     *
     * @param username 登录账号
     * @param clientId OAuth2 客户端ID
     * @param enterpriseId 企业ID
     * @return 认证用户
     */
    public SecurityUser loadUserDetail(String username, String clientId, Long enterpriseId)
            throws UsernameNotFoundException {
        if (properties.getMgrId().equals(clientId)) {
            return loadUserDetailForMgr(username, enterpriseId);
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

    private SecurityUser loadUserDetailForMgr(String username, Long enterpriseId)
            throws UsernameNotFoundException {
        // 1 通过用户名和企业ID查找用户对象
        LambdaQueryWrapper<User> query = new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username);
        if (enterpriseId != null) {
            query.eq(User::getEnterpriseId, enterpriseId);
        }
        User user = userService.getOne(query);
        if (user == null) {
            throw new UsernameNotFoundException("用户名或密码错误");
        }
        // 禁用或已删除账号不允许登录
        if (Integer.valueOf(1).equals(user.getDisabledFlag())
                || Integer.valueOf(1).equals(user.getDeletedFlag())
                || Integer.valueOf(1).equals(user.getLeaveFlag())) {
            throw new DisabledException("账号已禁用");
        }
        // 设置密码加密方式
        user.setPassword("{bcrypt}" + user.getPassword());
        // 2 管理员默认拥有企业全部角色，普通员工按关联关系加载
        List<Role> roles = Integer.valueOf(1).equals(user.getAdministratorFlag())
                ? roleService.listByEnterpriseId(user.getEnterpriseId())
                : roleService.listRoleByUserId(user.getId());
        // 3 构建权限角色对象
        return SecurityUser.create(user, user.getUsername(), user.getPassword(), roles.stream().map(Role::getKeyword).collect(Collectors.toList()));
    }

    private SecurityUser loadUserDetailForUser(String username) throws UsernameNotFoundException {
        // TODO：用户端查找用户尚未实现
        log.warn("用户端登录请求尚未实现，username={}", username);
        throw new UsernameNotFoundException("用户端查找用户尚未实现");
    }
}
