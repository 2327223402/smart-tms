package com.zeroone.star.affairs.team.service;

import com.zeroone.star.affairs.team.entity.Fleet;
import com.zeroone.star.affairs.team.entity.FleetItem;
import com.zeroone.star.affairs.team.mapper.FleetMapper;
import com.zeroone.star.affairs.team.mapper.TeamDriverMapper;
import com.zeroone.star.affairs.team.service.impl.AddDriverToTeamImpl;
import com.zeroone.star.affairs.team.service.impl.RemoveDriverFromTeamImpl;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.j6.team.AddTeamDriverDTO;
import com.zeroone.star.project.dto.j6.team.RemoveTeamDriverDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
 * 车队司机关联业务规则测试，校验规则对齐原 team 服务实现。
 */
@ExtendWith(MockitoExtension.class)
class TeamDriverBindServiceTest {

    @Mock
    private TeamDriverMapper teamDriverMapper;

    @Mock
    private FleetMapper fleetMapper;

    @Mock
    private UserHolder userHolder;

    private AddDriverToTeamImpl addService;
    private RemoveDriverFromTeamImpl removeService;

    @BeforeEach
    void setUp() {
        addService = new AddDriverToTeamImpl(teamDriverMapper, fleetMapper, userHolder);
        removeService = new RemoveDriverFromTeamImpl(teamDriverMapper);
    }

    private AddTeamDriverDTO buildDTO(List<Long> driverIdList) {
        AddTeamDriverDTO dto = new AddTeamDriverDTO();
        dto.setFleetId(1001L);
        dto.setDriverIdList(driverIdList);
        return dto;
    }

    private RemoveTeamDriverDTO buildRemoveDTO(Long fleetItemId) {
        RemoveTeamDriverDTO dto = new RemoveTeamDriverDTO();
        dto.setFleetItemId(fleetItemId);
        return dto;
    }

    private Fleet fleet(boolean deleted) {
        Fleet fleet = new Fleet();
        fleet.setFleetId(1001L);
        fleet.setDeletedFlag(deleted);
        return fleet;
    }

    @Test
    void addDriverShouldRejectWhenFleetNotExist() {
        when(fleetMapper.selectById(1001L)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> addService.addDriverToTeam(buildDTO(List.of(2001L))));
        assertEquals("车队不存在或已被删除", ex.getMessage());
        verify(teamDriverMapper, never()).insert(any(FleetItem.class));
    }

    @Test
    void addDriverShouldRejectWhenFleetDeleted() {
        when(fleetMapper.selectById(1001L)).thenReturn(fleet(true));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> addService.addDriverToTeam(buildDTO(List.of(2001L))));
        assertEquals("车队不存在或已被删除", ex.getMessage());
        verify(teamDriverMapper, never()).insert(any(FleetItem.class));
    }

    @Test
    void addDriverShouldRejectWhenAnyDriverInvalid() {
        when(fleetMapper.selectById(1001L)).thenReturn(fleet(false));
        // 传入 2 个司机，只查到 1 个有效司机
        when(teamDriverMapper.countValidDrivers(anyList())).thenReturn(1L);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> addService.addDriverToTeam(buildDTO(List.of(2001L, 2002L))));
        assertEquals("存在无效司机，请刷新后重试", ex.getMessage());
        verify(teamDriverMapper, never()).insert(any(FleetItem.class));
    }

    @Test
    void addDriverShouldIgnoreAllAssociatedDrivers() {
        when(fleetMapper.selectById(1001L)).thenReturn(fleet(false));
        when(teamDriverMapper.countValidDrivers(anyList())).thenReturn(2L);
        when(teamDriverMapper.selectDriverIdsByFleet(1001L)).thenReturn(List.of(2001L, 2002L));

        addService.addDriverToTeam(buildDTO(List.of(2001L, 2002L)));
        verify(teamDriverMapper, never()).insert(any(FleetItem.class));
    }

    @Test
    void addDriverShouldInsertOnlyNewDrivers() {
        when(fleetMapper.selectById(1001L)).thenReturn(fleet(false));
        when(teamDriverMapper.countValidDrivers(anyList())).thenReturn(2L);
        when(teamDriverMapper.selectDriverIdsByFleet(1001L)).thenReturn(List.of(2001L));
        UserDTO user = UserDTO.builder().id("9").username("admin").build();
        when(userHolder.getCurrentUser()).thenReturn(user);

        addService.addDriverToTeam(buildDTO(List.of(2001L, 2002L)));

        ArgumentCaptor<FleetItem> captor = ArgumentCaptor.forClass(FleetItem.class);
        verify(teamDriverMapper, times(1)).insert(captor.capture());
        FleetItem saved = captor.getValue();
        assertEquals(1001L, saved.getFleetId());
        assertEquals(2002L, saved.getItemId());
        assertEquals(1, saved.getItemType());
        assertEquals(9L, saved.getCreateUserId());
        assertEquals("admin", saved.getCreateUserName());
    }

    @Test
    void removeDriverShouldRejectWhenItemNotExist() {
        when(teamDriverMapper.selectById(3001L)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> removeService.removeDriverFromTeam(buildRemoveDTO(3001L)));
        assertEquals("车队司机关联记录不存在", ex.getMessage());
        verify(teamDriverMapper, never()).deleteById(anyLong());
    }

    @Test
    void removeDriverShouldRejectWhenItemTypeIsVehicle() {
        FleetItem item = new FleetItem();
        item.setFleetItemId(3001L);
        item.setItemType(2);
        when(teamDriverMapper.selectById(3001L)).thenReturn(item);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> removeService.removeDriverFromTeam(buildRemoveDTO(3001L)));
        assertEquals("关联记录类型不是司机，无法移除", ex.getMessage());
        verify(teamDriverMapper, never()).deleteById(anyLong());
    }

    @Test
    void removeDriverShouldDeleteByFleetItemId() {
        FleetItem item = new FleetItem();
        item.setFleetItemId(3001L);
        item.setFleetId(1001L);
        item.setItemId(2001L);
        item.setItemType(1);
        when(teamDriverMapper.selectById(3001L)).thenReturn(item);

        removeService.removeDriverFromTeam(buildRemoveDTO(3001L));
        verify(teamDriverMapper, times(1)).deleteById(3001L);
    }
}
