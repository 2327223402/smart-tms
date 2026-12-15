package com.zeroone.star.affairs.syslog.support;

import com.zeroone.star.affairs.syslog.mapper.DictValueMapper;
import com.zeroone.star.project.vo.j6.syslog.DictOptionVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * <p>
 * 描述：数据字典名称解析器测试
 * </p>
 * <p>单据类型、操作类型、操作人类型的名称都必须实时从 t_dict_key / t_dict_value 解析，
 * 代码中不允许出现硬编码中文；这里验证解析、缓存、降级与异常兜底四种行为。</p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class DictValueResolverTest {

    @Mock
    private DictValueMapper dictValueMapper;

    private DictValueResolver dictValueResolver;

    @BeforeEach
    void setUp() {
        dictValueResolver = new DictValueResolver();
        ReflectionTestUtils.setField(dictValueResolver, "dictValueMapper", dictValueMapper);
    }

    @Test
    @DisplayName("按字典编码解析出名称，并命中本地缓存")
    void resolveNameShouldHitCache() {
        when(dictValueMapper.selectValueName("dataTracerBillType", "4")).thenReturn("车队");

        assertEquals("车队", dictValueResolver.resolveName("dataTracerBillType", 4));
        assertEquals("车队", dictValueResolver.resolveName("dataTracerBillType", 4));

        // 第二次必须走缓存，不能再次查库
        verify(dictValueMapper, times(1)).selectValueName("dataTracerBillType", "4");
    }

    @Test
    @DisplayName("字典项缺失时降级返回编码，保证 NOT NULL 的描述列可以落库")
    void resolveNameOrCodeShouldFallbackToCode() {
        when(dictValueMapper.selectValueName("dataTracerOperateType", "7")).thenReturn(null);

        assertEquals("7", dictValueResolver.resolveNameOrCode("dataTracerOperateType", 7));
    }

    @Test
    @DisplayName("字典查询异常时返回 null，不影响调用方继续执行")
    void resolveNameShouldSwallowException() {
        when(dictValueMapper.selectValueName("dataTracerOperatorType", "2"))
                .thenThrow(new RuntimeException("db unavailable"));

        assertNull(dictValueResolver.resolveName("dataTracerOperatorType", 2));
        assertEquals("2", dictValueResolver.resolveNameOrCode("dataTracerOperatorType", 2));
    }

    @Test
    @DisplayName("入参为空时不查库，直接返回 null")
    void resolveNameShouldReturnNullForBlankInput() {
        assertNull(dictValueResolver.resolveName(null, 1));
        assertNull(dictValueResolver.resolveName("dataTracerBillType", (Integer) null));
        assertNull(dictValueResolver.resolveName(" ", "1"));
        verify(dictValueMapper, times(0)).selectValueName(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    @DisplayName("查询字典选项失败时返回空列表，而不是抛异常")
    void listOptionsShouldReturnEmptyListOnFailure() {
        when(dictValueMapper.selectOptions("dataTracerBillType"))
                .thenReturn(null)
                .thenThrow(new RuntimeException("db unavailable"))
                .thenReturn(List.of(new DictOptionVO("1", "车辆")));

        assertTrue(dictValueResolver.listOptions("dataTracerBillType").isEmpty());
        assertTrue(dictValueResolver.listOptions("dataTracerBillType").isEmpty());
        assertEquals("车辆", dictValueResolver.listOptions("dataTracerBillType").get(0).getName());
    }

    @Test
    @DisplayName("三个字典键编码固定，供前端下拉框与列表翻译共用")
    void keysShouldBeStable() {
        assertEquals("dataTracerBillType", dictValueResolver.billTypeKey());
        assertEquals("dataTracerOperateType", dictValueResolver.operateTypeKey());
        assertEquals("dataTracerOperatorType", dictValueResolver.operatorTypeKey());
    }
}
