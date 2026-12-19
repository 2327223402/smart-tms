package com.zeroone.star.project.vo.j6.syslog;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 描述：单据操作记录的可选值集合（单据类型 / 操作类型 / 操作人类型）
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@Schema(description = "单据操作记录可选值集合，全部来源于数据字典")
public class DataTracerTypeOptionsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 单据类型选项
     */
    @Schema(description = "单据类型选项（数据字典 dataTracerBillType）", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<DictOptionVO> billTypes = new ArrayList<>();

    /**
     * 操作类型选项
     */
    @Schema(description = "操作类型选项（数据字典 dataTracerOperateType）", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<DictOptionVO> operateTypes = new ArrayList<>();

    /**
     * 操作人类型选项
     */
    @Schema(description = "操作人类型选项（数据字典 dataTracerOperatorType）", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<DictOptionVO> operatorTypes = new ArrayList<>();
}
