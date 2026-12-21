package com.tianshi.service.impl;

import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.dao.UserDao;
import com.tianshi.entity.User;
import com.tianshi.service.UserService;
import com.tianshi.util.MybatisUtil;
import com.tianshi.util.PasswordUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.Date;

/** 个人中心实现 */
public class UserServiceImpl implements UserService {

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
    public void updateProfile(Long id, String realName, String phone) {
        try (SqlSession session = MybatisUtil.getSession()) {
            UserDao dao = session.getMapper(UserDao.class);
            if (dao.selectById(id) == null) {
                throw new BizException(Code.NOT_FOUND, "用户不存在");
            }
            User user = new User();
            user.setId(id);
            user.setRealName(realName);
            user.setPhone(phone);
            user.setUpdateTime(new Date());
            dao.updateById(user);
            session.commit();
        }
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
