package com.zeroone.star.affairs.team.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroone.star.affairs.team.entity.Fleet;
import com.zeroone.star.project.dto.j6.team.FleetAddDTO;
import com.zeroone.star.project.dto.j6.team.FleetAuditDTO;
import com.zeroone.star.project.dto.j6.team.FleetUpdateDTO;

/**
 * <p>
 * 车队新增、修改与审核服务接口
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-team 原样迁入，方法签名保持不变。
 * </p>
 *
 * @author 椰鱼粥
 * @version 1.0.0
 */
public interface FleetService extends IService<Fleet> {

    /**
     * 新增车队及其银行卡。
     *
     * @param dto 新增参数
     */
    void addFleet(FleetAddDTO dto);

    /**
     * 修改车队及其银行卡。
     *
     * @param dto 修改参数
     */
    void updateFleet(FleetUpdateDTO dto);

    /**
     * 批量修改审核状态。
     *
     * @param dto 审核参数
     */
    void modifyFleetAuditStatus(FleetAuditDTO dto);
}
