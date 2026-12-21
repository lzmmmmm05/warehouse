package com.tianshi.web;

import com.tianshi.common.BaseServlet;
import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.common.Result;
import com.tianshi.entity.Category;
import com.tianshi.service.CategoryService;
import com.tianshi.service.impl.CategoryServiceImpl;
import com.tianshi.util.LogUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;

/**
 * 商品分类模块：GET /api/category/list | tree | get?id=
 *                POST /api/category/add | update | delete
 * 权限码：category:list / add / edit / delete（PermissionFilter 自动校验）
 */
@WebServlet("/api/category/*")
public class CategoryServlet extends BaseServlet {

    private final CategoryService categoryService = new CategoryServiceImpl();

    @Override
    protected Object handle(String action, HttpServletRequest req) {
        switch (action) {
            case "list":
                return list(req);
            case "tree":
                return Result.ok(categoryService.tree());
            case "get":
                return Result.ok(categoryService.getById(requiredId(req)));
            case "add":
                return add(req);
            case "update":
                return update(req);
            case "delete":
                return delete(req);
            default:
                throw new BizException(Code.NOT_FOUND, "接口不存在：/api/category/" + action);
        }
    }

    private Object list(HttpServletRequest req) {
        PageResult<Category> page = categoryService.page(param(req, "keyword"),
                pageNum(req), pageSize(req));
        return Result.ok(page);
    }

    private Object add(HttpServletRequest req) {
        Category category = new Category();
        category.setCategoryCode(required(req, "categoryCode", "分类编码"));
        category.setCategoryName(required(req, "categoryName", "分类名称"));
        category.setParentId(longParam(req, "parentId", 0L));
        category.setSort(intParam(req, "sort", 10));
        category.setStatus(intParam(req, "status", 1));
        category.setRemark(param(req, "remark"));
        Long id = categoryService.add(category);
        LogUtil.record(req, "category", "新增");
        return Result.ok("新增成功", id);
    }

    private Object update(HttpServletRequest req) {
        Category category = new Category();
        category.setId(requiredId(req));
        category.setCategoryCode(param(req, "categoryCode"));
        category.setCategoryName(param(req, "categoryName"));
        if (param(req, "parentId") != null) {
            category.setParentId(longParam(req, "parentId", 0L));
        }
        if (param(req, "sort") != null) {
            category.setSort(intParam(req, "sort", 10));
        }
        if (param(req, "status") != null) {
            category.setStatus(intParam(req, "status", 1));
        }
        category.setRemark(param(req, "remark"));
        categoryService.update(category);
        LogUtil.record(req, "category", "修改");
        return Result.ok("修改成功", null);
    }

    private Object delete(HttpServletRequest req) {
        Long id = requiredId(req);
        categoryService.delete(id);
        LogUtil.record(req, "category", "删除");
        return Result.ok("删除成功", null);
    }
}
