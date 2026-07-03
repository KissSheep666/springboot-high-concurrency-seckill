package com.tencent.miaosha.rabbitmq;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 配置类
 *
 * 职责：声明项目使用的消息队列
 *
 * 当前只配置了一个队列：
 *   MIAOSHA_QUEUE = "miaosha.queue" — 秒杀下单队列
 *   durable = true：队列元数据持久化（RabbitMQ 重启后队列不丢失）
 *
 * 为什么只有队列声明，没有交换机/绑定？
 *   使用了 RabbitMQ 的默认交换机（Direct Exchange），
 *   队列名直接作为 routing key，简单高效。
 *   生产环境建议声明专用 Exchange + Binding，便于扩展。
 */
@Configuration
public class MQConfig {

    /** 通用测试队列（当前未使用） */
    public static final String QUEUE = "queue";

    /** 秒杀下单队列 — MQSender 发送，MQReceiver 消费 */
    public static final String MIAOSHA_QUEUE = "miaosha.queue";

    /**
     * 向 Spring 容器注册队列 Bean
     *
     * new Queue(name, durable):
     *   name = MIAOSHA_QUEUE，队列名在 RabbitMQ 中唯一
     *   durable = true：队列元数据持久化，RabbitMQ 重启后队列还在
     *   注意：队列持久化 ≠ 消息持久化，消息持久化需在发送时设置 deliveryMode=2
     */
    @Bean
    public Queue queue() {
        return new Queue(MIAOSHA_QUEUE, true);
    }
}
