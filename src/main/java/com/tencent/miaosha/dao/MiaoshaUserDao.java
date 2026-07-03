package com.tencent.miaosha.dao;

import com.tencent.miaosha.domain.MiaoshaUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 秒杀用户数据访问层
 *
 * 手机号 = 用户 ID（本项目的特殊设计）
 * 只有两个操作：根据 ID 查询、更新密码
 */
@Mapper
public interface MiaoshaUserDao {

    @Select("select * from miaosha_user where id = #{id}")
    MiaoshaUser getMiaoshaUserById(@Param("id") long id);

    @Update("update miaosha_user set password = #{password} where id = #{id}")
    void update(MiaoshaUser miaoshaUser);
}
