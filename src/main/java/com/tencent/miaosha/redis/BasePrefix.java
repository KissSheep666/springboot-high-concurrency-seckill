package com.tencent.miaosha.redis;

/**
 * Redis Key 前缀抽象基类
 *
 * 设计思想（面试亮点）：
 *   通过"子类名 + 前缀"自动生成命名空间，避免不同业务模块的 Key 冲突。
 *
 * 例：
 *   new GoodsKey(60, "gl")  → getPrefix() 返回 "GoodsKey:gl"
 *   new MiaoshaKey(300, "vc") → getPrefix() 返回 "MiaoshaKey:vc"
 *
 * 好处：
 *   1. 自描述：看到 Key 就知道是哪个模块的什么数据
 *   2. 防冲突：不同模块即使业务 Key 相同，前缀不同也不会覆盖
 *   3. 统一管理：过期时间集中配置，不会到处散落硬编码的秒数
 *
 * 实际 Redis 存储示例：
 *   GoodsKey:gl           → 商品列表页面 HTML
 *   GoodsKey:gs1          → 商品 ID=1 的秒杀库存
 *   MiaoshaKey:vc13000000000,1 → 用户 13000000000 对商品 1 的验证码
 */
public abstract class BasePrefix implements KeyPrefix {

    /** Key 的过期时间（秒），0 表示永不过期 */
    private int expireSeconds;

    /** 业务标识前缀（如 "gl" = goods list, "vc" = verify code） */
    private String prefix;

    /**
     * 构造函数 — 永不过期
     * @param prefix 业务标识前缀
     */
    public BasePrefix(String prefix) {
        this(0, prefix);
    }

    /**
     * 构造函数 — 指定过期时间
     * @param expireSeconds 过期时间（秒）
     * @param prefix 业务标识前缀
     */
    public BasePrefix(int expireSeconds, String prefix) {
        this.expireSeconds = expireSeconds;
        this.prefix = prefix;
    }

    @Override
    public int expireSeconds() {
        return expireSeconds;
    }

    /**
     * 生成最终 Key 前缀
     *
     * 格式：子类类名 + ":" + 业务前缀
     *
     * getClass().getSimpleName() 在 GoodsKey 调用时返回 "GoodsKey"
     * 在 MiaoshaKey 调用时返回 "MiaoshaKey"
     * 从而实现"由调用者决定命名空间"的效果（模板方法模式的体现）
     */
    @Override
    public String getPrefix() {
        String className = getClass().getSimpleName();
        return className + ":" + prefix;
    }
}
