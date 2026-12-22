package com.tianshi.service;

import com.tianshi.entity.vo.InventoryView;

import java.util.List;

/** 库存查看（实时汇总） */
public interface InventoryService {

    List<InventoryView> list(String keyword);
}
