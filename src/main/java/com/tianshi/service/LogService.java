package com.tianshi.service;

import com.tianshi.common.PageResult;
import com.tianshi.entity.OperLog;

/** 操作日志查询与清理 */
public interface LogService {

    PageResult<OperLog> page(String keyword, int pageNum, int pageSize);

    void delete(Long id);
}