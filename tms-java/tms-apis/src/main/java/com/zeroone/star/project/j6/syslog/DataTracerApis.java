package com.zeroone.star.project.j6.syslog;

import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.syslog.DataTracerAddDTO;
import com.zeroone.star.project.query.j6.syslog.DataTracerQuery;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.syslog.DataTracerDetailVO;
import com.zeroone.star.project.vo.j6.syslog.DataTracerTypeOptionsVO;
import com.zeroone.star.project.vo.j6.syslog.DataTracerVO;

/**
 * <p>
 * 描述：单据操作记录接口定义（系统日志 - 单据操作追踪）
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
public interface DataTracerApis {

    /**
     * 分页查询单据操作记录
     * <p>对应接口：GET /data/tracer/log/query</p>
     * <p>各业务详情页（车辆详情、挂车详情、司机详情、车队详情）统一使用本接口，
     * 按单据类型 + 单据ID 过滤即可拿到该单据的全部操作记录。</p>
     *
     * @param query 查询条件（单据类型、单据ID、操作类型、操作人、时间范围、分页）
     * @return 单据操作记录分页数据，无数据时返回空列表且 total = 0
     */
    JsonVO<PageDTO<DataTracerVO>> queryOperateRecordPage(DataTracerQuery query);

    /**
     * 查询单据操作记录详情
     * <p>对应接口：GET /data/tracer/extData/{dataTracerId}</p>
     *
     * @param dataTracerId 操作记录主键
     * @return 操作记录详情，含变更差异与变更前后对象；记录不存在时返回业务错误码
     */
    JsonVO<DataTracerDetailVO> queryOperateRecordDetail(Long dataTracerId);

    /**
     * 查询单据类型、操作类型的可选值（来源于数据字典）
     * <p>对应接口：GET /data/tracer/type/options</p>
     * <p>前端下拉框直接使用本接口返回的编码与名称，新增字典项无需改代码。</p>
     *
     * @return 单据类型与操作类型的字典选项
     */
    JsonVO<DataTracerTypeOptionsVO> queryTypeOptions();

    /**
     * 新增单据操作记录
     * <p>对应接口：POST /data/tracer/log/add</p>
     * <p>业务服务在保存、更新、删除、审核成功后调用。单据类型名称、操作类型名称由服务端
     * 依据数据字典翻译，操作人信息由服务端从登录凭证注入（入参优先级更高），
     * 写入异常只记录日志，不影响主业务。</p>
     *
     * @param addDTO 操作记录数据
     * @return 新增结果
     */
    JsonVO<String> saveOperateRecord(DataTracerAddDTO addDTO);
}
