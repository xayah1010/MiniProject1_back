package com.example.mooddiary.dao;

import com.example.mooddiary.dto.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserDao {
  User findByEmail(@Param("email") String email);
  int insertUser(User u);
}
