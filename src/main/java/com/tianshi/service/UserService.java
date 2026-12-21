package com.tianshi.service;

import com.tianshi.common.PageResult;
import com.tianshi.entity.User;

/** 用户管理 */
public interface UserService {

    PageResult<User> page(String keyword, int pageNum, int pageSize);

    User getById(Long id);
}