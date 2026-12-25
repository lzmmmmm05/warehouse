package com.tianshi.common;

/**
 * 业务异常：由 Service 抛出，BaseServlet 统一转成 { code, msg } 返回。
  * @author 徐培博（公共基础模块）
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(int code, String msg) {
        super(msg);
        this.code = code;
    }

    public BizException(String msg) {
        this(Code.BAD_REQUEST, msg);
    }

    public int getCode() {
        return code;
    }
}