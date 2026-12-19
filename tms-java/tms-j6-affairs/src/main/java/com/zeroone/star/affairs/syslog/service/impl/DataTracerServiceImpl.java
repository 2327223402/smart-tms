package com.zeroone.star.affairs.syslog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroone.star.affairs.syslog.entity.DataTracer;
import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.enums.OperatorType;
import com.zeroone.star.affairs.syslog.mapper.DataTracerMapper;
import com.zeroone.star.affairs.syslog.service.IDataTracerService;
import com.zeroone.star.affairs.syslog.support.DictValueResolver;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.syslog.DataTracerAddDTO;
import com.zeroone.star.project.query.j6.syslog.DataTracerQuery;
import com.zeroone.star.project.vo.j6.syslog.DataTracerDetailVO;
import com.zeroone.star.project.vo.j6.syslog.DataTracerTypeOptionsVO;
import com.zeroone.star.project.vo.j6.syslog.DataTracerVO;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Map;

/**
 * <p>
 * 描述：单据操作记录服务实现类
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Slf4j
@Service
public class DataTracerServiceImpl extends ServiceImpl<DataTracerMapper, DataTracer>
        implements IDataTracerService {

    /**
     * 页码默认值
     */
    private static final long DEFAULT_PAGE_INDEX = 1L;

    /**
     * 每页条数默认值
     */
    private static final long DEFAULT_PAGE_SIZE = 10L;

    /**
     * 每页条数上限，防止前端传入过大值拖垮查询
     */
    private static final long MAX_PAGE_SIZE = 200L;

    /**
     * 操作人名称最大长度（与 t_data_tracer.operator_name 一致）
     */
    private static final int MAX_OPERATOR_NAME_LENGTH = 50;

    /**
     * 操作IP最大长度（与 t_data_tracer.ip 一致）
     */
    private static final int MAX_IP_LENGTH = 50;

    /**
     * User-Agent 最大长度（与 t_data_tracer.user_agent 一致）
     */
    private static final int MAX_USER_AGENT_LENGTH = 2000;

    /**
     * extra_data 中变更对象类型的字段名
     */
    private static final String EXTRA_OBJECT_CLASS = "objectClass";

    /**
     * extra_data 中变更前对象的字段名
     */
    private static final String EXTRA_BEFORE = "before";

    /**
     * extra_data 中变更后对象的字段名
     */
    private static final String EXTRA_AFTER = "after";

    /**
     * JSON 工具，仅用于解析 extra_data
     */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Resource
    private DictValueResolver dictValueResolver;

    @Resource
    private UserHolder userHolder;

    @Override
    public PageDTO<DataTracerVO> queryOperateRecordPage(DataTracerQuery query) {
        DataTracerQuery condition = query == null ? new DataTracerQuery() : query;
        long pageIndex = condition.getPageIndex() == null
                ? DEFAULT_PAGE_INDEX : Math.max(DEFAULT_PAGE_INDEX, condition.getPageIndex());
        long pageSize = condition.getPageSize() == null
                ? DEFAULT_PAGE_SIZE : Math.min(MAX_PAGE_SIZE, Math.max(1L, condition.getPageSize()));

        LambdaQueryWrapper<DataTracer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(condition.getBusinessType() != null, DataTracer::getBusinessType, condition.getBusinessType())
                .eq(condition.getBusinessId() != null, DataTracer::getBusinessId, condition.getBusinessId())
                .eq(condition.getOperateType() != null, DataTracer::getOperateType, condition.getOperateType())
                .like(!isBlank(condition.getOperatorName()), DataTracer::getOperatorName, condition.getOperatorName())
                .ge(condition.getStartDate() != null, DataTracer::getCreateTime,
                        condition.getStartDate() == null ? null : condition.getStartDate().atStartOfDay())
                .le(condition.getEndDate() != null, DataTracer::getCreateTime,
                        condition.getEndDate() == null ? null
                                : LocalDateTime.of(condition.getEndDate(), LocalTime.of(23, 59, 59)))
                .orderByDesc(DataTracer::getDataTracerId);

        Page<DataTracer> page = page(new Page<>(pageIndex, pageSize), wrapper);
        PageDTO<DataTracerVO> result = PageDTO.create(page, DataTracerVO::new);
        if (result.getRows() == null) {
            result.setRows(new ArrayList<>());
        }
        return result;
    }

    @Override
    public DataTracerDetailVO queryOperateRecordDetail(Long dataTracerId) {
        if (dataTracerId == null) {
            return null;
        }
        DataTracer entity = getById(dataTracerId);
        if (entity == null) {
            return null;
        }
        DataTracerDetailVO vo = new DataTracerDetailVO();
        copyBaseFields(entity, vo);
        vo.setDiff(entity.getDiff());
        vo.setExtraData(entity.getExtraData());
        vo.setUserAgent(entity.getUserAgent());
        vo.setUpdateTime(entity.getUpdateTime());
        fillExtraData(entity.getExtraData(), vo);
        return vo;
    }

    @Override
    public DataTracerTypeOptionsVO queryTypeOptions() {
        DataTracerTypeOptionsVO options = new DataTracerTypeOptionsVO();
        options.setBillTypes(dictValueResolver.listOptions(BillType.DICT_KEY));
        options.setOperateTypes(dictValueResolver.listOptions(OperateType.DICT_KEY));
        options.setOperatorTypes(dictValueResolver.listOptions(OperatorType.DICT_KEY));
        return options;
    }

    @Override
    public void saveOperateRecord(DataTracerAddDTO addDTO) {
        if (addDTO == null || addDTO.getBusinessId() == null
                || addDTO.getBusinessType() == null || addDTO.getOperateType() == null) {
            log.warn("单据操作记录参数不完整，忽略写入：{}", addDTO);
            return;
        }
        try {
            DataTracer entity = new DataTracer();
            entity.setBusinessId(addDTO.getBusinessId());
            entity.setBusinessType(addDTO.getBusinessType());
            entity.setBusinessTypeDesc(
                    dictValueResolver.resolveNameOrCode(BillType.DICT_KEY, addDTO.getBusinessType()));
            entity.setOperateType(addDTO.getOperateType());
            entity.setOperateTypeDesc(
                    dictValueResolver.resolveNameOrCode(OperateType.DICT_KEY, addDTO.getOperateType()));
            entity.setOperateContent(addDTO.getOperateContent());
            entity.setDiff(addDTO.getDiff());
            entity.setExtraData(addDTO.getExtraData());
            fillOperator(entity, addDTO);
            fillRequestInfo(entity);
            save(entity);
        } catch (Exception e) {
            // 记录操作日志失败不能影响主业务，这里只记录异常
            log.error("写入单据操作记录失败，businessType={}, businessId={}",
                    addDTO.getBusinessType(), addDTO.getBusinessId(), e);
        }
    }

    /**
     * 填充操作人信息，入参已有的值优先，缺失时从登录凭证注入
     *
     * @param entity 待写入的操作记录
     * @param addDTO 入参
     */
    private void fillOperator(DataTracer entity, DataTracerAddDTO addDTO) {
        Long operatorId = addDTO.getOperatorId();
        String operatorName = addDTO.getOperatorName();
        Integer operatorType = addDTO.getOperatorType();
        if (operatorId == null || isBlank(operatorName) || operatorType == null) {
            UserDTO user = currentUserQuietly();
            if (user != null) {
                if (operatorId == null) {
                    operatorId = parseLong(user.getId());
                }
                if (isBlank(operatorName)) {
                    operatorName = user.getUsername();
                }
                if (operatorType == null) {
                    operatorType = user.getUserType();
                }
            }
        }
        int resolvedOperatorType = operatorType == null ? OperatorType.SYSTEM.getCode() : operatorType;
        String operatorTypeDesc =
                dictValueResolver.resolveNameOrCode(OperatorType.DICT_KEY, resolvedOperatorType);
        if (isBlank(operatorName)) {
            operatorName = operatorTypeDesc;
        }
        entity.setOperatorId(operatorId == null ? 0L : operatorId);
        entity.setOperatorName(truncate(operatorName, MAX_OPERATOR_NAME_LENGTH));
        entity.setOperatorType(resolvedOperatorType);
        entity.setOperatorTypeDesc(operatorTypeDesc);
    }

    /**
     * 从当前请求补充 IP 与 User-Agent，入参已有的值优先
     *
     * @param entity 待写入的操作记录
     */
    private void fillRequestInfo(DataTracer entity) {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletAttributes)) {
            return;
        }
        HttpServletRequest request = servletAttributes.getRequest();
        if (isBlank(entity.getIp())) {
            entity.setIp(truncate(resolveIp(request), MAX_IP_LENGTH));
        }
        if (isBlank(entity.getUserAgent())) {
            entity.setUserAgent(truncate(request.getHeader("User-Agent"), MAX_USER_AGENT_LENGTH));
        }
    }

    /**
     * 获取请求来源 IP，网关转发时优先取 X-Forwarded-For 的第一个地址
     *
     * @param request 当前请求
     * @return 来源 IP
     */
    private String resolveIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (!isBlank(forwarded) && !"unknown".equalsIgnoreCase(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (!isBlank(realIp) && !"unknown".equalsIgnoreCase(realIp)) {
            return realIp;
        }
        return request.getRemoteAddr();
    }

    /**
     * 解析 extra_data，填充变更对象类型与变更前后数据
     * <p>约定结构：{"objectClass":"...","before":{...},"after":{...}}，解析失败时降级为只返回基础字段</p>
     *
     * @param extraData 额外信息 JSON
     * @param vo        详情对象
     */
    private void fillExtraData(String extraData, DataTracerDetailVO vo) {
        if (isBlank(extraData)) {
            return;
        }
        try {
            JsonNode json = OBJECT_MAPPER.readTree(extraData);
            vo.setObjectClass(json.path(EXTRA_OBJECT_CLASS).asText(null));
            vo.setBeforeData(toMap(json.get(EXTRA_BEFORE)));
            vo.setAfterData(toMap(json.get(EXTRA_AFTER)));
        } catch (Exception e) {
            log.warn("解析 extra_data 失败，extraData={}", extraData, e);
        }
    }

    /**
     * 把 JSON 节点转成 Map，非对象节点返回 null
     *
     * @param node JSON 节点
     * @return 转换结果
     */
    private Map<String, Object> toMap(JsonNode node) {
        if (node == null || !node.isObject()) {
            return null;
        }
        return OBJECT_MAPPER.convertValue(node, new TypeReference<Map<String, Object>>() {
        });
    }

    /**
     * 复制基础展示字段
     *
     * @param entity 实体
     * @param vo     列表展示对象
     */
    private void copyBaseFields(DataTracer entity, DataTracerVO vo) {
        vo.setDataTracerId(entity.getDataTracerId());
        vo.setBusinessId(entity.getBusinessId());
        vo.setBusinessType(entity.getBusinessType());
        vo.setBusinessTypeDesc(entity.getBusinessTypeDesc());
        vo.setOperateType(entity.getOperateType());
        vo.setOperateTypeDesc(entity.getOperateTypeDesc());
        vo.setOperateContent(entity.getOperateContent());
        vo.setOperatorId(entity.getOperatorId());
        vo.setOperatorName(entity.getOperatorName());
        vo.setOperatorType(entity.getOperatorType());
        vo.setOperatorTypeDesc(entity.getOperatorTypeDesc());
        vo.setIp(entity.getIp());
        vo.setCreateTime(entity.getCreateTime());
    }

    /**
     * 静默获取当前登录用户，无登录上下文时返回 null
     *
     * @return 当前用户
     */
    private UserDTO currentUserQuietly() {
        try {
            return userHolder.getCurrentUser();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 字符串转 Long，非法值返回 null
     *
     * @param value 字符串
     * @return 转换结果
     */
    private Long parseLong(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 按最大长度截断字符串
     *
     * @param value     原始字符串
     * @param maxLength 最大长度
     * @return 截断后的字符串
     */
    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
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
}
