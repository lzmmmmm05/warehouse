package com.tianshi.service.impl;

import com.tianshi.common.PageResult;
import com.tianshi.dao.InventoryDao;
import com.tianshi.entity.vo.InventoryView;
import com.tianshi.service.InventoryService;
import com.tianshi.util.MybatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.Collections;
import java.util.List;

/** 库存查看实现：直接查 Mapper 中按全部出入库单据汇总的 SQL */
public class InventoryServiceImpl implements InventoryService {

    private static final int MAX_PAGE_SIZE = 100;

    @Override
    public PageResult<InventoryView> page(String keyword, int pageNum, int pageSize) {
        int num = Math.max(pageNum, 1);
        int size = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
        String kw = keyword == null ? null : keyword.trim();
        try (SqlSession session = MybatisUtil.getSession()) {
            InventoryDao dao = session.getMapper(InventoryDao.class);
            long total = dao.countByKeyword(kw);
            List<InventoryView> list = total == 0 ? Collections.emptyList()
                    : dao.selectPage(kw, (num - 1) * size, size);
            return new PageResult<>(total, num, size, list);
        }
    }
}
