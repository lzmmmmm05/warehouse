package com.tianshi.web;

import com.tianshi.common.BaseServlet;
import com.tianshi.common.Code;
import com.tianshi.common.BizException;
import com.tianshi.common.Result;
import com.tianshi.common.SessionUtil;
import com.tianshi.entity.Menu;
import com.tianshi.entity.User;
import com.tianshi.service.AuthService;
import com.tianshi.service.impl.AuthServiceImpl;
import com.tianshi.util.LogUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 认证模块：POST /api/auth/login | /api/auth/register | /api/auth/logout
 */
@WebServlet("/api/auth/*")
public class AuthServlet extends BaseServlet {

    private final AuthService authService = new AuthServiceImpl();

    @Override
    protected Object handle(String action, HttpServletRequest req) {
        switch (action) {
            case "login":
                return login(req);
            case "register":
                return register(req);
            case "logout":
                SessionUtil.logout(req);
                return Result.ok("已退出登录", null);
            default:
                throw new BizException(Code.NOT_FOUND, "接口不存在：/api/auth/" + action);
        }
    }

    private Object login(HttpServletRequest req) {
        String username = required(req, "username", "用户名");
        String password = required(req, "password", "密码");
        User user = authService.login(username, password);
        List<String> roleCodes = authService.listRoleCodes(user.getId());
        Set<String> perms = authService.listPerms(user.getId());
        List<Menu> menus = authService.listMenus(user.getId());
        SessionUtil.login(req, user, roleCodes, perms);
        LogUtil.record(req, "auth", "登录");
        return Result.ok("登录成功", buildLoginData(user, roleCodes, perms, menus));
    }

    private Object register(HttpServletRequest req) {
        String username = required(req, "username", "用户名");
        String password = required(req, "password", "密码");
        String realName = param(req, "realName");
        String phone = param(req, "phone");
        User user = authService.register(username, password, realName, phone);
        LogUtil.record(req, "auth", "注册");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        return Result.ok("注册成功，请登录", data);
    }

    private Map<String, Object> buildLoginData(User user, List<String> roleCodes,
                                               Set<String> perms, List<Menu> menus) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("phone", user.getPhone());
        data.put("status", user.getStatus());
        data.put("roleCodes", roleCodes);
        data.put("perms", perms);
        data.put("menus", menus);
        return data;
    }
}