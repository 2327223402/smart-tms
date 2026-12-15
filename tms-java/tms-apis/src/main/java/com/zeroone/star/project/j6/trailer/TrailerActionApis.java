package com.zeroone.star.project.j6.trailer;

import com.zeroone.star.project.dto.j6.trailer.*;
import com.zeroone.star.project.vo.JsonVO;
import org.springframework.validation.annotation.Validated;

/**
 * <p>
 * 描述：TrailerActionApis 接口
 * </p>
 *
 * @author Eureka
 * @version 1.0.0
 */
public interface TrailerActionApis {

    /**
     * 挂车批量审核
     *
     * @param trailerAuditDTO 挂车审核参数
     * @return 审核结果
     */
    JsonVO<Void> batchAudit(TrailerAuditDTO trailerAuditDTO);

    /**
     * 批量分配挂车
     *
     * @param trailerAssignDTO 挂车分配参数
     * @return 批量分配结果
     */
    JsonVO<Void> batchAssign(TrailerAssignDTO trailerAssignDTO);


    /**
     * 批量删除
     *
     * @param trailerIdsDTO 挂车ID集合参数
     * @return 统一返回结果
     */
    JsonVO<Void> batchDelete(TrailerIdsDTO trailerIdsDTO);

    /**
     * 添加挂车
     *
     * @param addDTO 挂车新增参数
     * @return 新增后的挂车信息
     */
    JsonVO<com.zeroone.star.project.vo.j6.trailer.TrailerVO> addTrailer(@Validated TrailerAddDTO addDTO);

    /**
     * 修改挂车
     *
     * @param modifyDTO 挂车修改参数
     * @return 修改后的挂车信息
     */
    JsonVO<com.zeroone.star.project.vo.j6.trailer.TrailerVO> modifyTrailer(@Validated TrailerModifyDTO modifyDTO);

    /**
     * 修改挂车经营方式（支持批量）
     *
     * @param businessModeDTO 修改参数
     * @return 操作结果
     */
    JsonVO<Void> modifyBusinessMode(@Validated TrailerBusinessModeDTO businessModeDTO);
}
