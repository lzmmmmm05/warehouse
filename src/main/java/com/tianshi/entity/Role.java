package com.tianshi.entity;

import lombok.Data;

import java.util.Date;
import java.util.List;

/** 表 role */
@Data
public class Role {

    private Long id;
    private String roleName;
    /** admin / keeper / buyer / seller */
    private String roleCode;
    private String remark;
    private Date createTime;

    /** 非数据库字段：该角色已分配的菜单 id（授权弹窗回显用） */
    private List<Long> menuIds;
}