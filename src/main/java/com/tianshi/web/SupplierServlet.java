package com.tianshi.web;

import com.tianshi.common.BaseServlet;
import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.common.Result;
import com.tianshi.entity.Supplier;
import com.tianshi.service.SupplierService;
import com.tianshi.service.impl.SupplierServiceImpl;
import com.tianshi.util.LogUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;

/**
 * 供应商模块：GET /api/supplier/list | all | get?id=
 *             POST /api/supplier/add | update | delete
 * 权限码：supplier:list / add / edit / delete
 */
@WebServlet("/api/supplier/*")
public class SupplierServlet extends BaseServlet {

    private final SupplierService supplierService = new SupplierServiceImpl();

    @Override
    protected Object handle(String action, HttpServletRequest req) {
        switch (action) {
            case "list":
                return list(req);
            case "all":
                return Result.ok(supplierService.listAll());
            case "get":
                return Result.ok(supplierService.getById(requiredId(req)));
            case "add":
                return add(req);
            case "update":
                return update(req);
            case "delete":
                return delete(req);
            default:
                throw new BizException(Code.NOT_FOUND, "接口不存在：/api/supplier/" + action);
        }
    }

    private Object list(HttpServletRequest req) {
        PageResult<Supplier> page = supplierService.page(param(req, "keyword"),
                pageNum(req), pageSize(req));
        return Result.ok(page);
    }

    private Object add(HttpServletRequest req) {
        Supplier supplier = new Supplier();
        supplier.setSupplierCode(required(req, "supplierCode", "供应商编码"));
        supplier.setSupplierName(required(req, "supplierName", "供应商名称"));
        supplier.setContactName(param(req, "contactName"));
        supplier.setPhone(param(req, "phone"));
        supplier.setAddress(param(req, "address"));
        supplier.setSupplierType(param(req, "supplierType", "1"));
        supplier.setStatus(intParam(req, "status", 1));
        supplier.setRemark(param(req, "remark"));
        Long id = supplierService.add(supplier);
        LogUtil.record(req, "supplier", "新增");
        return Result.ok("新增成功", id);
    }

    private Object update(HttpServletRequest req) {
        Supplier supplier = new Supplier();
        supplier.setId(requiredId(req));
        supplier.setSupplierName(param(req, "supplierName"));
        supplier.setContactName(param(req, "contactName"));
        supplier.setPhone(param(req, "phone"));
        supplier.setAddress(param(req, "address"));
        supplier.setSupplierType(param(req, "supplierType"));
        if (param(req, "status") != null) {
            supplier.setStatus(intParam(req, "status", 1));
        }
        supplier.setRemark(param(req, "remark"));
        supplierService.update(supplier);
        LogUtil.record(req, "supplier", "修改");
        return Result.ok("修改成功", null);
    }

    private Object delete(HttpServletRequest req) {
        Long id = requiredId(req);
        supplierService.delete(id);
        LogUtil.record(req, "supplier", "删除");
        return Result.ok("删除成功", null);
    }
}
