package com.zeroone.star.project.vo.j6.syslog;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 描述：数据字典选项（编码 + 名称）
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "数据字典选项")
public class DictOptionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 字典编码（t_dict_value.value_code）
     */
    @Schema(description = "字典编码", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    /**
     * 字典名称（t_dict_value.value_name）
     */
    @Schema(description = "字典名称", example = "挂车", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
}
