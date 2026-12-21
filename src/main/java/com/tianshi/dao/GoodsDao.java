package com.tianshi.dao;

import com.tianshi.entity.Goods;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 表 goods（商品信息） */
public interface GoodsDao {

    Goods selectById(@Param("id") Long id);

    /** 动态条件统计：keyword / categoryId / supplierId / status 均可为 null */
    long countByKeyword(@Param("keyword") String keyword,
                        @Param("categoryId") Long categoryId,
                        @Param("supplierId") Long supplierId,
                        @Param("status") Integer status);

    List<Goods> selectPage(@Param("keyword") String keyword,
                           @Param("categoryId") Long categoryId,
                           @Param("supplierId") Long supplierId,
                           @Param("status") Integer status,
                           @Param("offset") int offset,
                           @Param("limit") int limit);

    /** 商品编号是否重复；修改时用 excludeId 排除自己 */
    int countByGoodsNo(@Param("goodsNo") String goodsNo, @Param("excludeId") Long excludeId);

    /** 入库明细引用数量（删除前检查） */
    long countInboundItems(@Param("goodsId") Long goodsId);

    /** 出库明细引用数量（删除前检查） */
    long countOutboundItems(@Param("goodsId") Long goodsId);

    /** 库存台账是否已存在（删除前检查） */
    long countInventory(@Param("goodsId") Long goodsId);

    int insert(Goods goods);

    int updateById(Goods goods);

    int deleteById(@Param("id") Long id);
}
