package com.tianshi.web;

import com.tianshi.common.BaseServlet;
import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.Result;
import com.tianshi.entity.Menu;
import com.tianshi.service.MenuService;
import com.tianshi.service.impl.MenuServiceImpl;
import com.tianshi.util.LogUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;

/**
 * 菜单模块 /api/menu/*：list tree add update delete
 * 权限码：menu:list / menu:add / menu:edit / menu:delete
 */
@WebServlet("/api/menu/*")
public class MenuServlet extends BaseServlet {

    private final MenuService menuService = new MenuServiceImpl();

    @Override
    protected Object handle(String action, HttpServletRequest req) {
        switch (action) {
            case "list":
            case "tree":
                return Result.ok(menuService.listAll());
            case "add":
                return add(req);
            case "update":
                return update(req);
            case "delete":
                return remove(req);
            default:
                throw new BizException(Code.NOT_FOUND, "接口不存在：/api/menu/" + action);
        }
    }

    private Object add(HttpServletRequest req) {
        Menu menu = new Menu();
        menu.setParentId(longParam(req, "parentId", 0L));
        menu.setMenuName(required(req, "menuName", "菜单名称"));
        menu.setMenuType(param(req, "menuType", "C"));
        menu.setPath(param(req, "path"));
        menu.setPerms(param(req, "perms"));
        menu.setIcon(param(req, "icon"));
        menu.setSort(intParam(req, "sort", 10));
        menu.setVisible(intParam(req, "visible", 1));
        Long id = menuService.add(menu);
        LogUtil.record(req, "menu", "新增");
        return Result.ok("新增成功", id);
    }

    private Object update(HttpServletRequest req) {
        Menu menu = new Menu();
        menu.setId(requiredId(req));
        menu.setParentId(longParam(req, "parentId", 0L));
        menu.setMenuName(required(req, "menuName", "菜单名称"));
        menu.setMenuType(param(req, "menuType", "C"));
        menu.setPath(param(req, "path"));
        menu.setPerms(param(req, "perms"));
        menu.setIcon(param(req, "icon"));
        menu.setSort(intParam(req, "sort", 10));
        menu.setVisible(intParam(req, "visible", 1));
        menuService.update(menu);
        LogUtil.record(req, "menu", "修改");
        return Result.ok("修改成功", null);
    }

    private Object remove(HttpServletRequest req) {
        menuService.delete(requiredId(req));
        LogUtil.record(req, "menu", "删除");
        return Result.ok("删除成功", null);
    }
}