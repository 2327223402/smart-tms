package com.zeroone.star.affairs.driver.service.impl;

import cn.hutool.core.convert.Convert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroone.star.affairs.driver.convert.DriverBankConvertMapper;
import com.zeroone.star.affairs.driver.entity.DriverBank;
import com.zeroone.star.affairs.driver.mapper.DriverBankMapper;
import com.zeroone.star.affairs.driver.service.IDriverBankService;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.driver.DriverBankVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 司机的银行信息 服务实现类
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-driver 迁入，查询条件、返回结果与提示语保持一致。
 * </p>
 *
 * @author 穗韬
 * @since 2026-11-19
 */
@Service
public class DriverBankServiceImpl extends ServiceImpl<DriverBankMapper, DriverBank> implements IDriverBankService {

    /**
     * 无法获取当前用户时使用的创建人名称
     */
    private static final String DEFAULT_USER_NAME = "系统";
    /**
     * 无法获取当前用户时使用的创建人类型
     */
    private static final int DEFAULT_USER_TYPE = 1;
    /**
     * 无法获取当前用户时使用的创建人类型描述
     */
    private static final String DEFAULT_USER_TYPE_DESC = "系统用户";

    @Resource
    private DriverBankConvertMapper driverBankConvertMapper;

    @Resource
    private UserHolder userHolder;

    /**
     * 查询司机银行列表，返回开户名和对应的银行账号列表
     *
     * @param id 司机id
     * @return 司机银行列表的JsonVO
     */
    @Override
    public JsonVO<List<DriverBankVO>> listByDriverId(String id) {
        // 只查开户名与银行账号两列
        LambdaQueryWrapper<DriverBank> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DriverBank::getDriverId, id)
                .select(DriverBank::getAccountName, DriverBank::getBankAccount);
        List<DriverBank> list = this.list(wrapper);
        // DO -> VO
        List<DriverBankVO> voList = driverBankConvertMapper.driverBankToDriverBankVOList(list);
        // 有银行卡就返回数据，没有则返回提示
        if (!list.isEmpty()) {
            return JsonVO.success(voList);
        }
        return JsonVO.fail("司机银行列表为空！");
    }

    /**
     * 新增司机银行账号前补齐审计列。
     * <p>
     * t_driver_bank 的 create_user_id、create_user_name、create_user_type、create_user_type_desc
     * 均为 NOT NULL 且无数据库默认值，而 DriverBank 实体未配置 MyBatis-Plus 自动填充，
     * 因此按项目既有约定（TrailerServiceImpl#fillCreateUser、VehicleManageServiceImpl#fillCreateUser）
     * 在落库前手动填充，避免插入时抛 "Field 'create_user_id' doesn't have a default value"。
     * </p>
     *
     * @param entity 司机银行信息
     * @return 是否保存成功
     */
    @Override
    public boolean save(DriverBank entity) {
        if (entity != null) {
            fillCreateUser(entity);
        }
        return super.save(entity);
    }

    /**
     * 填充创建人与时间审计字段。
     *
     * @param bank 司机银行信息
     */
    private void fillCreateUser(DriverBank bank) {
        UserDTO user = userHolder.getCurrentUser();
        LocalDateTime now = LocalDateTime.now();
        bank.setCreateUserId(Convert.toLong(user == null ? null : user.getId(), 0L));
        bank.setCreateUserName(user == null || !StringUtils.hasText(user.getUsername())
                ? DEFAULT_USER_NAME : user.getUsername());
        bank.setCreateUserType(user == null || user.getUserType() == null
                ? DEFAULT_USER_TYPE : user.getUserType());
        bank.setCreateUserTypeDesc(user == null || !StringUtils.hasText(user.getUserTypeDesc())
                ? DEFAULT_USER_TYPE_DESC : user.getUserTypeDesc());
        bank.setCreateTime(now);
        bank.setUpdateTime(now);
    }
}
