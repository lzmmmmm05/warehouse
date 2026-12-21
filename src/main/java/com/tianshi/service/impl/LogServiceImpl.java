package com.tianshi.service.impl;

import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.dao.OperLogDao;
import com.tianshi.entity.OperLog;
import com.tianshi.service.LogService;
import com.tianshi.util.MybatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.Collections;
import java.util.List;

public class LogServiceImpl implements LogService {

    @Override
    public PageResult<OperLog> page(String keyword, int pageNum, int pageSize) {
        int num = Math.max(pageNum, 1);
        int size = Math.min(Math.max(pageSize, 1), 100);
        String kw = keyword == null ? null : keyword.trim();
        try (SqlSession session = MybatisUtil.getSession()) {
            OperLogDao dao = session.getMapper(OperLogDao.class);
            long total = dao.countByKeyword(kw);
            List<OperLog> list = total == 0 ? Collections.emptyList()
                    : dao.selectPage(kw, (num - 1) * size, size);
            return new PageResult<>(total, num, size, list);
        }
    }

    @Override
    public void delete(Long id) {
        try (SqlSession session = MybatisUtil.getSession()) {
            OperLogDao dao = session.getMapper(OperLogDao.class);
            if (dao.deleteById(id) == 0) {
                throw new BizException(Code.NOT_FOUND, "日志不存在");
            }
            session.commit();
        }
    }
}