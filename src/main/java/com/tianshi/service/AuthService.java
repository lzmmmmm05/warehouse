package com.tianshi.service;

import com.tianshi.entity.User;

/** 认证：登录、注册 */
public interface AuthService {

    /** 登录成功返回已清空 password/salt 的用户；失败抛 BizException */
    User login(String username, String password);

    /** 注册账号，返回新用户 */
    User register(String username, String password, String realName, String phone);
}
