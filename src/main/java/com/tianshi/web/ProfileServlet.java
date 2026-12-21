package com.tianshi.web;

import com.tianshi.common.BaseServlet;
import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.Result;
import com.tianshi.common.SessionUtil;
import com.tianshi.entity.User;
import com.tianshi.service.UserService;
import com.tianshi.service.impl.UserServiceImpl;
import com.tianshi.util.LogUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 个人中心 /api/profile/*：info update password
 * 登录即可访问，无需权限码（PermissionFilter 白名单里放行）。
 */
@WebServlet("/api/profile/*")
public class ProfileServlet extends BaseServlet {

    private final UserService userService = new UserServiceImpl();

    @Override
    protected Object handle(String action, HttpServletRequest req) {
        switch (action) {
            case "info":
                return info(req);
            case "update":
                return update(req);
            case "password":
                return password(req);
            default:
                throw new BizException(Code.NOT_FOUND, "接口不存在：/api/profile/" + action);
        }
    }

    private Object info(HttpServletRequest req) {
        User login = requireLogin(req);
        User user = userService.getById(login.getId());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("phone", user.getPhone());
        data.put("roleCodes", SessionUtil.currentRoles(req));
        data.put("perms", SessionUtil.currentPerms(req));
        return Result.ok(data);
    }

    private Object update(HttpServletRequest req) {
        User login = requireLogin(req);
        userService.updateProfile(login.getId(), param(req, "realName"), param(req, "phone"));
        // 同步刷新 session 里的用户快照，页面不用重新登录就能看到新名字
        login.setRealName(param(req, "realName"));
        login.setPhone(param(req, "phone"));
        LogUtil.record(req, "user", "修改");
        return Result.ok("资料已更新", null);
    }

    private Object password(HttpServletRequest req) {
        User login = requireLogin(req);
        userService.changePassword(login.getId(),
                required(req, "oldPassword", "原密码"),
                required(req, "newPassword", "新密码"));
        LogUtil.record(req, "user", "修改");
        return Result.ok("密码已修改，请重新登录", null);
    }

    private User requireLogin(HttpServletRequest req) {
        User user = SessionUtil.currentUser(req);
        if (user == null) {
            throw new BizException(Code.UNAUTHORIZED, "未登录");
        }
        return user;
    }
}