package com.tianshi.service;

import com.tianshi.entity.InboundOrder;

import java.util.List;

/** 入库单管理 */
public interface InboundService {

    List<InboundOrder> list(String keyword);

    InboundOrder getById(Long id);

    /** 新增入库单（含明细），返回单据 id */
    Long add(InboundOrder order, String username);

    void delete(Long id);
}
