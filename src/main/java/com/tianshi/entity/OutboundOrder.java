package com.tianshi.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/** 表 outbound_order（出库单主表） */
@Data
public class OutboundOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String orderNo;
    private String customerName;
    private String outType;
    private BigDecimal totalQty;
    private BigDecimal totalAmt;
    /** 0草稿 1待审核 2已完成 3已作废 */
    private Integer status;
    private String remark;
    private String createBy;
    private Date createTime;
    private String auditBy;
    private Date auditTime;

    /** 非数据库字段：单据明细 */
    private List<OutboundOrderItem> items;
}
