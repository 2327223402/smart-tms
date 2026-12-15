package com.zeroone.star.affairs.vehicle.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroone.star.affairs.vehicle.entity.TVehicle;
import com.zeroone.star.affairs.vehicle.mapper.TVehicleMapper;
import com.zeroone.star.affairs.vehicle.service.IVehicleManageService;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.j6.vehicle.VehicleAddDTO;
import com.zeroone.star.project.dto.j6.vehicle.VehicleModifyDTO;
import com.zeroone.star.project.query.j6.vehicle.VehicleBusinessModeQuery;
import com.zeroone.star.project.vo.j6.VehicleVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * <p>
 * 描述：车辆新增、修改与经营方式维护实现
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-vehicle 原样迁入，仅调整包路径。
 * </p>
 *
 * @author 灵檬
 * @version 1.0.0
 */
@Service
public class VehicleManageServiceImpl extends ServiceImpl<TVehicleMapper, TVehicle> implements IVehicleManageService {

    private static final int AUDIT_STATUS_WAIT = 1;
    private static final int ENABLED = 0;
    private static final long DEFAULT_ENTERPRISE_ID = 0L;
    private static final int CREATE_USER_TYPE = 1;
    private static final String CREATE_USER_TYPE_DESC = "系统用户";

    @Resource
    private UserHolder userHolder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VehicleVO addVehicle(VehicleAddDTO addDTO) {
        checkBusinessMode(addDTO.getBusinessMode());
        String vehicleNumber = StringUtils.trimWhitespace(addDTO.getVehicleNumber());
        checkVehicleNumberUnique(vehicleNumber, null);
        TVehicle vehicle = new TVehicle();
        BeanUtil.copyProperties(addDTO, vehicle);
        vehicle.setVehicleNumber(vehicleNumber);
        vehicle.setEnterpriseId(DEFAULT_ENTERPRISE_ID);
        vehicle.setAuditStatus(AUDIT_STATUS_WAIT);
        vehicle.setDisabledFlag(ENABLED);
        vehicle.setDeletedFlag(Boolean.FALSE);
        fillCreateUser(vehicle);
        vehicle.setUpdateTime(LocalDateTime.now());
        if (!save(vehicle)) {
            throw new IllegalStateException("车辆新增失败");
        }
        return convertToVO(queryVehicleSummary(vehicle.getVehicleId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VehicleVO modifyVehicle(VehicleModifyDTO modifyDTO) {
        checkBusinessMode(modifyDTO.getBusinessMode());
        Long vehicleId = modifyDTO.getVehicleId();
        if (baseMapper.selectVehicleIdById(vehicleId) == null) {
            throw new IllegalArgumentException("车辆不存在");
        }
        String vehicleNumber = StringUtils.trimWhitespace(modifyDTO.getVehicleNumber());
        checkVehicleNumberUnique(vehicleNumber, vehicleId);
        TVehicle vehicle = new TVehicle();
        BeanUtil.copyProperties(modifyDTO, vehicle);
        vehicle.setVehicleNumber(vehicleNumber);
        vehicle.setAuditStatus(AUDIT_STATUS_WAIT);
        fillUpdateUser(vehicle);
        if (!updateById(vehicle)) {
            throw new IllegalStateException("车辆修改失败");
        }
        return convertToVO(queryVehicleSummary(vehicleId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VehicleVO modifyBusinessMode(VehicleBusinessModeQuery query) {
        checkBusinessMode(query.getBusinessMode());
        Long vehicleId = query.getVehicleId();
        if (baseMapper.selectVehicleIdById(vehicleId) == null) {
            throw new IllegalArgumentException("车辆不存在");
        }
        TVehicle vehicle = new TVehicle();
        vehicle.setVehicleId(vehicleId);
        vehicle.setBusinessMode(query.getBusinessMode());
        fillUpdateUser(vehicle);
        if (!updateById(vehicle)) {
            throw new IllegalStateException("经营方式修改失败");
        }
        return convertToVO(queryVehicleSummary(vehicleId));
    }

    private void checkBusinessMode(Integer businessMode) {
        if (businessMode == null || businessMode < 1 || businessMode > 3) {
            throw new IllegalArgumentException("经营方式不合法");
        }
    }

    private void checkVehicleNumberUnique(String vehicleNumber, Long excludeVehicleId) {
        if (!StringUtils.hasText(vehicleNumber)) {
            return;
        }
        Long existVehicleId = baseMapper.selectVehicleIdByVehicleNumber(vehicleNumber.trim(), excludeVehicleId);
        if (existVehicleId != null) {
            throw new IllegalArgumentException("车牌号已存在：" + vehicleNumber);
        }
    }

    private TVehicle queryVehicleSummary(Long vehicleId) {
        TVehicle vehicle = baseMapper.selectVehicleSummaryById(vehicleId);
        if (vehicle == null) {
            throw new IllegalStateException("车辆信息查询失败");
        }
        return vehicle;
    }

    private void fillCreateUser(TVehicle vehicle) {
        UserDTO user = getCurrentUser();
        vehicle.setCreateUserId(Convert.toLong(user == null ? null : user.getId(), 0L));
        vehicle.setCreateUserName(user == null ? "系统" : user.getUsername());
        vehicle.setCreateUserType(CREATE_USER_TYPE);
        vehicle.setCreateUserTypeDesc(CREATE_USER_TYPE_DESC);
    }

    private void fillUpdateUser(TVehicle vehicle) {
        UserDTO user = getCurrentUser();
        vehicle.setUpdateUserId(Convert.toLong(user == null ? null : user.getId(), 0L));
        vehicle.setUpdateUserName(user == null ? "系统" : user.getUsername());
    }

    private UserDTO getCurrentUser() {
        try {
            return userHolder.getCurrentUser();
        } catch (Exception e) {
            return null;
        }
    }

    private VehicleVO convertToVO(TVehicle vehicle) {
        VehicleVO vo = new VehicleVO();
        BeanUtil.copyProperties(vehicle, vo);
        Integer auditStatus = vehicle.getAuditStatus();
        if (auditStatus != null) {
            vo.setAuditStatusName(switch (auditStatus) {
                case 2 -> "审核通过";
                case 3 -> "审核驳回";
                default -> "待审核";
            });
        }
        Integer disabledFlag = vehicle.getDisabledFlag();
        if (disabledFlag != null) {
            vo.setDisabledFlagName(switch (disabledFlag) {
                case 1 -> "禁用";
                default -> "启用";
            });
        }
        Integer businessMode = vehicle.getBusinessMode();
        if (businessMode != null) {
            vo.setBusinessModeName(switch (businessMode) {
                case 2 -> "挂靠";
                case 3 -> "外派";
                default -> "内管";
            });
        }
        Integer ownerType = vehicle.getOwnerType();
        if (ownerType != null) {
            vo.setOwnerTypeName(switch (ownerType) {
                case 1 -> "个人";
                case 2 -> "企业";
                default -> null;
            });
        }
        return vo;
    }
}
