package com.tianshi.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/** 表 goods（商品信息） */
@Data
public class Goods implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String goodsNo;
    private String goodsName;
    private String spec;
    /** 单位：1件 2箱 3千克 4米 */
    private String unit;
    private BigDecimal unitPrice;
    private BigDecimal safetyQty;
    /** 商品图片相对路径，如 /upload/goods/xxx.png */
    private String imageUrl;
    /** 1 启用 0 停用 */
    private Integer status;
    private String remark;
    private Date createTime;
    private Date updateTime;
}
