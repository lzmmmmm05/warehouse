package com.tianshi.dao;

import com.tianshi.entity.DictItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 表 dict_item */
public interface DictItemDao {

    List<DictItem> selectByCode(@Param("dictCode") String dictCode);

    DictItem selectById(@Param("id") Long id);

    int insert(DictItem item);

    int updateById(DictItem item);

    int deleteById(@Param("id") Long id);
}