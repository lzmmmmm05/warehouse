package com.tianshi.web;

import com.tianshi.common.BaseServlet;
import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.common.Result;
import com.tianshi.entity.Goods;
import com.tianshi.service.GoodsService;
import com.tianshi.service.impl.GoodsServiceImpl;
import com.tianshi.util.LogUtil;
import com.tianshi.util.UploadUtil;

import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

/**
 * 商品信息模块：GET /api/goods/list | get?id=
 *               POST /api/goods/add | update | delete | upload（图片，字段名 file）
 * 权限码：goods:list / add / edit / delete
 */
@WebServlet("/api/goods/*")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class GoodsServlet extends BaseServlet {

    private final GoodsService goodsService = new GoodsServiceImpl();

    @Override
    protected Object handle(String action, HttpServletRequest req) {
        switch (action) {
            case "list":
                return list(req);
            case "get":
                return Result.ok(goodsService.getById(requiredId(req)));
            case "add":
                return add(req);
            case "update":
                return update(req);
            case "delete":
                return delete(req);
            case "upload":
                return Result.ok(UploadUtil.save(req, "file", "goods"));
            default:
                throw new BizException(Code.NOT_FOUND, "接口不存在：/api/goods/" + action);
        }
    }

    private Object list(HttpServletRequest req) {
        String categoryId = param(req, "categoryId");
        String supplierId = param(req, "supplierId");
        String status = param(req, "status");
        PageResult<Goods> page = goodsService.page(
                param(req, "keyword"),
                categoryId == null ? null : longParam(req, "categoryId", 0L),
                supplierId == null ? null : longParam(req, "supplierId", 0L),
                status == null ? null : intParam(req, "status", 1),
                pageNum(req), pageSize(req));
        return Result.ok(page);
    }

    private Object add(HttpServletRequest req) {
        Goods goods = new Goods();
        goods.setGoodsNo(required(req, "goodsNo", "商品编号"));
        goods.setGoodsName(required(req, "goodsName", "商品名称"));
        goods.setCategoryId(longParam(req, "categoryId", 0L));
        goods.setSpec(param(req, "spec"));
        goods.setUnit(param(req, "unit", "1"));
        goods.setUnitPrice(decimal(req, "unitPrice", "0"));
        goods.setSafetyQty(decimal(req, "safetyQty", "0"));
        goods.setSupplierId(longParam(req, "supplierId", 0L));
        goods.setImageUrl(param(req, "imageUrl"));
        goods.setStatus(intParam(req, "status", 1));
        goods.setRemark(param(req, "remark"));
        Long id = goodsService.add(goods);
        LogUtil.record(req, "goods", "新增");
        return Result.ok("新增成功", id);
    }

    private Object update(HttpServletRequest req) {
        Goods goods = new Goods();
        goods.setId(requiredId(req));
        goods.setGoodsName(param(req, "goodsName"));
        if (param(req, "categoryId") != null) {
            goods.setCategoryId(longParam(req, "categoryId", 0L));
        }
        goods.setSpec(param(req, "spec"));
        goods.setUnit(param(req, "unit"));
        if (param(req, "unitPrice") != null) {
            goods.setUnitPrice(decimal(req, "unitPrice", "0"));
        }
        if (param(req, "safetyQty") != null) {
            goods.setSafetyQty(decimal(req, "safetyQty", "0"));
        }
        if (param(req, "supplierId") != null) {
            goods.setSupplierId(longParam(req, "supplierId", 0L));
        }
        goods.setImageUrl(param(req, "imageUrl"));
        if (param(req, "status") != null) {
            goods.setStatus(intParam(req, "status", 1));
        }
        goods.setRemark(param(req, "remark"));
        goodsService.update(goods);
        LogUtil.record(req, "goods", "修改");
        return Result.ok("修改成功", null);
    }

    private Object delete(HttpServletRequest req) {
        Long id = requiredId(req);
        goodsService.delete(id);
        LogUtil.record(req, "goods", "删除");
        return Result.ok("删除成功", null);
    }

    /** 金额入参统一按字符串接收，格式不对给中文提示 */
    private BigDecimal decimal(HttpServletRequest req, String name, String defaultValue) {
        try {
            return new BigDecimal(param(req, name, defaultValue));
        } catch (NumberFormatException e) {
            throw new BizException(Code.BAD_REQUEST, name + " 格式不正确");
        }
    }
}
