package com.zeroone.star.project.components.user;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 描述：用户数据
 * FIXME 此类需要根据实际业务需求来添加字段
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 阿伟学长
 * @version 1.0.0
 */
@Data
@Builder
public class UserDTO {
    /**
     * 用户编号
     */
    private String id;
    /**
     * 用户名称
     */
    private String username;
    /**
     * 用户姓名
     */
    private String actualName;
    /**
     * 性别 0男 1女 2其他
     */
    private Integer gender;
    /**
     * 手机号码
     */
    private String phone;
    /**
     * 是否启用
     */
    private Byte isEnabled;
    /**
     * 用户拥有角色列表
     */
    private List<String> roles;
    /**
     * 用户所属企业编号
     */
    private Long enterpriseId;
    /**
     * 所属企业名称
     */
    private String enterpriseName;
    /**
     * 用户类型 1 员工 2 司机 3 货主
     */
    private Integer userType;
    /**
     * 用户类型描述
     */
    private String userTypeDesc;
}
