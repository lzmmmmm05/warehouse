package com.tianshi.filter;

import com.tianshi.common.Code;
import com.tianshi.common.Result;
import com.tianshi.common.SessionUtil;
import com.tianshi.util.JsonUtil;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 登录拦截：/api/auth/** 白名单放行，其余 /api/** 必须已登录，否则 401。
  * @author 徐培博（公共基础模块）
 */
public class LoginFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
        // nothing
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            chain.doFilter(req, resp);
            return;
        }

        String path = path(req);
        if (path.startsWith("/api/auth/")) {
            chain.doFilter(req, resp);
            return;
        }
        if (SessionUtil.currentUser(req) == null) {
            write(resp, Result.fail(Code.UNAUTHORIZED, "未登录或登录已过期，请重新登录"));
            return;
        }
        chain.doFilter(req, resp);
    }

    @Override
    public void destroy() {
        // nothing
    }

    private String path(HttpServletRequest req) {
        String uri = req.getRequestURI();
        String ctx = req.getContextPath();
        return ctx != null && uri.startsWith(ctx) ? uri.substring(ctx.length()) : uri;
    }

    private void write(HttpServletResponse resp, Result result) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            out.write(JsonUtil.toJson(result));
        }
    }
}
