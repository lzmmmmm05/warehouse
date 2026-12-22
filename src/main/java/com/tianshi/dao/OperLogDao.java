package com.tianshi.dao;

import com.tianshi.entity.OperLog;
import org.apache.ibatis.annotations.Param;

/** 表 oper_log */
public interface OperLogDao {

    int insert(OperLog log);

    int deleteById(@Param("id") Long id);
}