package com.zeroone.star.affairs.team.exception;

import com.zeroone.star.affairs.controller.FleetCommandController;
import com.zeroone.star.affairs.controller.FleetQueryController;
import com.zeroone.star.affairs.controller.TeamModifyController;
import com.zeroone.star.project.enums.ResultStatus;
import com.zeroone.star.project.vo.JsonVO;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

/**
 * <p>
 * 描述：为车队查询和分配接口保留正确的 HTTP 错误状态
 * </p>
 * <p>
 * 迁移说明：由 team 服务迁入，作用范围改为 affairs 模块内的车队控制器，
 * 响应包装与错误码保持不变。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author nono
 * @version 1.0.0
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = {
        FleetQueryController.class,
        FleetCommandController.class,
        TeamModifyController.class
})
public class FleetExceptionHandler {

    /**
     * 将带状态码的业务异常转换为对应的 HTTP 状态和统一响应体。
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<JsonVO<Void>> handleStatus(
            ResponseStatusException exception) {

        ResultStatus status = switch (exception.getStatusCode().value()) {
            case 401 -> ResultStatus.UNAUTHORIZED;
            case 403 -> ResultStatus.FORBIDDEN;
            case 400 -> ResultStatus.PARAMS_INVALID;
            default -> ResultStatus.FAIL;
        };

        String message = exception.getReason() == null
                ? "请求失败" : exception.getReason();

        JsonVO<Void> body = JsonVO.create(
                null, status.getCode(), message);

        return ResponseEntity.status(exception.getStatusCode()).body(body);
    }

    /**
     * 将请求参数校验失败转换为 HTTP 400。
     * 同时处理查询参数和 JSON 请求体的校验错误。
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<JsonVO<Void>> handleValidation(
            BindException exception) {

        FieldError error = exception.getBindingResult().getFieldError();
        String message = error == null
                ? "请求参数不合法"
                : error.getField() + "：" + error.getDefaultMessage();

        JsonVO<Void> body = JsonVO.create(
                null, ResultStatus.PARAMS_INVALID.getCode(), message);

        return ResponseEntity.badRequest().body(body);
    }

    /**
     * 参数类型不正确或请求体无法解析时，返回 HTTP 400。
     */
    @ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<JsonVO<Void>> handleMalformedRequest(Exception exception) {
        String message = exception instanceof HttpMessageNotReadableException
                ? "请求体缺失、JSON 格式错误或字段类型不正确"
                : "请求参数类型不正确";

        JsonVO<Void> body = JsonVO.create(
                null, ResultStatus.PARAMS_INVALID.getCode(), message);

        return ResponseEntity.badRequest().body(body);
    }

    /**
     * 车队业务异常：统一返回 9999，并把业务提示原样带回前端。
     * <p>
     * 迁移说明：由 tms-j6-team 迁入，作用范围扩展到车队新增/修改/审核接口。
     * </p>
     */
    @ExceptionHandler(FleetBizException.class)
    public JsonVO<Void> handleBizException(FleetBizException exception) {
        return JsonVO.create(
                null,
                ResultStatus.FAIL.getCode(),
                exception.getMessage()
        );
    }
}
