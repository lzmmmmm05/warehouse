package com.tianshi.web;

import com.tianshi.common.BaseServlet;
import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.common.Result;
import com.tianshi.entity.OperLog;
import com.tianshi.service.LogService;
import com.tianshi.service.impl.LogServiceImpl;
import com.tianshi.util.LogUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;

/**
 * 日志模块 /api/log/*：list delete
 * 权限码：log:list / log:delete
 */
@WebServlet("/api/log/*")
public class LogServlet extends BaseServlet {

    private final LogService logService = new LogServiceImpl();

    @Override
    protected Object handle(String action, HttpServletRequest req) {
        switch (action) {
            case "list":
                PageResult<OperLog> page = logService.page(param(req, "keyword"), pageNum(req), pageSize(req));
                return Result.ok(page);
            case "delete":
                logService.delete(requiredId(req));
                LogUtil.record(req, "log", "删除");
                return Result.ok("删除成功", null);
            default:
                throw new BizException(Code.NOT_FOUND, "接口不存在：/api/log/" + action);
        }
    }
}