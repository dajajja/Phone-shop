package com.vueshop.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一响应结果。
 *
 * @param <T> 响应数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    /** 成功状态码 */
    public static final int CODE_SUCCESS = 200;
    /** 业务失败状态码 */
    public static final int CODE_ERROR = 400;
    /** 未登录 */
    public static final int CODE_UNAUTHORIZED = 401;
    /** 无权限 */
    public static final int CODE_FORBIDDEN = 403;
    /** 服务器内部错误 */
    public static final int CODE_SERVER_ERROR = 500;

    /** 状态码 */
    private Integer code;
    /** 提示信息 */
    private String msg;
    /** 响应数据 */
    private T data;

    /** 成功响应（带数据） */
    public static <T> Result<T> success(T data) {
        return new Result<>(CODE_SUCCESS, "success", data);
    }

    /** 成功响应（无数据） */
    public static Result<Void> success() {
        return new Result<>(CODE_SUCCESS, "success", null);
    }

    /** 失败响应 */
    public static <T> Result<T> error(String msg) {
        return new Result<>(CODE_ERROR, msg, null);
    }

    /** 失败响应（自定义状态码） */
    public static <T> Result<T> error(Integer code, String msg) {
        return new Result<>(code, msg, null);
    }
}
