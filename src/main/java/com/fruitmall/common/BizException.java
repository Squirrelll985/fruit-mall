package com.fruitmall.common;

/**
 * 业务异常。Service 层遇到可预期的失败（库存不足、账号禁用等）
 * 直接抛这个，由 GlobalExceptionHandler 转成 4xx/5xx 消息。
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        super(message);
        this.code = 500;
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
