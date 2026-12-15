package com.zeroone.star.project.query.j6.team;

import com.zeroone.star.project.query.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
/**
 * 车队列表的分页查询参数。
 * 前端通过它传入筛选条件、页码和每页条数。
 *
 * @author nono
 * @since 2026-11-16
 * @version 1.0.0
 */

@Getter
@Setter
@Schema(description = "车队列表分页查询条件")
public class FleetPageQuery extends PageQuery {

    public FleetPageQuery() {
        setPageIndex(1);
        setPageSize(15);
    }

    @Schema(description = "关键字，可查车队名称、车队长、联系方式或创建人", example = "测试车")
    private String keyword;

    @Schema(description = "注册地址省份编码")
    private String province;

    @Schema(description = "注册地址城市编码")
    private String city;

    @Schema(description = "审核状态：1 待审核，2 审核通过，3 审核驳回", example = "2")
    private Integer auditStatus;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "创建开始日期（含当天）", example = "2026-11-14")
    private LocalDate createStartDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "创建结束日期（含当天）", example = "2026-11-15")
    private LocalDate createEndDate;
}