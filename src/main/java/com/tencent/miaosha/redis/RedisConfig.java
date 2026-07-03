package com.tencent.miaosha.redis;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

/**
 * Redis 配置类 — 创建 JedisPool 连接池 Bean
 *
 * JedisPool 是 Jedis 客户端提供的连接池实现。
 *
 * 为什么需要连接池？
 *   Jedis 连接不是线程安全的，每次操作需要从池中获取一个连接，
 *   用完归还。连接池避免了频繁创建/销毁 TCP 连接的开销。
 *
 * 重要配置项说明：
 *   maxActive = 1000（application.properties）：最大活跃连接数
 *     → 调大可以支持更多并发 Redis 操作
 *   maxIdle = 800：最大空闲连接数
 *   minIdle = 500：最小空闲连接数（预热连接池，减少冷启动延迟）
 *     → 这 3 个值偏大，适合高并发秒杀场景
 *
 * 生产环境建议：
 *   1. 使用 Lettuce 替代 Jedis（Spring Boot 2.x 默认，基于 Netty，非阻塞）
 *   2. 连接池大小根据实际 QPS 调整，不是越大越好
 */
@Configuration
public class RedisConfig {

    @Value("${spring.redis.host}")
    private String host;

    @Value("${spring.redis.port}")
    private int port;

    /** Redis 连接超时时间（毫秒） */
    @Value("${spring.redis.timeout}")
    private int timeout;

    /** 连接池最大活跃连接数 */
    @Value("${spring.redis.pool.max-active}")
    private int maxActive;

    /** 连接池最大空闲连接数 */
    @Value("${spring.redis.pool.max-idle}")
    private int maxIdle;

    /** 连接池最小空闲连接数（预热用） */
    @Value("${spring.redis.pool.min-idle}")
    private int minIdle;

    /**
     * 创建 JedisPool Bean 并注册到 Spring 容器
     *
     * JedisPoolConfig：连接池配置对象
     * JedisPool(poolConfig, host, port, timeout)：创建连接池
     *   最后一个参数 timeout 是连接超时（不是命令执行超时）
     */
    @Bean
    public JedisPool jedisPoolFactory() {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMinIdle(minIdle);
        poolConfig.setMaxIdle(maxIdle);
        poolConfig.setMaxTotal(maxActive);

        JedisPool jedisPool = new JedisPool(poolConfig, host, port, timeout);
        return jedisPool;
    }
}
