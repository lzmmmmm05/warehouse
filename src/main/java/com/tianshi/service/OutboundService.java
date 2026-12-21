package com.tianshi.service;

import com.tianshi.common.PageResult;
import com.tianshi.entity.OutboundOrder;

/** 出库单管理 */
public interface OutboundService {

    PageResult<OutboundOrder> page(String keyword, int pageNum, int pageSize);

    OutboundOrder getById(Long id);

    /** 新增出库单（含明细），返回单据 id */
    Long add(OutboundOrder order, String username);

    void delete(Long id);
}
