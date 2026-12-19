package com.zeroone.star.oauth2.service;

import com.zeroone.star.oauth2.entity.Enterprise;
import com.zeroone.star.oauth2.mapper.EnterpriseMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 登录企业可用性校验服务。
 */
@Service
public class EnterpriseAccessService {

    @Resource
    private EnterpriseMapper enterpriseMapper;

    /**
     * 查询启用且未删除的企业。
     *
     * @param enterpriseId 企业ID
     * @return 可用企业；不存在或不可用时返回 null
     */
    public Enterprise getActiveEnterprise(Long enterpriseId) {
        if (enterpriseId == null) {
            return null;
        }
        Enterprise enterprise = enterpriseMapper.selectById(enterpriseId);
        if (enterprise == null
                || Integer.valueOf(1).equals(enterprise.getDisabledFlag())
                || Integer.valueOf(1).equals(enterprise.getDeletedFlag())) {
            return null;
        }
        return enterprise;
    }
}
