package com.zeroone.star.project.vo.j6.team;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 车队列表中的一条记录。
 * 列表页用它渲染表格。点击车队名称后，前端会用车队 ID 请求详情。
 *
 * @author nono
 * @since 2026-11-16
 * @version 1.0.0
 */
@Data // 由 Lombok 生成 getter 和 setter 等常用方法。
@Schema(description = "车队列表中的一条记录")
public class FleetListVO {

    /** 车队唯一编号。点击名称查详情、勾选车队批量分配负责人时都会用到。 */
    @Schema(description = "车队 ID", example = "2")
    private Long fleetId;

    /** 显示在列表的「车队名称」列，前端可以把它渲染成详情链接。 */
    @Schema(description = "车队名称", example = "测试车队")
    private String fleetName;

    /** 车队长的姓名。前端将姓名和联系方式拼在同一列展示。 */
    @Schema(description = "车队长姓名", example = "张三")
    private String captainName;



    /** 列表只接收脱敏后的联系方式。使用字符串可以保留星号。 */
    @Schema(description = "脱敏后的车队长联系方式", example = "132****0001")
    private String captainPhone;

    /** 列表只接收脱敏后的身份证号。示例中的星号由后续脱敏逻辑生成。 */
    @Schema(description = "脱敏后的车队长身份证号", example = "410***********1234")
    private String captainIdCard;

    /** 注册地址的省份名称。列表展示时使用可读的名称。 */
    @Schema(description = "省份名称", example = "河南省")
    private String provinceName;

    /** 注册地址的城市名称，可与省份名称一起展示。 */
    @Schema(description = "城市名称", example = "洛阳市")
    private String cityName;

    /** 注册地址的区县名称。有值时可以拼到城市名称后面。 */
    @Schema(description = "区县名称")
    private String districtName;

    /** 审核状态编码。前端根据编码显示对应的状态标签。 */
    @Schema(description = "审核状态：1 待审核，2 审核通过，3 审核驳回", example = "2")
    private Integer auditStatus;

    /** 显示在「创建人」列的是名字，所以这里返回名称。 */
    @Schema(description = "创建人", example = "测试员")
    private String createUserName;

    /** 创建时间精确到时分秒，因此使用 LocalDateTime。 */
    @Schema(description = "创建时间", example = "2026-11-14T19:50:54")
    private LocalDateTime createTime;
}