package com.tianshi.service.impl;

import com.tianshi.dao.InventoryDao;
import com.tianshi.entity.vo.InventoryView;
import com.tianshi.service.InventoryService;
import com.tianshi.util.MybatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.List;

/** 库存查看实现：直接查 Mapper 中按全部出入库单据汇总的 SQL */
public class InventoryServiceImpl implements InventoryService {

    @Override
    public List<InventoryView> list(String keyword) {
        String kw = keyword == null ? null : keyword.trim();
        try (SqlSession session = MybatisUtil.getSession()) {
            return session.getMapper(InventoryDao.class).selectList(kw);
        }
    }
}
