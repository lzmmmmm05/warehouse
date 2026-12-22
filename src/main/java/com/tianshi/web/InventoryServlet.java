package com.tianshi.web;

import com.tianshi.common.BaseServlet;
import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.Result;
import com.tianshi.service.InventoryService;
import com.tianshi.service.impl.InventoryServiceImpl;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;

/**
 * 库存查看：GET /api/inventory/list?keyword=
 * 库存数量按全部入库单/出库单实时汇总。
 */
@WebServlet("/api/inventory/*")
public class InventoryServlet extends BaseServlet {

    private final InventoryService inventoryService = new InventoryServiceImpl();

    @Override
    protected Object handle(String action, HttpServletRequest req) {
        if ("list".equals(action)) {
            return Result.ok(inventoryService.list(param(req, "keyword")));
        }
        throw new BizException(Code.NOT_FOUND, "接口不存在：/api/inventory/" + action);
    }
}
