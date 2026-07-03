package com.tencent.miaosha.redis;

/**
 * 秒杀用户 Redis Key 前缀
 *
 * Key 列表：
 *   MiaoshaUserKey:tk（token）→ 用户 Session，TOKEN_EXPIRE=2天过期
 *   MiaoshaUserKey:id（id）→ 用户 ID → 用户信息缓存，永不过期
 *
 * Token 过期时间为什么是 2 天？
 *   平衡安全性和用户体验：太短（几小时）用户频繁登录，太长（永久）不安全。
 *   每次请求会刷新 Cookie 有效期（续期机制）。
 */
public class MiaoshaUserKey extends BasePrefix {

    /** Token 有效期：2 天（秒） */
    public static final int TOKEN_EXPIRE = 3600 * 24 * 2;

    private MiaoshaUserKey(int expireSeconds, String prefix) {
        super(expireSeconds, prefix);
    }

    public static MiaoshaUserKey token = new MiaoshaUserKey(TOKEN_EXPIRE, "tk");
    public static MiaoshaUserKey getById = new MiaoshaUserKey(0, "id");
}
