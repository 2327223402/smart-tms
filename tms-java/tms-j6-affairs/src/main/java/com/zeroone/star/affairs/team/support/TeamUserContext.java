package com.zeroone.star.affairs.team.support;

import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

/**
 * <p>
 * 描述：为车队接口获取并检查当前登录用户信息
 * </p>
 * <p>
 * 迁移说明：原 team 服务中的同名组件，随车队查询/负责人分配业务一并迁入，
 * 保持企业隔离与错误码行为不变。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author nono
 * @version 1.0.0
 */
@Component
public class TeamUserContext {

    private final UserHolder userHolder;

    public TeamUserContext(UserHolder userHolder) {
        this.userHolder = userHolder;
    }

    /**
     * 获取当前登录用户，并校验企业ID、用户ID和用户名称。
     *
     * @return 当前登录用户
     * @throws ResponseStatusException 未登录返回 401，缺少企业ID返回 403
     */
    public UserDTO requireCurrentUser() {
        UserDTO user = userHolder.getCurrentUser();

        if (user == null || !StringUtils.hasText(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "请先登录");
        }

        if (user.getEnterpriseId() == null || user.getEnterpriseId() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "登录信息缺少有效的企业 ID");
        }

        // 分配负责人时，需要把操作人 ID 写进数据库。
        try {
            if (Long.parseLong(user.getId()) <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "登录用户 ID 无效");
        }

        if (!StringUtils.hasText(user.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "登录信息缺少用户名称");
        }

        return user;
    }
}
