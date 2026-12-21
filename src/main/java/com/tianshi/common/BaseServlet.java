package com.tianshi.common;

import com.tianshi.util.JsonUtil;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 所有 Servlet 的基类：负责 URL 动作分发、参数读取、JSON 输出、异常兜底。
 * 子类只实现 {@link #handle(String, HttpServletRequest)}，不写 SQL、不拼 JSON。
 */
public abstract class BaseServlet extends BaseHttpServlet {

    /** 无 pathInfo 时的默认动作 */
    protected static final String DEFAULT_ACTION = "list";

    /**
     * 处理一次请求。返回值会被包成 Result：
     * 返回 Result 直接输出，返回其它对象包成 { code:200, data:... }。
     */
    protected abstract Object handle(String action, HttpServletRequest req) throws Exception;

    @Override
    protected final void dispatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        String action = resolveAction(req);
        try {
            Object data = handle(action, req);
            Result result = data instanceof Result ? (Result) data : Result.ok(data);
            print(resp, result);
        } catch (BizException e) {
            print(resp, Result.fail(e.getCode(), e.getMessage()));
        } catch (IllegalArgumentException e) {
            print(resp, Result.fail(Code.BAD_REQUEST, e.getMessage()));
        } catch (Exception e) {
            log("请求处理失败 action=" + action, e);
            print(resp, Result.fail(Code.SERVER_ERROR, "服务器异常：" + e.getMessage()));
        }
    }

    /** /api/user/current → current；/api/user → list */
    protected String resolveAction(HttpServletRequest req) {
        String path = req.getPathInfo();
        if (path == null) {
            return DEFAULT_ACTION;
        }
        path = path.replaceFirst("^/+", "");
        int slash = path.indexOf('/');
        if (slash >= 0) {
            path = path.substring(0, slash);
        }
        return path.isEmpty() ? DEFAULT_ACTION : path;
    }

    // ------------------------------------------------------------ 参数

    /** 先取 query/form 参数，再取 JSON 请求体字段；都没有返回 null */
    protected String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        if (v != null && !v.isEmpty()) {
            return v;
        }
        Object o = jsonBody(req).get(name);
        return o == null ? null : String.valueOf(o);
    }

    protected String param(HttpServletRequest req, String name, String defaultValue) {
        String v = param(req, name);
        return v == null || v.trim().isEmpty() ? defaultValue : v.trim();
    }

    /** JSON 请求体必须存在的字段，缺失时抛 400 */
    protected String required(HttpServletRequest req, String name, String label) {
        String v = param(req, name);
        if (v == null || v.trim().isEmpty()) {
            throw new BizException(Code.BAD_REQUEST, label + "不能为空");
        }
        return v.trim();
    }

    protected int intParam(HttpServletRequest req, String name, int defaultValue) {
        String v = param(req, name);
        if (v == null || v.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    protected long longParam(HttpServletRequest req, String name, long defaultValue) {
        String v = param(req, name);
        if (v == null || v.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Long.parseLong(v.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // ------------------------------------------------------------ 分页（pageNum 从 1 开始，pageSize 上限 100）

    protected int pageNum(HttpServletRequest req) {
        return Math.max(intParam(req, "pageNum", 1), 1);
    }

    protected int pageSize(HttpServletRequest req) {
        int size = intParam(req, "pageSize", 10);
        return Math.min(Math.max(size, 1), 100);
    }

    protected int offset(int pageNum, int pageSize) {
        return (pageNum - 1) * pageSize;
    }

    /** 常用：一页查询的 offset，配合 pageSize(req) 使用 */
    protected int offset(HttpServletRequest req) {
        return offset(pageNum(req), pageSize(req));
    }

    protected Long requiredId(HttpServletRequest req) {
        long id = longParam(req, "id", -1L);
        if (id <= 0) {
            throw new BizException(Code.BAD_REQUEST, "缺少有效 id");
        }
        return id;
    }

    /**
     * 读取 Long 数组参数，兼容三种写法：
     * roleIds=1,2,3 ／ roleIds=[1,2,3] ／ JSON 体 "roleIds": [1,2,3]（JsonUtil 按原文返回）
     */
    protected java.util.List<Long> idList(HttpServletRequest req, String name) {
        String raw = param(req, name);
        java.util.List<Long> ids = new java.util.ArrayList<>();
        if (raw == null) {
            return ids;
        }
        raw = raw.trim().replaceAll("[\\[\\]\"\\s]", "");
        if (raw.isEmpty()) {
            return ids;
        }
        for (String s : raw.split(",")) {
            if (s.isEmpty()) {
                continue;
            }
            try {
                ids.add(Long.parseLong(s));
            } catch (NumberFormatException e) {
                throw new BizException(Code.BAD_REQUEST, name + " 含非法 id：" + s);
            }
        }
        return ids;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> jsonBody(HttpServletRequest req) {
        Object cached = req.getAttribute("__jsonBody");
        if (cached != null) {
            return (Map<String, Object>) cached;
        }
        Map<String, Object> map = new java.util.LinkedHashMap<>();
        String contentType = req.getContentType();
        if (contentType != null && contentType.toLowerCase().contains("json")) {
            try {
                String body = readBody(req);
                map = JsonUtil.parseObject(body);
            } catch (IOException ignore) {
                // 体读取失败按无参数处理
            }
        }
        req.setAttribute("__jsonBody", map);
        return map;
    }

    private String readBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (java.io.BufferedReader reader = req.getReader()) {
            char[] buf = new char[1024];
            int len;
            while ((len = reader.read(buf)) != -1) {
                sb.append(buf, 0, len);
            }
        }
        return sb.toString();
    }

    // ------------------------------------------------------------ JSON 数组 / 金额助手

    /** 读取 JSON 请求体中的对象数组，如 items:[{goodsId:1,inQty:2}] */
    protected java.util.List<java.util.Map<String, Object>> jsonList(HttpServletRequest req, String name) {
        return JsonUtil.parseArray(param(req, name));
    }

    /** 金额/数量入参统一按字符串转 BigDecimal，格式不对给中文提示 */
    protected BigDecimal decimalParam(HttpServletRequest req, String name, String defaultValue) {
        try {
            return new BigDecimal(param(req, name, defaultValue));
        } catch (NumberFormatException e) {
            throw new BizException(Code.BAD_REQUEST, name + " 格式不正确");
        }
    }

    /** 从数组元素 Map 中取金额字段 */
    protected static BigDecimal mapDecimal(java.util.Map<String, Object> map, String key, String label) {
        Object v = map.get(key);
        if (v == null || String.valueOf(v).trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(String.valueOf(v).trim());
        } catch (NumberFormatException e) {
            throw new BizException(Code.BAD_REQUEST, label + " 格式不正确");
        }
    }

    /** 从数组元素 Map 中取 Long 字段 */
    protected static Long mapLong(java.util.Map<String, Object> map, String key, String label) {
        Object v = map.get(key);
        if (v == null || String.valueOf(v).trim().isEmpty()) {
            throw new BizException(Code.BAD_REQUEST, label + "不能为空");
        }
        try {
            return Long.parseLong(String.valueOf(v).trim());
        } catch (NumberFormatException e) {
            throw new BizException(Code.BAD_REQUEST, label + " 格式不正确");
        }
    }

    // ------------------------------------------------------------ 输出

    private void print(HttpServletResponse resp, Result result) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            out.write(JsonUtil.toJson(result));
            out.flush();
        }
    }
}