package com.zeroone.star.affairs.team.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroone.star.affairs.team.entity.FleetItem;
import com.zeroone.star.affairs.vehicle.entity.TVehicle;
import com.zeroone.star.project.query.j6.team.bind.vehicle.TeamVehicleQuery;
import com.zeroone.star.project.vo.j6.team.bind.vehicle.TeamVehicleVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 描述：车队车辆关系 Mapper
 * </p>
 * <p>
 * 主体数据来自 {@code t_fleet_item}，车辆列表查询时与 {@code t_vehicle}
 * 联表获取车辆展示字段。
 * </p>
 * <p>
 * 迁移说明：车辆校验结果复用 affairs 模块已有的 {@link TVehicle} 实体，
 * 不再保留原 team 模块中只包含少量字段的 VehicleDO，避免同一张表出现两个映射类。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 响宾
 * @version 1.0.0
 */
public interface TeamVehicleBindMapper extends BaseMapper<FleetItem> {

    /**
     * 分页查询指定车队下的车辆。
     * <p>
     * SQL 只查询 {@code item_type = 2} 的车辆关系，
     * 并过滤逻辑删除的车辆。
     * </p>
     *
     * @param page  MyBatis-Plus 分页参数
     * @param query 车队编号和可选车辆筛选条件
     * @return 车队车辆分页结果
     */
    @Select("""
            <script>
            SELECT fi.fleet_item_id AS teamItemId,
                   fi.fleet_id AS teamId,
                   v.vehicle_id AS vehicleId,
                   v.vehicle_number AS vehicleNumber,
                   v.vehicle_plate_color_code AS vehiclePlateColorCode,
                   v.vehicle_type AS vehicleType,
                   v.owner AS owner,
                   v.model AS model,
                   v.audit_status AS auditStatus,
                   v.disabled_flag AS disabledFlag,
                   v.manager_id AS managerId,
                   fi.create_time AS bindTime
            FROM t_fleet_item fi
            JOIN t_vehicle v ON v.vehicle_id = fi.item_id
            WHERE fi.fleet_id = #{query.teamId}
              AND fi.item_type = 2
              AND v.deleted_flag = 0
            <if test="query.vehicleNumber != null and query.vehicleNumber != ''">
              AND v.vehicle_number LIKE CONCAT('%', #{query.vehicleNumber}, '%')
            </if>
            <if test="query.vehicleType != null and query.vehicleType != ''">
              AND v.vehicle_type = #{query.vehicleType}
            </if>
            <if test="query.auditStatus != null">
              AND v.audit_status = #{query.auditStatus}
            </if>
            <if test="query.disabledFlag != null">
              AND v.disabled_flag = #{query.disabledFlag}
            </if>
            ORDER BY fi.create_time DESC
            </script>
            """)
    Page<TeamVehicleVO> selectTeamVehiclePage(
            Page<TeamVehicleVO> page,
            @Param("query") TeamVehicleQuery query);

    /**
     * 查询用于车队绑定的车辆。
     * <p>
     * 只返回指定企业下、未逻辑删除的车辆，用于添加关系前的合法性校验。
     * </p>
     *
     * @param vehicleIds   待校验车辆编号集合，不能为空
     * @param enterpriseId 车队所属企业编号
     * @return 确实存在且属于该企业的车辆集合
     */
    @Select("""
            <script>
            SELECT vehicle_id,
                   enterprise_id,
                   vehicle_number,
                   vehicle_plate_color_code,
                   vehicle_type,
                   owner,
                   model,
                   audit_status,
                   disabled_flag,
                   manager_id,
                   deleted_flag
            FROM t_vehicle
            WHERE deleted_flag = 0
              AND enterprise_id = #{enterpriseId}
              AND vehicle_id IN
            <foreach collection="vehicleIds" item="vehicleId"
                     open="(" separator="," close=")">
                #{vehicleId}
            </foreach>
            </script>
            """)
    List<TVehicle> selectVehiclesByIds(
            @Param("vehicleIds") List<Long> vehicleIds,
            @Param("enterpriseId") Long enterpriseId);
}
