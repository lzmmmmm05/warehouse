package com.tianshi.service;

import com.tianshi.common.PageResult;
import com.tianshi.entity.Goods;

/** 商品信息 */
public interface GoodsService {

    PageResult<Goods> page(String keyword, int pageNum, int pageSize);

    Goods getById(Long id);

    Long add(Goods goods);

    void update(Goods goods);

    void delete(Long id);
}
