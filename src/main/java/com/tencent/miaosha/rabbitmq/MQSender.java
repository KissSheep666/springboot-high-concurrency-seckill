package com.tencent.miaosha.rabbitmq;

import com.tencent.miaosha.redis.RedisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * RabbitMQ 消息发送者
 *
 * 职责：将秒杀请求序列化为 JSON 字符串，发送到 RabbitMQ 队列
 *
 * 使用 Spring AMQP 的 AmqpTemplate（高层封装）：
 *   convertAndSend(queueName, message) → 自动处理连接/序列化/确认
 *
 * 调用链：
 *   MiaoshaController → MQSender.sendMiaoshaMessage() → AmqpTemplate.convertAndSend()
 *   → RabbitMQ miaosha.queue → MQReceiver.receive()
 */
@Service
public class MQSender {

    private static Logger log = LoggerFactory.getLogger(MQReceiver.class);

    /**
     * AmqpTemplate 是 Spring AMQP 提供的消息发送模板，
     * 类似于 JdbcTemplate，封装了底层 RabbitMQ 连接的细节。
     */
    @Autowired
    AmqpTemplate amqpTemplate;

    /**
     * 发送普通消息到测试队列
     * @param message 任意 Java 对象（会被自动序列化）
     */
    public void send(Object message) {
        String msg = RedisService.beanToString(message);
        log.info("send info:" + msg);
        amqpTemplate.convertAndSend(MQConfig.QUEUE, msg);
    }

    /**
     * 发送秒杀消息
     *
     * 消息体 MiaoshaMessage 只包含两个字段：
     *   - MiaoshaUser：秒杀用户信息
     *   - goodsId：秒杀商品 ID
     *
     * 为什么不在 Controller 层直接操作数据库，而是发到 MQ？
     *   1. 削峰填谷：瞬时高并发请求进入队列，Consumer 以自己的速度消费
     *   2. 解耦：Controller 只负责校验和入队，Consumer 负责下单
     *   3. 弹性：如果 Consumer 处理慢，队列积压不会丢失（durable queue）
     */
    public void sendMiaoshaMessage(MiaoshaMessage mm) {
        String msg = RedisService.beanToString(mm);  // Fastjson 序列化
        log.info("send message:" + msg);
        amqpTemplate.convertAndSend(MQConfig.MIAOSHA_QUEUE, msg);
    }
}
