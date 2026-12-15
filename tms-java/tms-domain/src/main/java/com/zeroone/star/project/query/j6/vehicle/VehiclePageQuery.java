package com.zeroone.star.project.query.j6.vehicle;

import com.zeroone.star.project.query.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 车辆分页查询参数
 * </p>
 *
 * @author Guuuy
 * @since 2026-11-16
 */
@Data
@Schema(description = "车辆分页查询对象")
public class VehiclePageQuery extends PageQuery {

    /**
     * 审核状态 1待审核  2审核通过  3审核驳回
     */
    @Schema(description = "审核状态", example = "1")
    @Range(min = 1, max = 3, message = "审核状态必须在1到3之间")
    private Integer auditStatus;

    /**
     * 经营方式
     */
    @Schema(description = "经营方式", example = "1")
    private Integer businessMode;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间列表")
    private List<LocalDateTime> createTime;

    /**
     * 创建时间结束
     */
    @Schema(description = "创建时间结束", example = "2026-12-12")
    private LocalDateTime createEndTime;

    /**
     * 创建时间开始
     */
    @Schema(description = "创建时间开始", example = "2026-12-12")
    private LocalDateTime createStartTime;

    /**
     * 禁用状态：0没禁用，1禁用
     */
    @Schema(description = "禁用状态", example = "0")
    @Range(min = 0, max = 1, message = "禁用状态必须在0到1之间")
    private Integer disabledFlag;

    /**
     * 企业id列表
     */
    @Schema(description = "企业id列表")
    private List<Long> enterpriseIdList;

    /**
     * 所属人性质
     */
    @Schema(description = "所属人性质", example = "1")
    private Integer ownerType;

    /**
     * 挂靠到期时间
     */
    @Schema(description = "挂靠到期时间列表")
    private List<LocalDateTime> relyEnterpriseExpireDate;

    /**
     * 挂靠到期时间结束
     */
    @Schema(description = "挂靠到期时间结束", example = "2026-12-12")
    private LocalDateTime relyEnterpriseEndTime;
    /**
     * 挂靠到期时间开始
     */
    @Schema(description = "挂靠到期时间开始", example = "2026-12-12")
    private LocalDateTime relyEnterpriseStartTime;

    /**
     * 道路运输证到期时间
     */
    @Schema(description = "道路运输证到期时间列表")
    private List<LocalDateTime> roadTransportCertificateExpireDate;

    @Schema(description = "道路运输证到期时间结束", example = "2026-12-12")
    private LocalDateTime roadTransportCertificateExpireDateEndTime;

    @Schema(description = "道路运输证到期时间开始", example = "2026-12-12")
    private LocalDateTime roadTransportCertificateExpireDateStartTime;

    /**
     * 车辆审验到期时间
     */
    @Schema(description = "车辆审验到期时间列表")
    private List<LocalDateTime> vehicleAuditExpireDate;

    @Schema(description = "车辆审验到期时间结束", example = "2026-12-12")
    private LocalDateTime vehicleAuditExpireEndTime;

    @Schema(description = "车辆审验到期时间开始", example = "2026-12-12")
    private LocalDateTime vehicleAuditExpireStartTime;

    /**
     * 车辆类型代码
     */
    @Schema(description = "车辆类型代码", example = "Q11")
    private String vehicleType;

    /**
     * 车牌号关键字
     */
    @Schema(description = "车牌号关键字", example = "豫C")
    private String vehicleKeyWords;
}
