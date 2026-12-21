package com.tianshi.dao;

import com.tianshi.entity.Role;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/** 表 role / role_menu */
public interface RoleDao {

    List<Role> selectByUserId(@Param("userId") Long userId);

    List<Role> selectAll();

    Role selectByCode(@Param("roleCode") String roleCode);

    Role selectById(@Param("id") Long id);

    List<Role> selectPage(@Param("keyword") String keyword,
                          @Param("offset") int offset,
                          @Param("limit") int limit);

    long countByKeyword(@Param("keyword") String keyword);

    int countByCode(@Param("roleCode") String roleCode, @Param("id") Long id);

    int insert(Role role);

    int updateById(Role role);

    int deleteById(@Param("id") Long id);

    int deleteUserRoleByRoleId(@Param("roleId") Long roleId);

    /** 角色已分配的菜单 id */
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);

    int deleteRoleMenu(@Param("roleId") Long roleId);

    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);

    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /** 角色创建时间用 Date 参数，避免实体字段为空时 SQL 失败 */
    int touchCreateTime(@Param("id") Long id, @Param("createTime") Date createTime);
}