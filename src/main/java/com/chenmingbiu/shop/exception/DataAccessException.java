package com.chenmingbiu.shop.exception;

/**
 * 数据访问异常：DAO 层把受检的 SQLException 包装为运行时异常向上抛出。
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
