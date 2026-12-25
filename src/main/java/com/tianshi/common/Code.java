package com.tianshi.common;

/** 统一返回码  * @author 徐培博（公共基础模块）
 */
public final class Code {

    public static final int OK = 200;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int SERVER_ERROR = 500;

    /** 用户名已存在 */
    public static final int DUP_USERNAME = 1001;
    /** 用户名或密码错误 */
    public static final int BAD_CREDENTIALS = 1002;
    /** 库存不足 */
    public static final int STOCK_NOT_ENOUGH = 1004;
    /** 单据状态不允许该操作 */
    public static final int ORDER_STATUS_ILLEGAL = 1005;

    private Code() {
    }
}