package com.zeroone.star.project.j6.driver;

import com.zeroone.star.project.dto.j6.driver.DriverBankAddDTO;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.driver.DriverBankVO;

import java.util.List;

/**
 * <p>
 * 描述：司机银行信息API接口定义
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 穗韬
 * @version 1.0.0
 */
public interface DriverBankApis {
    /**
     * 司机银行账号新增
     * @param addDto 新增数据
     * @return 新增结果
     */
    JsonVO<String> addDriverBank(DriverBankAddDTO addDto);

    /**
     * 司机银行列表查询数据
     * @param id 司机id
     * @return 查询结果
     */
    JsonVO<List<DriverBankVO>> queryDriverBankListById(String id);



}
