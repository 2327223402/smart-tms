package com.zeroone.star.affairs.driver;

import com.zeroone.star.project.dto.j6.driver.DriverAuditBatchDTO;
import com.zeroone.star.project.dto.j6.driver.DriverAuditDTO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * <p>
 * 司机审核入参校验测试：锁定 @Size 误用于 Integer 导致的 HV000030 不再复现，
 * 并覆盖「审核驳回必须填写审核备注」的约束。
 * </p>
 *
 * @author Eureka
 * @version 1.0.0
 */
class DriverAuditDtoValidationTest {

    private static final String REJECT_REMARK_MESSAGE = "审核驳回时必须填写审核备注";

    private static ValidatorFactory validatorFactory;

    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    private static DriverAuditDTO singleAudit(Integer auditStatus, String auditRemark) {
        DriverAuditDTO dto = new DriverAuditDTO();
        dto.setDriverId(1L);
        dto.setAuditStatus(auditStatus);
        dto.setAuditRemark(auditRemark);
        return dto;
    }

    private static DriverAuditBatchDTO batchAudit(Integer auditStatus, String auditRemark) {
        DriverAuditBatchDTO dto = new DriverAuditBatchDTO();
        dto.setDriverIds(List.of(1L, 2L, 3L));
        dto.setAuditStatus(auditStatus);
        dto.setAuditRemark(auditRemark);
        return dto;
    }

    @Test
    @DisplayName("审核通过（2）且未填备注时校验通过")
    void passWithoutRemarkShouldBeValid() {
        assertTrue(validator.validate(singleAudit(2, null)).isEmpty());
        assertTrue(validator.validate(batchAudit(2, null)).isEmpty());
    }

    @Test
    @DisplayName("审核状态为 Integer 时校验器正常构建，不再抛 HV000030")
    void integerAuditStatusShouldNotThrowNoValidatorFound() {
        // @Size 标在 Integer 上会抛 UnexpectedTypeException(HV000030)，
        // 改为 @Min/@Max 后 validate 必须正常返回而非抛异常
        assertTrue(validator.validate(singleAudit(2, "信息无误")).isEmpty());
        assertEquals(1, validator.validate(singleAudit(1, null)).size());
    }

    @Test
    @DisplayName("审核状态只能是 2 或 3")
    void auditStatusOutOfRangeShouldBeRejected() {
        assertFalse(validator.validate(singleAudit(1, null)).isEmpty());
        assertFalse(validator.validate(singleAudit(4, null)).isEmpty());
        assertFalse(validator.validate(batchAudit(1, null)).isEmpty());
        assertFalse(validator.validate(batchAudit(4, null)).isEmpty());
    }

    @Test
    @DisplayName("审核状态为空时提示不能为空")
    void nullAuditStatusShouldBeRejected() {
        Set<ConstraintViolation<DriverAuditDTO>> violations = validator.validate(singleAudit(null, null));
        assertTrue(violations.stream().anyMatch(v -> "审核状态不能为空".equals(v.getMessage())));
    }

    @Test
    @DisplayName("审核驳回（3）未填备注时被拒绝")
    void rejectWithoutRemarkShouldBeRejected() {
        assertTrue(hasRejectRemarkViolation(validator.validate(singleAudit(3, null))));
        assertTrue(hasRejectRemarkViolation(validator.validate(singleAudit(3, "   "))));
        assertTrue(hasRejectRemarkViolation(validator.validate(batchAudit(3, null))));
    }

    @Test
    @DisplayName("审核驳回（3）填写备注后校验通过")
    void rejectWithRemarkShouldBeValid() {
        assertTrue(validator.validate(singleAudit(3, "证件照片不清晰")).isEmpty());
        assertTrue(validator.validate(batchAudit(3, "证件照片不清晰")).isEmpty());
    }

    @Test
    @DisplayName("批量审核的司机ID集合不能为空")
    void emptyDriverIdsShouldBeRejected() {
        DriverAuditBatchDTO dto = batchAudit(2, null);
        dto.setDriverIds(Collections.emptyList());
        assertFalse(validator.validate(dto).isEmpty());
    }

    private boolean hasRejectRemarkViolation(Set<? extends ConstraintViolation<?>> violations) {
        return violations.stream().anyMatch(v -> REJECT_REMARK_MESSAGE.equals(v.getMessage()));
    }
}
