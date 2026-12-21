package com.tianshi.dao;

import com.tianshi.entity.Menu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 表 menu / role_menu */
public interface MenuDao {

    /** 某用户拥有的权限码（menu_type='F'） */
    List<String> selectPermsByUserId(@Param("userId") Long userId);

    /** 某用户可见的目录与菜单（menu_type in ('M','C')），用于前端动态菜单 */
    List<Menu> selectMenusByUserId(@Param("userId") Long userId);

    List<Menu> selectAll();

    Menu selectById(@Param("id") Long id);

    int insert(Menu menu);

    int updateById(Menu menu);

    int deleteById(@Param("id") Long id);

    int countChildren(@Param("parentId") Long parentId);

    int deleteRoleMenuByMenuId(@Param("menuId") Long menuId);
}