package com.tianshi.service.impl;

import com.tianshi.common.BizException;
import com.tianshi.common.Code;
import com.tianshi.common.PageResult;
import com.tianshi.dao.SupplierDao;
import com.tianshi.entity.Supplier;
import com.tianshi.service.SupplierService;
import com.tianshi.util.MybatisUtil;
import org.apache.ibatis.session.SqlSession;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/** 供应商管理：增删改查 + 删除前引用检查 */
public class SupplierServiceImpl implements SupplierService {

    private static final int MAX_PAGE_SIZE = 100;

    @Override
    public PageResult<Supplier> page(String keyword, int pageNum, int pageSize) {
        int num = Math.max(pageNum, 1);
        int size = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
        String kw = keyword == null ? null : keyword.trim();
        try (SqlSession session = MybatisUtil.getSession()) {
            SupplierDao dao = session.getMapper(SupplierDao.class);
            long total = dao.countByKeyword(kw);
            List<Supplier> list = total == 0 ? Collections.emptyList()
                    : dao.selectPage(kw, (num - 1) * size, size);
            return new PageResult<>(total, num, size, list);
        }
    }

    @Override
    public List<Supplier> listAll() {
        try (SqlSession session = MybatisUtil.getSession()) {
            return session.getMapper(SupplierDao.class).selectAll();
        }
    }

    @Override
    public Supplier getById(Long id) {
        try (SqlSession session = MybatisUtil.getSession()) {
            Supplier supplier = session.getMapper(SupplierDao.class).selectById(id);
            if (supplier == null) {
                throw new BizException(Code.NOT_FOUND, "供应商不存在");
            }
            return supplier;
        }
    }

    @Override
    public Long add(Supplier supplier) {
        if (supplier == null || isBlank(supplier.getSupplierCode())) {
            throw new BizException(Code.BAD_REQUEST, "供应商编码不能为空");
        }
        if (isBlank(supplier.getSupplierName())) {
            throw new BizException(Code.BAD_REQUEST, "供应商名称不能为空");
        }
        supplier.setSupplierCode(supplier.getSupplierCode().trim());
        supplier.setSupplierName(supplier.getSupplierName().trim());
        if (supplier.getSupplierType() == null) {
            supplier.setSupplierType("1");
        }
        if (supplier.getStatus() == null) {
            supplier.setStatus(1);
        }
        try (SqlSession session = MybatisUtil.getSession()) {
            SupplierDao dao = session.getMapper(SupplierDao.class);
            if (dao.countByCode(supplier.getSupplierCode(), null) > 0) {
                throw new BizException(Code.BAD_REQUEST, "供应商编码已存在：" + supplier.getSupplierCode());
            }
            Date now = new Date();
            supplier.setCreateTime(now);
            supplier.setUpdateTime(now);
            dao.insert(supplier);
            session.commit();
            return supplier.getId();
        }
    }

    @Override
    public void update(Supplier supplier) {
        if (supplier == null || supplier.getId() == null) {
            throw new BizException(Code.BAD_REQUEST, "缺少供应商 id");
        }
        if (supplier.getSupplierName() != null) {
            if (isBlank(supplier.getSupplierName())) {
                throw new BizException(Code.BAD_REQUEST, "供应商名称不能为空");
            }
            supplier.setSupplierName(supplier.getSupplierName().trim());
        }
        // 供应商编码创建后不允许修改（页面也置灰）
        supplier.setSupplierCode(null);
        try (SqlSession session = MybatisUtil.getSession()) {
            SupplierDao dao = session.getMapper(SupplierDao.class);
            if (dao.selectById(supplier.getId()) == null) {
                throw new BizException(Code.NOT_FOUND, "供应商不存在");
            }
            supplier.setUpdateTime(new Date());
            dao.updateById(supplier);
            session.commit();
        }
    }

    @Override
    public void delete(Long id) {
        try (SqlSession session = MybatisUtil.getSession()) {
            SupplierDao dao = session.getMapper(SupplierDao.class);
            if (dao.selectById(id) == null) {
                throw new BizException(Code.NOT_FOUND, "供应商不存在");
            }
            if (dao.countGoods(id) > 0) {
                throw new BizException(Code.BAD_REQUEST, "还有商品使用该供应商，不能删除");
            }
            if (dao.countInboundOrders(id) > 0) {
                throw new BizException(Code.BAD_REQUEST, "还有入库单使用该供应商，不能删除");
            }
            dao.deleteById(id);
            session.commit();
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
