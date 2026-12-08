package com.vueshop.common;

/**
 * 业务异常，用于业务逻辑中的预期错误场景。
 *
 * <p>由 {@link GlobalExceptionHandler} 统一捕获并转换为 {@link Result}。</p>
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
