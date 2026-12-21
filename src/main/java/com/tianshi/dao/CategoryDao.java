package com.tianshi.dao;

import com.tianshi.entity.Category;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 表 category（商品分类） */
public interface CategoryDao {

    Category selectById(@Param("id") Long id);

    List<Category> selectAll();

    long countByKeyword(@Param("keyword") String keyword);

    List<Category> selectPage(@Param("keyword") String keyword,
                              @Param("offset") int offset,
                              @Param("limit") int limit);

    /** 分类编码是否重复；修改时用 excludeId 排除自己 */
    int countByCode(@Param("code") String code, @Param("excludeId") Long excludeId);

    /** 子分类数量（删除前检查） */
    long countChildren(@Param("parentId") Long parentId);

    /** 使用该分类的商品数量（删除前检查） */
    long countGoods(@Param("categoryId") Long categoryId);

    int insert(Category category);

    int updateById(Category category);

    int deleteById(@Param("id") Long id);
}
