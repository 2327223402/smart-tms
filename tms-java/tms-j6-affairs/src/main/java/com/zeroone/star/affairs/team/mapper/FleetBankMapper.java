package com.zeroone.star.affairs.team.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroone.star.affairs.team.entity.FleetBank;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 描述：车队银行账号 Mapper
 * </p>
 * <p>
 * 删除车队时通过该 Mapper 清理 {@code t_fleet_bank} 中的银行账号记录。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 响宾
 * @version 1.0.0
 */
public interface FleetBankMapper extends BaseMapper<FleetBank> {

    /**
     * 查询指定企业下指定车队的未删除银行卡。
     * <p>
     * t_fleet_bank 没有 enterprise_id，通过 INNER JOIN t_fleet 做企业隔离。
     * </p>
     *
     * @param fleetId      车队ID
     * @param enterpriseId 企业ID
     * @return 银行卡集合，默认卡在前
     */
    List<FleetBank> selectByFleetIdAndEnterprise(@Param("fleetId") Long fleetId,
                                                 @Param("enterpriseId") Long enterpriseId);

    /**
     * 批量新增银行卡。
     *
     * @param banks 银行卡集合
     * @return 影响行数
     */
    int insertBatch(@Param("banks") List<FleetBank> banks);

    /**
     * 修改银行卡。
     *
     * @param bank 银行卡实体
     * @return 影响行数
     */
    int updateBankInfo(@Param("bank") FleetBank bank);

    /**
     * 批量软删除银行卡。
     *
     * @param fleetId    车队ID
     * @param bankIds    银行卡ID集合
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int softDeleteByIds(@Param("fleetId") Long fleetId,
                        @Param("bankIds") List<Long> bankIds,
                        @Param("updateTime") LocalDateTime updateTime);
}
