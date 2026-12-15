package com.zeroone.star.project.vo.bracket;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 描述：挂车列表行数据（VO = View Object，只放页面要显示的字段）
 * <p>
 * 为什么不直接把数据库实体 Bracket 返回给前端：
 * 实体里有 deleted_flag、create_user_id 这类内部字段，暴露出去既不安全也没意义。
 * </p>
 *
 * @author 岛
 * @version 1.0.0
 */
@Data
@Schema(description = "挂车列表行数据")
public class BracketVO implements Serializable {

    @Schema(description = "挂车ID", example = "6")
    private Long bracketId;

    @Schema(description = "挂车车牌号", example = "C**31")
    private String bracketNo;

    @Schema(description = "车辆型号", example = "重型集装箱半挂车")
    private String type;

    @Schema(description = "经营方式 1内管 2挂靠 3外派", example = "1")
    private Integer businessMode;

    @Schema(description = "重量(kg)", example = "445.00")
    private BigDecimal weight;

    @Schema(description = "载重(kg)", example = "123.00")
    private BigDecimal tonnage;

    @Schema(description = "审核状态 1待审核 2审核通过 3驳回", example = "2")
    private Integer auditStatus;

    @Schema(description = "负责人ID", example = "12")
    private Long managerId;

    @Schema(description = "负责人姓名（需关联员工表）", example = "蔡武")
    private String managerName;

    @Schema(description = "交强险到期时间")
    private LocalDateTime expireTime;

    @Schema(description = "创建人", example = "智运")
    private String createUserName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
