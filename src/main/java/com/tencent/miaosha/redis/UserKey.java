package com.tencent.miaosha.redis;

/**
 * 普通用户 Redis Key 前缀（区别于 MiaoshaUserKey，本项目主要使用 MiaoshaUserKey）
 */
public class UserKey extends BasePrefix {

    public UserKey(String prefix) {
        super(prefix);
    }

    public static UserKey getById = new UserKey("id");
    public static UserKey getByName = new UserKey("name");
}
