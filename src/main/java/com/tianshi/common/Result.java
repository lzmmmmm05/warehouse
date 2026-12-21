package com.tianshi.common;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 统一响应结构：{ "code": 200, "msg": "ok", "data": ... }
 */
public class Result {

    private int code;
    private String msg;
    private Object data;

    public Result() {
    }

    public Result(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static Result ok() {
        return new Result(Code.OK, "ok", null);
    }

    public static Result ok(Object data) {
        return new Result(Code.OK, "ok", data);
    }

    public static Result ok(String msg, Object data) {
        return new Result(Code.OK, msg, data);
    }

    public static Result fail(int code, String msg) {
        return new Result(code, msg, null);
    }

    public static Result fail(String msg) {
        return new Result(Code.BAD_REQUEST, msg, null);
    }

    /** 分页结构：{ total, pageNum, pageSize, list } */
    public static Result page(long total, int pageNum, int pageSize, Object list) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", total);
        data.put("pageNum", pageNum);
        data.put("pageSize", pageSize);
        data.put("list", list);
        return new Result(Code.OK, "ok", data);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}