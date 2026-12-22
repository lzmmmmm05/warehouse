package com.tianshi.service;

import com.tianshi.entity.Goods;

import java.util.List;

/** 商品信息 */
public interface GoodsService {

    List<Goods> list(String keyword);

    Goods getById(Long id);

    Long add(Goods goods);

    void update(Goods goods);

    void delete(Long id);
}
