package com.zeroone.star.affairs.trailer.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.zeroone.star.affairs.trailer.convert.TrailerConvertMapperImpl;
import com.zeroone.star.affairs.trailer.entity.Bracket;
import com.zeroone.star.affairs.trailer.mapper.BracketMapper;
import com.zeroone.star.affairs.trailer.service.impl.TrailerServiceImpl;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.j6.trailer.TrailerAddDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerAssignDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerAuditDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerBusinessModeDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerIdsDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerModifyDTO;
import com.zeroone.star.project.vo.j6.trailer.TrailerVO;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * <p>
 * 挂车批量操作服务测试：覆盖迁入实现的参数校验与更新条件。
 * </p>
 * <p>
 * 说明：{@code batchAudit}/{@code batchAssign}/{@code batchDelete} 在失败回滚路径上会
 * 调用 {@code TransactionAspectSupport}，必须在真实事务中执行；成功路径依赖
 * MyBatis-Plus 的 Lambda 列缓存，需启动容器。因此这里只覆盖进入更新之前的参数校验分支。
 * </p>
 * <p>
 * 新增/修改/经营方式三个方法不涉及事务回滚标记，按普通单元测试覆盖字段映射与默认值。
 * </p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class TrailerServiceImplTest {

    @Mock
    private BracketMapper bracketMapper;

    @Mock
    private UserHolder userHolder;

    private TrailerServiceImpl trailerService;

    @BeforeEach
    void setUp() {
        // LambdaUpdateWrapper 的列名解析依赖实体表信息缓存
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), Bracket.class);

        trailerService = new TrailerServiceImpl();
        // ServiceImpl 的 baseMapper 是父类泛型字段，Mockito 无法按类型注入，显式赋值
        ReflectionTestUtils.setField(trailerService, "baseMapper", bracketMapper);
        ReflectionTestUtils.setField(trailerService, "userHolder", userHolder);
        ReflectionTestUtils.setField(trailerService, "trailerConvertMapper", new TrailerConvertMapperImpl());
    }

    @Test
    void batchAuditShouldRejectEmptyIds() {
        TrailerAuditDTO dto = new TrailerAuditDTO();
        dto.setTrailerIds(List.of());
        dto.setTrailerAuditStatus(2);

        var result = trailerService.batchAudit(dto);

        assertFalse(result.isSuccess());
        assertEquals("挂车ID列表不能为空", result.getMessage());
        verify(bracketMapper, never()).update(any(), any());
    }

    @Test
    void batchAuditShouldRejectPendingStatus() {
        TrailerAuditDTO dto = new TrailerAuditDTO();
        dto.setTrailerIds(List.of(1L));
        dto.setTrailerAuditStatus(1);

        var result = trailerService.batchAudit(dto);

        assertFalse(result.isSuccess());
        assertEquals("审核状态不能为空", result.getMessage());
        verify(bracketMapper, never()).update(any(), any());
    }

    @Test
    void batchAssignShouldRejectNullManagerId() {
        TrailerAssignDTO dto = new TrailerAssignDTO();
        dto.setTrailerIds(List.of(1L));
        dto.setManagerId(null);

        var result = trailerService.batchAssign(dto);

        assertFalse(result.isSuccess());
        assertEquals("负责人ID不能为空", result.getMessage());
    }

    @Test
    void batchAssignShouldRejectUnavailableManager() {
        when(bracketMapper.existsAssignableManager(9L)).thenReturn(false);

        TrailerAssignDTO dto = new TrailerAssignDTO();
        dto.setTrailerIds(List.of(1L));
        dto.setManagerId(9L);

        var result = trailerService.batchAssign(dto);

        assertFalse(result.isSuccess());
        assertEquals("负责人ID不存在", result.getMessage());
    }

    @Test
    void batchDeleteShouldRejectEmptyIds() {
        TrailerIdsDTO dto = new TrailerIdsDTO();
        dto.setTrailerIds(List.of());

        var result = trailerService.batchDelete(dto);

        assertFalse(result.isSuccess());
        assertEquals("挂车ID列表不能为空", result.getMessage());
    }

    @Test
    void addTrailerShouldMapDtoToBracketAndFillDefaults() {
        when(userHolder.getCurrentUser()).thenReturn(UserDTO.builder()
                .id("1001")
                .username("admin")
                .enterpriseId(100L)
                .build());
        when(bracketMapper.insert(any(Bracket.class))).thenReturn(1);

        TrailerAddDTO dto = new TrailerAddDTO();
        dto.setTrailerPlateNumber("豫C8888挂");
        dto.setBusinessMode(1);
        dto.setManagerId(12L);
        dto.setVin("LV1234567890");
        dto.setVehicleType("重型集装箱半挂车");
        dto.setPlateColor(2);
        dto.setLoadCapacity(new BigDecimal("30000.00"));
        dto.setWeight(new BigDecimal("8000.00"));
        dto.setActualOwner("张三");
        dto.setVehicleLicenseOriginal("origin.jpg");
        dto.setVehicleLicenseCopy("copy.jpg");
        dto.setRegistrationDate(LocalDateTime.of(2024, 1, 1, 0, 0));
        dto.setIssueDate(LocalDateTime.of(2024, 1, 2, 0, 0));

        TrailerVO vo = trailerService.addTrailer(dto);

        ArgumentCaptor<Bracket> captor = ArgumentCaptor.forClass(Bracket.class);
        verify(bracketMapper).insert(captor.capture());
        Bracket saved = captor.getValue();

        // t_bracket 主键为 INPUT 策略，需在保存前生成
        assertNotNull(saved.getBracketId());
        // 新增后进入待审核、未删除，并写入企业隔离字段
        assertEquals(1, saved.getAuditStatus());
        assertEquals(Boolean.FALSE, saved.getDeletedFlag());
        assertEquals(100L, saved.getEnterpriseId());
        assertEquals("admin", saved.getCreateUserName());
        assertEquals(1001L, saved.getCreateUserId());
        assertNotNull(saved.getCreateTime());
        // DTO 字段按 t_bracket 实际列名映射
        assertEquals("豫C8888挂", saved.getBracketNo());
        assertEquals("重型集装箱半挂车", saved.getType());
        assertEquals(2, saved.getPlateColorCode());
        assertEquals(new BigDecimal("30000.00"), saved.getTonnage());
        assertEquals(new BigDecimal("8000.00"), saved.getWeight());
        assertEquals("张三", saved.getOwner());
        assertEquals("origin.jpg", saved.getDrivingLicensePic());
        assertEquals("copy.jpg", saved.getDrivingLicenseEctypePic());
        assertEquals(LocalDateTime.of(2024, 1, 1, 0, 0), saved.getRegisterTime());
        assertEquals(LocalDateTime.of(2024, 1, 2, 0, 0), saved.getIssueTime());

        // 返回值按接口 DTO 字段名回填
        assertEquals(saved.getBracketId(), vo.getTrailerId());
        assertEquals("豫C8888挂", vo.getTrailerPlateNumber());
        assertEquals(1, vo.getAuditStatus());
    }

    @Test
    void addTrailerShouldFallbackWhenNoLoginUser() {
        when(userHolder.getCurrentUser()).thenReturn(null);
        when(bracketMapper.insert(any(Bracket.class))).thenReturn(1);

        TrailerAddDTO dto = new TrailerAddDTO();
        dto.setTrailerPlateNumber("豫C9999挂");
        dto.setBusinessMode(1);

        trailerService.addTrailer(dto);

        ArgumentCaptor<Bracket> captor = ArgumentCaptor.forClass(Bracket.class);
        verify(bracketMapper).insert(captor.capture());
        assertEquals(0L, captor.getValue().getEnterpriseId());
        assertEquals("系统", captor.getValue().getCreateUserName());
        assertEquals(0L, captor.getValue().getCreateUserId());
    }

    @Test
    void addTrailerShouldThrowWhenInsertFailed() {
        when(userHolder.getCurrentUser()).thenReturn(null);
        when(bracketMapper.insert(any(Bracket.class))).thenReturn(0);

        TrailerAddDTO dto = new TrailerAddDTO();
        dto.setTrailerPlateNumber("豫C8888挂");
        dto.setBusinessMode(1);

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> trailerService.addTrailer(dto));
        assertEquals("挂车新增失败", exception.getMessage());
    }

    @Test
    void modifyTrailerShouldRejectMissingTrailer() {
        when(bracketMapper.selectById(1L)).thenReturn(null);

        TrailerModifyDTO dto = new TrailerModifyDTO();
        dto.setTrailerId(1L);
        dto.setTrailerPlateNumber("豫C8888挂");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> trailerService.modifyTrailer(dto));
        assertEquals("挂车不存在", exception.getMessage());
        verify(bracketMapper, never()).updateById(any(Bracket.class));
    }

    @Test
    void modifyTrailerShouldResetAuditStatusAndUpdateById() {
        Bracket exist = new Bracket();
        exist.setBracketId(1L);
        exist.setAuditStatus(2);
        Bracket updated = new Bracket();
        updated.setBracketId(1L);
        updated.setAuditStatus(1);
        updated.setBracketNo("豫C7777挂");

        when(bracketMapper.selectById(1L)).thenReturn(exist, updated);
        when(bracketMapper.updateById(any(Bracket.class))).thenReturn(1);
        when(userHolder.getCurrentUser()).thenReturn(UserDTO.builder().id("1001").username("admin").build());

        TrailerModifyDTO dto = new TrailerModifyDTO();
        dto.setTrailerId(1L);
        dto.setTrailerPlateNumber("豫C7777挂");
        dto.setBusinessMode(2);

        TrailerVO vo = trailerService.modifyTrailer(dto);

        ArgumentCaptor<Bracket> captor = ArgumentCaptor.forClass(Bracket.class);
        verify(bracketMapper).updateById(captor.capture());
        assertEquals(1L, captor.getValue().getBracketId());
        assertEquals("豫C7777挂", captor.getValue().getBracketNo());
        assertEquals(1, captor.getValue().getAuditStatus());
        assertEquals("admin", captor.getValue().getUpdateUserName());
        assertEquals("豫C7777挂", vo.getTrailerPlateNumber());
    }

    @Test
    void modifyBusinessModeShouldReturnFalseWhenIdsEmpty() {
        TrailerBusinessModeDTO dto = new TrailerBusinessModeDTO();
        dto.setTrailerIds(List.of());
        dto.setBusinessMode(2);

        assertFalse(trailerService.modifyBusinessMode(dto));
        verify(bracketMapper, never()).update(any(), any());
    }

    @Test
    void modifyBusinessModeShouldUpdateByBracketIds() {
        when(bracketMapper.update(any(), any())).thenReturn(2);

        TrailerBusinessModeDTO dto = new TrailerBusinessModeDTO();
        dto.setTrailerIds(List.of(1L, 2L));
        dto.setBusinessMode(2);

        assertTrue(trailerService.modifyBusinessMode(dto));
        verify(bracketMapper).update(any(), any());
        verify(bracketMapper, never()).selectById(anyLong());
    }
}
