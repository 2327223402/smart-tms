package com.zeroone.star.affairs.trailer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroone.star.affairs.trailer.entity.Bracket;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 * 描述：挂车数据访问层，对应 t_bracket 表
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-trailer 的 BracketMapper（查询）与 TrailerMapper（操作）
 * 合并而来。两者操作的都是 t_bracket 表，合并后统一由本接口承载，避免同一张表
 * 出现两套 Mapper。
 * </p>
 *
 * @author 岛 / Eureka
 * @version 1.0.0
 */
public interface BracketMapper extends BaseMapper<Bracket> {

    /**
     * 判断负责人是否为可分配的员工（在职、未删除、未禁用）。
     *
     * @param managerId 负责人（员工）ID
     * @return 可分配返回 true
     */
    @Select("""
            SELECT EXISTS (
                SELECT 1
                FROM t_employee
                WHERE employee_id = #{managerId}
                  AND deleted_flag = 0
                  AND disabled_flag = 0
                  AND leave_flag = 0
            )
            """)
    boolean existsAssignableManager(@Param("managerId") Long managerId);
}
