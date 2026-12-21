package com.tianshi.entity;

import lombok.Data;

import java.util.Date;

/** 表 role */
@Data
public class Role {

    private Long id;
    private String roleName;
    /** admin / keeper / buyer / seller */
    private String roleCode;
    private String remark;
    private Date createTime;
}