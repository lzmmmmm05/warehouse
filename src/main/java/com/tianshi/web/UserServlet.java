package com.tianshi.web;

import com.tianshi.common.BaseServlet;
import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.common.Result;
import com.tianshi.common.SessionUtil;
import com.tianshi.entity.User;
import com.tianshi.service.UserService;
import com.tianshi.service.impl.UserServiceImpl;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 用户模块：GET /api/user/current | /api/user/list | /api/user/get?id=
 * 权限码：user:list
 */
@WebServlet("/api/user/*")
public class UserServlet extends BaseServlet {

    private final UserService userService = new UserServiceImpl();

    @Override
    protected Object handle(String action, HttpServletRequest req) {
        switch (action) {
            case "current":
                return current(req);
            case "list":
                return list(req);
            case "get":
                return userService.getById(requiredId(req));
            default:
                throw new BizException(Code.NOT_FOUND, "接口不存在：/api/user/" + action);
        }
    }

    private Object current(HttpServletRequest req) {
        User user = SessionUtil.currentUser(req);
        if (user == null) {
            // 兜底：LoginFilter 已拦，这里防御性返回
            return Result.fail(Code.UNAUTHORIZED, "未登录");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("phone", user.getPhone());
        data.put("roleCodes", SessionUtil.currentRoles(req));
        data.put("perms", SessionUtil.currentPerms(req));
        return Result.ok(data);
    }

    private Object list(HttpServletRequest req) {
        String keyword = param(req, "keyword");
        int pageNum = intParam(req, "pageNum", 1);
        int pageSize = intParam(req, "pageSize", 10);
        PageResult<User> page = userService.page(keyword, pageNum, pageSize);
        return Result.ok(page);
    }
}