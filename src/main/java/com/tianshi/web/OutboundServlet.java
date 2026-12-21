package com.tianshi.web;

import com.tianshi.common.BaseServlet;
import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.Result;
import com.tianshi.common.SessionUtil;
import com.tianshi.entity.OutboundOrder;
import com.tianshi.entity.OutboundOrderItem;
import com.tianshi.entity.User;
import com.tianshi.service.OutboundService;
import com.tianshi.service.impl.OutboundServiceImpl;
import com.tianshi.util.LogUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 出库单模块：GET /api/outbound/list | get?id=
 *             POST /api/outbound/add | delete | audit
 */
@WebServlet("/api/outbound/*")
public class OutboundServlet extends BaseServlet {

    private final OutboundService outboundService = new OutboundServiceImpl();

    @Override
    protected Object handle(String action, HttpServletRequest req) {
        switch (action) {
            case "list":
                return Result.ok(outboundService.page(param(req, "keyword"), pageNum(req), pageSize(req)));
            case "get":
                return Result.ok(outboundService.getById(requiredId(req)));
            case "add":
                return add(req);
            case "delete":
                outboundService.delete(requiredId(req));
                LogUtil.record(req, "outbound", "删除");
                return Result.ok("删除成功", null);
            case "audit":
                outboundService.audit(requiredId(req), currentUsername(req));
                LogUtil.record(req, "outbound", "审核");
                return Result.ok("审核成功", null);
            default:
                throw new BizException(Code.NOT_FOUND, "接口不存在：/api/outbound/" + action);
        }
    }

    private Object add(HttpServletRequest req) {
        OutboundOrder order = new OutboundOrder();
        order.setCustomerName(param(req, "customerName"));
        order.setOutType(param(req, "outType", "1"));
        order.setRemark(param(req, "remark"));
        List<OutboundOrderItem> items = new ArrayList<>();
        for (Map<String, Object> m : jsonList(req, "items")) {
            OutboundOrderItem it = new OutboundOrderItem();
            it.setGoodsId(mapLong(m, "goodsId", "商品"));
            it.setOutQty(mapDecimal(m, "outQty", "出库数量"));
            it.setUnitPrice(mapDecimal(m, "unitPrice", "单价"));
            items.add(it);
        }
        order.setItems(items);
        Long id = outboundService.add(order, currentUsername(req));
        LogUtil.record(req, "outbound", "新增");
        return Result.ok("出库单已创建（待审核）", id);
    }

    private String currentUsername(HttpServletRequest req) {
        User user = SessionUtil.currentUser(req);
        return user == null ? null : user.getUsername();
    }
}
