package com.zeroone.star.affairs.vehicle.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroone.star.affairs.vehicle.convert.VehicleConvertMapperImpl;
import com.zeroone.star.affairs.vehicle.entity.TVehicle;
import com.zeroone.star.affairs.vehicle.mapper.TVehicleMapper;
import com.zeroone.star.affairs.vehicle.service.impl.VehicleQueryServiceImpl;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.vehicle.VehicleDTO;
import com.zeroone.star.project.dto.j6.vehicle.VehicleTypeDTO;
import com.zeroone.star.project.query.j6.vehicle.VehiclePageQuery;
import com.zeroone.star.project.vo.j6.vehicle.DriverVehicleVO;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * <p>
 * 车辆查询服务测试：锁定「详情/分页返回车辆类型对象与司机车辆关联」这一对外契约。
 * </p>
 * <p>
 * 背景：源实现 {@code tms-j6-vehicle} 的 {@code queryById}/{@code queryPage} 会回填
 * {@code vehicleTypeObject} 与 {@code driverVehicleList}（并给每条关联补车牌号），
 * 前端详情页与列表页依赖这两个字段。迁移后若只剩实体字段拷贝，接口虽然不报错，
 * 但响应内容会静默变窄，属于功能丢失，因此用测试固定住。
 * </p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class VehicleQueryServiceImplTest {

    private static final Long VEHICLE_ID = 1001L;

    private static final String VEHICLE_NUMBER = "豫C12345";

    private static final String VEHICLE_TYPE_CODE = "Q11";

    @Mock
    private TVehicleMapper vehicleMapper;

    private VehicleQueryServiceImpl vehicleQueryService;

    @BeforeEach
    void setUp() {
        // 分页条件构造依赖实体表信息缓存
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), TVehicle.class);

        vehicleQueryService = new VehicleQueryServiceImpl();
        ReflectionTestUtils.setField(vehicleQueryService, "baseMapper", vehicleMapper);
        ReflectionTestUtils.setField(vehicleQueryService, "vehicleConvertMapper", new VehicleConvertMapperImpl());
    }

    @Test
    void queryByIdShouldFillVehicleTypeObjectAndDriverList() {
        TVehicle vehicle = newVehicle();
        VehicleTypeDTO vehicleType = new VehicleTypeDTO();
        DriverVehicleVO driverVehicle = new DriverVehicleVO();
        driverVehicle.setDriverId(9L);
        driverVehicle.setDriverName("谢逊");

        when(vehicleMapper.selectById(VEHICLE_ID)).thenReturn(vehicle);
        when(vehicleMapper.getVehicleTypeByCode(VEHICLE_TYPE_CODE)).thenReturn(vehicleType);
        when(vehicleMapper.getDriverVehicleList(VEHICLE_ID)).thenReturn(List.of(driverVehicle));

        VehicleDTO result = vehicleQueryService.queryById(VEHICLE_ID);

        assertNotNull(result);
        assertEquals(VEHICLE_NUMBER, result.getVehicleNumber());
        assertSame(vehicleType, result.getVehicleTypeObject(), "详情必须回填车辆类型对象");
        assertEquals(1, result.getDriverVehicleList().size(), "详情必须回填司机车辆关联");
        assertEquals(VEHICLE_NUMBER, result.getDriverVehicleList().get(0).getVehicleNumber(),
                "司机车辆关联必须补上车牌号");
    }

    @Test
    void queryByIdShouldReturnNullWhenVehicleMissing() {
        when(vehicleMapper.selectById(VEHICLE_ID)).thenReturn(null);

        assertNull(vehicleQueryService.queryById(VEHICLE_ID));
        verify(vehicleMapper, never()).getDriverVehicleList(any());
    }

    @Test
    void queryPageShouldFillVehicleTypeObjectAndDriverListForEachRow() {
        Page<TVehicle> page = new Page<>(1, 10);
        page.setRecords(List.of(newVehicle()));
        page.setTotal(1);
        VehicleTypeDTO vehicleType = new VehicleTypeDTO();
        DriverVehicleVO driverVehicle = new DriverVehicleVO();
        driverVehicle.setDriverId(9L);

        when(vehicleMapper.selectPage(any(), any())).thenReturn(page);
        when(vehicleMapper.getVehicleTypeByCode(VEHICLE_TYPE_CODE)).thenReturn(vehicleType);
        when(vehicleMapper.getDriverVehicleList(VEHICLE_ID)).thenReturn(List.of(driverVehicle));

        PageDTO<VehicleDTO> result = vehicleQueryService.queryPage(newQuery());

        assertNotNull(result);
        assertEquals(1, result.getRows().size());
        VehicleDTO row = result.getRows().get(0);
        assertSame(vehicleType, row.getVehicleTypeObject(), "列表每行都必须回填车辆类型对象");
        assertEquals(1, row.getDriverVehicleList().size(), "列表每行都必须回填司机车辆关联");
        assertEquals(VEHICLE_NUMBER, row.getDriverVehicleList().get(0).getVehicleNumber(),
                "列表行的司机车辆关联必须补上车牌号");
    }

    private TVehicle newVehicle() {
        TVehicle vehicle = new TVehicle();
        vehicle.setVehicleId(VEHICLE_ID);
        vehicle.setVehicleNumber(VEHICLE_NUMBER);
        vehicle.setVehicleType(VEHICLE_TYPE_CODE);
        return vehicle;
    }

    private VehiclePageQuery newQuery() {
        VehiclePageQuery query = new VehiclePageQuery();
        query.setPageIndex(1);
        query.setPageSize(10);
        query.setEnterpriseIdList(List.of());
        query.setVehicleType("");
        query.setVehicleKeyWords("");
        return query;
    }
}
