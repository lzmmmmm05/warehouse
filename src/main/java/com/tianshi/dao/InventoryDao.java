package com.tianshi.dao;

import com.tianshi.entity.vo.InventoryView;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/** 库存查看（按全部出入库单据实时汇总，不建库存表） */
public interface InventoryDao {

    List<InventoryView> selectList(@Param("keyword") String keyword);

    /** 某商品当前库存 = 入库合计 - 出库合计 */
    BigDecimal selectStockQty(@Param("goodsId") Long goodsId);
}
