package com.tianshi.service.impl;

import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.dao.RoleDao;
import com.tianshi.dao.UserRoleDao;
import com.tianshi.entity.Role;
import com.tianshi.service.RoleService;
import com.tianshi.util.MybatisUtil;
import com.tianshi.util.TransactionUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.Collections;
import java.util.Date;
import java.util.List;

public class RoleServiceImpl implements RoleService {

    @Override
    public PageResult<Role> page(String keyword, int pageNum, int pageSize) {
        int num = Math.max(pageNum, 1);
        String kw = keyword == null ? null : keyword.trim();
        int size = Math.min(Math.max(pageSize, 1), 100);
        try (SqlSession session = MybatisUtil.getSession()) {
            RoleDao dao = session.getMapper(RoleDao.class);
            long total = dao.countByKeyword(kw);
            List<Role> list = total == 0 ? Collections.emptyList()
                    : dao.selectPage(kw, (num - 1) * size, size);
            return new PageResult<>(total, num, size, list);
        }
    }

    @Override
    public List<Role> all() {
        try (SqlSession session = MybatisUtil.getSession()) {
            return session.getMapper(RoleDao.class).selectAll();
        }
    }

    @Override
    public Long add(Role role) {
        String code = role.getRoleCode() == null ? "" : role.getRoleCode().trim();
        if (role.getRoleName() == null || role.getRoleName().trim().isEmpty()) {
            throw new BizException(Code.BAD_REQUEST, "角色名称不能为空");
        }
        if (!code.matches("^[a-z][a-z0-9_]{1,29}$")) {
            throw new BizException(Code.BAD_REQUEST, "角色编码需小写字母开头，仅含小写字母/数字/下划线");
        }
        role.setRoleCode(code);
        role.setCreateTime(new Date());
        try (SqlSession session = MybatisUtil.getSession()) {
            RoleDao dao = session.getMapper(RoleDao.class);
            if (dao.countByCode(code, null) > 0) {
                throw new BizException(Code.BAD_REQUEST, "角色编码已存在");
            }
            dao.insert(role);
            session.commit();
            return role.getId();
        }
    }

    @Override
    public void update(Role role) {
        if (role.getId() == null) {
            throw new BizException(Code.BAD_REQUEST, "缺少角色 id");
        }
        try (SqlSession session = MybatisUtil.getSession()) {
            RoleDao dao = session.getMapper(RoleDao.class);
            if (dao.selectById(role.getId()) == null) {
                throw new BizException(Code.NOT_FOUND, "角色不存在");
            }
            if (role.getRoleCode() != null && dao.countByCode(role.getRoleCode(), role.getId()) > 0) {
                throw new BizException(Code.BAD_REQUEST, "角色编码已存在");
            }
            dao.updateById(role);
            session.commit();
        }
    }

    @Override
    public void delete(Long id) {
        TransactionUtil.execute(session -> {
            RoleDao dao = session.getMapper(RoleDao.class);
            Role role = dao.selectById(id);
            if (role == null) {
                throw new BizException(Code.NOT_FOUND, "角色不存在");
            }
            if ("admin".equals(role.getRoleCode())) {
                throw new BizException(Code.BAD_REQUEST, "内置超管角色不允许删除");
            }
            if (session.getMapper(UserRoleDao.class).countByRoleId(id) > 0) {
                throw new BizException(Code.BAD_REQUEST, "该角色下还有用户，请先调整用户角色");
            }
            dao.deleteRoleMenu(id);
            dao.deleteById(id);
            return true;
        });
    }

    @Override
    public void auth(Long roleId, List<Long> menuIds) {
        TransactionUtil.execute(session -> {
            RoleDao dao = session.getMapper(RoleDao.class);
            if (dao.selectById(roleId) == null) {
                throw new BizException(Code.NOT_FOUND, "角色不存在");
            }
            dao.deleteRoleMenu(roleId);
            if (menuIds != null && !menuIds.isEmpty()) {
                dao.insertRoleMenu(roleId, menuIds);
            }
            return true;
        });
    }

    @Override
    public List<Long> menuIds(Long roleId) {
        try (SqlSession session = MybatisUtil.getSession()) {
            return session.getMapper(RoleDao.class).selectMenuIdsByRoleId(roleId);
        }
    }
}