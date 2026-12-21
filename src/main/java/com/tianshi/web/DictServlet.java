package com.tianshi.web;

import com.tianshi.common.BaseServlet;
import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.Result;
import com.tianshi.entity.DictItem;
import com.tianshi.entity.DictType;
import com.tianshi.service.DictService;
import com.tianshi.service.impl.DictServiceImpl;
import com.tianshi.util.LogUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;

/**
 * 字典模块 /api/dict/*：items（登录即可） types addType add update delete
 * 权限码：dict:list / dict:add / dict:edit / dict:delete
 */
@WebServlet("/api/dict/*")
public class DictServlet extends BaseServlet {

    private final DictService dictService = new DictServiceImpl();

    @Override
    protected Object handle(String action, HttpServletRequest req) {
        switch (action) {
            case "items":
                return Result.ok(dictService.listItems(required(req, "dictCode", "字典编码")));
            case "types":
                return Result.ok(dictService.listTypes());
            case "addType":
                return addType(req);
            case "add":
                return addItem(req);
            case "update":
                return updateItem(req);
            case "delete":
                return removeItem(req);
            default:
                throw new BizException(Code.NOT_FOUND, "接口不存在：/api/dict/" + action);
        }
    }

    private Object addType(HttpServletRequest req) {
        DictType type = new DictType();
        type.setDictCode(required(req, "dictCode", "字典编码"));
        type.setDictName(param(req, "dictName", type.getDictCode()));
        type.setRemark(param(req, "remark"));
        Long id = dictService.addType(type);
        LogUtil.record(req, "dict", "新增");
        return Result.ok("新增成功", id);
    }

    private Object addItem(HttpServletRequest req) {
        DictItem item = new DictItem();
        item.setDictCode(required(req, "dictCode", "字典编码"));
        item.setItemText(required(req, "itemText", "显示文本"));
        item.setItemValue(required(req, "itemValue", "存储值"));
        item.setSort(intParam(req, "sort", 10));
        item.setStatus(intParam(req, "status", 1));
        Long id = dictService.addItem(item);
        LogUtil.record(req, "dict", "新增");
        return Result.ok("新增成功", id);
    }

    private Object updateItem(HttpServletRequest req) {
        DictItem item = new DictItem();
        item.setId(requiredId(req));
        item.setDictCode(required(req, "dictCode", "字典编码"));
        item.setItemText(required(req, "itemText", "显示文本"));
        item.setItemValue(required(req, "itemValue", "存储值"));
        item.setSort(intParam(req, "sort", 10));
        item.setStatus(intParam(req, "status", 1));
        dictService.updateItem(item);
        LogUtil.record(req, "dict", "修改");
        return Result.ok("修改成功", null);
    }

    private Object removeItem(HttpServletRequest req) {
        dictService.deleteItem(requiredId(req));
        LogUtil.record(req, "dict", "删除");
        return Result.ok("删除成功", null);
    }
}