package com.tianshi.service;

import com.tianshi.entity.OutboundOrder;

import java.util.List;

/** 出库单管理 */
public interface OutboundService {

    List<OutboundOrder> list(String keyword);

    OutboundOrder getById(Long id);

    /** 新增出库单（含明细），返回单据 id */
    Long add(OutboundOrder order, String username);

    void delete(Long id);
}
