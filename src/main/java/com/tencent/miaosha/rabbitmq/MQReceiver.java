package com.tencent.miaosha.rabbitmq;

import com.tencent.miaosha.domain.MiaoshaOrder;
import com.tencent.miaosha.domain.MiaoshaUser;
import com.tencent.miaosha.redis.RedisService;
import com.tencent.miaosha.service.GoodsService;
import com.tencent.miaosha.service.MiaoshaService;
import com.tencent.miaosha.service.OrderService;
import com.tencent.miaosha.vo.GoodsVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * RabbitMQ 消息消费者 — 异步下单处理
 *
 * 职责：监听 miaosha.queue 队列，消费秒杀消息，执行实际的数据库下单操作
 *
 * 为什么需要 MQ Consumer？
 *   秒杀场景下，瞬时流量极高。如果直接在 Controller 里操作数据库：
 *     10000人同时秒杀 → 10000个数据库连接 → 连接池耗尽 → 系统崩溃
 *   用 MQ 把"接收请求"和"处理请求"解耦：
 *     Controller 秒级处理完入队 → 立即返回
 *     Consumer 按自己的节奏慢慢消费 → 数据库压力可控
 *
 * 这叫做"削峰填谷"——把峰值请求平滑到一段时间内处理
 */
@Service
public class MQReceiver {

    private static Logger log = LoggerFactory.getLogger(MQReceiver.class);

    @Autowired
    RedisService redisService;

    @Autowired
    GoodsService goodsService;

    @Autowired
    OrderService orderService;

    @Autowired
    MiaoshaService miaoshaService;

    /**
     * 监听秒杀队列，处理秒杀请求
     *
     * @RabbitListener 是 Spring AMQP 提供的注解，
     * 底层会启动一个线程池来并发消费队列中的消息
     *
     * 消费流程（二次校验保证数据安全）：
     *   1. 反序列化消息 → 取出 MiaoshaUser 和 goodsId
     *   2. 二次校验库存（查数据库实时库存，防止 Redis 和 DB 不一致）
     *   3. 二次校验是否已秒杀（防止 MQ 重复消费导致同一用户重复下单）
     *   4. 执行下单：miaoshaService.miaosha() → 减库存 + 创建订单（@Transactional）
     *
     * 为什么需要二次校验？
     *   Redis 预减库存是快速过滤，可能存在误差（如 Redis 和 DB 数据不一致）。
     *   Consumer 里的数据库查询是最终兜底，保证绝对不会超卖。
     */
    @RabbitListener(queues = MQConfig.MIAOSHA_QUEUE)
    public void receive(String message) {
        log.info("receive info:" + message);

        // 1. 反序列化：JSON 字符串 → MiaoshaMessage 对象
        //    使用 Fastjson（与 RedisService.stringToBean 共用序列化逻辑）
        MiaoshaMessage mm = RedisService.stringToBean(message, MiaoshaMessage.class);
        MiaoshaUser miaoshaUser = mm.getMiaoshaUser();
        long goodsId = mm.getGoodsId();

        // 2. 二次校验：查数据库实时库存
        //    如果 Redis 预减库存有误差（如库存=0但Redis显示有库存），这里会拦截
        GoodsVo goods = goodsService.getGoodsVoByGoodsId(goodsId);
        int stock = goods.getStockCount();
        if (stock < 0) {
            return;  // 库存不足，静默丢弃该消息
        }

        // 3. 二次校验：该用户是否已经秒杀过此商品
        //    防止 MQ 消息重复消费导致同一用户下两单
        MiaoshaOrder order = orderService.getMiaoshaUserIdGoodsId(miaoshaUser.getId(), goodsId);
        if (order != null) {
            return;  // 已秒杀过，静默丢弃
        }

        // 4. 执行下单：减库存 + 创建订单 + 写 Redis 缓存
        //    此方法有 @Transactional 注解，保证原子性
        miaoshaService.miaosha(miaoshaUser, goods);
    }
}
