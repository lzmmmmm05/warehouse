package com.tianshi.service;

import com.tianshi.common.PageResult;
import com.tianshi.entity.InboundOrder;

/** 入库单管理 */
public interface InboundService {

    PageResult<InboundOrder> page(String keyword, int pageNum, int pageSize);

    InboundOrder getById(Long id);

    /** 新增入库单（含明细），返回单据 id */
    Long add(InboundOrder order, String username);

    void delete(Long id);

    /** 审核：待审核 → 已完成 */
    void audit(Long id, String username);
}
