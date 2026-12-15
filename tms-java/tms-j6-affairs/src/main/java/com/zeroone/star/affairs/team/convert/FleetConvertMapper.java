package com.zeroone.star.affairs.team.convert;

import com.zeroone.star.affairs.team.entity.Fleet;
import com.zeroone.star.affairs.team.entity.FleetBank;
import com.zeroone.star.project.dto.j6.team.FleetAddDTO;
import com.zeroone.star.project.dto.j6.team.FleetBankDTO;
import com.zeroone.star.project.dto.j6.team.FleetUpdateDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

/**
 * <p>
 * 车队 DTO 与 DO 转换器
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-team 的 {@code MsFleetMapper} 迁入。原类放在 service.impl
 * 包下且命名不符合转换器约定，迁入后统一为 convert 包下的转换器。
 * </p>
 *
 * @author 椰鱼粥
 * @version 1.0.0
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface FleetConvertMapper {

    Fleet fleetAddDtoToFleet(FleetAddDTO dto);

    Fleet fleetUpdateDtoToFleet(FleetUpdateDTO dto);

    FleetBank fleetBankDtoToFleetBank(FleetBankDTO dto);
}
