package com.zeroone.star.project.vo.login;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录页企业公开展示信息。
 */
@Data
@Schema(description = "登录页企业公开展示信息")
public class LoginEnterpriseVO {

    @Schema(description = "企业ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long enterpriseId;

    @Schema(description = "企业名称", example = "零壹物流", requiredMode = Schema.RequiredMode.REQUIRED)
    private String enterpriseName;

    @Schema(description = "企业简称", example = "零运")
    private String enterpriseShortName;

    @Schema(description = "企业Logo地址")
    private String enterpriseLogo;

    @Schema(description = "域名列表，多个域名以逗号分隔")
    private String domainName;

    @Schema(description = "企业类型 1非网络货运平台企业 2网络货运平台企业", example = "1")
    private Integer type;

    @Schema(description = "站点名称")
    private String websiteName;

    @Schema(description = "站点描述")
    private String websiteDesc;
}
