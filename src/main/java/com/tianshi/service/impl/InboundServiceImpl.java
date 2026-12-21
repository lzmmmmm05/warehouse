package com.tianshi.service.impl;

import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.dao.GoodsDao;
import com.tianshi.dao.InboundOrderDao;
import com.tianshi.entity.InboundOrder;
import com.tianshi.entity.InboundOrderItem;
import com.tianshi.service.InboundService;
import com.tianshi.util.MybatisUtil;
import com.tianshi.util.OrderNoUtil;
import com.tianshi.util.TransactionUtil;
import org.apache.ibatis.session.SqlSession;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/** 入库单：分页、明细、新增、删除、审核 */
public class InboundServiceImpl implements InboundService {

    private static final int MAX_PAGE_SIZE = 100;

    @Override
    public PageResult<InboundOrder> page(String keyword, int pageNum, int pageSize) {
        int num = Math.max(pageNum, 1);
        int size = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
        String kw = keyword == null ? null : keyword.trim();
        try (SqlSession session = MybatisUtil.getSession()) {
            InboundOrderDao dao = session.getMapper(InboundOrderDao.class);
            long total = dao.countByKeyword(kw);
            List<InboundOrder> list = total == 0 ? Collections.emptyList()
                    : dao.selectPage(kw, (num - 1) * size, size);
            return new PageResult<>(total, num, size, list);
        }
    }

    @Override
    public InboundOrder getById(Long id) {
        try (SqlSession session = MybatisUtil.getSession()) {
            InboundOrderDao dao = session.getMapper(InboundOrderDao.class);
            InboundOrder order = dao.selectById(id);
            if (order == null) {
                throw new BizException(Code.NOT_FOUND, "入库单不存在");
            }
            order.setItems(dao.selectItemsByOrderId(id));
            return order;
        }
    }

    @Override
    public Long add(InboundOrder order, String username) {
        if (order == null || order.getItems() == null || order.getItems().isEmpty()) {
            throw new BizException(Code.BAD_REQUEST, "至少添加一条入库明细");
        }
        List<InboundOrderItem> items = order.getItems();
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmt = BigDecimal.ZERO;
        for (int i = 0; i < items.size(); i++) {
            InboundOrderItem it = items.get(i);
            int row = i + 1;
            if (it == null || it.getGoodsId() == null || it.getGoodsId() <= 0) {
                throw new BizException(Code.BAD_REQUEST, "第 " + row + " 行明细商品不能为空");
            }
            if (it.getInQty() == null || it.getInQty().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BizException(Code.BAD_REQUEST, "第 " + row + " 行入库数量必须大于 0");
            }
            if (it.getUnitPrice() == null) {
                it.setUnitPrice(BigDecimal.ZERO);
            }
            if (it.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new BizException(Code.BAD_REQUEST, "第 " + row + " 行单价不能为负数");
            }
            it.setInQty(it.getInQty().setScale(2, RoundingMode.HALF_UP));
            it.setUnitPrice(it.getUnitPrice().setScale(2, RoundingMode.HALF_UP));
            BigDecimal lineAmt = it.getInQty().multiply(it.getUnitPrice()).setScale(2, RoundingMode.HALF_UP);
            it.setTotalAmt(lineAmt);
            totalQty = totalQty.add(it.getInQty());
            totalAmt = totalAmt.add(lineAmt);
        }
        final BigDecimal finalQty = totalQty.setScale(2, RoundingMode.HALF_UP);
        final BigDecimal finalAmt = totalAmt.setScale(2, RoundingMode.HALF_UP);

        return TransactionUtil.execute(session -> {
            GoodsDao goodsDao = session.getMapper(GoodsDao.class);
            for (InboundOrderItem it : items) {
                if (goodsDao.selectById(it.getGoodsId()) == null) {
                    throw new BizException(Code.BAD_REQUEST, "商品不存在：id=" + it.getGoodsId());
                }
            }
            InboundOrderDao orderDao = session.getMapper(InboundOrderDao.class);
            String maxNo = orderDao.selectMaxOrderNo("RK" + OrderNoUtil.today());
            Date now = new Date();
            order.setOrderNo(OrderNoUtil.next("RK", maxNo));
            order.setInType(isBlank(order.getInType()) ? "1" : order.getInType());
            order.setTotalQty(finalQty);
            order.setTotalAmt(finalAmt);
            order.setStatus(1);
            order.setCreateBy(username);
            order.setCreateTime(now);
            orderDao.insert(order);
            for (InboundOrderItem it : items) {
                it.setOrderId(order.getId());
                orderDao.insertItem(it);
            }
            return order.getId();
        });
    }

    @Override
    public void delete(Long id) {
        TransactionUtil.execute(session -> {
            InboundOrderDao orderDao = session.getMapper(InboundOrderDao.class);
            InboundOrder order = orderDao.selectById(id);
            if (order == null) {
                throw new BizException(Code.NOT_FOUND, "入库单不存在");
            }
            if (order.getStatus() != null && order.getStatus() == 2) {
                throw new BizException(Code.ORDER_STATUS_ILLEGAL, "已完成的入库单不能删除");
            }
            orderDao.deleteItemsByOrderId(id);
            orderDao.deleteById(id);
            return true;
        });
    }

    @Override
    public void audit(Long id, String username) {
        TransactionUtil.execute(session -> {
            InboundOrderDao orderDao = session.getMapper(InboundOrderDao.class);
            InboundOrder order = orderDao.selectById(id);
            if (order == null) {
                throw new BizException(Code.NOT_FOUND, "入库单不存在");
            }
            if (order.getStatus() == null || order.getStatus() != 1) {
                throw new BizException(Code.ORDER_STATUS_ILLEGAL, "只有待审核的入库单可以审核");
            }
            orderDao.updateStatus(id, 2, username, new Date());
            return true;
        });
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
