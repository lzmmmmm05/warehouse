package com.tianshi.dao;

import com.tianshi.entity.DictType;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 表 dict_type */
public interface DictTypeDao {

    List<DictType> selectAll();

    DictType selectByCode(@Param("dictCode") String dictCode);

    int insert(DictType type);

    int deleteByCode(@Param("dictCode") String dictCode);
}