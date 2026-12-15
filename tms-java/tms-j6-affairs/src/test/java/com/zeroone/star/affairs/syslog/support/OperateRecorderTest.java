package com.zeroone.star.affairs.syslog.support;

import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.service.IDataTracerService;
import com.zeroone.star.project.dto.j6.syslog.DataTracerAddDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * <p>
 * 描述：单据操作记录写入门面测试
 * </p>
 * <p>记录动作必须做到：单据ID为空不写、批量去重、写入异常不影响主业务。</p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class OperateRecorderTest {

    @Mock
    private IDataTracerService dataTracerService;

    private OperateRecorder operateRecorder;

    @BeforeEach
    void setUp() {
        operateRecorder = new OperateRecorder();
        ReflectionTestUtils.setField(operateRecorder, "dataTracerService", dataTracerService);
    }

    @Test
    @DisplayName("单据ID为空或类型为空时不写记录")
    void recordShouldSkipWhenIdAbsent() {
        operateRecorder.record(BillType.TEAM, OperateType.DELETE, null, "删除车队");
        operateRecorder.record(null, OperateType.DELETE, 1L, "删除车队");
        operateRecorder.recordBatch(BillType.TEAM, OperateType.DELETE, List.of(), "删除车队");

        verifyNoInteractions(dataTracerService);
    }

    @Test
    @DisplayName("单条写入时把枚举编码与内容转成 DTO")
    void recordShouldMapEnumToCode() {
        operateRecorder.record(BillType.TRAILER, OperateType.AUDIT, 1001L, "审核挂车：通过");

        ArgumentCaptor<DataTracerAddDTO> captor = ArgumentCaptor.forClass(DataTracerAddDTO.class);
        verify(dataTracerService).saveOperateRecord(captor.capture());
        DataTracerAddDTO dto = captor.getValue();
        assertEquals(1001L, dto.getBusinessId());
        assertEquals(BillType.TRAILER.getCode(), dto.getBusinessType().intValue());
        assertEquals(OperateType.AUDIT.getCode(), dto.getOperateType().intValue());
        assertEquals("审核挂车：通过", dto.getOperateContent());
    }

    @Test
    @DisplayName("批量写入按单据逐条记录，并去重、过滤空ID")
    void recordBatchShouldDistinctAndSkipNull() {
        operateRecorder.recordBatch(BillType.VEHICLE, OperateType.DELETE,
                Arrays.asList(1L, 1L, 2L, null), "批量删除车辆");

        ArgumentCaptor<DataTracerAddDTO> captor = ArgumentCaptor.forClass(DataTracerAddDTO.class);
        verify(dataTracerService, times(2)).saveOperateRecord(captor.capture());
        List<DataTracerAddDTO> all = captor.getAllValues();
        assertEquals(2, all.size());
        assertTrue(all.stream().anyMatch(dto -> dto.getBusinessId() == 1L));
        assertTrue(all.stream().anyMatch(dto -> dto.getBusinessId() == 2L));
    }

    @Test
    @DisplayName("写入失败只吞异常，不向业务流程抛错")
    void recordShouldSwallowException() {
        doThrow(new IllegalStateException("db down"))
                .when(dataTracerService).saveOperateRecord(org.mockito.ArgumentMatchers.any());

        // 不抛异常即为通过
        operateRecorder.record(BillType.DRIVER, OperateType.UPDATE, 9L, "修改司机");
        verify(dataTracerService).saveOperateRecord(org.mockito.ArgumentMatchers.any());
    }
}
