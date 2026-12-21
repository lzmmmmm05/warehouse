package com.tianshi.dao;

import com.tianshi.entity.Supplier;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 表 supplier（供应商） */
public interface SupplierDao {

    Supplier selectById(@Param("id") Long id);

    List<Supplier> selectAll();

    long countByKeyword(@Param("keyword") String keyword);

    List<Supplier> selectPage(@Param("keyword") String keyword,
                              @Param("offset") int offset,
                              @Param("limit") int limit);

    /** 供应商编码是否重复；修改时用 excludeId 排除自己 */
    int countByCode(@Param("code") String code, @Param("excludeId") Long excludeId);

    /** 默认使用该供应商的商品数量（删除前检查） */
    long countGoods(@Param("supplierId") Long supplierId);

    /** 使用该供应商的入库单数量（删除前检查） */
    long countInboundOrders(@Param("supplierId") Long supplierId);

    int insert(Supplier supplier);

    int updateById(Supplier supplier);

    int deleteById(@Param("id") Long id);
}
