package com.tianshi.service;

import com.tianshi.common.PageResult;
import com.tianshi.entity.vo.InventoryView;

/** 库存查看（实时汇总） */
public interface InventoryService {

    PageResult<InventoryView> page(String keyword, int pageNum, int pageSize);
}
