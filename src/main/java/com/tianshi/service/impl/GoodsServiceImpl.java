package com.tianshi.service.impl;

import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.dao.GoodsDao;
import com.tianshi.entity.Goods;
import com.tianshi.service.GoodsService;
import com.tianshi.util.MybatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/** 商品信息：分页查询 + 增删改 + 编号唯一/引用检查 */
public class GoodsServiceImpl implements GoodsService {

    private static final int MAX_PAGE_SIZE = 100;

    @Override
    public PageResult<Goods> page(String keyword, int pageNum, int pageSize) {
        int num = Math.max(pageNum, 1);
        int size = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
        String kw = keyword == null ? null : keyword.trim();
        try (SqlSession session = MybatisUtil.getSession()) {
            GoodsDao dao = session.getMapper(GoodsDao.class);
            long total = dao.countByKeyword(kw);
            List<Goods> list = total == 0 ? Collections.emptyList()
                    : dao.selectPage(kw, (num - 1) * size, size);
            return new PageResult<>(total, num, size, list);
        }
    }

    @Override
    public Goods getById(Long id) {
        try (SqlSession session = MybatisUtil.getSession()) {
            Goods goods = session.getMapper(GoodsDao.class).selectById(id);
            if (goods == null) {
                throw new BizException(Code.NOT_FOUND, "商品不存在");
            }
            return goods;
        }
    }

    @Override
    public Long add(Goods goods) {
        if (goods == null || isBlank(goods.getGoodsNo())) {
            throw new BizException(Code.BAD_REQUEST, "商品编号不能为空");
        }
        if (isBlank(goods.getGoodsName())) {
            throw new BizException(Code.BAD_REQUEST, "商品名称不能为空");
        }
        goods.setGoodsNo(goods.getGoodsNo().trim());
        goods.setGoodsName(goods.getGoodsName().trim());
        if (goods.getUnitPrice() == null) {
            goods.setUnitPrice(BigDecimal.ZERO);
        }
        if (goods.getSafetyQty() == null) {
            goods.setSafetyQty(BigDecimal.ZERO);
        }
        checkAmount(goods);
        if (goods.getStatus() == null) {
            goods.setStatus(1);
        }
        try (SqlSession session = MybatisUtil.getSession()) {
            GoodsDao dao = session.getMapper(GoodsDao.class);
            if (dao.countByGoodsNo(goods.getGoodsNo(), null) > 0) {
                throw new BizException(Code.BAD_REQUEST, "商品编号已存在：" + goods.getGoodsNo());
            }
            Date now = new Date();
            goods.setCreateTime(now);
            goods.setUpdateTime(now);
            dao.insert(goods);
            session.commit();
            return goods.getId();
        }
    }

    @Override
    public void update(Goods goods) {
        if (goods == null || goods.getId() == null) {
            throw new BizException(Code.BAD_REQUEST, "缺少商品 id");
        }
        if (goods.getGoodsName() != null) {
            if (isBlank(goods.getGoodsName())) {
                throw new BizException(Code.BAD_REQUEST, "商品名称不能为空");
            }
            goods.setGoodsName(goods.getGoodsName().trim());
        }
        checkAmount(goods);
        // 商品编号创建后不允许修改（页面也置灰）
        goods.setGoodsNo(null);
        try (SqlSession session = MybatisUtil.getSession()) {
            GoodsDao dao = session.getMapper(GoodsDao.class);
            if (dao.selectById(goods.getId()) == null) {
                throw new BizException(Code.NOT_FOUND, "商品不存在");
            }
            goods.setUpdateTime(new Date());
            dao.updateById(goods);
            session.commit();
        }
    }

    @Override
    public void delete(Long id) {
        try (SqlSession session = MybatisUtil.getSession()) {
            GoodsDao dao = session.getMapper(GoodsDao.class);
            if (dao.selectById(id) == null) {
                throw new BizException(Code.NOT_FOUND, "商品不存在");
            }
            if (dao.countInboundItems(id) > 0 || dao.countOutboundItems(id) > 0) {
                throw new BizException(Code.BAD_REQUEST, "该商品已有出入库记录，不能删除");
            }
            dao.deleteById(id);
            session.commit();
        }
    }

    /** 金额/数量不能为负 */
    private void checkAmount(Goods goods) {
        if (goods.getUnitPrice() != null
                && goods.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException(Code.BAD_REQUEST, "单价不能为负数");
        }
        if (goods.getSafetyQty() != null
                && goods.getSafetyQty().compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException(Code.BAD_REQUEST, "安全库存不能为负数");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
