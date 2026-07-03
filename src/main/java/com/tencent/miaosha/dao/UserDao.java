package com.tencent.miaosha.dao;

import com.tencent.miaosha.domain.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 普通用户数据访问层（测试用，本项目主要使用 MiaoshaUserDao）
 */
@Mapper
public interface UserDao {

    @Select("select * from user where id = #{id}")
    User getById(@Param("id") int id);

    @Insert("insert into user(id, name) values (#{id},#{name})")
    void insert(User user);
}
