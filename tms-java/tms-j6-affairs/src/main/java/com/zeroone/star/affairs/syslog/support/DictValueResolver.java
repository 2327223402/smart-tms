package com.zeroone.star.affairs.syslog.support;

import com.zeroone.star.affairs.syslog.mapper.DictValueMapper;
import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.enums.OperatorType;
import com.zeroone.star.project.vo.j6.syslog.DictOptionVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * <p>
 * 描述：数据字典名称解析器（带本地缓存）
 * </p>
 * <p>单据类型、操作类型、操作人类型的名称全部在线从 t_dict_key / t_dict_value 读取，
 * 代码中不硬编码任何中文名称，字典维护后无需发版；缓存 5 分钟，字典变更最迟 5 分钟后生效。</p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Slf4j
@Component
public class DictValueResolver {

    /**
     * 缓存有效期（毫秒）
     */
    private static final long CACHE_TTL_MILLIS = 5 * 60 * 1000L;

    /**
     * 缓存 key 拼接符
     */
    private static final String CACHE_KEY_SEPARATOR = ":";

    @Resource
    private DictValueMapper dictValueMapper;

    /**
     * 名称缓存：keyCode:valueCode -> 名称
     */
    private final Map<String, CacheEntry> nameCache = new ConcurrentHashMap<>();

    /**
     * 解析字典名称
     *
     * @param keyCode 字典键编码（如 dataTracerBillType）
     * @param code    字典值编码
     * @return 字典名称；字典项不存在或查询异常时返回 null
     */
    public String resolveName(String keyCode, Integer code) {
        if (keyCode == null || code == null) {
            return null;
        }
        return resolveName(keyCode, String.valueOf(code));
    }

    /**
     * 解析字典名称
     *
     * @param keyCode   字典键编码
     * @param valueCode 字典值编码
     * @return 字典名称；字典项不存在或查询异常时返回 null
     */
    public String resolveName(String keyCode, String valueCode) {
        if (isBlank(keyCode) || isBlank(valueCode)) {
            return null;
        }
        String cacheKey = keyCode + CACHE_KEY_SEPARATOR + valueCode;
        CacheEntry cached = nameCache.get(cacheKey);
        long now = System.currentTimeMillis();
        if (cached != null && cached.expireAt() > now) {
            return cached.value();
        }
        try {
            String name = dictValueMapper.selectValueName(keyCode, valueCode);
            if (name != null && !name.isEmpty()) {
                nameCache.put(cacheKey, new CacheEntry(name, now + CACHE_TTL_MILLIS));
            }
            return name;
        } catch (Exception e) {
            log.warn("解析数据字典名称失败，keyCode={}, valueCode={}", keyCode, valueCode, e);
            return null;
        }
    }

    /**
     * 解析字典名称，字典项缺失时降级返回编码本身，保证非空列可以落库
     *
     * @param keyCode 字典键编码
     * @param code    字典值编码
     * @return 字典名称，缺失时返回编码字符串
     */
    public String resolveNameOrCode(String keyCode, Integer code) {
        String name = resolveName(keyCode, code);
        return name != null ? name : String.valueOf(code);
    }

    /**
     * 查询某个字典键的全部可选值（不做缓存，允许字典维护后立即在前端下拉框生效）
     *
     * @param keyCode 字典键编码
     * @return 选项列表，查询异常时返回空列表
     */
    public List<DictOptionVO> listOptions(String keyCode) {
        if (isBlank(keyCode)) {
            return Collections.emptyList();
        }
        try {
            List<DictOptionVO> options = dictValueMapper.selectOptions(keyCode);
            return options == null ? Collections.emptyList() : new ArrayList<>(options);
        } catch (Exception e) {
            log.warn("查询数据字典选项失败，keyCode={}", keyCode, e);
            return Collections.emptyList();
        }
    }

    /**
     * 单据类型字典键编码
     *
     * @return 字典键编码
     */
    public String billTypeKey() {
        return BillType.DICT_KEY;
    }

    /**
     * 操作类型字典键编码
     *
     * @return 字典键编码
     */
    public String operateTypeKey() {
        return OperateType.DICT_KEY;
    }

    /**
     * 操作人类型字典键编码
     *
     * @return 字典键编码
     */
    public String operatorTypeKey() {
        return OperatorType.DICT_KEY;
    }

    /**
     * 判断字符串是否为空
     *
     * @param value 待判断字符串
     * @return true 表示 null 或全空白
     */
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * 缓存条目，记录名称与过期时间
     *
     * @param value    字典名称
     * @param expireAt 过期时间戳（毫秒）
     */
    private record CacheEntry(String value, long expireAt) {
    }
}
