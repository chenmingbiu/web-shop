package com.chenmingbiu.shop.exception;

/**
 * 业务异常：携带可直接展示给用户的提示信息（如“用户名已被占用”）。
 * 属于运行时异常，由 Servlet 捕获后回显到表单。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
