package com.tianshi.web;

import com.tianshi.common.BaseServlet;
import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.common.Result;
import com.tianshi.entity.Role;
import com.tianshi.service.RoleService;
import com.tianshi.service.impl.RoleServiceImpl;
import com.tianshi.util.LogUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;

/**
 * 角色模块 /api/role/*：list all add update delete auth
 * 权限码：role:list / role:add / role:edit / role:delete / role:auth
 */
@WebServlet("/api/role/*")
public class RoleServlet extends BaseServlet {

    private final RoleService roleService = new RoleServiceImpl();

    @Override
    protected Object handle(String action, HttpServletRequest req) {
        switch (action) {
            case "list":
                return list(req);
            case "all":
                return Result.ok(roleService.all());
            case "add":
                return add(req);
            case "update":
                return update(req);
            case "delete":
                return remove(req);
            case "auth":
                return auth(req);
            default:
                throw new BizException(Code.NOT_FOUND, "接口不存在：/api/role/" + action);
        }
    }

    private Object list(HttpServletRequest req) {
        PageResult<Role> page = roleService.page(param(req, "keyword"), pageNum(req), pageSize(req));
        // 授权弹窗回显需要 menuIds
        page.getList().forEach(r -> r.setMenuIds(roleService.menuIds(r.getId())));
        return Result.ok(page);
    }

    private Object add(HttpServletRequest req) {
        Role role = new Role();
        role.setRoleName(required(req, "roleName", "角色名称"));
        role.setRoleCode(required(req, "roleCode", "角色编码"));
        role.setRemark(param(req, "remark"));
        Long id = roleService.add(role);
        LogUtil.record(req, "role", "新增");
        return Result.ok("新增成功", id);
    }

    private Object update(HttpServletRequest req) {
        Role role = new Role();
        role.setId(requiredId(req));
        role.setRoleName(param(req, "roleName"));
        role.setRoleCode(param(req, "roleCode"));
        role.setRemark(param(req, "remark"));
        roleService.update(role);
        LogUtil.record(req, "role", "修改");
        return Result.ok("修改成功", null);
    }

    private Object remove(HttpServletRequest req) {
        roleService.delete(requiredId(req));
        LogUtil.record(req, "role", "删除");
        return Result.ok("删除成功", null);
    }

    private Object auth(HttpServletRequest req) {
        Long roleId = longParam(req, "roleId", 0L);
        if (roleId <= 0) {
            throw new BizException(Code.BAD_REQUEST, "缺少 roleId");
        }
        roleService.auth(roleId, idList(req, "menuIds"));
        LogUtil.record(req, "role", "分配角色");
        return Result.ok("权限已保存", null);
    }
}