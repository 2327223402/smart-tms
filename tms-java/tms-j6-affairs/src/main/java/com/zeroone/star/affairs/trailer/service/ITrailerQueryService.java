package com.zeroone.star.affairs.trailer.service;

import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.bracket.BracketDetailDTO;
import com.zeroone.star.project.dto.bracket.BracketExportVO;
import com.zeroone.star.project.query.bracket.BracketQueryForm;
import com.zeroone.star.project.vo.bracket.BracketVO;

import java.util.List;

/**
 * <p>
 * 描述：挂车查询业务接口
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-trailer 迁入，方法签名保持不变。
 * </p>
 *
 * @author 岛
 * @version 1.0.0
 */
public interface ITrailerQueryService {

    /**
     * 分页查询挂车列表
     *
     * @param form 查询条件（含分页查询）
     * @return 分页结果
     */
    PageDTO<BracketVO> queryPage(BracketQueryForm form);

    /**
     * 查询挂车详情
     *
     * @param bracketId 挂车ID
     * @return 详情，不存在返回 null
     */
    BracketDetailDTO queryDetail(Long bracketId);

    /**
     * 导出用：同列表条件，但不分页
     *
     * @param form 查询条件
     * @return 导出数据集合
     */
    List<BracketExportVO> queryForExport(BracketQueryForm form);
}
