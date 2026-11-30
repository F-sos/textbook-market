package com.campus.textbook.common;

/**
 * 业务异常。由 Service 层在业务规则不满足时抛出，由 {@link GlobalExceptionHandler} 统一转为友好提示。
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(Result.CODE_BAD_REQUEST, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    /** 401 未登录 */
    public static BusinessException unauthorized(String message) {
        return new BusinessException(Result.CODE_UNAUTHORIZED, message);
    }

    /** 403 无权限 */
    public static BusinessException forbidden(String message) {
        return new BusinessException(Result.CODE_FORBIDDEN, message);
    }
}
