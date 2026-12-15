package com.zeroone.star.affairs.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroone.star.affairs.vehicle.entity.TVehicle;
import com.zeroone.star.affairs.vehicle.mapper.TVehicleMapper;
import com.zeroone.star.affairs.vehicle.service.IVehicleService;
import com.zeroone.star.project.dto.vehicle.VehicleAuditDTO;
import com.zeroone.star.project.dto.vehicle.VehicleBatchDTO;
import com.zeroone.star.project.dto.vehicle.VehicleManagerUpdateDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 描述：车辆批量操作服务实现类
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-vehicle 原样迁入，仅把实体统一为 TVehicle。
 * </p>
 *
 * @author 灵檬
 * @version 1.0.0
 */
@Service
public class VehicleServiceImpl extends ServiceImpl<TVehicleMapper, TVehicle> implements IVehicleService {

    @Override
    public boolean batchAudit(VehicleAuditDTO dto) {
        List<Long> ids = dto.getVehicleIdList();
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        LambdaUpdateWrapper<TVehicle> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(TVehicle::getVehicleId, ids)
                .eq(TVehicle::getDeletedFlag, 0)
                .set(TVehicle::getAuditStatus, dto.getAuditStatus())
                .set(TVehicle::getAuditRemark, dto.getAuditRemark())
                .set(TVehicle::getUpdateTime, LocalDateTime.now());
        return update(wrapper);
    }

    @Override
    public boolean batchDelete(VehicleBatchDTO dto) {
        List<Long> ids = dto.getVehicleIdList();
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        LambdaUpdateWrapper<TVehicle> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(TVehicle::getVehicleId, ids)
                .eq(TVehicle::getDeletedFlag, 0)
                .set(TVehicle::getDeletedFlag, 1)
                .set(TVehicle::getUpdateTime, LocalDateTime.now());
        return update(wrapper);
    }

    @Override
    public boolean batchDisabled(VehicleBatchDTO dto) {
        List<Long> ids = dto.getVehicleIdList();
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        LambdaUpdateWrapper<TVehicle> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(TVehicle::getVehicleId, ids)
                .eq(TVehicle::getDeletedFlag, 0)
                .set(TVehicle::getDisabledFlag, 1)
                .set(TVehicle::getUpdateTime, LocalDateTime.now());
        return update(wrapper);
    }

    @Override
    public boolean batchEnabled(VehicleBatchDTO dto) {
        List<Long> ids = dto.getVehicleIdList();
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        LambdaUpdateWrapper<TVehicle> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(TVehicle::getVehicleId, ids)
                .eq(TVehicle::getDeletedFlag, 0)
                .set(TVehicle::getDisabledFlag, 0)
                .set(TVehicle::getUpdateTime, LocalDateTime.now());
        return update(wrapper);
    }

    @Override
    public boolean updateManager(VehicleManagerUpdateDTO dto) {
        List<Long> ids = dto.getVehicleIdList();
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        LambdaUpdateWrapper<TVehicle> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(TVehicle::getVehicleId, ids)
                .eq(TVehicle::getDeletedFlag, 0)
                .set(TVehicle::getManagerId, dto.getManagerId())
                .set(TVehicle::getUpdateTime, LocalDateTime.now());
        return update(wrapper);
    }
}
