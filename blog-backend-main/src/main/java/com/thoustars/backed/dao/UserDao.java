package com.thoustars.backed.dao;

import com.thoustars.backed.entity.User;
import com.thoustars.backed.entity.Role;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface UserDao {
    @Insert("insert into user(username, password, role) values(#{username}, #{password}, #{role})")
    Integer addUser(User user);
    @Delete("delete from user where id = #{id}")
    Integer deleteUser(Integer id);
    @Update("update user set username = #{username}, password = #{password}, role = #{role} where id = #{id}")
    Integer updateUser(User user);
    @Select("select * from user where id = #{id}")
    User getUserById(Integer id);
    @Select("select * from user where username = #{username}")
    User getUserByUsername(String username);
    @Select("select * from user")
    List<User> getAllUser();
    
    @Select("select * from user where role = #{role}")
    List<User> findByRole(Role role);
}