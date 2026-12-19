package com.zeroone.star.affairs.driver.convert;

import com.zeroone.star.affairs.driver.entity.Driver;
import com.zeroone.star.project.dto.j6.driver.DriverAuditBatchDTO;
import com.zeroone.star.project.dto.j6.driver.DriverAuditDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * <p>
 * 描述：司机审核相关的 DTO 与 DO 转换器
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-driver 的 {@code MsDriverAuditMapper} 迁入，按模块约定放入
 * convert 包并规范命名，转换规则保持不变。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 穗韬
 * @version 1.0.0
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DriverAuditConvertMapper {

    /**
     * 单个审核数据转司机 DO，字段同名映射（driverId、auditStatus、auditRemark）。
     *
     * @param auditDTO 审核数据
     * @return 司机 DO
     */
    Driver driverAuditDtoToDriver(DriverAuditDTO auditDTO);

    /**
     * 批量审核数据转司机 DO 集合。
     * <p>
     * 批量 DTO 里是 driverIds 集合，需要展开成多个只带主键与审核结果的 DO，
     * MapStruct 无法把集合属性直接映射到单个元素字段，故在此显式实现。
     * </p>
     *
     * @param auditBatchDTO 批量审核数据
     * @return 司机 DO 集合
     */
    default List<Driver> driverAuditBatchDtoToDriverList(DriverAuditBatchDTO auditBatchDTO) {
        if (auditBatchDTO == null || auditBatchDTO.getDriverIds() == null) {
            return List.of();
        }
        return auditBatchDTO.getDriverIds().stream()
                .map(driverId -> {
                    Driver driver = new Driver();
                    driver.setDriverId(driverId);
                    driver.setAuditStatus(auditBatchDTO.getAuditStatus());
                    driver.setAuditRemark(auditBatchDTO.getAuditRemark());
                    return driver;
                })
                .toList();
    }
}
