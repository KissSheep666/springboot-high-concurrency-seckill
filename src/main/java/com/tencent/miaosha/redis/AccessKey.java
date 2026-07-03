package com.tencent.miaosha.redis;

/**
 * 接口限流专用 Key 前缀（动态过期时间）
 *
 * 与其他 Key 类不同：
 *   其他 Key 的过期时间是固定的（如 GoodsKey 60 秒）
 *   AccessKey 的过期时间是动态的，由 @AccessLimit 注解传入
 *
 * 使用方式：
 *   AccessKey ak = AccessKey.withExpire(5);  // 5 秒后过期
 *   redisService.setKey(ak, "/miaosha/path_13000000000", 1);
 */
public class AccessKey extends BasePrefix {

    /** 私有构造函数，只能通过 withExpire 工厂方法创建 */
    private AccessKey(int expireSeconds, String prefix) {
        super(expireSeconds, prefix);
    }

    /**
     * 静态工厂方法 — 创建指定过期时间的 AccessKey
     *
     * @param expireSeconds 过期时间（秒），来自 @AccessLimit 注解
     * @return AccessKey 实例
     */
    public static AccessKey withExpire(int expireSeconds) {
        return new AccessKey(expireSeconds, "access");
    }
}
