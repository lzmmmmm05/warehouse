package com.tianshi.service.impl;

import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.dao.RoleDao;
import com.tianshi.dao.UserDao;
import com.tianshi.dao.UserRoleDao;
import com.tianshi.entity.User;
import com.tianshi.service.UserService;
import com.tianshi.util.MybatisUtil;
import com.tianshi.util.PasswordUtil;
import com.tianshi.util.TransactionUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.Collections;
import java.util.Date;
import java.util.List;

public class UserServiceImpl implements UserService {

    private static final int MAX_PAGE_SIZE = 100;
    /** 内置超管账号不允许被删除 */
    private static final String PROTECTED_USERNAME = "admin";

    @Override
    public PageResult<User> page(String keyword, int pageNum, int pageSize) {
        int num = Math.max(pageNum, 1);
        int size = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
        String kw = keyword == null ? null : keyword.trim();
        try (SqlSession session = MybatisUtil.getSession()) {
            UserDao dao = session.getMapper(UserDao.class);
            long total = dao.countByKeyword(kw);
            List<User> list = total == 0 ? Collections.emptyList()
                    : dao.selectPage(kw, (num - 1) * size, size);
            return new PageResult<>(total, num, size, list);
        }
    }

    @Override
    public User getById(Long id) {
        try (SqlSession session = MybatisUtil.getSession()) {
            User user = session.getMapper(UserDao.class).selectById(id);
            if (user == null) {
                throw new BizException(Code.NOT_FOUND, "用户不存在");
            }
            user.setPassword(null);
            user.setSalt(null);
            return user;
        }
    }

    @Override
    public Long add(User user, String plainPassword, List<Long> roleIds) {
        String username = user.getUsername() == null ? "" : user.getUsername().trim();
        if (username.length() < 3 || username.length() > 20) {
            throw new BizException(Code.BAD_REQUEST, "用户名长度需为 3-20 个字符");
        }
        if (!username.matches("^[A-Za-z0-9_]+$")) {
            throw new BizException(Code.BAD_REQUEST, "用户名只能包含字母、数字和下划线");
        }
        if (plainPassword == null || plainPassword.length() < 6) {
            throw new BizException(Code.BAD_REQUEST, "密码至少 6 位");
        }
        String salt = PasswordUtil.randomSalt();
        Date now = new Date();
        user.setUsername(username);
        user.setSalt(salt);
        user.setPassword(PasswordUtil.encrypt(plainPassword, salt));
        user.setStatus(user.getStatus() == null ? 1 : user.getStatus());
        user.setDeleted(0);
        user.setCreateTime(now);
        user.setUpdateTime(now);

        return TransactionUtil.execute(session -> {
            UserDao userDao = session.getMapper(UserDao.class);
            if (userDao.countByUsername(username) > 0) {
                throw new BizException(Code.DUP_USERNAME, "用户名已存在");
            }
            userDao.insert(user);
            if (roleIds != null && !roleIds.isEmpty()) {
                session.getMapper(UserRoleDao.class).insertBatch(user.getId(), roleIds);
            }
            return user.getId();
        });
    }

    @Override
    public void update(User user) {
        if (user.getId() == null) {
            throw new BizException(Code.BAD_REQUEST, "缺少用户 id");
        }
        user.setUpdateTime(new Date());
        try (SqlSession session = MybatisUtil.getSession()) {
            UserDao dao = session.getMapper(UserDao.class);
            if (dao.selectById(user.getId()) == null) {
                throw new BizException(Code.NOT_FOUND, "用户不存在");
            }
            dao.updateById(user);
            session.commit();
        }
    }

    @Override
    public void delete(Long id) {
        try (SqlSession session = MybatisUtil.getSession()) {
            UserDao dao = session.getMapper(UserDao.class);
            User user = dao.selectById(id);
            if (user == null) {
                throw new BizException(Code.NOT_FOUND, "用户不存在");
            }
            if (PROTECTED_USERNAME.equals(user.getUsername())) {
                throw new BizException(Code.BAD_REQUEST, "内置超管账号不允许删除");
            }
            dao.deleteById(id, new Date());
            session.commit();
        }
    }

    @Override
    public void resetPassword(Long id, String plainPassword) {
        if (plainPassword == null || plainPassword.length() < 6) {
            throw new BizException(Code.BAD_REQUEST, "密码至少 6 位");
        }
        String salt = PasswordUtil.randomSalt();
        try (SqlSession session = MybatisUtil.getSession()) {
            UserDao dao = session.getMapper(UserDao.class);
            if (dao.selectById(id) == null) {
                throw new BizException(Code.NOT_FOUND, "用户不存在");
            }
            dao.updatePassword(id, PasswordUtil.encrypt(plainPassword, salt), salt, new Date());
            session.commit();
        }
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException(Code.BAD_REQUEST, "状态只能是 0 或 1");
        }
        try (SqlSession session = MybatisUtil.getSession()) {
            UserDao dao = session.getMapper(UserDao.class);
            User user = dao.selectById(id);
            if (user == null) {
                throw new BizException(Code.NOT_FOUND, "用户不存在");
            }
            if (PROTECTED_USERNAME.equals(user.getUsername()) && status == 0) {
                throw new BizException(Code.BAD_REQUEST, "内置超管账号不允许禁用");
            }
            dao.updateStatus(id, status, new Date());
            session.commit();
        }
    }

    @Override
    public void assignRoles(Long id, List<Long> roleIds) {
        TransactionUtil.execute(session -> {
            UserDao userDao = session.getMapper(UserDao.class);
            if (userDao.selectById(id) == null) {
                throw new BizException(Code.NOT_FOUND, "用户不存在");
            }
            UserRoleDao userRoleDao = session.getMapper(UserRoleDao.class);
            userRoleDao.deleteByUserId(id);
            if (roleIds != null && !roleIds.isEmpty()) {
                userRoleDao.insertBatch(id, roleIds);
            }
            return true;
        });
    }

    @Override
    public List<Long> listRoleIds(Long id) {
        try (SqlSession session = MybatisUtil.getSession()) {
            return session.getMapper(UserRoleDao.class).selectRoleIdsByUserId(id);
        }
    }

    @Override
    public void updateProfile(Long id, String realName, String phone) {
        User user = new User();
        user.setId(id);
        user.setRealName(realName);
        user.setPhone(phone);
        update(user);
    }

    @Override
    public void changePassword(Long id, String oldPassword, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new BizException(Code.BAD_REQUEST, "新密码至少 6 位");
        }
        try (SqlSession session = MybatisUtil.getSession()) {
            UserDao dao = session.getMapper(UserDao.class);
            User user = dao.selectById(id);
            if (user == null) {
                throw new BizException(Code.NOT_FOUND, "用户不存在");
            }
            if (!PasswordUtil.matches(oldPassword, user.getSalt(), user.getPassword())) {
                throw new BizException(Code.BAD_CREDENTIALS, "原密码不正确");
            }
            if (PasswordUtil.matches(newPassword, user.getSalt(), user.getPassword())) {
                throw new BizException(Code.BAD_REQUEST, "新密码不能与原密码相同");
            }
            String salt = PasswordUtil.randomSalt();
            dao.updatePassword(id, PasswordUtil.encrypt(newPassword, salt), salt, new Date());
            session.commit();
        }
    }
}