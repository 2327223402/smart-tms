package com.zeroone.star.affairs.driver.service;

import com.zeroone.star.project.dto.driver.modify.DriverAddDTO;
import com.zeroone.star.project.dto.driver.modify.DriverBatchDeleteDTO;
import com.zeroone.star.project.dto.driver.modify.DriverBusinessModeDTO;
import com.zeroone.star.project.dto.driver.modify.DriverManagerDTO;
import com.zeroone.star.project.dto.driver.modify.DriverStatusDTO;
import com.zeroone.star.project.dto.driver.modify.DriverUpdateDTO;
import com.zeroone.star.project.vo.driver.modify.DriverBatchResultVO;
import com.zeroone.star.project.vo.driver.modify.DriverModifyVO;

/**
 * <p>
 * 司机新增、修改、删除业务接口。
 * </p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
public interface IDriverModifyService {

    /**
     * 新增司机档案。
     *
     * @param addDTO 新增司机数据
     * @return 新增结果
     */
    DriverModifyVO addDriver(DriverAddDTO addDTO);

    /**
     * 修改司机档案。
     *
     * @param updateDTO 修改司机数据
     * @return 修改结果
     */
    DriverModifyVO updateDriver(DriverUpdateDTO updateDTO);

    /**
     * 批量逻辑删除司机。
     *
     * @param deleteDTO 批量删除数据
     * @return 批量操作结果
     */
    DriverBatchResultVO batchDeleteDriver(DriverBatchDeleteDTO deleteDTO);

    /**
     * 修改司机经营方式。
     *
     * @param updateDTO 经营方式数据
     * @return 修改结果
     */
    DriverBatchResultVO updateDriverBusinessMode(DriverBusinessModeDTO updateDTO);

    /**
     * 批量修改司机负责人。
     *
     * @param updateDTO 负责人数据
     * @return 批量操作结果
     */
    DriverBatchResultVO batchUpdateDriverManager(DriverManagerDTO updateDTO);

    /**
     * 批量启用/禁用司机。
     *
     * @param statusDTO 司机状态数据（司机ID列表 + 状态 1激活/2禁用）
     * @return 批量操作结果
     */
    DriverBatchResultVO batchUpdateDriverStatus(DriverStatusDTO statusDTO);
}
