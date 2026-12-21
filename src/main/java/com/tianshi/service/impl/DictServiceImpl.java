package com.tianshi.service.impl;

import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.dao.DictItemDao;
import com.tianshi.entity.DictItem;
import com.tianshi.service.DictService;
import com.tianshi.util.MybatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.List;

public class DictServiceImpl implements DictService {

    @Override
    public List<DictItem> listItems(String dictCode) {
        if (dictCode == null || dictCode.trim().isEmpty()) {
            throw new BizException(Code.BAD_REQUEST, "dictCode 不能为空");
        }
        try (SqlSession session = MybatisUtil.getSession()) {
            return session.getMapper(DictItemDao.class).selectByCode(dictCode.trim());
        }
    }
}