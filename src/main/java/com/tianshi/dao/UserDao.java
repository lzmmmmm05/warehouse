package com.tianshi.dao;

import com.tianshi.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 表 user */
public interface UserDao {

    User selectById(@Param("id") Long id);

    User selectByUsername(@Param("username") String username);

    int countByUsername(@Param("username") String username);

    int insert(User user);

    int updateById(User user);

    List<User> selectPage(@Param("keyword") String keyword,
                          @Param("offset") int offset,
                          @Param("limit") int limit);

    long countByKeyword(@Param("keyword") String keyword);
}