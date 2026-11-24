package com.booktally.mapper;

import com.booktally.entity.User;
import org.apache.ibatis.annotations.Param;

public interface UserMapper {

    int insert(User user);

    User selectByUsername(@Param("username") String username);
}