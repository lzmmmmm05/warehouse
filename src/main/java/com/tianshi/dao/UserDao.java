package com.tianshi.dao;

import com.tianshi.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/** 表 user */
public interface UserDao {

    User selectById(@Param("id") Long id);

    User selectByUsername(@Param("username") String username);

    int countByUsername(@Param("username") String username);

    int countByUsernameExceptId(@Param("username") String username, @Param("id") Long id);

    int insert(User user);

    int updateById(User user);

    /** 逻辑删除：deleted = 1 */
    int deleteById(@Param("id") Long id, @Param("updateTime") Date updateTime);

    int updatePassword(@Param("id") Long id,
                       @Param("password") String password,
                       @Param("salt") String salt,
                       @Param("updateTime") Date updateTime);

    int updateStatus(@Param("id") Long id,
                     @Param("status") Integer status,
                     @Param("updateTime") Date updateTime);

    List<User> selectPage(@Param("keyword") String keyword,
                          @Param("offset") int offset,
                          @Param("limit") int limit);

    long countByKeyword(@Param("keyword") String keyword);
}