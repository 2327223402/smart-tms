package com.zeroone.star.project.j6.vehicle;


import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.vehicle.VehicleDTO;
import com.zeroone.star.project.query.j6.vehicle.VehiclePageQuery;
import com.zeroone.star.project.vo.JsonVO;
import jakarta.servlet.ServletRequest;
import org.springframework.http.ResponseEntity;

/**
 * <p>
 * 描述：车辆查询、导出接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author Guuuy
 * @version 1.0.0
 */
public interface VehicleQueryApis {

    /**
     * 根据条件对车辆表进行分页查询
     * @param query 车辆分页查询对象
     * @return 分页查询数据
     */
    JsonVO<PageDTO<VehicleDTO>> queryVehiclePage(VehiclePageQuery query);

    /**
     * 根据id查询车辆信息
     * @param id 车辆id
     * @return 车辆信息
     */
    JsonVO<VehicleDTO> queryById(Long id);

    /**
     * 导出车辆信息Excel
     * @param query 车辆分页查询对象
     */
    ResponseEntity<byte[]> export(VehiclePageQuery query);
}
