package com.zeroone.star.affairs.driver.service;

import com.zeroone.star.affairs.driver.entity.DriverBank;
import com.zeroone.star.affairs.driver.mapper.DriverBankMapper;
import com.zeroone.star.affairs.driver.service.impl.DriverBankServiceImpl;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * <p>
 * 司机银行账号新增测试：t_driver_bank 的四个创建人审计列均为 NOT NULL 且无默认值，
 * 保存前必须由服务层补齐，否则插入时抛 "Field 'create_user_id' doesn't have a default value"。
 * </p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class DriverBankServiceImplSaveTest {

    @Mock
    private DriverBankMapper driverBankMapper;

    @Mock
    private UserHolder userHolder;

    private DriverBankServiceImpl driverBankService;

    @BeforeEach
    void setUp() {
        driverBankService = new DriverBankServiceImpl();
        // ServiceImpl 的 baseMapper 是父类泛型字段，Mockito 无法按类型注入，显式赋值
        ReflectionTestUtils.setField(driverBankService, "baseMapper", driverBankMapper);
        ReflectionTestUtils.setField(driverBankService, "userHolder", userHolder);
    }

    private DriverBank newBank() {
        DriverBank bank = new DriverBank();
        bank.setBankId(1L);
        bank.setDriverId(1L);
        return bank;
    }

    @Test
    @DisplayName("保存时按当前登录用户补齐四个创建人审计列")
    void saveShouldFillCreateUserColumnsWithCurrentUser() {
        UserDTO user = UserDTO.builder()
                .id("1001")
                .username("张三")
                .userType(1)
                .userTypeDesc("员工")
                .build();
        when(userHolder.getCurrentUser()).thenReturn(user);
        when(driverBankMapper.insert(any(DriverBank.class))).thenReturn(1);

        DriverBank bank = newBank();

        assertTrue(driverBankService.save(bank));
        assertEquals(1001L, bank.getCreateUserId().longValue());
        assertEquals("张三", bank.getCreateUserName());
        assertEquals(1, bank.getCreateUserType().intValue());
        assertEquals("员工", bank.getCreateUserTypeDesc());
        assertNotNull(bank.getCreateTime());
        assertNotNull(bank.getUpdateTime());
    }

    @Test
    @DisplayName("无登录用户时使用系统默认值，保证 NOT NULL 审计列有值")
    void saveShouldFallbackWhenUserAbsent() {
        when(userHolder.getCurrentUser()).thenReturn(null);
        when(driverBankMapper.insert(any(DriverBank.class))).thenReturn(1);

        DriverBank bank = newBank();

        assertTrue(driverBankService.save(bank));
        assertEquals(0L, bank.getCreateUserId().longValue());
        assertEquals("系统", bank.getCreateUserName());
        assertEquals(1, bank.getCreateUserType().intValue());
        assertEquals("系统用户", bank.getCreateUserTypeDesc());
    }

    @Test
    @DisplayName("用户信息缺少类型描述时使用默认描述")
    void saveShouldFallbackWhenUserTypeDescMissing() {
        UserDTO user = UserDTO.builder()
                .id("2002")
                .username(" ")
                .build();
        when(userHolder.getCurrentUser()).thenReturn(user);
        when(driverBankMapper.insert(any(DriverBank.class))).thenReturn(1);

        DriverBank bank = newBank();

        assertTrue(driverBankService.save(bank));
        assertEquals(2002L, bank.getCreateUserId().longValue());
        assertEquals("系统", bank.getCreateUserName());
        assertEquals(1, bank.getCreateUserType().intValue());
        assertEquals("系统用户", bank.getCreateUserTypeDesc());
    }
}
