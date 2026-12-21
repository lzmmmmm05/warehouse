package com.tianshi.dao;

import com.tianshi.entity.OperLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 表 oper_log */
public interface OperLogDao {

    int insert(OperLog log);

    List<OperLog> selectPage(@Param("keyword") String keyword,
                             @Param("offset") int offset,
                             @Param("limit") int limit);

    long countByKeyword(@Param("keyword") String keyword);

    int deleteById(@Param("id") Long id);
}