package com.zeroone.star.affairs.team.service;

import com.zeroone.star.affairs.team.entity.Fleet;
import com.zeroone.star.affairs.team.entity.FleetItem;
import com.zeroone.star.affairs.team.mapper.FleetMapper;
import com.zeroone.star.affairs.team.mapper.TeamVehicleBindMapper;
import com.zeroone.star.affairs.team.service.impl.TeamVehicleBindServiceImpl;
import com.zeroone.star.affairs.vehicle.entity.TVehicle;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.j6.team.bind.vehicle.TeamVehicleDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 车队车辆绑定业务测试，校验规则与原 team 服务实现一致。
 */
@ExtendWith(MockitoExtension.class)
class TeamVehicleBindServiceTest {

    @Mock
    private FleetMapper fleetMapper;

    @Mock
    private TeamVehicleBindMapper teamVehicleBindMapper;

    @Mock
    private UserHolder userHolder;

    private TeamVehicleBindServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TeamVehicleBindServiceImpl();
        ReflectionTestUtils.setField(service, "fleetMapper", fleetMapper);
        ReflectionTestUtils.setField(service, "teamVehicleBindMapper", teamVehicleBindMapper);
        ReflectionTestUtils.setField(service, "userHolder", userHolder);
    }

    private TeamVehicleDTO dto(List<Long> vehicleIds) {
        return new TeamVehicleDTO(1001L, vehicleIds);
    }

    private Fleet fleet() {
        Fleet fleet = new Fleet();
        fleet.setFleetId(1001L);
        fleet.setEnterpriseId(88L);
        fleet.setDeletedFlag(false);
        return fleet;
    }

    private TVehicle vehicle(Long vehicleId) {
        TVehicle vehicle = new TVehicle();
        vehicle.setVehicleId(vehicleId);
        vehicle.setEnterpriseId(88L);
        return vehicle;
    }

    @Test
    void addShouldRejectWhenFleetNotExist() {
        when(fleetMapper.selectById(1001L)).thenReturn(null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.addTeamVehicles(dto(List.of(1L))));
        assertEquals("车队不存在", ex.getMessage());
        verify(teamVehicleBindMapper, never()).insert(any(FleetItem.class));
    }

    @Test
    void addShouldRejectWhenVehicleNotInSameEnterprise() {
        when(fleetMapper.selectById(1001L)).thenReturn(fleet());
        // 传入 2 辆车，只查到 1 辆有效车辆
        when(teamVehicleBindMapper.selectVehiclesByIds(anyList(), anyLong()))
                .thenReturn(List.of(vehicle(1L)));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.addTeamVehicles(dto(List.of(1L, 2L))));
        assertEquals("部分车辆不存在或不属于当前车队企业", ex.getMessage());
        verify(teamVehicleBindMapper, never()).insert(any(FleetItem.class));
    }

    @Test
    void addShouldSkipBoundVehiclesAndInsertNewOnes() {
        when(fleetMapper.selectById(1001L)).thenReturn(fleet());
        when(teamVehicleBindMapper.selectVehiclesByIds(anyList(), anyLong()))
                .thenReturn(List.of(vehicle(1L), vehicle(2L)));
        FleetItem bound = new FleetItem();
        bound.setFleetId(1001L);
        bound.setItemId(1L);
        bound.setItemType(2);
        when(teamVehicleBindMapper.selectList(any())).thenReturn(List.of(bound));
        when(userHolder.getCurrentUser())
                .thenReturn(UserDTO.builder().id("7").username("tester").build());
        when(teamVehicleBindMapper.insert(any(FleetItem.class))).thenReturn(1);

        int added = service.addTeamVehicles(dto(List.of(1L, 2L)));

        assertEquals(1, added);
        ArgumentCaptor<FleetItem> captor = ArgumentCaptor.forClass(FleetItem.class);
        verify(teamVehicleBindMapper, times(1)).insert(captor.capture());
        FleetItem saved = captor.getValue();
        assertEquals(2L, saved.getItemId());
        assertEquals(2, saved.getItemType());
        assertEquals(7L, saved.getCreateUserId());
        assertEquals("tester", saved.getCreateUserName());
    }

    @Test
    void addShouldRejectWhenNoLoginUser() {
        when(fleetMapper.selectById(1001L)).thenReturn(fleet());
        when(teamVehicleBindMapper.selectVehiclesByIds(anyList(), anyLong()))
                .thenReturn(List.of(vehicle(1L)));
        when(teamVehicleBindMapper.selectList(any())).thenReturn(List.of());
        when(userHolder.getCurrentUser()).thenReturn(null);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.addTeamVehicles(dto(List.of(1L))));
        assertEquals("未获取到当前登录用户", ex.getMessage());
    }

    @Test
    void removeShouldDeleteOnlyVehicleRelations() {
        when(fleetMapper.selectById(1001L)).thenReturn(fleet());
        when(teamVehicleBindMapper.delete(any())).thenReturn(2);

        int removed = service.removeTeamVehicles(dto(List.of(1L, 2L, 2L)));

        assertEquals(2, removed);
        verify(teamVehicleBindMapper, times(1)).delete(any());
    }
}
