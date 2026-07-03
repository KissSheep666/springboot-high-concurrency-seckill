package com.tencent.miaosha.redis;

import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

/**
 * Redis 操作服务层
 *
 * 对 Jedis 原生 API 的统一封装，提供类型安全的泛型方法。
 * 所有方法都遵循"获取连接 → 操作 → finally 归还连接"的模式，防止连接泄漏。
 *
 * 核心特性：
 *   1. 泛型方法：自动根据 clazz 参数进行 JSON ↔ 对象序列化/反序列化
 *   2. KeyPrefix 机制：自动拼接命名空间 + 过期时间管理
 *   3. finally 归还连接：无论操作成功与否，连接都会归还到连接池
 *
 * 为什么不用 Spring Data Redis？
 *   课程教学目的，直接使用 Jedis 原生化操作来理解 Redis 底层交互。
 *   生产环境推荐使用 Spring Data Redis 或 Lettuce。
 */
@Service
public class RedisService {

    @Autowired
    JedisPool jedisPool;

    /**
     * 从 Redis 获取数据并自动反序列化为指定类型
     *
     * @param prefix Key 前缀对象（包含过期时间和命名空间）
     * @param key    业务 Key
     * @param clazz  目标类型（String / Integer / Long / 复杂对象）
     * @return 反序列化后的对象，Key 不存在则返回 null
     *
     * 例：redisService.getKey(GoodsKey.getGoodsList, "", String.class)
     *     → 实际 Redis Key = "GoodsKey:gl"
     */
    public <T> T getKey(KeyPrefix prefix, String key, Class<T> clazz) {
        Jedis jedis = null;
        try {
            jedis = jedisPool.getResource();                // 从连接池获取连接
            String real = prefix.getPrefix() + key;         // 拼接完整 Key
            String str = jedis.get(real);                   // 执行 GET 命令
            T t = stringToBean(str, clazz);                 // 反序列化
            return t;
        } finally {
            returnToPool(jedis);                            // finally 保证归还连接
        }
    }

    /**
     * 向 Redis 存入数据（带过期时间）
     *
     * @param prefix Key 前缀对象
     * @param key    业务 Key
     * @param value  要存储的值（支持基本类型、String、复杂对象）
     * @return 是否操作成功
     *
     * 逻辑：
     *   - 如果 prefix.expireSeconds() <= 0 → 使用 SET（永不过期）
     *   - 如果 prefix.expireSeconds() > 0  → 使用 SETEX（带自动过期）
     *
     * 例：redisService.setKey(GoodsKey.getGoodsList, "", html)
     *     → SETEX GoodsKey:gl 60 "<html>...</html>"  （60秒后自动删除）
     */
    public <T> Boolean setKey(KeyPrefix prefix, String key, T value) {
        Jedis jedis = null;
        try {
            jedis = jedisPool.getResource();
            String str = beanToString(value);               // 序列化为字符串
            if (str == null || str.length() <= 0) {
                return false;
            }
            String real = prefix.getPrefix() + key;         // 拼接完整 Key
            int seconds = prefix.expireSeconds();           // 获取过期时间
            if (seconds <= 0) {
                jedis.set(real, str);                       // 永不过期
            } else {
                jedis.setex(real, seconds, str);            // seconds 秒后自动过期
            }
            return true;
        } finally {
            returnToPool(jedis);
        }
    }

    /**
     * 判断 Key 是否存在
     */
    public <T> Boolean exists(KeyPrefix prefix, String key) {
        Jedis jedis = null;
        try {
            jedis = jedisPool.getResource();
            String real = prefix.getPrefix() + key;
            return jedis.exists(real);
        } finally {
            returnToPool(jedis);
        }
    }

    /**
     * 自增计数器（原子操作）
     *
     * 使用场景：接口限流计数
     * Redis INCR 是原子操作，不会被并发打断
     */
    public <T> Long incr(KeyPrefix prefix, String key) {
        Jedis jedis = null;
        try {
            jedis = jedisPool.getResource();
            String real = prefix.getPrefix() + key;
            return jedis.incr(real);
        } finally {
            returnToPool(jedis);
        }
    }

    /**
     * 自减计数器（原子操作）
     *
     * 使用场景：秒杀库存预减
     * 这是整个秒杀系统最核心的操作之一：
     *   - 原子性：Redis 单线程，DECR 不会被其他命令打断
     *   - 返回当前值：减完后如果 < 0 说明库存不足
     *
     * 为什么不用 GET + SET？
     *   GET 读到库存=5，然后 SET 为 4，中间可能被其他线程插入
     *   线程A GET=5 → 线程B GET=5 → A SET=4 → B SET=4
     *   → 两个请求只减了1个库存！而 DECR 一次就完成，不会出现这种问题
     */
    public <T> Long decr(KeyPrefix prefix, String key) {
        Jedis jedis = null;
        try {
            jedis = jedisPool.getResource();
            String real = prefix.getPrefix() + key;
            return jedis.decr(real);
        } finally {
            returnToPool(jedis);
        }
    }

    /**
     * 删除 Key
     */
    public <T> Long delete(KeyPrefix prefix, String key) {
        Jedis jedis = null;
        try {
            jedis = jedisPool.getResource();
            String real = prefix.getPrefix() + key;
            return jedis.del(real);
        } finally {
            returnToPool(jedis);
        }
    }

    // ==================== 序列化工具方法 ====================

    /**
     * 对象 → JSON 字符串
     *
     * 基础类型直接 toString()，复杂对象用 Fastjson 序列化
     */
    public static <T> String beanToString(T value) {
        if (value == null) {
            return null;
        }
        Class<?> clazz = value.getClass();
        if (clazz == int.class || clazz == Integer.class) {
            return "" + value;
        } else if (clazz == String.class) {
            return (String) value;
        } else if (clazz == long.class || clazz == Long.class) {
            return "" + value;
        } else {
            // 复杂对象（如 MiaoshaUser）→ JSON
            return JSON.toJSONString(value);
        }
    }

    /**
     * JSON 字符串 → 指定类型对象
     *
     * 基础类型直接强转，复杂对象用 Fastjson 反序列化
     */
    @SuppressWarnings("unchecked")
    public static <T> T stringToBean(String str, Class<T> clazz) {
        if (str == null || str.length() <= 0 || clazz == null) {
            return null;
        }
        if (clazz == int.class || clazz == Integer.class) {
            return (T) Integer.valueOf(str);
        } else if (clazz == String.class) {
            return (T) str;
        } else if (clazz == long.class || clazz == Long.class) {
            return (T) Long.valueOf(str);
        } else {
            // 复杂对象 → JSON 反序列化
            return JSON.toJavaObject(JSON.parseObject(str), clazz);
        }
    }

    /**
     * 归还 Jedis 连接到连接池
     *
     * 为什么使用 Jedis 连接池？
     *   Jedis 连接不是线程安全的，每次操作从池中取一个连接，
     *   用完归还（复用连接，避免频繁创建/销毁 TCP 连接的开销）
     */
    private void returnToPool(Jedis jedis) {
        if (jedis != null) {
            jedis.close();  // 本质是归还连接，不是关闭 TCP
        }
    }
}
