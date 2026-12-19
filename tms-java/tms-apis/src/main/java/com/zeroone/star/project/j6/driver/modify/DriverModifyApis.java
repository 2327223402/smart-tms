package com.zeroone.star.project.j6.driver.modify;

import com.zeroone.star.project.dto.driver.modify.DriverAddDTO;
import com.zeroone.star.project.dto.driver.modify.DriverBatchDeleteDTO;
import com.zeroone.star.project.dto.driver.modify.DriverBusinessModeDTO;
import com.zeroone.star.project.dto.driver.modify.DriverManagerDTO;
import com.zeroone.star.project.dto.driver.modify.DriverStatusDTO;
import com.zeroone.star.project.dto.driver.modify.DriverUpdateDTO;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.driver.modify.DriverBatchResultVO;
import com.zeroone.star.project.vo.driver.modify.DriverModifyVO;
import jakarta.validation.Valid;

/**
 * <p>
 * 描述：司机新增、修改、删除接口定义
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
public interface DriverModifyApis {

    /**
     * 新增司机档案
     *
     * @param addDTO 新增司机数据
     * @return 新增结果
     */
    JsonVO<DriverModifyVO> addDriver(@Valid DriverAddDTO addDTO);

    /**
     * 修改司机档案
     *
     * @param updateDTO 修改司机数据
     * @return 修改结果
     */
    JsonVO<DriverModifyVO> updateDriver(@Valid DriverUpdateDTO updateDTO);

    /**
     * 批量删除司机
     *
     * @param deleteDTO 批量删除数据
     * @return 批量操作结果
     */
    JsonVO<DriverBatchResultVO> batchDeleteDriver(@Valid DriverBatchDeleteDTO deleteDTO);

    /**
     * 修改司机经营方式
     *
     * @param updateDTO 经营方式数据
     * @return 修改结果
     */
    JsonVO<DriverBatchResultVO> updateDriverBusinessMode(@Valid DriverBusinessModeDTO updateDTO);

    /**
     * 批量修改司机负责人
     *
     * @param updateDTO 负责人数据
     * @return 批量操作结果
     */
    JsonVO<DriverBatchResultVO> batchUpdateDriverManager(@Valid DriverManagerDTO updateDTO);

    /**
     * 批量启用/禁用司机
     *
     * @param statusDTO 司机状态数据
     * @return 批量操作结果
     */
    JsonVO<DriverBatchResultVO> batchUpdateDriverStatus(@Valid DriverStatusDTO statusDTO);
}
