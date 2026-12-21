package com.tianshi.dao;

import com.tianshi.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

/** 表 user */
public interface UserDao {

    User selectById(@Param("id") Long id);

    User selectByUsername(@Param("username") String username);

    int countByUsername(@Param("username") String username);

    int insert(User user);

    int updateById(User user);

    int updatePassword(@Param("id") Long id,
                       @Param("password") String password,
                       @Param("salt") String salt,
                       @Param("updateTime") Date updateTime);
}
