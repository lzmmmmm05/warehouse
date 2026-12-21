package com.tianshi.entity;

import lombok.Data;

/** 表 menu：菜单与权限点（M 目录 / C 菜单 / F 按钮） */
@Data
public class Menu {

    private Long id;
    private Long parentId;
    private String menuName;
    /** M 目录 C 菜单 F 按钮 */
    private String menuType;
    /** 前端路由 path，M 类型为 # */
    private String path;
    /** 权限码，仅 F 类型，如 user:add */
    private String perms;
    private String icon;
    private Integer sort;
    /** 1 显示 0 隐藏 */
    private Integer visible;
}