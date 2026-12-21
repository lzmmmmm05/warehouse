package com.tianshi.web;

import com.tianshi.common.BaseServlet;
import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.Result;
import com.tianshi.common.SessionUtil;
import com.tianshi.entity.InboundOrder;
import com.tianshi.entity.InboundOrderItem;
import com.tianshi.entity.User;
import com.tianshi.service.InboundService;
import com.tianshi.service.impl.InboundServiceImpl;
import com.tianshi.util.LogUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 入库单模块：GET /api/inbound/list | get?id=
 *             POST /api/inbound/add | delete | audit
 */
@WebServlet("/api/inbound/*")
public class InboundServlet extends BaseServlet {

    private final InboundService inboundService = new InboundServiceImpl();

    @Override
    protected Object handle(String action, HttpServletRequest req) {
        switch (action) {
            case "list":
                return Result.ok(inboundService.page(param(req, "keyword"), pageNum(req), pageSize(req)));
            case "get":
                return Result.ok(inboundService.getById(requiredId(req)));
            case "add":
                return add(req);
            case "delete":
                inboundService.delete(requiredId(req));
                LogUtil.record(req, "inbound", "删除");
                return Result.ok("删除成功", null);
            case "audit":
                inboundService.audit(requiredId(req), currentUsername(req));
                LogUtil.record(req, "inbound", "审核");
                return Result.ok("审核成功", null);
            default:
                throw new BizException(Code.NOT_FOUND, "接口不存在：/api/inbound/" + action);
        }
    }

    private Object add(HttpServletRequest req) {
        InboundOrder order = new InboundOrder();
        order.setInType(param(req, "inType", "1"));
        order.setRemark(param(req, "remark"));
        List<InboundOrderItem> items = new ArrayList<>();
        for (Map<String, Object> m : jsonList(req, "items")) {
            InboundOrderItem it = new InboundOrderItem();
            it.setGoodsId(mapLong(m, "goodsId", "商品"));
            it.setInQty(mapDecimal(m, "inQty", "入库数量"));
            it.setUnitPrice(mapDecimal(m, "unitPrice", "单价"));
            items.add(it);
        }
        order.setItems(items);
        Long id = inboundService.add(order, currentUsername(req));
        LogUtil.record(req, "inbound", "新增");
        return Result.ok("入库单已创建（待审核）", id);
    }

    private String currentUsername(HttpServletRequest req) {
        User user = SessionUtil.currentUser(req);
        return user == null ? null : user.getUsername();
    }
}
