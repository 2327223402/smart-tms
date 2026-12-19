package com.zeroone.star.project.dto.j6.syslog;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 描述：单据操作记录写入数据对象
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@Schema(description = "单据操作记录写入数据对象")
public class DataTracerAddDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 单据ID（车辆ID、挂车ID、司机ID、车队ID）
     */
    @Schema(description = "单据ID", example = "88250", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "单据ID不能为空")
    private Long businessId;

    /**
     * 单据类型编码，取自数据字典 dataTracerBillType 的 value_code
     */
    @Schema(description = "单据类型编码（数据字典 dataTracerBillType）", example = "2",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "单据类型不能为空")
    private Integer businessType;

    /**
     * 操作类型编码，取自数据字典 dataTracerOperateType 的 value_code
     */
    @Schema(description = "操作类型编码（数据字典 dataTracerOperateType）：1新增 2修改 3删除 4审核 5分配负责人 6启用/停用 7绑定 8解绑",
            example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "操作类型不能为空")
    private Integer operateType;

    /**
     * 操作内容
     */
    @Schema(description = "操作内容", example = "修改挂车车牌号：豫C8888挂")
    private String operateContent;

    /**
     * 变更差异（统一 diff 文本，前端可用 diff2html 渲染）
     */
    @Schema(description = "变更差异，统一 diff 文本", example = "- 豫C8888挂\n+ 豫C9999挂")
    private String diff;

    /**
     * 额外信息（JSON 串，约定结构 {"objectClass":"...","before":{...},"after":{...}}）
     */
    @Schema(description = "额外信息，JSON 串，含变更前/后对象与 objectClass",
            example = "{\"objectClass\":\"com.zeroone.star.affairs.trailer.entity.Bracket\"}")
    private String extraData;

    /**
     * 操作人ID（服务端已从登录凭证注入，通常无需传入）
     */
    @Schema(description = "操作人ID，服务端从登录凭证注入时可不传", example = "1001")
    private Long operatorId;

    /**
     * 操作人名称（服务端已从登录凭证注入，通常无需传入）
     */
    @Schema(description = "操作人名称，服务端从登录凭证注入时可不传", example = "王志强")
    private String operatorName;

    /**
     * 操作人类型编码，取自数据字典 dataTracerOperatorType 的 value_code
     */
    @Schema(description = "操作人类型编码（数据字典 dataTracerOperatorType）：1员工 2司机 3货主 4系统", example = "1")
    private Integer operatorType;
}
