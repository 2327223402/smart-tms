package com.zeroone.star.oauth2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 企业登录状态实体，对应 t_oa_enterprise 表。
 */
@Data
@TableName("t_oa_enterprise")
public class Enterprise implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "enterprise_id", type = IdType.INPUT)
    private Long enterpriseId;
    private String enterpriseName;
    private Integer disabledFlag;
    private Integer deletedFlag;
}
