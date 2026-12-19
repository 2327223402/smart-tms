package com.zeroone.star.project.exception;

/**
 * <p>
 * 描述：请求参数格式错误
 * </p>
 * <p>用于控制器对无法交给 Spring 直接转换的参数（例如前端传来的 {@code NaN}）做手工解析后，
 * 统一以 9995 参数异常返回，而不是落成 9994 服务器错误。</p>
 * <p>版权：&copy;01星球</p>
 *
 * @author lead
 * @version 1.0.0
 */
public class ParamFormatException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ParamFormatException(String message) {
        super(message);
    }
}
