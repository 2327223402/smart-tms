package com.zeroone.star.affairs.driver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroone.star.affairs.driver.entity.Driver;
import com.zeroone.star.affairs.driver.entity.DriverVehicle;
import com.zeroone.star.affairs.driver.mapper.DriverMapper;
import com.zeroone.star.affairs.driver.mapper.DriverVehicleMapper;
import com.zeroone.star.affairs.driver.service.IDriverQueryService;
import com.zeroone.star.affairs.vehicle.entity.TVehicle;
import com.zeroone.star.affairs.vehicle.mapper.TVehicleMapper;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.driver.DriverDTO;
import com.zeroone.star.project.dto.j6.driver.DriverExcelDTO;
import com.zeroone.star.project.query.j6.driver.DriverPageQuery;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 司机查询业务实现（列表 / 详情 / 导出）。
 * </p>
 * <p>
 * 说明：
 * 1. 司机按企业隔离，列表与详情都只返回当前企业的数据；
 * 2. 列表按参考系统的筛选项逐项过滤，关键字覆盖姓名/手机号/身份证号/创建人；
 * 3. 关联车辆通过 t_driver_vehicle + t_vehicle 补充车牌号，列表不产生 N+1 查询；
 * 4. 导出沿用列表筛选条件且不分页，数据转为 Excel 导出对象。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Service
public class DriverQueryServiceImpl implements IDriverQueryService {

    /**
     * 未传分页大小时的默认每页条数，与参考系统列表默认值一致
     */
    private static final long DEFAULT_PAGE_SIZE = 15L;

    /**
     * 单页最大条数，防止一次拉取过多数据
     */
    private static final long MAX_PAGE_SIZE = 200L;

    private static final int STATUS_ACTIVE = 1;

    private static final int AUDIT_WAIT = 1;

    private static final int AUDIT_PASS = 2;

    private final DriverMapper driverMapper;
    private final DriverVehicleMapper driverVehicleMapper;
    private final TVehicleMapper vehicleMapper;
    private final UserHolder userHolder;

    public DriverQueryServiceImpl(DriverMapper driverMapper,
                                  DriverVehicleMapper driverVehicleMapper,
                                  TVehicleMapper vehicleMapper,
                                  UserHolder userHolder) {
        this.driverMapper = driverMapper;
        this.driverVehicleMapper = driverVehicleMapper;
        this.vehicleMapper = vehicleMapper;
        this.userHolder = userHolder;
    }

    @Override
    public PageDTO<DriverDTO> queryDriverPage(DriverPageQuery query) {
        if (query == null) {
            throw new IllegalArgumentException("查询条件不能为空");
        }
        long pageIndex = query.getPageIndex() <= 0 ? 1 : query.getPageIndex();
        long pageSize = query.getPageSize() <= 0
                ? DEFAULT_PAGE_SIZE
                : Math.min(query.getPageSize(), MAX_PAGE_SIZE);
        Long enterpriseId = requireEnterpriseId();

        // 关联车辆筛选：先定位车辆关联的司机，命中为空时直接返回空页
        List<Long> vehicleLimitedDriverIds = null;
        if (query.getVehicleId() != null) {
            vehicleLimitedDriverIds = driverIdsByVehicleId(query.getVehicleId());
            if (vehicleLimitedDriverIds.isEmpty()) {
                return emptyPage(pageIndex, pageSize);
            }
        }

        LambdaQueryWrapper<Driver> wrapper = buildWrapper(query, enterpriseId, vehicleLimitedDriverIds);
        wrapper.orderByDesc(Driver::getCreateTime).orderByDesc(Driver::getDriverId);

        Page<Driver> page = driverMapper.selectPage(new Page<>(pageIndex, pageSize), wrapper);
        List<DriverDTO> rows = page.getRecords().stream()
                .map(DriverQueryServiceImpl::toDTO)
                .collect(Collectors.toList());
        fillVehicles(rows);

        PageDTO<DriverDTO> result = new PageDTO<>();
        result.setPageIndex(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setTotal(page.getTotal());
        result.setPages(page.getPages());
        result.setRows(rows);
        return result;
    }

    @Override
    public DriverDTO queryDriverDetail(Long driverId) {
        if (driverId == null) {
            throw new IllegalArgumentException("司机ID不能为空");
        }
        Long enterpriseId = requireEnterpriseId();
        Driver driver = driverMapper.selectById(driverId);
        if (driver == null || Boolean.TRUE.equals(driver.getDeletedFlag())) {
            throw new IllegalArgumentException("司机不存在");
        }
        if (!Objects.equals(enterpriseId, driver.getEnterpriseId())) {
            throw new IllegalArgumentException("无权查看该司机");
        }

        DriverDTO dto = toDTO(driver);
        fillVehicles(new ArrayList<>(List.of(dto)));
        if (driver.getManagerId() != null) {
            dto.setManagerName(driverMapper.selectEmployeeName(driver.getManagerId()));
        }
        return dto;
    }

    @Override
    public List<DriverExcelDTO> export(DriverPageQuery query) {
        DriverPageQuery exportQuery = query == null ? new DriverPageQuery() : query;
        Long enterpriseId = requireEnterpriseId();

        // 导出沿用列表筛选条件，但不分页
        List<Long> vehicleLimitedDriverIds = null;
        if (exportQuery.getVehicleId() != null) {
            vehicleLimitedDriverIds = driverIdsByVehicleId(exportQuery.getVehicleId());
            if (vehicleLimitedDriverIds.isEmpty()) {
                return Collections.emptyList();
            }
        }

        LambdaQueryWrapper<Driver> wrapper = buildWrapper(exportQuery, enterpriseId, vehicleLimitedDriverIds);
        wrapper.orderByDesc(Driver::getCreateTime).orderByDesc(Driver::getDriverId);

        List<Driver> drivers = driverMapper.selectList(wrapper);
        if (drivers.isEmpty()) {
            return Collections.emptyList();
        }

        List<DriverDTO> rows = drivers.stream()
                .map(DriverQueryServiceImpl::toDTO)
                .collect(Collectors.toList());
        fillVehicles(rows);
        return rows.stream()
                .map(DriverQueryServiceImpl::toExcelDTO)
                .collect(Collectors.toList());
    }

    /**
     * 组装列表 / 导出的公共查询条件。
     */
    private LambdaQueryWrapper<Driver> buildWrapper(DriverPageQuery query,
                                                    Long enterpriseId,
                                                    List<Long> vehicleLimitedDriverIds) {
        LambdaQueryWrapper<Driver> wrapper = Wrappers.<Driver>lambdaQuery()
                .eq(Driver::getEnterpriseId, enterpriseId)
                .eq(Driver::getDeletedFlag, Boolean.FALSE);

        // 关键字：姓名/手机号/身份证号/创建人模糊匹配
        if (StringUtils.hasText(query.getKeyWords())) {
            String keyWords = query.getKeyWords().trim();
            wrapper.and(item -> item.like(Driver::getDriverName, keyWords)
                    .or().like(Driver::getTelephone, keyWords)
                    .or().like(Driver::getDrivingLicense, keyWords)
                    .or().like(Driver::getCreateUserName, keyWords));
        }
        if (StringUtils.hasText(query.getDriverName())) {
            wrapper.like(Driver::getDriverName, query.getDriverName().trim());
        }
        if (StringUtils.hasText(query.getTelephone())) {
            wrapper.like(Driver::getTelephone, query.getTelephone().trim());
        }
        if (StringUtils.hasText(query.getIdCardNo())) {
            wrapper.like(Driver::getDrivingLicense, query.getIdCardNo().trim());
        }
        if (query.getBusinessMode() != null) {
            wrapper.eq(Driver::getBusinessMode, query.getBusinessMode());
        }
        if (query.getAuditStatus() != null) {
            wrapper.eq(Driver::getAuditStatus, query.getAuditStatus());
        }
        if (query.getStatus() != null) {
            wrapper.eq(Driver::getStatus, query.getStatus());
        }
        if (query.getCreateUserType() != null) {
            wrapper.eq(Driver::getCreateUserType, query.getCreateUserType());
        }
        if (query.getCreateUserId() != null) {
            wrapper.eq(Driver::getCreateUserId, query.getCreateUserId());
        }
        if (vehicleLimitedDriverIds != null) {
            wrapper.in(Driver::getDriverId, vehicleLimitedDriverIds);
        }

        // 身份证有效期区间：按有效期结束日期筛选，长期有效的司机结束日期为空不参与区间匹配
        if (query.getIdCardValidStartDate() != null) {
            wrapper.ge(Driver::getIdCardEffectiveEndDate, query.getIdCardValidStartDate().atStartOfDay());
        }
        if (query.getIdCardValidEndDate() != null) {
            wrapper.le(Driver::getIdCardEffectiveEndDate,
                    query.getIdCardValidEndDate().atTime(LocalTime.MAX));
        }
        if (query.getCreateStartTime() != null) {
            wrapper.ge(Driver::getCreateTime, query.getCreateStartTime());
        }
        if (query.getCreateEndTime() != null) {
            wrapper.le(Driver::getCreateTime, query.getCreateEndTime());
        }
        return wrapper;
    }

    /**
     * 查询车辆关联的司机ID。
     */
    private List<Long> driverIdsByVehicleId(Long vehicleId) {
        return driverVehicleMapper.selectList(Wrappers.<DriverVehicle>lambdaQuery()
                        .eq(DriverVehicle::getVehicleId, vehicleId))
                .stream()
                .map(DriverVehicle::getDriverId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 批量补充关联车辆，避免逐行查询。
     */
    private void fillVehicles(List<DriverDTO> rows) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        List<Long> driverIds = rows.stream()
                .map(DriverDTO::getDriverId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (driverIds.isEmpty()) {
            return;
        }

        List<DriverVehicle> relations = driverVehicleMapper.selectList(Wrappers.<DriverVehicle>lambdaQuery()
                .in(DriverVehicle::getDriverId, driverIds));
        Map<Long, List<Long>> driverToVehicleIds = relations.stream()
                .filter(relation -> relation.getVehicleId() != null)
                .collect(Collectors.groupingBy(DriverVehicle::getDriverId,
                        Collectors.mapping(DriverVehicle::getVehicleId, Collectors.toList())));

        List<Long> vehicleIds = relations.stream()
                .map(DriverVehicle::getVehicleId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> vehicleIdToNumber = vehicleIds.isEmpty()
                ? Collections.emptyMap()
                : vehicleMapper.selectBatchIds(vehicleIds).stream()
                .filter(vehicle -> vehicle.getVehicleNumber() != null)
                .collect(Collectors.toMap(TVehicle::getVehicleId, TVehicle::getVehicleNumber, (a, b) -> a));

        for (DriverDTO row : rows) {
            List<Long> ownedVehicleIds = driverToVehicleIds.getOrDefault(row.getDriverId(), Collections.emptyList());
            row.setVehicleIds(ownedVehicleIds);
            row.setVehicleCount(ownedVehicleIds.size());
            row.setVehicleNumbers(ownedVehicleIds.stream()
                    .map(vehicleIdToNumber::get)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList()));
        }
    }

    private PageDTO<DriverDTO> emptyPage(long pageIndex, long pageSize) {
        PageDTO<DriverDTO> result = new PageDTO<>();
        result.setPageIndex(pageIndex);
        result.setPageSize(pageSize);
        result.setTotal(0L);
        result.setPages(0L);
        result.setRows(Collections.emptyList());
        return result;
    }

    private Long requireEnterpriseId() {
        UserDTO user = userHolder.getCurrentUser();
        if (user == null || user.getEnterpriseId() == null) {
            throw new IllegalStateException("无法获取当前企业信息");
        }
        return user.getEnterpriseId();
    }

    private static DriverDTO toDTO(Driver driver) {
        DriverDTO dto = new DriverDTO();
        BeanUtils.copyProperties(driver, dto);

        // 字段映射：t_driver.driving_license 存身份证号，gender 表内为 0/1
        dto.setIdCardNo(driver.getDrivingLicense());
        dto.setGender(driver.getGender() == null ? null : (driver.getGender() ? 1 : 0));
        dto.setBirthday(toLocalDate(driver.getBirthday()));
        dto.setIdCardEffectiveStartDate(toLocalDate(driver.getIdCardEffectiveStartDate()));
        dto.setIdCardEffectiveEndDate(toLocalDate(driver.getIdCardEffectiveEndDate()));
        dto.setLicenseFirstGetDate(toLocalDate(driver.getLicenseFirstGetDate()));
        dto.setValidPeriodFrom(toLocalDate(driver.getValidPeriodFrom()));
        dto.setValidPeriodTo(toLocalDate(driver.getValidPeriodTo()));
        dto.setQualificationCertificateStartDate(toLocalDate(driver.getQualificationCertificateStartDate()));
        dto.setQualificationCertificateEndDate(toLocalDate(driver.getQualificationCertificateEndDate()));

        dto.setBusinessModeName(businessModeName(driver.getBusinessMode()));
        dto.setStatusName(statusName(driver.getStatus()));
        dto.setAuditStatusName(auditStatusName(driver.getAuditStatus()));
        return dto;
    }

    private static DriverExcelDTO toExcelDTO(DriverDTO dto) {
        DriverExcelDTO excel = new DriverExcelDTO();
        excel.setDriverName(dto.getDriverName());
        excel.setTelephone(dto.getTelephone());
        excel.setBusinessModeName(dto.getBusinessModeName());
        excel.setVehicleNumbers(dto.getVehicleNumbers() == null || dto.getVehicleNumbers().isEmpty()
                ? ""
                : String.join(",", dto.getVehicleNumbers()));
        excel.setIdCardNo(dto.getIdCardNo());
        excel.setIdCardEffectivePeriod(formatIdCardPeriod(dto));
        excel.setAuditStatusName(dto.getAuditStatusName());
        excel.setStatusName(dto.getStatusName());
        excel.setCreateUserTypeDesc(dto.getCreateUserTypeDesc());
        excel.setCreateUserName(dto.getCreateUserName());
        excel.setCreateTime(dto.getCreateTime());
        return excel;
    }

    /**
     * 身份证有效期展示：长期有效显示"长期"，否则显示起止日期。
     */
    private static String formatIdCardPeriod(DriverDTO dto) {
        if (Boolean.TRUE.equals(dto.getIdCardEndlessFlag())) {
            return "长期";
        }
        LocalDate start = dto.getIdCardEffectiveStartDate();
        LocalDate end = dto.getIdCardEffectiveEndDate();
        if (start == null && end == null) {
            return "";
        }
        return (start == null ? "" : start.toString()) + " ~ " + (end == null ? "" : end.toString());
    }

    private static LocalDate toLocalDate(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.toLocalDate();
    }

    private static String businessModeName(Integer businessMode) {
        if (businessMode == null) {
            return null;
        }
        if (businessMode == 1) {
            return "内管";
        }
        if (businessMode == 2) {
            return "挂靠";
        }
        if (businessMode == 3) {
            return "外派";
        }
        return null;
    }

    private static String statusName(Integer status) {
        if (status == null) {
            return null;
        }
        if (status == STATUS_ACTIVE) {
            return "启用";
        }
        return "禁用";
    }

    private static String auditStatusName(Integer auditStatus) {
        if (auditStatus == null) {
            return null;
        }
        if (auditStatus == AUDIT_WAIT) {
            return "待审核";
        }
        if (auditStatus == AUDIT_PASS) {
            return "审核通过";
        }
        return "审核驳回";
    }
}
