package com.tianshi.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/** 表 supplier（供应商） */
@Data
public class Supplier implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String supplierCode;
    private String supplierName;
    private String contactName;
    private String phone;
    private String address;
    /** 字典 supplier_type */
    private String supplierType;
    /** 1 启用 0 停用 */
    private Integer status;
    private String remark;
    private Date createTime;
    private Date updateTime;
}
