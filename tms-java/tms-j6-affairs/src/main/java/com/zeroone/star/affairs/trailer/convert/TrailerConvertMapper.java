package com.zeroone.star.affairs.trailer.convert;

import com.zeroone.star.affairs.trailer.entity.Bracket;
import com.zeroone.star.project.dto.j6.trailer.TrailerAddDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerModifyDTO;
import com.zeroone.star.project.vo.j6.trailer.TrailerVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * <p>
 * 描述：挂车新增/修改 DTO 与 {@link Bracket}、{@link TrailerVO} 之间的转换器
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-trailer 的 {@code TrailerConverter} 迁入。源实现基于一个
 * “字段名与 DO 同名”的 {@code Trailer} 实体，而库中实际表是 {@code t_bracket}
 * （见 {@link Bracket}），字段名与接口 DTO 并不一致，直接同名映射会写到不存在的列上。
 * 因此这里显式声明字段对应关系，映射规则见各 {@code @Mapping}：
 * <ul>
 * <li>{@code trailerPlateNumber} ↔ {@code bracketNo}（挂车车牌号 / 托架号）</li>
 * <li>{@code vehicleType} ↔ {@code type}（车型）</li>
 * <li>{@code plateColor} ↔ {@code plateColorCode}（车牌颜色代码）</li>
 * <li>{@code loadCapacity} ↔ {@code tonnage}（核定载质量）</li>
 * <li>{@code actualOwner} ↔ {@code owner}（实际所有者 / 所属人）</li>
 * <li>{@code vehicleLicenseOriginal}/{@code vehicleLicenseCopy} ↔
 * {@code drivingLicensePic}/{@code drivingLicenseEctypePic}（行驶证正/副本）</li>
 * <li>{@code registrationDate}/{@code issueDate} ↔
 * {@code registerTime}/{@code issueTime}（注册/发证日期）</li>
 * </ul>
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TrailerConvertMapper {

    /**
     * 新增参数转挂车 DO。
     *
     * @param addDTO 新增参数
     * @return 挂车 DO
     */
    @Mapping(target = "bracketId", ignore = true)
    @Mapping(target = "bracketNo", source = "trailerPlateNumber")
    @Mapping(target = "type", source = "vehicleType")
    @Mapping(target = "plateColorCode", source = "plateColor")
    @Mapping(target = "tonnage", source = "loadCapacity")
    @Mapping(target = "owner", source = "actualOwner")
    @Mapping(target = "drivingLicensePic", source = "vehicleLicenseOriginal")
    @Mapping(target = "drivingLicenseEctypePic", source = "vehicleLicenseCopy")
    @Mapping(target = "registerTime", source = "registrationDate")
    @Mapping(target = "issueTime", source = "issueDate")
    @Mapping(target = "auditStatus", ignore = true)
    @Mapping(target = "auditRemark", ignore = true)
    @Mapping(target = "deletedFlag", ignore = true)
    Bracket trailerAddDTOToBracket(TrailerAddDTO addDTO);

    /**
     * 修改参数转挂车 DO，除主键外与新增参数一致。
     *
     * @param modifyDTO 修改参数
     * @return 挂车 DO
     */
    @Mapping(target = "bracketId", source = "trailerId")
    @Mapping(target = "bracketNo", source = "trailerPlateNumber")
    @Mapping(target = "type", source = "vehicleType")
    @Mapping(target = "plateColorCode", source = "plateColor")
    @Mapping(target = "tonnage", source = "loadCapacity")
    @Mapping(target = "owner", source = "actualOwner")
    @Mapping(target = "drivingLicensePic", source = "vehicleLicenseOriginal")
    @Mapping(target = "drivingLicenseEctypePic", source = "vehicleLicenseCopy")
    @Mapping(target = "registerTime", source = "registrationDate")
    @Mapping(target = "issueTime", source = "issueDate")
    @Mapping(target = "auditStatus", ignore = true)
    @Mapping(target = "auditRemark", ignore = true)
    @Mapping(target = "deletedFlag", ignore = true)
    Bracket trailerModifyDTOToBracket(TrailerModifyDTO modifyDTO);

    /**
     * 挂车 DO 转视图对象，字段关系与入参方向互为逆映射。
     *
     * @param bracket 挂车 DO
     * @return 挂车视图对象
     */
    @Mapping(target = "trailerId", source = "bracketId")
    @Mapping(target = "trailerPlateNumber", source = "bracketNo")
    @Mapping(target = "vehicleType", source = "type")
    @Mapping(target = "plateColor", source = "plateColorCode")
    @Mapping(target = "loadCapacity", source = "tonnage")
    @Mapping(target = "actualOwner", source = "owner")
    @Mapping(target = "vehicleLicenseOriginal", source = "drivingLicensePic")
    @Mapping(target = "vehicleLicenseCopy", source = "drivingLicenseEctypePic")
    @Mapping(target = "registrationDate", source = "registerTime")
    @Mapping(target = "issueDate", source = "issueTime")
    TrailerVO bracketToTrailerVO(Bracket bracket);
}
