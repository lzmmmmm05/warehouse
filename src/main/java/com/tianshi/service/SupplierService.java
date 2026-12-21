package com.tianshi.service;

import com.tianshi.common.PageResult;
import com.tianshi.entity.Supplier;

import java.util.List;

/** 供应商管理 */
public interface SupplierService {

    PageResult<Supplier> page(String keyword, int pageNum, int pageSize);

    /** 下拉框用：全部供应商 */
    List<Supplier> listAll();

    Supplier getById(Long id);

    Long add(Supplier supplier);

    void update(Supplier supplier);

    void delete(Long id);
}
