package com.zeroone.star.affairs.driver.service;

import com.zeroone.star.affairs.driver.entity.Driver;
import com.zeroone.star.affairs.driver.entity.DriverVehicle;
import com.zeroone.star.affairs.driver.mapper.DriverMapper;
import com.zeroone.star.affairs.driver.mapper.DriverVehicleMapper;
import com.zeroone.star.affairs.driver.service.impl.DriverModifyServiceImpl;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.driver.modify.DriverAddDTO;
import com.zeroone.star.project.dto.driver.modify.DriverBatchDeleteDTO;
import com.zeroone.star.project.dto.driver.modify.DriverBusinessModeDTO;
import com.zeroone.star.project.dto.driver.modify.DriverManagerDTO;
import com.zeroone.star.project.dto.driver.modify.DriverStatusDTO;
import com.zeroone.star.project.dto.driver.modify.DriverUpdateDTO;
import com.zeroone.star.project.vo.driver.modify.DriverBatchResultVO;
import com.zeroone.star.project.vo.driver.modify.DriverModifyVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 司机修改业务规则测试。
 */
@ExtendWith(MockitoExtension.class)
class DriverModifyServiceImplTest {

    @Mock
    private DriverMapper driverMapper;

    @Mock
    private DriverVehicleMapper driverVehicleMapper;

    @Mock
    private UserHolder userHolder;

    private DriverModifyServiceImpl service;

    @BeforeEach
    void setUp() {
        UserDTO user = UserDTO.builder()
                .id("1")
                .username("admin")
                .enterpriseId(1L)
                .userType(1)
                .userTypeDesc("员工")
                .build();
        lenient().when(userHolder.getCurrentUser()).thenReturn(user);
        service = new DriverModifyServiceImpl(driverMapper, driverVehicleMapper, userHolder);
    }

    @Test
    void addDriverCreatesDriverAndVehicle() {
        when(driverMapper.selectCount(any())).thenReturn(0L);
        when(driverMapper.insert(any(Driver.class))).thenReturn(1);
        when(driverVehicleMapper.insert(any(DriverVehicle.class))).thenReturn(1);

        DriverAddDTO dto = new DriverAddDTO();
        dto.setDriverName("张三");
        dto.setTelephone("13800138000");
        dto.setBusinessMode(1);
        dto.setGender(1);
        dto.setVehicleIdList(List.of(30001L));

        DriverModifyVO result = service.addDriver(dto);

        assertNotNull(result.getDriverId());
        assertEquals("张三", result.getDriverName());
        assertEquals("新增成功", result.getMessage());

        ArgumentCaptor<Driver> driverCaptor = ArgumentCaptor.forClass(Driver.class);
        verify(driverMapper).insert(driverCaptor.capture());
        Driver saved = driverCaptor.getValue();
        assertEquals(1L, saved.getEnterpriseId());
        assertEquals(1L, saved.getCreateUserId());
        assertEquals(Integer.valueOf(1), saved.getAuditStatus());
        assertEquals(Boolean.FALSE, saved.getDeletedFlag());
        assertEquals(Boolean.TRUE, saved.getGender());
        verify(driverVehicleMapper).insert(any(DriverVehicle.class));
    }

    @Test
    void addDriverRejectsDuplicateTelephone() {
        when(driverMapper.selectCount(any())).thenReturn(1L);

        DriverAddDTO dto = new DriverAddDTO();
        dto.setDriverName("张三");
        dto.setTelephone("13800138000");
        dto.setBusinessMode(1);

        assertThrows(IllegalStateException.class, () -> service.addDriver(dto));
        verify(driverMapper, never()).insert(any(Driver.class));
    }

    @Test
    void updateDriverRejectsMissingDriver() {
        when(driverMapper.selectById(99L)).thenReturn(null);

        DriverUpdateDTO dto = new DriverUpdateDTO();
        dto.setDriverId(99L);
        dto.setDriverName("李四");
        dto.setTelephone("13900139000");
        dto.setBusinessMode(1);

        assertThrows(IllegalStateException.class, () -> service.updateDriver(dto));
    }

    @Test
    void updateDriverResetsAuditStatusAndReplacesVehicles() {
        Driver existing = driver(1L);
        existing.setAuditStatus(2);
        existing.setTelephone("13800138000");
        when(driverMapper.selectById(1L)).thenReturn(existing);
        when(driverMapper.selectCount(any())).thenReturn(0L);
        when(driverMapper.updateById(any(Driver.class))).thenReturn(1);
        when(driverVehicleMapper.delete(any())).thenReturn(1);
        when(driverVehicleMapper.insert(any(DriverVehicle.class))).thenReturn(1);

        DriverUpdateDTO dto = new DriverUpdateDTO();
        dto.setDriverId(1L);
        dto.setDriverName("李四");
        dto.setTelephone("13900139000");
        dto.setBusinessMode(2);
        dto.setVehicleIdList(List.of(30002L));

        DriverModifyVO result = service.updateDriver(dto);

        assertEquals("修改成功", result.getMessage());
        ArgumentCaptor<Driver> driverCaptor = ArgumentCaptor.forClass(Driver.class);
        verify(driverMapper).updateById(driverCaptor.capture());
        Driver updated = driverCaptor.getValue();
        assertEquals("李四", updated.getDriverName());
        assertEquals("13900139000", updated.getTelephone());
        assertEquals(Integer.valueOf(1), updated.getAuditStatus());
        verify(driverVehicleMapper).delete(any());
        verify(driverVehicleMapper).insert(any(DriverVehicle.class));
    }

    @Test
    void batchDeleteSkipsDriverInFleet() {
        when(driverMapper.selectBatchIds(any())).thenReturn(List.of(driver(1L), driver(2L)));
        when(driverMapper.selectDriverIdsInFleet(anyList())).thenReturn(List.of(2L));
        when(driverMapper.selectDriverIdsWithActiveWaybill(anyList())).thenReturn(Collections.emptyList());
        when(driverVehicleMapper.delete(any())).thenReturn(0);
        when(driverMapper.update(isNull(), any())).thenReturn(1);

        DriverBatchDeleteDTO dto = new DriverBatchDeleteDTO();
        dto.setDriverIdList(List.of(1L, 2L));

        DriverBatchResultVO result = service.batchDeleteDriver(dto);

        assertEquals(1, result.getSuccessCount());
        assertEquals(1, result.getFailCount());
        verify(driverMapper).update(isNull(), any());
    }

    @Test
    void managerUpdateCanClearManager() {
        when(driverMapper.selectBatchIds(any())).thenReturn(List.of(driver(1L), driver(2L)));
        when(driverMapper.update(isNull(), any())).thenReturn(2);

        DriverManagerDTO dto = new DriverManagerDTO();
        dto.setDriverIdList(List.of(1L, 2L));
        dto.setManagerId(null);

        DriverBatchResultVO result = service.batchUpdateDriverManager(dto);

        assertEquals(2, result.getSuccessCount());
        assertEquals(0, result.getFailCount());
        verify(driverMapper, never()).countEmployeeById(any());
        verify(driverMapper).update(isNull(), any());
    }

    @Test
    void businessModeUpdateReturnsSuccess() {
        when(driverMapper.selectById(1L)).thenReturn(driver(1L));
        when(driverMapper.updateById(any(Driver.class))).thenReturn(1);

        DriverBusinessModeDTO dto = new DriverBusinessModeDTO();
        dto.setDriverId(1L);
        dto.setBusinessMode(3);

        DriverBatchResultVO result = service.updateDriverBusinessMode(dto);

        assertEquals(1, result.getSuccessCount());
        assertEquals(0, result.getFailCount());
        assertEquals("经营方式修改成功", result.getMessage());
    }

    @Test
    void batchUpdateDriverStatusDisablesDrivers() {
        when(driverMapper.selectBatchIds(any())).thenReturn(List.of(driver(1L), driver(2L)));
        when(driverMapper.update(isNull(), any())).thenReturn(2);

        DriverStatusDTO dto = new DriverStatusDTO();
        dto.setDriverIdList(List.of(1L, 2L));
        dto.setStatus(2);

        DriverBatchResultVO result = service.batchUpdateDriverStatus(dto);

        assertEquals(2, result.getSuccessCount());
        assertEquals(0, result.getFailCount());
        assertEquals("禁用成功", result.getMessage());
        verify(driverMapper).update(isNull(), any());
    }

    @Test
    void batchUpdateDriverStatusRejectsInvalidStatus() {
        DriverStatusDTO dto = new DriverStatusDTO();
        dto.setDriverIdList(List.of(1L));
        dto.setStatus(3);

        assertThrows(IllegalStateException.class, () -> service.batchUpdateDriverStatus(dto));
        verify(driverMapper, never()).update(isNull(), any());
    }

    private Driver driver(Long driverId) {
        Driver driver = new Driver();
        driver.setDriverId(driverId);
        driver.setEnterpriseId(1L);
        driver.setDriverName("司机" + driverId);
        driver.setDeletedFlag(Boolean.FALSE);
        return driver;
    }
}
