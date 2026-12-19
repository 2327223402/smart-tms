package com.zeroone.star.affairs.team.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroone.star.affairs.team.entity.Fleet;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 车队 Mapper 接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 等待幸福 / nono
 * @version 1.0.0
 */
public interface FleetMapper extends BaseMapper<Fleet> {

    /**
     * 查询同一企业下未删除的员工姓名。
     *
     * @param managerId    负责人（员工）ID
     * @param enterpriseId 企业ID
     * @return 员工姓名，不存在时返回 null
     */
    @Select("""
            SELECT actual_name
            FROM t_employee
            WHERE employee_id = #{managerId}
              AND enterprise_id = #{enterpriseId}
              AND deleted_flag = 0
            """)
    String findManagerName(@Param("managerId") long managerId,
                          @Param("enterpriseId") long enterpriseId);

    /**
     * 查找本企业下可用的负责人，并锁定员工记录。
     *
     * @param managerId    负责人（员工）ID
     * @param enterpriseId 企业ID
     * @return 员工ID，不存在或不可用时返回 null
     */
    @Select("""
            SELECT employee_id
            FROM t_employee
            WHERE employee_id = #{managerId}
              AND enterprise_id = #{enterpriseId}
              AND deleted_flag = 0
              AND disabled_flag = 0
              AND leave_flag = 0
            FOR UPDATE
            """)
    Long lockAvailableManager(@Param("managerId") long managerId,
                              @Param("enterpriseId") long enterpriseId);

    /**
     * 查询并锁定本企业下未删除的目标车队。
     * <p>
     * 调用方通过比较返回数量判断选中的车队是否全部有效。
     * </p>
     *
     * @param fleetIds     目标车队ID集合，不能为空
     * @param enterpriseId 企业ID
     * @return 确实存在且属于该企业的车队ID集合
     */
    @Select("""
            <script>
            SELECT fleet_id
            FROM t_fleet
            WHERE enterprise_id = #{enterpriseId}
              AND deleted_flag = 0
              AND fleet_id IN
              <foreach collection="fleetIds" item="id"
                       open="(" separator="," close=")">
                #{id}
              </foreach>
            ORDER BY fleet_id
            FOR UPDATE
            </script>
            """)
    List<Long> lockAvailableFleetIds(@Param("fleetIds") List<Long> fleetIds,
                                     @Param("enterpriseId") long enterpriseId);

    /**
     * 查询并锁定当前企业下的车队，供修改时使用。
     *
     * @param fleetId      车队ID
     * @param enterpriseId 企业ID
     * @return 车队实体，不存在、已删除或不属于该企业时返回 null
     */
    Fleet selectByIdAndEnterpriseForUpdate(@Param("fleetId") Long fleetId,
                                           @Param("enterpriseId") Long enterpriseId);

    /**
     * 同企业下车队名称数量统计，用于查重。
     *
     * @param enterpriseId  企业ID
     * @param fleetName     车队名称
     * @param excludeFleetId 修改时传当前车队ID，新增时传 null
     * @return 同名车队数量
     */
    Long countByFleetName(@Param("enterpriseId") Long enterpriseId,
                          @Param("fleetName") String fleetName,
                          @Param("excludeFleetId") Long excludeFleetId);

    /**
     * 同企业下速记码数量统计，用于查重。
     *
     * @param enterpriseId   企业ID
     * @param shorthandCode  速记码
     * @param excludeFleetId 修改时传当前车队ID，新增时传 null
     * @return 同速记码车队数量
     */
    Long countByShorthandCode(@Param("enterpriseId") Long enterpriseId,
                              @Param("shorthandCode") String shorthandCode,
                              @Param("excludeFleetId") Long excludeFleetId);

    /**
     * 校验负责人是否为当前企业有效员工。
     *
     * @param employeeId   负责人（员工）ID
     * @param enterpriseId 企业ID
     * @return 1 表示有效，0 表示无效
     */
    Long countValidEmployee(@Param("employeeId") Long employeeId,
                            @Param("enterpriseId") Long enterpriseId);

    /**
     * 动态更新车队信息，未传字段不覆盖。
     *
     * @param fleet 车队实体
     * @return 影响行数
     */
    int updateFleetInfo(@Param("fleet") Fleet fleet);

    /**
     * 批量审核待审核车队。
     *
     * @param fleetIds           车队ID集合
     * @param enterpriseId       企业ID
     * @param pendingAuditStatus 原状态：待审核
     * @param targetAuditStatus  目标状态：通过或驳回
     * @param auditRemark        审核备注
     * @param updateUserId       更新人ID
     * @param updateUserName     更新人姓名
     * @param updateTime         更新时间
     * @return 影响行数
     */
    int auditPendingFleets(@Param("fleetIds") List<Long> fleetIds,
                           @Param("enterpriseId") Long enterpriseId,
                           @Param("pendingAuditStatus") Integer pendingAuditStatus,
                           @Param("targetAuditStatus") Integer targetAuditStatus,
                           @Param("auditRemark") String auditRemark,
                           @Param("updateUserId") Long updateUserId,
                           @Param("updateUserName") String updateUserName,
                           @Param("updateTime") LocalDateTime updateTime);
}
