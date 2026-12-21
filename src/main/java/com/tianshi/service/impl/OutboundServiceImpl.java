package com.tianshi.service.impl;

import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.dao.GoodsDao;
import com.tianshi.dao.InventoryDao;
import com.tianshi.dao.OutboundOrderDao;
import com.tianshi.entity.OutboundOrder;
import com.tianshi.entity.OutboundOrderItem;
import com.tianshi.service.OutboundService;
import com.tianshi.util.MybatisUtil;
import com.tianshi.util.OrderNoUtil;
import com.tianshi.util.TransactionUtil;
import org.apache.ibatis.session.SqlSession;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 出库单：分页、明细、新增、删除、审核（库存不足不能出库） */
public class OutboundServiceImpl implements OutboundService {

    private static final int MAX_PAGE_SIZE = 100;

    @Override
    public PageResult<OutboundOrder> page(String keyword, int pageNum, int pageSize) {
        int num = Math.max(pageNum, 1);
        int size = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
        String kw = keyword == null ? null : keyword.trim();
        try (SqlSession session = MybatisUtil.getSession()) {
            OutboundOrderDao dao = session.getMapper(OutboundOrderDao.class);
            long total = dao.countByKeyword(kw);
            List<OutboundOrder> list = total == 0 ? Collections.emptyList()
                    : dao.selectPage(kw, (num - 1) * size, size);
            return new PageResult<>(total, num, size, list);
        }
    }

    @Override
    public OutboundOrder getById(Long id) {
        try (SqlSession session = MybatisUtil.getSession()) {
            OutboundOrderDao dao = session.getMapper(OutboundOrderDao.class);
            OutboundOrder order = dao.selectById(id);
            if (order == null) {
                throw new BizException(Code.NOT_FOUND, "出库单不存在");
            }
            order.setItems(dao.selectItemsByOrderId(id));
            return order;
        }
    }

    @Override
    public Long add(OutboundOrder order, String username) {
        if (order == null || order.getItems() == null || order.getItems().isEmpty()) {
            throw new BizException(Code.BAD_REQUEST, "至少添加一条出库明细");
        }
        List<OutboundOrderItem> items = order.getItems();
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalAmt = BigDecimal.ZERO;
        for (int i = 0; i < items.size(); i++) {
            OutboundOrderItem it = items.get(i);
            int row = i + 1;
            if (it == null || it.getGoodsId() == null || it.getGoodsId() <= 0) {
                throw new BizException(Code.BAD_REQUEST, "第 " + row + " 行明细商品不能为空");
            }
            if (it.getOutQty() == null || it.getOutQty().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BizException(Code.BAD_REQUEST, "第 " + row + " 行出库数量必须大于 0");
            }
            if (it.getUnitPrice() == null) {
                it.setUnitPrice(BigDecimal.ZERO);
            }
            if (it.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new BizException(Code.BAD_REQUEST, "第 " + row + " 行单价不能为负数");
            }
            it.setOutQty(it.getOutQty().setScale(2, RoundingMode.HALF_UP));
            it.setUnitPrice(it.getUnitPrice().setScale(2, RoundingMode.HALF_UP));
            BigDecimal lineAmt = it.getOutQty().multiply(it.getUnitPrice()).setScale(2, RoundingMode.HALF_UP);
            it.setTotalAmt(lineAmt);
            totalQty = totalQty.add(it.getOutQty());
            totalAmt = totalAmt.add(lineAmt);
        }
        final BigDecimal finalQty = totalQty.setScale(2, RoundingMode.HALF_UP);
        final BigDecimal finalAmt = totalAmt.setScale(2, RoundingMode.HALF_UP);

        return TransactionUtil.execute(session -> {
            GoodsDao goodsDao = session.getMapper(GoodsDao.class);
            for (OutboundOrderItem it : items) {
                if (goodsDao.selectById(it.getGoodsId()) == null) {
                    throw new BizException(Code.BAD_REQUEST, "商品不存在：id=" + it.getGoodsId());
                }
            }
            OutboundOrderDao orderDao = session.getMapper(OutboundOrderDao.class);
            String maxNo = orderDao.selectMaxOrderNo("CK" + OrderNoUtil.today());
            Date now = new Date();
            order.setOrderNo(OrderNoUtil.next("CK", maxNo));
            order.setOutType(isBlank(order.getOutType()) ? "1" : order.getOutType());
            order.setTotalQty(finalQty);
            order.setTotalAmt(finalAmt);
            order.setStatus(1);
            order.setCreateBy(username);
            order.setCreateTime(now);
            orderDao.insert(order);
            for (OutboundOrderItem it : items) {
                it.setOrderId(order.getId());
                orderDao.insertItem(it);
            }
            return order.getId();
        });
    }

    @Override
    public void delete(Long id) {
        TransactionUtil.execute(session -> {
            OutboundOrderDao orderDao = session.getMapper(OutboundOrderDao.class);
            OutboundOrder order = orderDao.selectById(id);
            if (order == null) {
                throw new BizException(Code.NOT_FOUND, "出库单不存在");
            }
            if (order.getStatus() != null && order.getStatus() == 2) {
                throw new BizException(Code.ORDER_STATUS_ILLEGAL, "已完成的出库单不能删除");
            }
            orderDao.deleteItemsByOrderId(id);
            orderDao.deleteById(id);
            return true;
        });
    }

    @Override
    public void audit(Long id, String username) {
        TransactionUtil.execute(session -> {
            OutboundOrderDao orderDao = session.getMapper(OutboundOrderDao.class);
            OutboundOrder order = orderDao.selectById(id);
            if (order == null) {
                throw new BizException(Code.NOT_FOUND, "出库单不存在");
            }
            if (order.getStatus() == null || order.getStatus() != 1) {
                throw new BizException(Code.ORDER_STATUS_ILLEGAL, "只有待审核的出库单可以审核");
            }
            List<OutboundOrderItem> items = orderDao.selectItemsByOrderId(id);
            if (items == null || items.isEmpty()) {
                throw new BizException(Code.BAD_REQUEST, "出库单没有明细，不能审核");
            }
            // 同一商品可能分多行，先合计需要的数量
            Map<Long, BigDecimal> need = new LinkedHashMap<>();
            Map<Long, String> names = new LinkedHashMap<>();
            for (OutboundOrderItem it : items) {
                BigDecimal qty = it.getOutQty() == null ? BigDecimal.ZERO : it.getOutQty();
                need.merge(it.getGoodsId(), qty, BigDecimal::add);
                names.putIfAbsent(it.getGoodsId(),
                        it.getGoodsName() != null ? it.getGoodsName() : "商品" + it.getGoodsId());
            }
            InventoryDao inventoryDao = session.getMapper(InventoryDao.class);
            for (Map.Entry<Long, BigDecimal> e : need.entrySet()) {
                BigDecimal stock = inventoryDao.selectStockQty(e.getKey());
                if (stock == null) {
                    stock = BigDecimal.ZERO;
                }
                if (stock.compareTo(e.getValue()) < 0) {
                    throw new BizException(Code.STOCK_NOT_ENOUGH,
                            "库存不足：" + names.get(e.getKey())
                                    + " 当前库存 " + stock.toPlainString()
                                    + "，需要 " + e.getValue().toPlainString());
                }
            }
            orderDao.updateStatus(id, 2, username, new Date());
            return true;
        });
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
