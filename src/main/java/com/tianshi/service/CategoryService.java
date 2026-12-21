package com.tianshi.service;

import com.tianshi.common.PageResult;
import com.tianshi.entity.Category;
import com.tianshi.entity.vo.CategoryNode;

import java.util.List;

/** 商品分类 */
public interface CategoryService {

    PageResult<Category> page(String keyword, int pageNum, int pageSize);

    /** 分类树：平铺的 category 表 → 带 children 的树 */
    List<CategoryNode> tree();

    List<Category> listAll();

    Category getById(Long id);

    Long add(Category category);

    void update(Category category);

    void delete(Long id);
}
