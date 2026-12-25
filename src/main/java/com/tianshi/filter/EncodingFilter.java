package com.tianshi.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;

/** 统一 UTF-8 编码，必须排在所有过滤器最前（web.xml 中第一顺位）  * @author 徐培博（公共基础模块）
 */
public class EncodingFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
        // nothing
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        chain.doFilter(req, resp);
    }

    @Override
    public void destroy() {
        // nothing
    }
}