package com.tianshi.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/** 表 category（商品分类） */
@Data
public class Category implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String categoryCode;
    private String categoryName;
    /** 父分类id，顶层为 0 */
    private Long parentId;
    private Integer sort;
    /** 1 启用 0 停用 */
    private Integer status;
    private String remark;
    private Date createTime;
    private Date updateTime;
}
