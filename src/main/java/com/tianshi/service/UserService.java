package com.tianshi.service;

import com.tianshi.common.PageResult;
import com.tianshi.entity.User;

import java.util.List;

/** 用户管理 */
public interface UserService {

    PageResult<User> page(String keyword, int pageNum, int pageSize);

    User getById(Long id);

    /** 新增用户，roleIds 可为空（为空则不给角色） */
    Long add(User user, String plainPassword, List<Long> roleIds);

    void update(User user);

    void delete(Long id);

    void resetPassword(Long id, String plainPassword);

    void changeStatus(Long id, Integer status);

    void assignRoles(Long id, List<Long> roleIds);

    List<Long> listRoleIds(Long id);

    // ---------------- 个人中心 ----------------

    /** 修改自己的资料（姓名、手机） */
    void updateProfile(Long id, String realName, String phone);

    /** 修改自己的密码，需校验旧密码 */
    void changePassword(Long id, String oldPassword, String newPassword);
}