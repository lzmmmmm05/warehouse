package com.tianshi.service;

import com.tianshi.entity.Menu;

import java.util.List;

/** 菜单与权限点维护 */
public interface MenuService {

    List<Menu> listAll();

    Long add(Menu menu);

    void update(Menu menu);

    void delete(Long id);
}