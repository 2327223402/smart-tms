package com.zeroone.star.affairs.trailer;

import com.zeroone.star.affairs.controller.TrailerModifyController;
import com.zeroone.star.affairs.syslog.support.OperateRecorder;
import com.zeroone.star.affairs.trailer.service.ITrailerService;
import com.zeroone.star.project.dto.j6.trailer.TrailerAddDTO;
import com.zeroone.star.project.exception.GlobalExceptionHandler;
import com.zeroone.star.project.vo.JsonVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * <p>
 * 描述：新增挂车接口参数处理测试
 * </p>
 * <p>
 * 覆盖前端把 JavaScript 的 {@code NaN} 直接序列化成表单参数提交的场景：
 * 可选的负责人参数应按未传处理，其余类型错误应返回 9995 而不是 9994 服务器错误。
 * </p>
 *
 * @author lead
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class TrailerModifyControllerTest {

    @Mock
    private ITrailerService trailerService;

    @Mock
    private OperateRecorder operateRecorder;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        TrailerModifyController controller = new TrailerModifyController();
        ReflectionTestUtils.setField(controller, "trailerService", trailerService);
        ReflectionTestUtils.setField(controller, "operateRecorder", operateRecorder);
        GlobalExceptionHandler handler = new GlobalExceptionHandler(
                (message, resultStatus) -> JsonVO.create(null, resultStatus.getCode(), message));
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(handler)
                .build();
    }

    @Test
    @DisplayName("managerId=NaN 按未传处理，新增成功且负责人为空")
    void shouldTreatNaNManagerIdAsAbsent() throws Exception {
        when(trailerService.addTrailer(any(TrailerAddDTO.class))).thenReturn(null);

        mockMvc.perform(post("/trailer/save")
                        .param("bracketNo", "豫C8888挂")
                        .param("type", "重型集装箱半挂车")
                        .param("businessMode", "1")
                        .param("managerId", "NaN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(10000));

        ArgumentCaptor<TrailerAddDTO> captor = ArgumentCaptor.forClass(TrailerAddDTO.class);
        verify(trailerService).addTrailer(captor.capture());
        assertNull(captor.getValue().getManagerId());
        assertEquals("豫C8888挂", captor.getValue().getTrailerPlateNumber());
        assertEquals(1, captor.getValue().getBusinessMode());
    }

    @Test
    @DisplayName("managerId 为正常数字时按原值绑定")
    void shouldBindNumericManagerId() throws Exception {
        when(trailerService.addTrailer(any(TrailerAddDTO.class))).thenReturn(null);

        mockMvc.perform(post("/trailer/save")
                        .param("bracketNo", "豫C8888挂")
                        .param("businessMode", "1")
                        .param("managerId", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(10000));

        ArgumentCaptor<TrailerAddDTO> captor = ArgumentCaptor.forClass(TrailerAddDTO.class);
        verify(trailerService).addTrailer(captor.capture());
        assertEquals(12L, captor.getValue().getManagerId());
    }

    @Test
    @DisplayName("managerId 为非数字且非 JS 空值时返回 9995 参数异常")
    void shouldRejectInvalidManagerId() throws Exception {
        mockMvc.perform(post("/trailer/save")
                        .param("bracketNo", "豫C8888挂")
                        .param("businessMode", "1")
                        .param("managerId", "abc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(9995))
                .andExpect(jsonPath("$.message").value("[managerId]参数格式不正确"));
    }

    @Test
    @DisplayName("其他参数类型转换失败返回 9995 而不是 9994")
    void shouldReturnParamsInvalidForTypeMismatch() throws Exception {
        mockMvc.perform(post("/trailer/save")
                        .param("bracketNo", "豫C8888挂")
                        .param("businessMode", "abc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(9995))
                .andExpect(jsonPath("$.message").value("[businessMode]参数格式不正确"));
    }
}
