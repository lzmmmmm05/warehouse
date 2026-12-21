package com.tianshi.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/** 表 outbound_order_item（出库单明细） */
@Data
public class OutboundOrderItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long orderId;
    private Long goodsId;
    private BigDecimal outQty;
    private BigDecimal unitPrice;
    private BigDecimal totalAmt;
    private String remark;

    /** 非数据库字段：关联查询商品信息 */
    private String goodsNo;
    private String goodsName;
}
