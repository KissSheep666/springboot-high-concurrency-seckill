package com.tencent.miaosha.redis;

/**
 * Redis Key 前缀接口
 *
 * 定义了两个核心方法：
 *   expireSeconds()：Key 的过期时间（秒），0 表示永不过期
 *   getPrefix()：Key 的前缀（命名空间），如 "GoodsKey:gl"
 *
 * 所有 Key 前缀类（GoodsKey、MiaoshaKey 等）都实现此接口，
 * 通过 BasePrefix 抽象类提供默认实现。
 *
 * 这是一个典型的"面向接口编程"例子：
 *   RedisService 不依赖具体的 Key 类，只依赖 KeyPrefix 接口，
 *   新增一种 Key 类型时只需新建一个类实现此接口，RedisService 无需修改。
 */
public interface KeyPrefix {

    /** Key 的过期时间（秒） */
    int expireSeconds();

    /** Key 的前缀（含命名空间） */
    String getPrefix();
}
