package com.tianshi.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/** 表 user */
@Data
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String password;
    private String salt;
    private String realName;
    private String phone;
    /** 1 启用 0 禁用 */
    private Integer status;
    /** 0 正常 1 已删除 */
    private Integer deleted;
    private Date createTime;
    private Date updateTime;

    /** 非数据库字段：该用户拥有的角色 id（分配角色弹窗回显用） */
    private List<Long> roleIds;
}