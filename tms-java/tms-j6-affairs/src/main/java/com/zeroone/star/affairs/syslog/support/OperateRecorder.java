package com.zeroone.star.affairs.syslog.support;

import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.service.IDataTracerService;
import com.zeroone.star.project.dto.j6.syslog.DataTracerAddDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Objects;

/**
 * <p>
 * 描述：单据操作记录写入门面，供各业务模块在写操作成功后调用
 * </p>
 * <p>单据类型名称、操作类型名称由服务端按数据字典翻译，业务代码只需要传编码；
 * 写入异常在内部吞掉，绝不影响主业务。</p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Slf4j
@Component
public class OperateRecorder {

    @Resource
    private IDataTracerService dataTracerService;

    /**
     * 记录一条单据操作
     *
     * @param billType    单据类型
     * @param operateType 操作类型
     * @param businessId  单据ID
     * @param content     操作内容
     */
    public void record(BillType billType, OperateType operateType, Long businessId, String content) {
        record(billType, operateType, businessId, content, null, null);
    }

    /**
     * 记录一条单据操作（含差异化信息）
     *
     * @param billType    单据类型
     * @param operateType 操作类型
     * @param businessId  单据ID
     * @param content     操作内容
     * @param diff        变更差异
     * @param extraData   额外信息 JSON
     */
    public void record(BillType billType, OperateType operateType, Long businessId,
                       String content, String diff, String extraData) {
        if (billType == null || operateType == null || businessId == null) {
            return;
        }
        try {
            DataTracerAddDTO addDTO = new DataTracerAddDTO();
            addDTO.setBusinessId(businessId);
            addDTO.setBusinessType(billType.getCode());
            addDTO.setOperateType(operateType.getCode());
            addDTO.setOperateContent(content);
            addDTO.setDiff(diff);
            addDTO.setExtraData(extraData);
            dataTracerService.saveOperateRecord(addDTO);
        } catch (Exception e) {
            log.error("记录单据操作失败，billType={}, operateType={}, businessId={}",
                    billType, operateType, businessId, e);
        }
    }

    /**
     * 批量记录同一种操作（批量审核、批量删除、批量分配负责人等），每条单据各留一条记录
     *
     * @param billType    单据类型
     * @param operateType 操作类型
     * @param businessIds 单据ID集合
     * @param content     操作内容
     */
    public void recordBatch(BillType billType, OperateType operateType,
                            Collection<Long> businessIds, String content) {
        if (businessIds == null || businessIds.isEmpty()) {
            return;
        }
        businessIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .forEach(businessId -> record(billType, operateType, businessId, content));
    }
}
