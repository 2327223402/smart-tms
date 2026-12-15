package com.zeroone.star.affairs.driver.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zeroone.star.affairs.driver.entity.Driver;
import com.zeroone.star.affairs.driver.entity.DriverVehicle;
import com.zeroone.star.affairs.driver.mapper.DriverMapper;
import com.zeroone.star.affairs.driver.mapper.DriverVehicleMapper;
import com.zeroone.star.affairs.driver.service.IDriverModifyService;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.driver.modify.DriverAddDTO;
import com.zeroone.star.project.dto.driver.modify.DriverBatchDeleteDTO;
import com.zeroone.star.project.dto.driver.modify.DriverBusinessModeDTO;
import com.zeroone.star.project.dto.driver.modify.DriverManagerDTO;
import com.zeroone.star.project.dto.driver.modify.DriverStatusDTO;
import com.zeroone.star.project.dto.driver.modify.DriverUpdateDTO;
import com.zeroone.star.project.vo.driver.modify.DriverBatchResultVO;
import com.zeroone.star.project.vo.driver.modify.DriverModifyVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 司机新增、修改、删除业务实现。
 * </p>
 * <p>
 * 说明：
 * 1. 司机按企业隔离，新增、修改、删除、批量操作都校验当前企业；
 * 2. 新增和修改同步维护 t_driver_vehicle 关联；
 * 3. 批量删除只做逻辑删除，车队关联和未作废运单会阻止删除；
 * 4. 修改司机后重新进入待审核状态，审核本身由 driver/action 负责。
 * </p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Service
public class DriverModifyServiceImpl implements IDriverModifyService {

    /**
     * 待审核状态
     */
    private static final int AUDIT_WAIT = 1;

    /**
     * 激活状态
     */
    private static final int STATUS_ACTIVE = 1;

    /**
     * 禁用状态
     */
    private static final int STATUS_DISABLED = 2;

    /**
     * 默认创建人类型：员工
     */
    private static final int DEFAULT_USER_TYPE = 1;

    private final DriverMapper driverMapper;
    private final DriverVehicleMapper driverVehicleMapper;
    private final UserHolder userHolder;

    public DriverModifyServiceImpl(DriverMapper driverMapper,
                                   DriverVehicleMapper driverVehicleMapper,
                                   UserHolder userHolder) {
        this.driverMapper = driverMapper;
        this.driverVehicleMapper = driverVehicleMapper;
        this.userHolder = userHolder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DriverModifyVO addDriver(DriverAddDTO addDTO) {
        UserDTO user = requireCurrentUser();
        Long enterpriseId = requireEnterpriseId(user);
        checkTelephoneUnique(enterpriseId, addDTO.getTelephone(), null);

        Driver driver = new Driver();
        BeanUtils.copyProperties(addDTO, driver);
        applyGender(driver, addDTO.getGender());
        applyDates(driver, addDTO);

        driver.setDriverId(IdWorker.getId());
        driver.setEnterpriseId(enterpriseId);
        driver.setStatus(STATUS_ACTIVE);
        driver.setAuditStatus(AUDIT_WAIT);
        driver.setIdCardLicenseStatus(Boolean.FALSE);
        driver.setDeletedFlag(Boolean.FALSE);
        fillCreate(driver, user);
        fillUpdate(driver, user);

        if (driverMapper.insert(driver) != 1) {
            throw new IllegalStateException("新增司机失败");
        }
        replaceVehicles(driver.getDriverId(), addDTO.getVehicleIdList());
        return toModifyVO(driver, "新增成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DriverModifyVO updateDriver(DriverUpdateDTO updateDTO) {
        UserDTO user = requireCurrentUser();
        Long enterpriseId = requireEnterpriseId(user);
        Driver driver = requireDriver(updateDTO.getDriverId(), enterpriseId);
        checkTelephoneUnique(enterpriseId, updateDTO.getTelephone(), updateDTO.getDriverId());

        BeanUtils.copyProperties(updateDTO, driver);
        applyGender(driver, updateDTO.getGender());
        applyDates(driver, updateDTO);

        // 关键信息变更后重新进入待审核状态
        driver.setAuditStatus(AUDIT_WAIT);
        fillUpdate(driver, user);

        if (driverMapper.updateById(driver) != 1) {
            throw new IllegalStateException("修改司机失败");
        }
        replaceVehicles(driver.getDriverId(), updateDTO.getVehicleIdList());
        return toModifyVO(driver, "修改成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DriverBatchResultVO batchDeleteDriver(DriverBatchDeleteDTO deleteDTO) {
        UserDTO user = requireCurrentUser();
        Long enterpriseId = requireEnterpriseId(user);
        List<Long> requestedIds = distinct(deleteDTO.getDriverIdList());
        if (requestedIds.isEmpty()) {
            return batchResult(0, 0, "请选择司机");
        }

        Map<Long, Driver> driverMap = driverMapper.selectBatchIds(requestedIds).stream()
                .collect(Collectors.toMap(Driver::getDriverId, driver -> driver));

        // 只允许删除当前企业、未删除的司机
        List<Long> validIds = requestedIds.stream()
                .map(driverMap::get)
                .filter(Objects::nonNull)
                .filter(driver -> !Boolean.TRUE.equals(driver.getDeletedFlag()))
                .filter(driver -> Objects.equals(enterpriseId, driver.getEnterpriseId()))
                .map(Driver::getDriverId)
                .toList();

        // 已加入车队或存在未作废运单的司机不允许删除
        Set<Long> blockedIds = new HashSet<>();
        if (!validIds.isEmpty()) {
            blockedIds.addAll(nullSafe(driverMapper.selectDriverIdsInFleet(validIds)));
            blockedIds.addAll(nullSafe(driverMapper.selectDriverIdsWithActiveWaybill(validIds)));
        }
        List<Long> deletableIds = validIds.stream()
                .filter(driverId -> !blockedIds.contains(driverId))
                .toList();

        int successCount = 0;
        if (!deletableIds.isEmpty()) {
            driverVehicleMapper.delete(Wrappers.<DriverVehicle>lambdaQuery()
                    .in(DriverVehicle::getDriverId, deletableIds));
            successCount = driverMapper.update(null, new UpdateWrapper<Driver>()
                    .in("driver_id", deletableIds)
                    .eq("deleted_flag", Boolean.FALSE)
                    .set("deleted_flag", Boolean.TRUE)
                    .set("update_user_id", requireUserId(user))
                    .set("update_user_name", userName(user))
                    .set("update_time", LocalDateTime.now()));
        }

        int failCount = requestedIds.size() - successCount;
        String message = failCount == 0
                ? "删除成功"
                : "删除完成：成功" + successCount + "条，失败" + failCount + "条";
        return batchResult(successCount, failCount, message);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DriverBatchResultVO updateDriverBusinessMode(DriverBusinessModeDTO updateDTO) {
        UserDTO user = requireCurrentUser();
        Long enterpriseId = requireEnterpriseId(user);
        Driver driver = requireDriver(updateDTO.getDriverId(), enterpriseId);

        Driver update = new Driver();
        update.setDriverId(driver.getDriverId());
        update.setBusinessMode(updateDTO.getBusinessMode());
        fillUpdate(update, user);

        int rows = driverMapper.updateById(update);
        return rows > 0
                ? batchResult(1, 0, "经营方式修改成功")
                : batchResult(0, 1, "经营方式修改失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DriverBatchResultVO batchUpdateDriverManager(DriverManagerDTO updateDTO) {
        UserDTO user = requireCurrentUser();
        Long enterpriseId = requireEnterpriseId(user);

        if (updateDTO.getManagerId() != null) {
            Long employeeCount = driverMapper.countEmployeeById(updateDTO.getManagerId());
            if (employeeCount == null || employeeCount <= 0) {
                throw new IllegalStateException("负责人不存在");
            }
        }

        List<Long> requestedIds = distinct(updateDTO.getDriverIdList());
        if (requestedIds.isEmpty()) {
            return batchResult(0, 0, "请选择司机");
        }

        List<Driver> drivers = driverMapper.selectBatchIds(requestedIds);
        Set<Long> validIds = drivers.stream()
                .filter(driver -> !Boolean.TRUE.equals(driver.getDeletedFlag()))
                .filter(driver -> Objects.equals(enterpriseId, driver.getEnterpriseId()))
                .map(Driver::getDriverId)
                .collect(Collectors.toSet());

        int successCount = 0;
        if (!validIds.isEmpty()) {
            successCount = driverMapper.update(null, new UpdateWrapper<Driver>()
                    .in("driver_id", validIds)
                    .eq("deleted_flag", Boolean.FALSE)
                    .set("manager_id", updateDTO.getManagerId())
                    .set("update_user_id", requireUserId(user))
                    .set("update_user_name", userName(user))
                    .set("update_time", LocalDateTime.now()));
        }

        int failCount = requestedIds.size() - successCount;
        String message = failCount == 0
                ? "负责人修改成功"
                : "负责人修改完成：成功" + successCount + "条，失败" + failCount + "条";
        return batchResult(successCount, failCount, message);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DriverBatchResultVO batchUpdateDriverStatus(DriverStatusDTO statusDTO) {
        UserDTO user = requireCurrentUser();
        Long enterpriseId = requireEnterpriseId(user);

        // 状态取值兜底校验（DTO 已校验 1 或 2）
        Integer status = statusDTO.getStatus();
        if (status == null || (status != STATUS_ACTIVE && status != STATUS_DISABLED)) {
            throw new IllegalStateException("状态取值错误");
        }

        List<Long> requestedIds = distinct(statusDTO.getDriverIdList());
        if (requestedIds.isEmpty()) {
            return batchResult(0, 0, "请选择司机");
        }

        List<Driver> drivers = driverMapper.selectBatchIds(requestedIds);
        Set<Long> validIds = drivers.stream()
                .filter(driver -> !Boolean.TRUE.equals(driver.getDeletedFlag()))
                .filter(driver -> Objects.equals(enterpriseId, driver.getEnterpriseId()))
                .map(Driver::getDriverId)
                .collect(Collectors.toSet());

        int successCount = 0;
        if (!validIds.isEmpty()) {
            successCount = driverMapper.update(null, new UpdateWrapper<Driver>()
                    .in("driver_id", validIds)
                    .eq("deleted_flag", Boolean.FALSE)
                    .set("status", status)
                    .set("update_user_id", requireUserId(user))
                    .set("update_user_name", userName(user))
                    .set("update_time", LocalDateTime.now()));
        }

        int failCount = requestedIds.size() - successCount;
        String message = failCount == 0
                ? (status == STATUS_ACTIVE ? "启用成功" : "禁用成功")
                : "状态修改完成：成功" + successCount + "条，失败" + failCount + "条";
        return batchResult(successCount, failCount, message);
    }

    /**
     * 校验手机号在当前企业内唯一。
     */
    private void checkTelephoneUnique(Long enterpriseId, String telephone, Long excludeDriverId) {
        Long count = driverMapper.selectCount(Wrappers.<Driver>lambdaQuery()
                .eq(Driver::getEnterpriseId, enterpriseId)
                .eq(Driver::getTelephone, telephone)
                .eq(Driver::getDeletedFlag, Boolean.FALSE)
                .ne(excludeDriverId != null, Driver::getDriverId, excludeDriverId));
        if (count != null && count > 0) {
            throw new IllegalStateException("手机号已存在");
        }
    }

    /**
     * 校验司机存在、未删除且属于当前企业。
     */
    private Driver requireDriver(Long driverId, Long enterpriseId) {
        if (driverId == null) {
            throw new IllegalArgumentException("司机ID不能为空");
        }
        Driver driver = driverMapper.selectById(driverId);
        if (driver == null || Boolean.TRUE.equals(driver.getDeletedFlag())) {
            throw new IllegalStateException("司机不存在或已被删除");
        }
        if (!Objects.equals(enterpriseId, driver.getEnterpriseId())) {
            throw new IllegalStateException("无权操作该司机");
        }
        return driver;
    }

    /**
     * 全量替换司机车辆关联。
     */
    private void replaceVehicles(Long driverId, List<Long> vehicleIdList) {
        driverVehicleMapper.delete(Wrappers.<DriverVehicle>lambdaQuery()
                .eq(DriverVehicle::getDriverId, driverId));
        if (vehicleIdList == null || vehicleIdList.isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        vehicleIdList.stream()
                .filter(Objects::nonNull)
                .distinct()
                .forEach(vehicleId -> {
                    DriverVehicle driverVehicle = new DriverVehicle();
                    driverVehicle.setDriverVehicleId(IdWorker.getId());
                    driverVehicle.setDriverId(driverId);
                    driverVehicle.setVehicleId(vehicleId);
                    driverVehicle.setCreateTime(now);
                    driverVehicle.setUpdateTime(now);
                    if (driverVehicleMapper.insert(driverVehicle) != 1) {
                        throw new IllegalStateException("保存司机车辆关联失败");
                    }
                });
    }

    private UserDTO requireCurrentUser() {
        UserDTO user = userHolder.getCurrentUser();
        if (user == null) {
            throw new IllegalStateException("无法获取当前用户信息");
        }
        return user;
    }

    private Long requireEnterpriseId(UserDTO user) {
        if (user.getEnterpriseId() == null) {
            throw new IllegalStateException("无法获取当前企业信息");
        }
        return user.getEnterpriseId();
    }

    private Long requireUserId(UserDTO user) {
        try {
            return Long.valueOf(user.getId());
        } catch (Exception e) {
            throw new IllegalStateException("无法获取当前用户ID");
        }
    }

    private String userName(UserDTO user) {
        return StringUtils.hasText(user.getUsername()) ? user.getUsername() : "系统";
    }

    private void fillCreate(Driver driver, UserDTO user) {
        LocalDateTime now = LocalDateTime.now();
        driver.setCreateUserId(requireUserId(user));
        driver.setCreateUserName(userName(user));
        driver.setCreateUserType(user.getUserType() == null ? DEFAULT_USER_TYPE : user.getUserType());
        driver.setCreateUserTypeDesc(StringUtils.hasText(user.getUserTypeDesc())
                ? user.getUserTypeDesc() : "员工");
        driver.setCreateTime(now);
        driver.setUpdateTime(now);
    }

    private void fillUpdate(Driver driver, UserDTO user) {
        driver.setUpdateUserId(requireUserId(user));
        driver.setUpdateUserName(userName(user));
        driver.setUpdateTime(LocalDateTime.now());
    }

    private void applyGender(Driver driver, Integer gender) {
        if (gender != null) {
            driver.setGender(gender == 1);
        }
    }

    private void applyDates(Driver driver, DriverAddDTO dto) {
        driver.setBirthday(toDateTime(dto.getBirthday()));
        driver.setIdCardEffectiveStartDate(toDateTime(dto.getIdCardEffectiveStartDate()));
        driver.setIdCardEffectiveEndDate(toDateTime(dto.getIdCardEffectiveEndDate()));
        driver.setLicenseFirstGetDate(toDateTime(dto.getLicenseFirstGetDate()));
        driver.setValidPeriodFrom(toDateTime(dto.getValidPeriodFrom()));
        driver.setValidPeriodTo(toDateTime(dto.getValidPeriodTo()));
        driver.setQualificationCertificateStartDate(toDateTime(dto.getQualificationCertificateStartDate()));
        driver.setQualificationCertificateEndDate(toDateTime(dto.getQualificationCertificateEndDate()));
    }

    private LocalDateTime toDateTime(LocalDate date) {
        return date == null ? null : date.atStartOfDay();
    }

    private DriverModifyVO toModifyVO(Driver driver, String message) {
        DriverModifyVO vo = new DriverModifyVO();
        vo.setDriverId(driver.getDriverId());
        vo.setDriverName(driver.getDriverName());
        vo.setMessage(message);
        return vo;
    }

    private DriverBatchResultVO batchResult(int successCount, int failCount, String message) {
        DriverBatchResultVO vo = new DriverBatchResultVO();
        vo.setSuccessCount(successCount);
        vo.setFailCount(failCount);
        vo.setMessage(message);
        return vo;
    }

    private List<Long> distinct(List<Long> driverIdList) {
        if (driverIdList == null) {
            return Collections.emptyList();
        }
        return driverIdList.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private List<Long> nullSafe(List<Long> ids) {
        return ids == null ? Collections.emptyList() : ids;
    }
}
