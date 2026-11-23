package com.booktally.common;

import lombok.Getter;

/**
 * 可预期的业务异常：消息可以直接展示给用户，不需要打印堆栈。
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        this(400, message);
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }
}
