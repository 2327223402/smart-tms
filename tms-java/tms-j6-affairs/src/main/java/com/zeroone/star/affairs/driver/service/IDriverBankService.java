package com.zeroone.star.affairs.driver.service;

import com.zeroone.star.affairs.driver.entity.DriverBank;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.driver.DriverBankVO;

import java.util.List;

/**
 * <p>
 * 司机的银行信息 服务类
 * </p>
 *
 * @author 穗韬
 * @since 2026-11-19
 */
public interface IDriverBankService extends IService<DriverBank> {

    /**
     * 查询司机银行列表，返回开户名和对应的银行账号列表。
     * <p>
     * 迁移说明：由 tms-j6-driver 迁入，返回值包装方式与提示语保持不变。
     * </p>
     *
     * @param id 司机id
     * @return 司机银行列表
     */
    JsonVO<List<DriverBankVO>> listByDriverId(String id);
}
