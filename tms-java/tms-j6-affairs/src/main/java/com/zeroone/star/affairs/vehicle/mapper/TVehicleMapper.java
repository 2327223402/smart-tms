package com.zeroone.star.affairs.vehicle.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroone.star.affairs.vehicle.entity.TVehicle;
import com.zeroone.star.project.dto.j6.vehicle.VehicleTypeDTO;
import com.zeroone.star.project.vo.j6.vehicle.DriverVehicleVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 车辆表 Mapper 接口
 * </p>
 * <p>
 * 迁移说明：除 MyBatis-Plus 基础方法外，导出所需的关联查询
 * （司机、企业、车辆类型、挂车）由 XML 中的同名语句实现，
 * SQL 与原 vehicle 服务完全一致。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Guuuy
 * @since 2026-11-16
 */
public interface TVehicleMapper extends BaseMapper<TVehicle> {

    /**
     * 查询车辆关联的司机ID集合。
     *
     * @param vehicleId 车辆ID
     * @return 司机ID集合
     */
    List<Long> getDriverIdsByVehicleId(Long vehicleId);

    /**
     * 查询企业名称。
     *
     * @param enterpriseId 企业ID
     * @return 企业名称
     */
    String getEnterPriseNameById(Long enterpriseId);

    /**
     * 根据车辆类型编码查询字典值名称。
     *
     * @param vehicleTypeCode 车辆类型编码
     * @return 车辆类型名称
     */
    String getVehicleTypeNameByCode(String vehicleTypeCode);

    /**
     * 根据司机ID集合查询司机姓名。
     *
     * @param ids 司机ID集合
     * @return 司机姓名集合
     */
    List<String> getDriverNamesByIds(@Param("ids") List<Long> ids);

    /**
     * 查询挂车号。
     *
     * @param bracketId 挂车ID
     * @return 挂车号
     */
    String getBracketNoById(Long bracketId);

    /**
     * 根据车辆类型编码查询字典项。
     *
     * @param vehicleTypeCode 车辆类型编码
     * @return 车辆类型字典项
     */
    VehicleTypeDTO getVehicleTypeByCode(String vehicleTypeCode);

    /**
     * 查询车辆绑定的司机列表。
     *
     * @param vehicleId 车辆ID
     * @return 司机车辆关联信息集合
     */
    List<DriverVehicleVO> getDriverVehicleList(Long vehicleId);

    /**
     * 按车牌号查询车辆ID，用于新增/修改时的车牌唯一性校验。
     *
     * @param vehicleNumber    车牌号
     * @param excludeVehicleId 修改时排除自身，新增传 null
     * @return 已存在的车辆ID，不存在返回 null
     */
    Long selectVehicleIdByVehicleNumber(@Param("vehicleNumber") String vehicleNumber,
                                        @Param("excludeVehicleId") Long excludeVehicleId);

    /**
     * 查询未删除的车辆ID。
     *
     * @param vehicleId 车辆ID
     * @return 车辆ID，不存在返回 null
     */
    Long selectVehicleIdById(@Param("vehicleId") Long vehicleId);

    /**
     * 查询车辆概要信息，用于新增/修改后返回。
     *
     * @param vehicleId 车辆ID
     * @return 车辆概要
     */
    TVehicle selectVehicleSummaryById(@Param("vehicleId") Long vehicleId);

}
