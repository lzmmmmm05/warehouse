package com.tianshi.entity.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/** 库存查看视图：商品 + 实时库存（入库合计 - 出库合计） */
@Data
public class InventoryView implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long goodsId;
    private String goodsNo;
    private String goodsName;
    private String spec;
    private String unit;
    private BigDecimal safetyQty;
    private BigDecimal stockQty;
}
