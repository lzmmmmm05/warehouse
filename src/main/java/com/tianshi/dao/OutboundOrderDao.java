package com.tianshi.dao;

import com.tianshi.entity.OutboundOrder;
import com.tianshi.entity.OutboundOrderItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 出库单 + 明细 */
public interface OutboundOrderDao {

    List<OutboundOrder> selectList(@Param("keyword") String keyword);

    OutboundOrder selectById(@Param("id") Long id);

    List<OutboundOrderItem> selectItemsByOrderId(@Param("orderId") Long orderId);

    /** prefix 传 "CK"+yyyyMMdd，取当日最大单据号 */
    String selectMaxOrderNo(@Param("prefix") String prefix);

    int insert(OutboundOrder order);

    int insertItem(OutboundOrderItem item);

    int deleteById(@Param("id") Long id);

    int deleteItemsByOrderId(@Param("orderId") Long orderId);
}
