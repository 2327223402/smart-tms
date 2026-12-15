package com.zeroone.star.affairs.team.service;

import com.zeroone.star.affairs.team.convert.FleetConvertMapper;
import com.zeroone.star.affairs.team.entity.Fleet;
import com.zeroone.star.affairs.team.exception.FleetBizException;
import com.zeroone.star.affairs.team.mapper.FleetBankMapper;
import com.zeroone.star.affairs.team.mapper.FleetMapper;
import com.zeroone.star.affairs.team.service.impl.FleetServiceImpl;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.j6.team.FleetAddDTO;
import com.zeroone.star.project.dto.j6.team.FleetAuditDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * <p>
 * 车队新增与批量审核的业务规则测试，覆盖迁入实现中的查重、审核状态与备注校验。
 * </p>
 *
 * @author 椰鱼粥
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class FleetManageServiceTest {

    @Mock
    private FleetMapper fleetMapper;

    @Mock
    private FleetBankMapper fleetBankMapper;

    @Mock
    private FleetConvertMapper fleetConvertMapper;

    @Mock
    private UserHolder userHolder;

    private FleetServiceImpl fleetService;

    @BeforeEach
    void setUp() {
        fleetService = new FleetServiceImpl();
        // baseMapper 是 ServiceImpl 的泛型父类字段，Mockito 无法按类型注入，显式赋值
        ReflectionTestUtils.setField(fleetService, "baseMapper", fleetMapper);
        ReflectionTestUtils.setField(fleetService, "fleetBankMapper", fleetBankMapper);
        ReflectionTestUtils.setField(fleetService, "fleetConvertMapper", fleetConvertMapper);
        ReflectionTestUtils.setField(fleetService, "userHolder", userHolder);

        UserDTO user = UserDTO.builder()
                .id("1001")
                .username("admin")
                .enterpriseId(100L)
                .build();
        // 部分用例在取用户之前就抛异常，这里放宽为 lenient
        lenient().when(userHolder.getCurrentUser()).thenReturn(user);
    }

    @Test
    void addFleetShouldRejectDuplicatedName() {
        when(fleetMapper.countByFleetName(100L, "华东车队", null)).thenReturn(1L);

        FleetAddDTO dto = new FleetAddDTO();
        dto.setFleetName("华东车队");
        dto.setShorthandCode("HD");

        FleetBizException ex = assertThrows(FleetBizException.class,
                () -> fleetService.addFleet(dto));
        assertEquals("车队名称已存在", ex.getMessage());
    }

    @Test
    void addFleetShouldRejectDuplicatedShorthandCode() {
        when(fleetMapper.countByFleetName(100L, "华东车队", null)).thenReturn(0L);
        when(fleetMapper.countByShorthandCode(100L, "HD", null)).thenReturn(1L);

        FleetAddDTO dto = new FleetAddDTO();
        dto.setFleetName("华东车队");
        dto.setShorthandCode("HD");

        FleetBizException ex = assertThrows(FleetBizException.class,
                () -> fleetService.addFleet(dto));
        assertEquals("速记码已存在", ex.getMessage());
    }

    @Test
    void addFleetShouldInsertWithPendingStatus() {
        when(fleetMapper.countByFleetName(anyLong(), anyString(), any())).thenReturn(0L);
        when(fleetMapper.countByShorthandCode(anyLong(), anyString(), any())).thenReturn(0L);
        when(fleetConvertMapper.fleetAddDtoToFleet(any(FleetAddDTO.class)))
                .thenReturn(new Fleet());
        when(fleetMapper.insert(any(Fleet.class))).thenReturn(1);

        FleetAddDTO dto = new FleetAddDTO();
        dto.setFleetName("华东车队");
        dto.setShorthandCode("HD");

        assertDoesNotThrow(() -> fleetService.addFleet(dto));
        verify(fleetMapper).insert(any(Fleet.class));
    }

    @Test
    void auditShouldRejectIllegalStatus() {
        FleetAuditDTO dto = new FleetAuditDTO();
        dto.setFleetIdList(List.of(1L));
        dto.setAuditStatus(1);

        FleetBizException ex = assertThrows(FleetBizException.class,
                () -> fleetService.modifyFleetAuditStatus(dto));
        assertEquals("审核状态只能为2(通过)或3(驳回)", ex.getMessage());
    }

    @Test
    void auditShouldRequireRemarkWhenRejected() {
        FleetAuditDTO dto = new FleetAuditDTO();
        dto.setFleetIdList(List.of(1L));
        dto.setAuditStatus(3);
        dto.setAuditRemark("  ");

        FleetBizException ex = assertThrows(FleetBizException.class,
                () -> fleetService.modifyFleetAuditStatus(dto));
        assertEquals("审核驳回时必须填写审核备注", ex.getMessage());
    }

    @Test
    void auditShouldRejectDuplicatedIds() {
        FleetAuditDTO dto = new FleetAuditDTO();
        dto.setFleetIdList(List.of(1L, 1L));
        dto.setAuditStatus(2);

        FleetBizException ex = assertThrows(FleetBizException.class,
                () -> fleetService.modifyFleetAuditStatus(dto));
        assertEquals("审核列表中不能出现重复车队", ex.getMessage());
    }

    @Test
    void auditShouldIgnoreEmptyIds() {
        FleetAuditDTO dto = new FleetAuditDTO();
        dto.setFleetIdList(List.of());
        dto.setAuditStatus(2);

        assertDoesNotThrow(() -> fleetService.modifyFleetAuditStatus(dto));
        verify(fleetMapper, never()).auditPendingFleets(
                any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void auditShouldRejectWhenAffectedRowsMismatch() {
        when(fleetMapper.auditPendingFleets(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(1);

        FleetAuditDTO dto = new FleetAuditDTO();
        dto.setFleetIdList(List.of(1L, 2L));
        dto.setAuditStatus(2);

        FleetBizException ex = assertThrows(FleetBizException.class,
                () -> fleetService.modifyFleetAuditStatus(dto));
        assertEquals("部分车队不存在、已删除或已经审核，请刷新后重新操作", ex.getMessage());
    }
}
