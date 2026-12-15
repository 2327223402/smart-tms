package com.zeroone.star.affairs.syslog.service;

import com.zeroone.star.affairs.syslog.entity.DataTracer;
import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.enums.OperatorType;
import com.zeroone.star.affairs.syslog.mapper.DataTracerMapper;
import com.zeroone.star.affairs.syslog.service.impl.DataTracerServiceImpl;
import com.zeroone.star.affairs.syslog.support.DictValueResolver;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.j6.syslog.DataTracerAddDTO;
import com.zeroone.star.project.vo.j6.syslog.DataTracerDetailVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * <p>
 * 描述：单据操作记录服务测试
 * </p>
 * <p>写入时单据类型/操作类型/操作人类型的名称必须由数据字典翻译，操作人缺失时从登录凭证补齐；
 * 详情接口需要把 extra_data 解析成变更前/变更后数据。</p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class DataTracerServiceImplTest {

    @Mock
    private DataTracerMapper dataTracerMapper;

    @Mock
    private DictValueResolver dictValueResolver;

    @Mock
    private UserHolder userHolder;

    private DataTracerServiceImpl dataTracerService;

    @BeforeEach
    void setUp() {
        dataTracerService = new DataTracerServiceImpl();
        // ServiceImpl 的 baseMapper 是父类泛型字段，Mockito 无法按类型注入，显式赋值
        ReflectionTestUtils.setField(dataTracerService, "baseMapper", dataTracerMapper);
        ReflectionTestUtils.setField(dataTracerService, "dictValueResolver", dictValueResolver);
        ReflectionTestUtils.setField(dataTracerService, "userHolder", userHolder);
    }

    private DataTracerAddDTO newAddDTO() {
        DataTracerAddDTO addDTO = new DataTracerAddDTO();
        addDTO.setBusinessId(1001L);
        addDTO.setBusinessType(BillType.TEAM.getCode());
        addDTO.setOperateType(OperateType.AUDIT.getCode());
        addDTO.setOperateContent("审核车队：通过");
        addDTO.setOperatorId(9L);
        addDTO.setOperatorName("张三");
        addDTO.setOperatorType(OperatorType.EMPLOYEE.getCode());
        return addDTO;
    }

    @Test
    @DisplayName("写入时按字典翻译单据类型/操作类型/操作人类型名称")
    void saveShouldTranslateTypeNamesFromDict() {
        when(dictValueResolver.resolveNameOrCode(BillType.DICT_KEY, BillType.TEAM.getCode())).thenReturn("车队");
        when(dictValueResolver.resolveNameOrCode(OperateType.DICT_KEY, OperateType.AUDIT.getCode())).thenReturn("审核");
        when(dictValueResolver.resolveNameOrCode(OperatorType.DICT_KEY, OperatorType.EMPLOYEE.getCode()))
                .thenReturn("员工");
        when(dataTracerMapper.insert(any(DataTracer.class))).thenReturn(1);

        dataTracerService.saveOperateRecord(newAddDTO());

        ArgumentCaptor<DataTracer> captor = ArgumentCaptor.forClass(DataTracer.class);
        verify(dataTracerMapper).insert(captor.capture());
        DataTracer entity = captor.getValue();
        assertEquals(1001L, entity.getBusinessId());
        assertEquals("车队", entity.getBusinessTypeDesc());
        assertEquals("审核", entity.getOperateTypeDesc());
        assertEquals("员工", entity.getOperatorTypeDesc());
        assertEquals("张三", entity.getOperatorName());
        assertEquals("审核车队：通过", entity.getOperateContent());
        // 入参已带操作人，不需要再取登录凭证
        verifyNoInteractions(userHolder);
    }

    @Test
    @DisplayName("字典缺失时描述降级为编码；无登录用户时操作人回退为系统")
    void saveShouldFallbackWhenDictAndUserAbsent() {
        when(dictValueResolver.resolveNameOrCode(BillType.DICT_KEY, BillType.TRAILER.getCode())).thenReturn("2");
        when(dictValueResolver.resolveNameOrCode(OperateType.DICT_KEY, OperateType.DELETE.getCode())).thenReturn("3");
        when(dictValueResolver.resolveNameOrCode(OperatorType.DICT_KEY, OperatorType.SYSTEM.getCode()))
                .thenReturn("系统");
        when(userHolder.getCurrentUser()).thenReturn(null);
        when(dataTracerMapper.insert(any(DataTracer.class))).thenReturn(1);

        DataTracerAddDTO addDTO = new DataTracerAddDTO();
        addDTO.setBusinessId(2002L);
        addDTO.setBusinessType(BillType.TRAILER.getCode());
        addDTO.setOperateType(OperateType.DELETE.getCode());
        addDTO.setOperateContent("删除挂车");

        dataTracerService.saveOperateRecord(addDTO);

        ArgumentCaptor<DataTracer> captor = ArgumentCaptor.forClass(DataTracer.class);
        verify(dataTracerMapper).insert(captor.capture());
        DataTracer entity = captor.getValue();
        assertEquals("2", entity.getBusinessTypeDesc());
        assertEquals("3", entity.getOperateTypeDesc());
        assertEquals(0L, entity.getOperatorId().longValue());
        assertEquals(OperatorType.SYSTEM.getCode(), entity.getOperatorType().intValue());
        assertEquals("系统", entity.getOperatorName());
    }

    @Test
    @DisplayName("缺少单据ID/类型时直接忽略，不查库也不写库")
    void saveShouldSkipIncompleteDTO() {
        dataTracerService.saveOperateRecord(null);

        DataTracerAddDTO addDTO = new DataTracerAddDTO();
        addDTO.setBusinessType(BillType.DRIVER.getCode());
        addDTO.setOperateType(OperateType.UPDATE.getCode());
        dataTracerService.saveOperateRecord(addDTO);

        verifyNoInteractions(dataTracerMapper);
    }

    @Test
    @DisplayName("详情接口把 extra_data 解析成变更对象类型与前后数据")
    void detailShouldParseExtraData() {
        DataTracer entity = new DataTracer();
        entity.setDataTracerId(1L);
        entity.setBusinessId(1001L);
        entity.setBusinessTypeDesc("车队");
        entity.setExtraData("{\"objectClass\":\"FleetDTO\",\"before\":{\"fleetName\":\"旧名\"},"
                + "\"after\":{\"fleetName\":\"新名\"}}");
        when(dataTracerMapper.selectById(1L)).thenReturn(entity);

        DataTracerDetailVO vo = dataTracerService.queryOperateRecordDetail(1L);

        assertEquals("FleetDTO", vo.getObjectClass());
        assertEquals("旧名", vo.getBeforeData().get("fleetName"));
        assertEquals("新名", vo.getAfterData().get("fleetName"));
    }

    @Test
    @DisplayName("extra_data 非法时详情不报错，只返回基础字段")
    void detailShouldTolerateInvalidExtraData() {
        DataTracer entity = new DataTracer();
        entity.setDataTracerId(2L);
        entity.setExtraData("not-a-json");
        when(dataTracerMapper.selectById(2L)).thenReturn(entity);

        DataTracerDetailVO vo = dataTracerService.queryOperateRecordDetail(2L);

        assertEquals(2L, vo.getDataTracerId());
        assertNull(vo.getObjectClass());
        assertNull(vo.getBeforeData());
    }

    @Test
    @DisplayName("详情查询不到记录时返回 null，由控制器统一转成 20001")
    void detailShouldReturnNullWhenAbsent() {
        when(dataTracerMapper.selectById(3L)).thenReturn(null);

        assertNull(dataTracerService.queryOperateRecordDetail(3L));
        verify(dataTracerMapper, never()).insert(any(DataTracer.class));
    }
}
