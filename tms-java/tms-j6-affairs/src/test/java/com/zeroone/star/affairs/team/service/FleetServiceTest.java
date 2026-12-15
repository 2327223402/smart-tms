package com.zeroone.star.affairs.team.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroone.star.affairs.team.entity.Fleet;
import com.zeroone.star.affairs.team.mapper.FleetMapper;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.team.FleetAssignManagerDTO;
import com.zeroone.star.project.query.j6.team.FleetPageQuery;
import com.zeroone.star.project.vo.j6.team.FleetDetailVO;
import com.zeroone.star.project.vo.j6.team.FleetListVO;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 车队查询与负责人分配业务测试，校验规则与原 team 服务实现一致。
 */
@ExtendWith(MockitoExtension.class)
class FleetServiceTest {

    @Mock
    private FleetMapper fleetMapper;

    private FleetQueryService queryService;
    private FleetCommandService commandService;

    @BeforeAll
    static void initTableInfo() {
        // 提前初始化实体元数据，保证 LambdaQueryWrapper#select 在纯单元测试中可用。
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), Fleet.class);
    }

    @BeforeEach
    void setUp() {
        queryService = new FleetQueryService(fleetMapper);
        commandService = new FleetCommandService(fleetMapper);
    }

    private Fleet fleet() {
        Fleet fleet = new Fleet();
        fleet.setFleetId(2L);
        fleet.setFleetName("智运一号车队");
        fleet.setCaptainName("张三");
        fleet.setCaptainPhone("13800138000");
        fleet.setCaptainIdCard("110101199001011234");
        fleet.setProvinceName("河南省");
        fleet.setCityName("郑州市");
        fleet.setAuditStatus(2);
        fleet.setCreateUserName("admin");
        fleet.setManagerId(9L);
        return fleet;
    }

    @Test
    void findPageShouldMaskSensitiveFields() {
        when(fleetMapper.selectPage(any(), any())).thenAnswer(invocation -> {
            Page<Fleet> page = invocation.getArgument(0);
            page.setRecords(List.of(fleet()));
            page.setTotal(1);
            return page;
        });

        FleetPageQuery query = new FleetPageQuery();
        query.setPageIndex(1);
        query.setPageSize(15);

        PageDTO<FleetListVO> result = queryService.findPage(query, 88L);

        assertEquals(1, result.getRows().size());
        FleetListVO row = result.getRows().get(0);
        assertEquals("138****8000", row.getCaptainPhone());
        assertEquals("110***********1234", row.getCaptainIdCard());
        assertEquals("智运一号车队", row.getFleetName());
    }

    @Test
    void findPageShouldRejectInvalidDateRange() {
        FleetPageQuery query = new FleetPageQuery();
        query.setPageIndex(1);
        query.setPageSize(15);
        query.setCreateStartDate(LocalDate.of(2026, 11, 20));
        query.setCreateEndDate(LocalDate.of(2026, 11, 10));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> queryService.findPage(query, 88L));
        assertEquals("开始日期不能晚于结束日期", ex.getMessage());
    }

    @Test
    void findDetailShouldReturnNullWhenNotFound() {
        when(fleetMapper.selectOne(any())).thenReturn(null);

        assertNull(queryService.findDetail(2L, 88L));
    }

    @Test
    void findDetailShouldFillManagerNameWhenAssigned() {
        when(fleetMapper.selectOne(any())).thenReturn(fleet());
        when(fleetMapper.findManagerName(9L, 88L)).thenReturn("李四");

        FleetDetailVO detail = queryService.findDetail(2L, 88L);

        assertEquals("李四", detail.getManagerName());
        assertEquals("138****8000", detail.getCaptainPhone());
    }

    @Test
    void assignManagerShouldRejectUnavailableManager() {
        FleetAssignManagerDTO dto = new FleetAssignManagerDTO();
        dto.setFleetIds(List.of(1L, 2L));
        dto.setManagerId(9L);
        when(fleetMapper.lockAvailableManager(9L, 88L)).thenReturn(null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> commandService.assignManager(dto, 88L, 7L, "admin"));
        assertEquals("负责人不存在或不可用", ex.getMessage());
        verify(fleetMapper, times(0)).update(any(), any());
    }

    @Test
    void assignManagerShouldRejectPartialFleets() {
        FleetAssignManagerDTO dto = new FleetAssignManagerDTO();
        dto.setFleetIds(List.of(1L, 2L));
        dto.setManagerId(9L);
        when(fleetMapper.lockAvailableManager(9L, 88L)).thenReturn(9L);
        when(fleetMapper.lockAvailableFleetIds(any(), anyLong())).thenReturn(List.of(1L));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> commandService.assignManager(dto, 88L, 7L, "admin"));
        assertEquals("部分车队不存在、已删除或不属于当前企业", ex.getMessage());
    }

    @Test
    void assignManagerShouldUpdateAllSelectedFleets() {
        FleetAssignManagerDTO dto = new FleetAssignManagerDTO();
        dto.setFleetIds(List.of(2L, 1L, 2L));
        dto.setManagerId(9L);
        when(fleetMapper.lockAvailableManager(9L, 88L)).thenReturn(9L);
        when(fleetMapper.lockAvailableFleetIds(any(), anyLong())).thenReturn(List.of(1L, 2L));

        boolean success = commandService.assignManager(dto, 88L, 7L, "admin");

        assertEquals(true, success);
        verify(fleetMapper, times(1)).update(any(), any());
    }
}
