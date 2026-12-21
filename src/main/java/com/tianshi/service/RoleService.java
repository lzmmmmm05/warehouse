package com.tianshi.service;

import com.tianshi.common.PageResult;
import com.tianshi.entity.Role;

import java.util.List;

/** 角色与角色菜单授权 */
public interface RoleService {

    PageResult<Role> page(String keyword, int pageNum, int pageSize);

    List<Role> all();

    Long add(Role role);

    void update(Role role);

    void delete(Long id);

    /** 覆盖式授权：先清空再插入 */
    void auth(Long roleId, List<Long> menuIds);

    List<Long> menuIds(Long roleId);
}