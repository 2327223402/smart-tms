package com.zeroone.star.affairs.driver.convert;

import com.zeroone.star.affairs.driver.entity.DriverBank;
import com.zeroone.star.project.dto.j6.driver.DriverBankAddDTO;
import com.zeroone.star.project.vo.j6.driver.DriverBankVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * <p>
 * 描述：司机银行信息相关的 DTO、DO、VO 转换器
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-driver 的 {@code MsDriverBankMapper} 迁入，按模块约定放入
 * convert 包并规范命名，转换规则保持不变。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 穗韬
 * @version 1.0.0
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DriverBankConvertMapper {

    /**
     * 添加数据转司机银行 DO，字段同名映射。
     *
     * @param addDto 新增数据
     * @return 司机银行 DO
     */
    DriverBank driverBankAddDTOToDriverBank(DriverBankAddDTO addDto);

    /**
     * 司机银行 DO 集合转列表展示 VO 集合。
     * <p>
     * VO 中的 driverName 不在 DriverBank 中，查询时未关联司机表，故保持为空。
     * </p>
     *
     * @param list 司机银行 DO 集合
     * @return 列表展示 VO 集合
     */
    List<DriverBankVO> driverBankToDriverBankVOList(List<DriverBank> list);
}
