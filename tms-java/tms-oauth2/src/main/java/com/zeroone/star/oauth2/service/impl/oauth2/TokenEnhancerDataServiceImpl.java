package com.zeroone.star.oauth2.service.impl.oauth2;

import com.zeroone.cloud.oauth2.entity.SecurityUser;
import com.zeroone.cloud.starter.oauth2.service.TokenEnhancerDataService;
import com.zeroone.star.oauth2.entity.Enterprise;
import com.zeroone.star.oauth2.entity.User;
import com.zeroone.star.oauth2.service.EnterpriseAccessService;
import com.zeroone.star.oauth2.service.IPermissionService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * 描述：Token增强数据处理服务实现
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 阿伟学长
 * @version 1.0.0
 */
@Service
public class TokenEnhancerDataServiceImpl implements TokenEnhancerDataService {

    @Resource
    IPermissionService permissionService;

    @Resource
    EnterpriseAccessService enterpriseAccessService;

    @Override
    public Map<String, Object> enhance(SecurityUser securityUser) {
        Map<String, Object> info = new HashMap<>();
        // 管理端员工：把用户基础信息写入 JWT 负载，供网关与下游服务读取
        if (securityUser.getExtendsObject() instanceof User user) {
            info.put("id", user.getId());
            info.put("enterpriseId", user.getEnterpriseId());
            putEnterpriseName(info, user.getEnterpriseId());
            info.put("userType", 1);
            info.put("userTypeDesc", "员工");
            info.put("actualName", user.getActualName());
            info.put("phone", user.getPhone());
            info.put("gender", user.getGender());
            // 签发凭证时加载用户权限写入缓存，供业务服务直接取用，不要塞进JWT避免凭证膨胀
            permissionService.reloadUserPermsCache(user.getId());
        }
        return info;
    }

    private void putEnterpriseName(Map<String, Object> info, Long enterpriseId) {
        Enterprise enterprise = enterpriseAccessService.getActiveEnterprise(enterpriseId);
        if (enterprise != null) {
            info.put("enterpriseName", enterprise.getEnterpriseName());
        }
    }
}