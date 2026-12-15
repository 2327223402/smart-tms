package com.zeroone.star.affairs.driver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroone.star.affairs.driver.entity.Driver;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 司机表 Mapper 接口
 * </p>
 *
 * @author 穗韬
 * @since 2026-11-19
 */
public interface DriverMapper extends BaseMapper<Driver> {

    /**
     * 查询已加入车队的司机ID。
     *
     * @param driverIds 待检查的司机ID
     * @return 已加入车队的司机ID
     */
    @Select("<script>" +
            "SELECT DISTINCT driver_id FROM t_fleet_item " +
            "WHERE item_type = 1 AND driver_id IN " +
            "<foreach collection='driverIds' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    List<Long> selectDriverIdsInFleet(@Param("driverIds") List<Long> driverIds);

    /**
     * 查询存在未作废运单的司机ID。
     *
     * @param driverIds 待检查的司机ID
     * @return 存在未作废运单的司机ID
     */
    @Select("<script>" +
            "SELECT DISTINCT driver_id FROM t_waybill " +
            "WHERE waybill_status != 50 AND driver_id IN " +
            "<foreach collection='driverIds' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    List<Long> selectDriverIdsWithActiveWaybill(@Param("driverIds") List<Long> driverIds);

    /**
     * 统计有效员工数量，用于校验司机负责人是否存在。
     *
     * @param managerId 负责人ID
     * @return 有效员工数量
     */
    @Select("SELECT COUNT(1) FROM t_employee WHERE employee_id = #{managerId} AND deleted_flag = 0")
    Long countEmployeeById(@Param("managerId") Long managerId);

    /**
     * 查询有效员工姓名，用于回填司机详情中的负责人名称。
     *
     * @param managerId 负责人（员工）ID
     * @return 员工姓名，不存在时返回 null
     */
    @Select("SELECT actual_name FROM t_employee WHERE employee_id = #{managerId} AND deleted_flag = 0")
    String selectEmployeeName(@Param("managerId") Long managerId);
}
