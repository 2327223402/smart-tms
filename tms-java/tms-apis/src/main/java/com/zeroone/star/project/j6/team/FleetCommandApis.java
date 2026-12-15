package com.zeroone.star.project.j6.team;

import com.zeroone.star.project.dto.j6.team.FleetAssignManagerDTO;
import com.zeroone.star.project.vo.JsonVO;
import jakarta.validation.Valid;

/**
 * 车队操作接口，定义修改车队资料的请求和返回结构。
 *
 * @author nono
 * @since 2026-11-16
 * @version 1.0.0
 */
public interface FleetCommandApis {

    /**
     * 将同一名负责人分配给所选的一支或多支车队。
     *
     * @param dto 选中的车队 ID 列表和要分配的负责人 ID
     * @return 统一响应，全部车队分配成功时 data 为 true
     */
    JsonVO<Boolean> assignManager(@Valid FleetAssignManagerDTO dto);
}