package com.tianshi.service.impl;

import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.dao.DictItemDao;
import com.tianshi.dao.DictTypeDao;
import com.tianshi.entity.DictItem;
import com.tianshi.entity.DictType;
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

    @Override
    public List<DictType> listTypes() {
        try (SqlSession session = MybatisUtil.getSession()) {
            return session.getMapper(DictTypeDao.class).selectAll();
        }
    }

    @Override
    public Long addType(DictType type) {
        String code = type.getDictCode() == null ? "" : type.getDictCode().trim();
        if (!code.matches("^[a-z][a-z0-9_]{1,49}$")) {
            throw new BizException(Code.BAD_REQUEST, "字典编码需小写字母开头，仅含小写字母/数字/下划线");
        }
        if (type.getDictName() == null || type.getDictName().trim().isEmpty()) {
            type.setDictName(code);
        }
        try (SqlSession session = MybatisUtil.getSession()) {
            DictTypeDao dao = session.getMapper(DictTypeDao.class);
            if (dao.selectByCode(code) != null) {
                throw new BizException(Code.BAD_REQUEST, "字典编码已存在");
            }
            type.setDictCode(code);
            dao.insert(type);
            session.commit();
            return type.getId();
        }
    }

    @Override
    public Long addItem(DictItem item) {
        validate(item);
        try (SqlSession session = MybatisUtil.getSession()) {
            if (session.getMapper(DictTypeDao.class).selectByCode(item.getDictCode()) == null) {
                throw new BizException(Code.BAD_REQUEST, "字典类型不存在：" + item.getDictCode());
            }
            session.getMapper(DictItemDao.class).insert(item);
            session.commit();
            return item.getId();
        }
    }

    @Override
    public void updateItem(DictItem item) {
        if (item.getId() == null) {
            throw new BizException(Code.BAD_REQUEST, "缺少字典项 id");
        }
        validate(item);
        try (SqlSession session = MybatisUtil.getSession()) {
            DictItemDao dao = session.getMapper(DictItemDao.class);
            if (dao.selectById(item.getId()) == null) {
                throw new BizException(Code.NOT_FOUND, "字典项不存在");
            }
            dao.updateById(item);
            session.commit();
        }
    }

    @Override
    public void deleteItem(Long id) {
        try (SqlSession session = MybatisUtil.getSession()) {
            DictItemDao dao = session.getMapper(DictItemDao.class);
            if (dao.selectById(id) == null) {
                throw new BizException(Code.NOT_FOUND, "字典项不存在");
            }
            dao.deleteById(id);
            session.commit();
        }
    }

    private void validate(DictItem item) {
        if (item.getDictCode() == null || item.getDictCode().trim().isEmpty()) {
            throw new BizException(Code.BAD_REQUEST, "dictCode 不能为空");
        }
        if (item.getItemText() == null || item.getItemText().trim().isEmpty()) {
            throw new BizException(Code.BAD_REQUEST, "显示文本不能为空");
        }
        if (item.getItemValue() == null || item.getItemValue().trim().isEmpty()) {
            throw new BizException(Code.BAD_REQUEST, "存储值不能为空");
        }
        if (item.getSort() == null) {
            item.setSort(10);
        }
        if (item.getStatus() == null) {
            item.setStatus(1);
        }
    }
}