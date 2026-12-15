package com.zeroone.star.project.dto.j6.vehicle;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class VehicleTypeDTO {

    @Schema(description = "字典值ID", example = "1")
    private Long dictValueId;
    @Schema(description = "字典键ID", example = "1")
    private Long dictKeyId;
    @Schema(description = "值编码", example = "Q11")
    private String valueCode;
    @Schema(description = "值名称", example = "重型半挂牵引车")
    private String valueName;
    @Schema(description = "排序", example = "1")
    private Integer sort;
    @Schema(description = "备注", example = "备注")
    private String remark;
}
