package com.tianshi.service.impl;

import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.dao.UserDao;
import com.tianshi.entity.User;
import com.tianshi.service.UserService;
import com.tianshi.util.MybatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.List;

public class UserServiceImpl implements UserService {

    private static final int MAX_PAGE_SIZE = 100;

    @Override
    public PageResult<User> page(String keyword, int pageNum, int pageSize) {
        int num = Math.max(pageNum, 1);
        int size = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
        String kw = keyword == null ? null : keyword.trim();
        try (SqlSession session = MybatisUtil.getSession()) {
            UserDao dao = session.getMapper(UserDao.class);
            long total = dao.countByKeyword(kw);
            List<User> list = total == 0 ? java.util.Collections.emptyList()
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
}