package com.zeroone.star.project.dto.j6.team;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 描述：新建车队，填写相关信息
 * </p>
 *
 * @author 椰鱼粥
 * @version 1.0.0
 */
@Data
@Schema(description = "添加车队数据传输对象")
public class FleetAddDTO implements Serializable {

    /**
     * 车队名称（必填）
     */
    @Schema(description = "车队名称", example = "智运一号车队")
    @NotBlank(message = "车队名称不能为空")
    @Size(max = 200, message = "车队名称不能超过200个字符")
    private String fleetName;

    /**
     * 速记码（业务必填，数据库没要求填，可对@NotBlank进行操作）
     */
    @Schema(description = "速记码", example = "ZY001")
    @NotBlank(message = "速记码不能为空")
    @Size(max = 100, message = "速记码不能超过100个字符")
    private String shorthandCode;

    /**
     * 车队长名称
     */
    @Schema(description = "车队长名称", example = "张三")
    @Size(max = 100, message = "车队长名称不能超过100个字符")
    private String captainName;

    /**
     * 车队长联系方式
     */
    @Schema(description = "车队长联系方式", example = "13800138000")
    @Size(max = 100, message = "车队长联系方式不能超过100个字符")
    private String captainPhone;

    /**
     * 车队长身份证号
     */
    @Schema(description = "车队长身份证号", example = "110105199001011234")
    @Size(max = 100, message = "车队长身份证号不能超过100个字符")
    private String captainIdCard;

    /**
     * 身份证人像面URL
     */
    @Schema(description = "身份证(人像面)URL", example = "https://oss.com/img1.jpg")
    @Size(max = 200, message = "身份证人像面URL不能超过200个字符")
    private String captainIdCardBackPic;

    /**
     * 身份证国徽面URL
     */
    @Schema(description = "身份证(国徽面)URL", example = "https://oss.com/img2.jpg")
    @Size(max = 200, message = "身份证国徽面URL不能超过200个字符")
    private String captainIdCardFrontPic;

    /**
     * 省份编码（
     */
    @Schema(description = "省份编码", example = "110000")
    @Size(max = 100, message = "省份编码不能超过100个字符")
    private String province;

    /**
     * 省份名称
     */
    @Schema(description = "省份名称", example = "北京市")
    @Size(max = 100, message = "省份名称不能超过100个字符")
    private String provinceName;

    /**
     * 城市编码
     */
    @Schema(description = "城市编码", example = "110100")
    @Size(max = 100, message = "城市编码不能超过100个字符")
    private String city;

    /**
     * 城市名称
     */
    @Schema(description = "城市名称", example = "北京市")
    @Size(max = 100, message = "城市名称不能超过100个字符")
    private String cityName;

    /**
     * 区县编码
     */
    @Schema(description = "区县编码", example = "110101")
    @Size(max = 100, message = "区县编码不能超过100个字符")
    private String district;

    /**
     * 区县名称
     */
    @Schema(description = "区县名称", example = "东城区")
    @Size(max = 100, message = "区县名称不能超过100个字符")
    private String districtName;

    /**
     * 负责人ID
     */
    @Schema(description = "负责人ID", example = "10001")
    @Positive(message = "负责人ID必须为正数")
    private Long managerId;

    /**
     * 备注
     */
    @Schema(description = "备注", example = "暂无")
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;

    /**
     * 银行卡信息列表（传入时对每张银行卡字段进行级联校验）
     */
    @Valid
    @Schema(description = "银行卡信息列表")
    private List<@NotNull(message = "银行卡信息不能为空") FleetBankDTO> bankList;
}
