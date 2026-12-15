package com.zeroone.star.project.dto.bracket;

import com.zeroone.star.project.vo.bracket.BracketVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 描述：挂车详情数据对象
 * <p>
 * 继承 BracketVO 复用列表字段，再补充"只有详情页才看"的证件类字段。
 * 这样列表接口返回 BracketVO，详情接口返回 BracketDetailDTO，字段不会重复定义。
 * </p>
 *
 * @author 岛
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "挂车详情数据")
public class BracketDetailDTO extends BracketVO {

    @Schema(description = "速记码", example = "124")
    private String shorthandCode;

    @Schema(description = "使用性质", example = "公用")
    private String nature;

    @Schema(description = "实际所属人", example = "张无忌")
    private String owner;

    @Schema(description = "所属人性质", example = "1")
    private Integer ownerType;

    @Schema(description = "住址")
    private String address;

    @Schema(description = "车辆识别代号", example = "C231")
    private String vin;

    @Schema(description = "车牌颜色代码", example = "2")
    private Integer plateColorCode;

    @Schema(description = "行驶证正本照片地址")
    private String drivingLicensePic;

    @Schema(description = "行驶证正本附件")
    private String drivingLicenseAttachment;

    @Schema(description = "行驶证副本照片地址")
    private String drivingLicenseEctypePic;

    @Schema(description = "行驶证副本附件")
    private String drivingLicenseEctypeAttachment;

    @Schema(description = "发证机关")
    private String issuingOrganizations;

    @Schema(description = "注册日期")
    private LocalDateTime registerTime;

    @Schema(description = "发证日期")
    private LocalDateTime issueTime;

    @Schema(description = "审核备注")
    private String auditRemark;

    @Schema(description = "备注")
    private String remark;
}
