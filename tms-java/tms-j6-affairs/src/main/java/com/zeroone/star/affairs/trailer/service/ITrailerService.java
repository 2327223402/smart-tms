package com.zeroone.star.affairs.trailer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroone.star.affairs.trailer.entity.Bracket;
import com.zeroone.star.project.dto.j6.trailer.TrailerActionResult;
import com.zeroone.star.project.dto.j6.trailer.TrailerAddDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerAssignDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerAuditDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerBusinessModeDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerIdsDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerModifyDTO;
import com.zeroone.star.project.vo.j6.trailer.TrailerVO;

/**
 * <p>
 * 描述：挂车批量操作业务接口
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-trailer 迁入。原实现操作的是 t_bracket 表（Bracket 实体），
 * 因此泛型由 Trailer 统一为 Bracket，避免与查询侧出现两套表映射。
 * </p>
 *
 * @author Eureka
 * @version 1.0.0
 */
public interface ITrailerService extends IService<Bracket> {

    /**
     * 批量审核挂车
     *
     * @param trailerAuditDTO 挂车审核参数
     * @return 批量审核结果
     */
    TrailerActionResult batchAudit(TrailerAuditDTO trailerAuditDTO);

    /**
     * 挂车批量分配
     *
     * @param trailerAssignDTO 挂车分配参数
     * @return 批量分配结果
     */
    TrailerActionResult batchAssign(TrailerAssignDTO trailerAssignDTO);

    /**
     * 批量删除挂车
     *
     * @param trailerIdsDTO 挂车ID集合
     * @return 删除结果
     */
    TrailerActionResult batchDelete(TrailerIdsDTO trailerIdsDTO);

    /**
     * 新增挂车，保存后进入待审核状态。
     *
     * @param addDTO 新增参数
     * @return 新增后的挂车视图对象
     */
    TrailerVO addTrailer(TrailerAddDTO addDTO);

    /**
     * 修改挂车，修改后重新进入待审核状态。
     *
     * @param modifyDTO 修改参数
     * @return 修改后的挂车视图对象
     */
    TrailerVO modifyTrailer(TrailerModifyDTO modifyDTO);

    /**
     * 修改挂车经营方式（支持批量）。
     *
     * @param businessModeDTO 经营方式修改参数
     * @return 是否有记录被更新
     */
    boolean modifyBusinessMode(TrailerBusinessModeDTO businessModeDTO);
}
