package com.vueshop.common;
/**
 * 自定义业务异常类，用于处理业务逻辑中的异常情况
 *
 * <p>继承自RuntimeException，属于非受检异常(unchecked exception)</p>
 *
 * <p>使用场景示例：</p>
 * <pre>
 * if (userExists(username)) {
 *     throw new BusinessException("用户名已存在");
 * }
 * </pre>
 *
 * <p>全局异常处理器中可捕获此类异常，返回统一格式的错误响应</p>
 *
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
