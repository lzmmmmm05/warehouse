package com.tianshi.service.impl;

import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.dao.MenuDao;
import com.tianshi.entity.Menu;
import com.tianshi.service.MenuService;
import com.tianshi.util.MybatisUtil;
import com.tianshi.util.TransactionUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.List;

public class MenuServiceImpl implements MenuService {

    @Override
    public List<Menu> listAll() {
        try (SqlSession session = MybatisUtil.getSession()) {
            return session.getMapper(MenuDao.class).selectAll();
        }
    }

    @Override
    public Long add(Menu menu) {
        validate(menu, true);
        try (SqlSession session = MybatisUtil.getSession()) {
            session.getMapper(MenuDao.class).insert(menu);
            session.commit();
            return menu.getId();
        }
    }

    @Override
    public void update(Menu menu) {
        if (menu.getId() == null) {
            throw new BizException(Code.BAD_REQUEST, "缺少菜单 id");
        }
        validate(menu, false);
        if (menu.getId().equals(menu.getParentId())) {
            throw new BizException(Code.BAD_REQUEST, "上级不能是自己");
        }
        try (SqlSession session = MybatisUtil.getSession()) {
            session.getMapper(MenuDao.class).updateById(menu);
            session.commit();
        }
    }

    @Override
    public void delete(Long id) {
        TransactionUtil.execute(session -> {
            MenuDao dao = session.getMapper(MenuDao.class);
            if (dao.selectById(id) == null) {
                throw new BizException(Code.NOT_FOUND, "菜单不存在");
            }
            if (dao.countChildren(id) > 0) {
                throw new BizException(Code.BAD_REQUEST, "请先删除子项");
            }
            dao.deleteRoleMenuByMenuId(id);
            dao.deleteById(id);
            return true;
        });
    }

    private void validate(Menu menu, boolean isAdd) {
        if (menu.getMenuName() == null || menu.getMenuName().trim().isEmpty()) {
            throw new BizException(Code.BAD_REQUEST, "菜单名称不能为空");
        }
        String type = menu.getMenuType();
        if (type == null || (!"M".equals(type) && !"C".equals(type) && !"F".equals(type))) {
            throw new BizException(Code.BAD_REQUEST, "menuType 只能是 M/C/F");
        }
        if ("F".equals(type) && (menu.getPerms() == null || menu.getPerms().trim().isEmpty())) {
            throw new BizException(Code.BAD_REQUEST, "按钮必须填写权限码");
        }
        if ("F".equals(type)) {
            menu.setPath(null);
        }
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        if (menu.getSort() == null) {
            menu.setSort(10);
        }
        if (menu.getVisible() == null) {
            menu.setVisible(1);
        }
        if (isAdd && menu.getParentId() != 0L) {
            try (SqlSession session = MybatisUtil.getSession()) {
                if (session.getMapper(MenuDao.class).selectById(menu.getParentId()) == null) {
                    throw new BizException(Code.BAD_REQUEST, "上级菜单不存在");
                }
            }
        }
    }
}