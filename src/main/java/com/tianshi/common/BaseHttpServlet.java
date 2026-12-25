package com.tianshi.common;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 只做请求转发的薄壳：所有业务 Servlet 通过 BaseServlet 间接继承它。
  * @author 徐培博（公共基础模块）
 */
public abstract class BaseHttpServlet extends HttpServlet {

    /** 处理一次请求；响应由子类/BaseServlet 负责写出 */
    protected abstract void dispatch(HttpServletRequest req, HttpServletResponse resp) throws IOException;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        dispatch(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        dispatch(req, resp);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        dispatch(req, resp);
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        dispatch(req, resp);
    }
}