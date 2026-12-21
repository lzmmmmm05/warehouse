package com.tianshi.web;

import com.tianshi.common.BaseServlet;
import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.Result;
import com.tianshi.service.DictService;
import com.tianshi.service.impl.DictServiceImpl;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;

/**
 * 字典模块：GET /api/dict/items?dictCode=goods_unit（登录即可，不需要权限码）
 */
@WebServlet("/api/dict/*")
public class DictServlet extends BaseServlet {

    private final DictService dictService = new DictServiceImpl();

    @Override
    protected Object handle(String action, HttpServletRequest req) {
        switch (action) {
            case "items":
                return Result.ok(dictService.listItems(required(req, "dictCode", "字典编码")));
            default:
                throw new BizException(Code.NOT_FOUND, "接口不存在：/api/dict/" + action);
        }
    }
}