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
import com.tianshi.util.LogUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 用户模块 /api/user/*：current list get add update delete resetPwd role status
 * 权限码：user:list / user:add / user:edit / user:delete / user:reset / user:role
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
                return get(req);
            case "add":
                return add(req);
            case "update":
                return update(req);
            case "delete":
                return delete(req);
            case "resetPwd":
                return resetPwd(req);
            case "role":
                return assignRole(req);
            case "status":
                return status(req);
            default:
                throw new BizException(Code.NOT_FOUND, "接口不存在：/api/user/" + action);
        }
    }

    private Object current(HttpServletRequest req) {
        User user = SessionUtil.currentUser(req);
        if (user == null) {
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
        PageResult<User> page = userService.page(param(req, "keyword"), pageNum(req), pageSize(req));
        // 分配角色弹窗需要回显用户已有角色
        page.getList().forEach(u -> u.setRoleIds(userService.listRoleIds(u.getId())));
        return Result.ok(page);
    }

    private Object get(HttpServletRequest req) {
        User user = userService.getById(requiredId(req));
        user.setRoleIds(userService.listRoleIds(user.getId()));
        return Result.ok(user);
    }

    private Object add(HttpServletRequest req) {
        User user = new User();
        user.setUsername(required(req, "username", "用户名"));
        user.setRealName(param(req, "realName"));
        user.setPhone(param(req, "phone"));
        user.setStatus(intParam(req, "status", 1));
        Long id = userService.add(user, required(req, "password", "密码"), idList(req, "roleIds"));
        LogUtil.record(req, "user", "新增");
        return Result.ok("新增成功", id);
    }

    private Object update(HttpServletRequest req) {
        User user = new User();
        user.setId(requiredId(req));
        user.setRealName(param(req, "realName"));
        user.setPhone(param(req, "phone"));
        if (param(req, "status") != null) {
            user.setStatus(intParam(req, "status", 1));
        }
        userService.update(user);
        LogUtil.record(req, "user", "修改");
        return Result.ok("修改成功", null);
    }

    private Object delete(HttpServletRequest req) {
        userService.delete(requiredId(req));
        LogUtil.record(req, "user", "删除");
        return Result.ok("删除成功", null);
    }

    private Object resetPwd(HttpServletRequest req) {
        userService.resetPassword(requiredId(req), required(req, "password", "新密码"));
        LogUtil.record(req, "user", "重置密码");
        return Result.ok("密码已重置", null);
    }

    private Object assignRole(HttpServletRequest req) {
        Long id = requiredId(req);
        userService.assignRoles(id, idList(req, "roleIds"));
        LogUtil.record(req, "user", "分配角色");
        return Result.ok("角色已更新", null);
    }

    private Object status(HttpServletRequest req) {
        userService.changeStatus(requiredId(req), intParam(req, "status", 1));
        LogUtil.record(req, "user", "修改");
        return Result.ok("状态已更新", null);
    }
}