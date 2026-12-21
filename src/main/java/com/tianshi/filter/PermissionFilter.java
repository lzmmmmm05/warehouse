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
import java.util.HashMap;
import java.util.Map;

/**
 * 权限拦截：按「URL 模块 + 动作」映射权限码，session 的 perms 不含则 403。
 * 映射规则见 docs/命名规范.md §5：/api/inbound/add → inbound:add。
 * 页面隐藏按钮不算权限，写操作必须在这里拦住。
 */
public class PermissionFilter implements Filter {

    /** 动作 → 权限码动词 */
    private static final Map<String, String> ACTION_PERM = new HashMap<>();

    /** 无需权限码的接口（已登录即可） */
    private static final String[] NO_PERM_PREFIX = {
            "/api/user/current",
            "/api/profile",
            "/api/dict/items"
    };

    static {
        ACTION_PERM.put("list", "list");
        ACTION_PERM.put("get", "list");
        ACTION_PERM.put("all", "list");
        ACTION_PERM.put("types", "list");
        ACTION_PERM.put("tree", "list");
        ACTION_PERM.put("detail", "detail");
        ACTION_PERM.put("add", "add");
        ACTION_PERM.put("addType", "add");
        ACTION_PERM.put("update", "edit");
        ACTION_PERM.put("status", "edit");
        ACTION_PERM.put("delete", "delete");
        ACTION_PERM.put("audit", "audit");
        ACTION_PERM.put("resetPwd", "reset");
        ACTION_PERM.put("role", "role");
        ACTION_PERM.put("auth", "auth");
    }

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
        String[] seg = path.split("/");
        // /api/{module}/{action}
        if (seg.length < 3 || !"api".equals(seg[1])) {
            chain.doFilter(req, resp);
            return;
        }
        for (String prefix : NO_PERM_PREFIX) {
            if (path.startsWith(prefix)) {
                chain.doFilter(req, resp);
                return;
            }
        }

        String module = seg[2];
        String action = seg.length > 3 && !seg[3].isEmpty() ? seg[3] : "list";
        String verb = ACTION_PERM.get(action);
        if (verb == null) {
            // 未登记的动作不做权限断言，由 Servlet 自己返回 404
            chain.doFilter(req, resp);
            return;
        }
        String perm = module + ":" + verb;
        if (!SessionUtil.hasPerm(req, perm)) {
            write(resp, Result.fail(Code.FORBIDDEN, "没有权限执行该操作（需要 " + perm + "）"));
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