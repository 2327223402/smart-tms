package com.zeroone.star.affairs.vehicle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroone.star.affairs.vehicle.convert.VehicleConvertMapper;
import com.zeroone.star.affairs.vehicle.entity.TVehicle;
import com.zeroone.star.affairs.vehicle.mapper.TVehicleMapper;
import com.zeroone.star.affairs.vehicle.service.VehicleQueryService;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.vehicle.VehicleDTO;
import com.zeroone.star.project.dto.j6.vehicle.VehicleExcelDTO;
import com.zeroone.star.project.query.j6.vehicle.VehiclePageQuery;
import com.zeroone.star.project.vo.j6.vehicle.DriverVehicleVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 描述：车辆查询服务实现
 * </p>
 * <p>
 * 迁移说明：查询条件、分页方式与导出字段拼装逻辑与原 vehicle 服务保持一致；
 * 原类名注入（{@code vehicleQueryServiceImpl}）保持不变，避免控制器引用失效。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Guuuy
 * @version 1.0.0
 */
@Service("vehicleQueryServiceImpl")
public class VehicleQueryServiceImpl extends ServiceImpl<TVehicleMapper, TVehicle> implements VehicleQueryService {

    @Resource
    private VehicleConvertMapper vehicleConvertMapper;

    /**
     * 根据ID查询车辆详情。
     *
     * @param id 车辆ID
     * @return 车辆详情，不存在时返回 null
     */
    @Override
    public VehicleDTO queryById(Long id) {
        TVehicle vehicle = getById(id);
        if (vehicle == null) {
            return null;
        }
        return toVehicleDTO(vehicle);
    }

    /**
     * 车辆 DO 转详情 DTO，并补齐联表字段。
     * <p>
     * 迁移说明：源 {@code tms-j6-vehicle} 的详情与列表都会回填 {@code vehicleTypeObject}
     * （字典值）与 {@code driverVehicleList}（司机-车辆关联，并逐条补车牌号），
     * 前端详情页与列表页依赖这两个字段，这里统一收敛到一个方法，避免两处实现走偏。
     * </p>
     *
     * @param vehicle 车辆 DO
     * @return 已补齐联表字段的车辆 DTO
     */
    private VehicleDTO toVehicleDTO(TVehicle vehicle) {
        VehicleDTO vehicleDTO = vehicleConvertMapper.vehicleToVehicleDTO(vehicle);
        vehicleDTO.setVehicleTypeObject(baseMapper.getVehicleTypeByCode(vehicle.getVehicleType()));
        List<DriverVehicleVO> driverVehicleList = baseMapper.getDriverVehicleList(vehicle.getVehicleId());
        if (driverVehicleList != null) {
            driverVehicleList.forEach(item -> item.setVehicleNumber(vehicle.getVehicleNumber()));
            vehicleDTO.setDriverVehicleList(driverVehicleList);
        }
        return vehicleDTO;
    }

    /**
     * 按查询条件构造分页查询。
     *
     * @param query 查询条件
     * @return 车辆分页结果
     */
    private Page<TVehicle> getPage(VehiclePageQuery query) {
        Page<TVehicle> page = new Page<>(query.getPageIndex(), query.getPageSize());

        LambdaQueryWrapper<TVehicle> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(query.getAuditStatus() != null, TVehicle::getAuditStatus, query.getAuditStatus())
                .eq(query.getBusinessMode() != null, TVehicle::getBusinessMode, query.getBusinessMode())
                .between(query.getCreateStartTime() != null, TVehicle::getCreateTime, query.getCreateStartTime(), query.getCreateEndTime())
                .eq(query.getDisabledFlag() != null, TVehicle::getDisabledFlag, query.getDisabledFlag())
                .in(!query.getEnterpriseIdList().isEmpty(), TVehicle::getEnterpriseId, query.getEnterpriseIdList())
                .eq(query.getOwnerType() != null, TVehicle::getOwnerType, query.getOwnerType())
                .between(query.getRelyEnterpriseStartTime() != null, TVehicle::getRelyEnterpriseExpireDate, query.getRelyEnterpriseStartTime(), query.getRelyEnterpriseEndTime())
                .between(query.getRoadTransportCertificateExpireDateStartTime() != null, TVehicle::getRoadTransportCertificateExpireDate, query.getRoadTransportCertificateExpireDateStartTime(), query.getRoadTransportCertificateExpireDateEndTime())
                .between(query.getVehicleAuditExpireStartTime() != null, TVehicle::getVehicleAuditExpireDate, query.getVehicleAuditExpireStartTime(), query.getVehicleAuditExpireEndTime())
                .eq(!query.getVehicleType().isBlank(), TVehicle::getVehicleType, query.getVehicleType())
                .like(!query.getVehicleKeyWords().isBlank(), TVehicle::getVehicleNumber, query.getVehicleKeyWords());

        return baseMapper.selectPage(page, queryWrapper);
    }

    /**
     * 根据条件分页查询车辆。
     *
     * @param query 查询条件
     * @return 车辆分页数据
     */
    @Override
    public PageDTO<VehicleDTO> queryPage(VehiclePageQuery query) {
        return PageDTO.create(getPage(query), this::toVehicleDTO);
    }

    /**
     * 导出车辆信息。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    public PageDTO<VehicleExcelDTO> export(VehiclePageQuery query) {
        Page<TVehicle> pageResult = getPage(query);
        if (pageResult.getTotal() == 0) {
            pageResult.setRecords(List.of(new TVehicle()));
            return PageDTO.create(pageResult, src -> vehicleConvertMapper.vehicleToVehicleExcelDTO(src));
        }
        return PageDTO.create(pageResult, src -> {
            // 将 DO 转化为 ExcelDTO
            VehicleExcelDTO vehicleExcelDTO = vehicleConvertMapper.vehicleToVehicleExcelDTO(src);
            // 审核状态 1待审核  2审核通过  3审核驳回
            vehicleExcelDTO.setAuditStatus(src.getAuditStatus() == 1 ? "待审核" : src.getAuditStatus() == 2 ? "审核通过" : "审核驳回");
            // 禁用状态：0启用，1禁用
            vehicleExcelDTO.setDisabledFlag(src.getDisabledFlag() == 0 ? "启用" : "禁用");
            // 关联司机
            List<String> driverNames = baseMapper.getDriverNamesByIds(baseMapper.getDriverIdsByVehicleId(src.getVehicleId()));
            StringBuilder names = new StringBuilder();
            driverNames.forEach(name -> names.append(name).append(" "));
            vehicleExcelDTO.setDriverNames(names.toString());
            // 所属企业名称
            vehicleExcelDTO.setEnterpriseName(baseMapper.getEnterPriseNameById(src.getEnterpriseId()));
            // 车辆类型
            vehicleExcelDTO.setVehicleType(baseMapper.getVehicleTypeNameByCode(src.getVehicleType()));
            // 经营方式
            vehicleExcelDTO.setBusinessMode(src.getBusinessMode() == 1 ? "内管车" : src.getBusinessMode() == 2 ? "挂靠车" : "外派车");
            // 关联挂车
            vehicleExcelDTO.setBracketNumber(baseMapper.getBracketNoById(src.getBracketId()));
            return vehicleExcelDTO;
        });
    }

}
