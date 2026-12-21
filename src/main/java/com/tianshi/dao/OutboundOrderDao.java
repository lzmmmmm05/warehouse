package com.tianshi.dao;

import com.tianshi.entity.OutboundOrder;
import com.tianshi.entity.OutboundOrderItem;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/** 出库单 + 明细 */
public interface OutboundOrderDao {

    long countByKeyword(@Param("keyword") String keyword);

    List<OutboundOrder> selectPage(@Param("keyword") String keyword,
                                   @Param("offset") int offset,
                                   @Param("limit") int limit);

    OutboundOrder selectById(@Param("id") Long id);

    List<OutboundOrderItem> selectItemsByOrderId(@Param("orderId") Long orderId);

    /** prefix 传 "CK"+yyyyMMdd，取当日最大单据号 */
    String selectMaxOrderNo(@Param("prefix") String prefix);

    int insert(OutboundOrder order);

    int insertItem(OutboundOrderItem item);

    int updateStatus(@Param("id") Long id,
                     @Param("status") int status,
                     @Param("auditBy") String auditBy,
                     @Param("auditTime") Date auditTime);

    int deleteById(@Param("id") Long id);

    int deleteItemsByOrderId(@Param("orderId") Long orderId);
}
