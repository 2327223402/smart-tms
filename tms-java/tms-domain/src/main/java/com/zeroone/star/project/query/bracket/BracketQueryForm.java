package com.zeroone.star.project.query.bracket;

import com.zeroone.star.project.query.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * <p>
 * 描述：挂车分页查询条件对象
 * <p>
 * 继承 PageQuery 后自动拥有 pageIndex（页码）和 pageSize（每页条数），
 * 因此这里只写"业务筛选字段"，分页参数不用重复定义。
 * </p>
 *
 * @author 岛
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "挂车分页查询条件")
public class BracketQueryForm extends PageQuery {

    @Schema(description = "关键字（挂车车牌号/创建人）", example = "C**31")
    private String keyword;

    @Schema(description = "挂车车牌号", example = "C**31")
    private String bracketNo;

    @Schema(description = "车辆型号", example = "重型集装箱半挂车")
    private String type;

    @Schema(description = "经营方式 1内管 2挂靠 3外派", example = "1")
    private Integer businessMode;

    @Schema(description = "审核状态 1待审核 2审核通过 3驳回", example = "1")
    private Integer auditStatus;

    @Schema(description = "车牌颜色代码", example = "2")
    private Integer plateColorCode;

    @Schema(description = "到期日期开始（交强险/商业险）", example = "2026-01-01")
    private LocalDate expireTimeStart;

    @Schema(description = "到期日期结束", example = "2026-12-31")
    private LocalDate expireTimeEnd;
}
