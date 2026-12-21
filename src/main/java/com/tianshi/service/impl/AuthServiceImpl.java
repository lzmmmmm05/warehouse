package com.tianshi.service.impl;

import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.dao.UserDao;
import com.tianshi.entity.User;
import com.tianshi.service.AuthService;
import com.tianshi.util.MybatisUtil;
import com.tianshi.util.PasswordUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.Date;

/** 登录注册实现 */
public class AuthServiceImpl implements AuthService {

    @Override
    public User login(String username, String password) {
        try (SqlSession session = MybatisUtil.getSession()) {
            UserDao userDao = session.getMapper(UserDao.class);
            User user = userDao.selectByUsername(username);
            if (user == null) {
                throw new BizException(Code.BAD_CREDENTIALS, "用户名或密码错误");
            }
            if (user.getStatus() == null || user.getStatus() != 1) {
                throw new BizException(Code.USER_DISABLED, "账号已被禁用，请联系管理员");
            }
            if (!PasswordUtil.matches(password, user.getSalt(), user.getPassword())) {
                throw new BizException(Code.BAD_CREDENTIALS, "用户名或密码错误");
            }
            // 会话里不放密码与盐
            user.setPassword(null);
            user.setSalt(null);
            return user;
        }
    }

    @Override
    public User register(String username, String password, String realName, String phone) {
        String name = username == null ? "" : username.trim();
        if (name.length() < 3 || name.length() > 20) {
            throw new BizException(Code.BAD_REQUEST, "用户名长度需为 3-20 个字符");
        }
        if (!name.matches("^[A-Za-z0-9_]+$")) {
            throw new BizException(Code.BAD_REQUEST, "用户名只能包含字母、数字和下划线");
        }
        if (password == null || password.length() < 6) {
            throw new BizException(Code.BAD_REQUEST, "密码至少 6 位");
        }
        try (SqlSession session = MybatisUtil.getSession()) {
            UserDao userDao = session.getMapper(UserDao.class);
            if (userDao.countByUsername(name) > 0) {
                throw new BizException(Code.DUP_USERNAME, "用户名已存在");
            }
            String salt = PasswordUtil.randomSalt();
            Date now = new Date();

            User user = new User();
            user.setUsername(name);
            user.setSalt(salt);
            user.setPassword(PasswordUtil.encrypt(password, salt));
            user.setRealName(realName);
            user.setPhone(phone);
            user.setStatus(1);
            user.setDeleted(0);
            user.setCreateTime(now);
            user.setUpdateTime(now);
            userDao.insert(user);
            session.commit();

            user.setPassword(null);
            user.setSalt(null);
            return user;
        }
    }
}
