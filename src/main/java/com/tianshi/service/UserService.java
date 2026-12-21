package com.tianshi.service;

import com.tianshi.entity.User;

/** 个人中心相关：查询资料、修改资料、修改密码 */
public interface UserService {

    User getById(Long id);

    /** 修改自己的资料（姓名、手机） */
    void updateProfile(Long id, String realName, String phone);

    /** 修改自己的密码，需校验旧密码 */
    void changePassword(Long id, String oldPassword, String newPassword);
}
