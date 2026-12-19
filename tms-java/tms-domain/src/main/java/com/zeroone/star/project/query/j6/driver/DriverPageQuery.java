package com.zeroone.star.project.query.j6.driver;

import com.zeroone.star.project.query.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <p>
 * 描述：司机分页查询对象，字段与参考系统司机管理列表页的筛选项一一对应
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "司机分页查询对象")
public class DriverPageQuery extends PageQuery {

    /**
     * 单页最大条数，防止一次拉取过多数据
     */
    private static final long MAX_PAGE_SIZE = 200L;

    /**
     * 未传分页大小时的默认每页条数，与参考系统列表默认值一致
     */
    private static final long DEFAULT_PAGE_SIZE = 15L;

    /**
     * 分页参数给默认值，避免不传 pageIndex/pageSize 时触发 PageQuery 的最小值校验。
     */
    public DriverPageQuery() {
        super.setPageIndex(1L);
        super.setPageSize(DEFAULT_PAGE_SIZE);
    }

    /**
     * 页码缺省为 1，保证不传分页参数时不会触发 PageQuery 的最小值校验。
     *
     * @param pageIndex 页码
     */
    @Override
    public void setPageIndex(long pageIndex) {
        super.setPageIndex(pageIndex <= 0 ? 1 : pageIndex);
    }

    /**
     * 分页大小缺省为 15，并限制单页最大 200 条。
     *
     * @param pageSize 每页条数
     */
    @Override
    public void setPageSize(long pageSize) {
        super.setPageSize(pageSize <= 0 ? DEFAULT_PAGE_SIZE : Math.min(pageSize, MAX_PAGE_SIZE));
    }

    @Schema(description = "关键字，按司机姓名/手机号/身份证号/创建人模糊匹配", example = "张三")
    private String keyWords;

    @Schema(description = "司机姓名（模糊匹配，保留兼容）", example = "张")
    private String driverName;

    @Schema(description = "司机手机号（模糊匹配，保留兼容）", example = "13800138000")
    private String telephone;

    @Schema(description = "经营方式：1内管车 2挂靠车 3外派车，不传查询全部", example = "1")
    @Min(value = 1, message = "经营方式取值错误")
    @Max(value = 3, message = "经营方式取值错误")
    private Integer businessMode;

    @Schema(description = "关联车辆ID，按 t_driver_vehicle 关联关系过滤", example = "30001")
    private Long vehicleId;

    @Schema(description = "身份证号（对应 t_driver.driving_license，模糊匹配）", example = "410000")
    private String idCardNo;

    @Schema(description = "身份证有效期筛选区间-开始日期，作用于有效期结束日期", example = "2026-01-01")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate idCardValidStartDate;

    @Schema(description = "身份证有效期筛选区间-结束日期，作用于有效期结束日期", example = "2026-12-31")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate idCardValidEndDate;

    @Schema(description = "审核状态：1待审核 2审核通过 3审核驳回", example = "1")
    @Min(value = 1, message = "审核状态取值错误")
    @Max(value = 3, message = "审核状态取值错误")
    private Integer auditStatus;

    @Schema(description = "状态：1启用 2禁用", example = "1")
    @Min(value = 1, message = "状态取值错误")
    @Max(value = 2, message = "状态取值错误")
    private Integer status;

    @Schema(description = "创建人类型", example = "1")
    private Integer createUserType;

    @Schema(description = "创建人ID", example = "20001")
    private Long createUserId;

    @Schema(description = "创建时间-开始", example = "2026-11-01 00:00:00")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createStartTime;

    @Schema(description = "创建时间-结束", example = "2026-11-30 23:59:59")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createEndTime;
}
