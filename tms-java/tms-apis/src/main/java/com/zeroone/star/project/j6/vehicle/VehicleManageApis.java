package com.zeroone.star.project.j6.vehicle;

import com.zeroone.star.project.dto.j6.vehicle.VehicleAddDTO;
import com.zeroone.star.project.dto.j6.vehicle.VehicleModifyDTO;
import com.zeroone.star.project.query.j6.vehicle.VehicleBusinessModeQuery;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.VehicleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * <p>
 * 描述：车辆新增、修改接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 会走位的土豆雷
 * @version 1.0.0
 */
@Tag(name = "车辆管理", description = "车辆管理接口")
public interface VehicleManageApis {

    /**
     * 新增车辆档案
     *
     * @param addDTO 车辆新增数据
     * @return 新增车辆的简要信息
     */
    @Operation(summary = "添加车辆", description = "新增车辆档案（含基础信息、行驶证、道路运输证、挂靠信息、车主信息），保存后默认进入待审核状态")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "新增成功，返回新增车辆的简要信息"),
            @ApiResponse(responseCode = "400", description = "车牌号已存在或参数校验失败")
    })
    JsonVO<VehicleVO> addVehicle(VehicleAddDTO addDTO);

    /**
     * 修改车辆档案
     *
     * @param modifyDTO 车辆修改数据
     * @return 修改后车辆的简要信息
     */
    @Operation(summary = "修改车辆", description = "按车辆ID修改车辆档案，修改后重新进入待审核状态")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功，返回修改后车辆的简要信息"),
            @ApiResponse(responseCode = "400", description = "车辆不存在、车牌号重复或参数校验失败")
    })
    JsonVO<VehicleVO> modifyVehicle(VehicleModifyDTO modifyDTO);

    /**
     * 修改车辆经营方式
     *
     * @param query 经营方式修改参数
     * @return 修改后车辆的简要信息
     */
    @Operation(summary = "修改经营方式", description = "单独修改车辆的经营方式（内管/挂靠等），不影响其他档案信息")
    @Parameters({
            @Parameter(name = "vehicleId", description = "车辆ID", required = true, example = "1"),
            @Parameter(name = "businessMode", description = "经营方式：1内管 2挂靠", required = true, example = "1")
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功，返回修改后车辆的简要信息"),
            @ApiResponse(responseCode = "400", description = "车辆不存在或参数校验失败")
    })
    JsonVO<VehicleVO> modifyBusinessMode(VehicleBusinessModeQuery query);
}