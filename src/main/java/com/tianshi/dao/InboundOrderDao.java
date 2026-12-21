package com.tianshi.dao;

import com.tianshi.entity.InboundOrder;
import com.tianshi.entity.InboundOrderItem;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/** 入库单 + 明细 */
public interface InboundOrderDao {

    long countByKeyword(@Param("keyword") String keyword);

    List<InboundOrder> selectPage(@Param("keyword") String keyword,
                                  @Param("offset") int offset,
                                  @Param("limit") int limit);

    InboundOrder selectById(@Param("id") Long id);

    List<InboundOrderItem> selectItemsByOrderId(@Param("orderId") Long orderId);

    /** prefix 传 "RK"+yyyyMMdd，取当日最大单据号 */
    String selectMaxOrderNo(@Param("prefix") String prefix);

    int insert(InboundOrder order);

    int insertItem(InboundOrderItem item);

    int updateStatus(@Param("id") Long id,
                     @Param("status") int status,
                     @Param("auditBy") String auditBy,
                     @Param("auditTime") Date auditTime);

    int deleteById(@Param("id") Long id);

    int deleteItemsByOrderId(@Param("orderId") Long orderId);
}
