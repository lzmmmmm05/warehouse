package com.tianshi.dao;

import com.tianshi.entity.Role;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 表 role / user_role */
public interface RoleDao {

    List<Role> selectByUserId(@Param("userId") Long userId);

    List<Role> selectAll();

    Role selectByCode(@Param("roleCode") String roleCode);

    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);
}