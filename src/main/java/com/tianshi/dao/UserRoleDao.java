package com.tianshi.dao;

import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 表 user_role */
public interface UserRoleDao {

    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    int deleteByUserId(@Param("userId") Long userId);

    int insertBatch(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);

    int countByRoleId(@Param("roleId") Long roleId);
}