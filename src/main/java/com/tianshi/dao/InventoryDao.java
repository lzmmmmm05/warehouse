package com.tianshi.dao;

import com.tianshi.entity.vo.InventoryView;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/** 库存查看（按已审核的出入库单据实时汇总，不建库存表） */
public interface InventoryDao {

    long countByKeyword(@Param("keyword") String keyword);

    List<InventoryView> selectPage(@Param("keyword") String keyword,
                                   @Param("offset") int offset,
                                   @Param("limit") int limit);

    /** 某商品当前库存 = 已审核入库合计 - 已审核出库合计 */
    BigDecimal selectStockQty(@Param("goodsId") Long goodsId);
}
