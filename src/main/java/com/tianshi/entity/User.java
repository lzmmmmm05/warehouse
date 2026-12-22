package com.tianshi.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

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
    private Date createTime;
    private Date updateTime;
}
