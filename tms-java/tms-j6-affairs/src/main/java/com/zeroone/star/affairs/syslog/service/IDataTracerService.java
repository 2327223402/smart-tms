package com.zeroone.star.affairs.syslog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroone.star.affairs.syslog.entity.DataTracer;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.syslog.DataTracerAddDTO;
import com.zeroone.star.project.query.j6.syslog.DataTracerQuery;
import com.zeroone.star.project.vo.j6.syslog.DataTracerDetailVO;
import com.zeroone.star.project.vo.j6.syslog.DataTracerTypeOptionsVO;
import com.zeroone.star.project.vo.j6.syslog.DataTracerVO;

/**
 * <p>
 * 描述：单据操作记录服务接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
public interface IDataTracerService extends IService<DataTracer> {

    /**
     * 条件 + 分页查询单据操作记录
     *
     * @param query 查询条件
     * @return 分页数据，无数据时返回空列表且 total = 0
     */
    PageDTO<DataTracerVO> queryOperateRecordPage(DataTracerQuery query);

    /**
     * 查询单据操作记录详情
     *
     * @param dataTracerId 操作记录主键
     * @return 详情数据，记录不存在时返回 null
     */
    DataTracerDetailVO queryOperateRecordDetail(Long dataTracerId);

    /**
     * 查询单据类型、操作类型、操作人类型的可选值（全部来源于数据字典）
     *
     * @return 可选值集合
     */
    DataTracerTypeOptionsVO queryTypeOptions();

    /**
     * 写入单据操作记录，写入异常只记录日志不外抛，避免影响主业务
     *
     * @param addDTO 操作记录数据
     */
    void saveOperateRecord(DataTracerAddDTO addDTO);
}
