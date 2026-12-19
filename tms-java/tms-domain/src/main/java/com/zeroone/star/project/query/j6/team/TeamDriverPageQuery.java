package com.zeroone.star.project.query.j6.team;

import com.zeroone.star.project.query.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <p>
 * 描述：车队司机列表分页查询对象
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 等待幸福
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
public class TeamDriverPageQuery extends PageQuery {

    /**
     * 车队ID（必填）
     */
    @NotNull(message = "车队ID不能为空")
    @Schema(description = "车队ID（必填）", example = "1001", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long fleetId;

    /**
     * 关键字（司机姓名/手机号/创建人模糊匹配）
     */
    @Schema(description = "关键字，按司机姓名/手机号/创建人模糊匹配（可选）", example = "张三")
    private String keyWords;
}
