package com.zeroone.star.login.entity.enterprise;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 企业实体，对应 t_oa_enterprise 表。
 */
@Data
@TableName("t_oa_enterprise")
public class Enterprise implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "enterprise_id", type = IdType.INPUT)
    private Long enterpriseId;
    private String enterpriseName;
    private String enterpriseLogo;
    private String domainName;
    private Integer platformFlag;
    private Integer type;
    private String accessKey;
    private String unifiedSocialCreditCode;
    private String networkFreightTransportCode;
    private String contact;
    private String contactPhone;
    private String email;
    private String province;
    private String provinceName;
    private String city;
    private String cityName;
    private String district;
    private String districtName;
    private String address;
    private String businessLicense;
    private String enterpriseShortName;
    private String websiteName;
    private String websiteDesc;
    private String beiAnNo;
    private Integer disabledFlag;
    private Integer deletedFlag;
    private Long createUserId;
    private String createUserName;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
