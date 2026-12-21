package com.tianshi.entity;

import lombok.Data;

import java.util.Date;

/** 表 oper_log：操作日志 */
@Data
public class OperLog {

    private Long id;
    private String username;
    /** auth / user / role / goods / inbound ... */
    private String module;
    /** 登录 / 注册 / 新增 / 修改 / 删除 */
    private String operation;
    private String ip;
    private Date createTime;
}