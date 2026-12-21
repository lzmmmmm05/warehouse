package com.tianshi.service;

import com.tianshi.entity.Menu;
import com.tianshi.entity.User;

import java.util.List;
import java.util.Set;

/** 认证与权限：登录、注册、角色/权限码加载 */
public interface AuthService {

    /** 登录成功返回已清空 password/salt 的用户；失败抛 BizException */
    User login(String username, String password);

    /** 注册普通账号（默认角色 keeper），返回新用户 */
    User register(String username, String password, String realName, String phone);

    List<String> listRoleCodes(Long userId);

    Set<String> listPerms(Long userId);

    List<Menu> listMenus(Long userId);
}