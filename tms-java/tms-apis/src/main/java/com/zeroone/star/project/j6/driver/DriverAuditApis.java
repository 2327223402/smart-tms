package com.zeroone.star.project.j6.driver;

import com.zeroone.star.project.dto.j6.driver.DriverAuditBatchDTO;
import com.zeroone.star.project.dto.j6.driver.DriverAuditDTO;
import com.zeroone.star.project.vo.JsonVO;

public interface DriverAuditApis {
    /**
     * 司机审核
     * @param auditDTO 审核数据
     * @return 审核结果
     */
    JsonVO<String> auditDriver(DriverAuditDTO auditDTO);

    /**
     * 司机批量审核
     * @param auditBatchDTO 批量审核数据
     * @return 审核结果
     */
    JsonVO<String> auditBatchDriver(DriverAuditBatchDTO auditBatchDTO);
}
