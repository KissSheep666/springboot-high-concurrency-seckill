package com.tencent.miaosha.rabbitmq;

import com.tencent.miaosha.domain.MiaoshaUser;
import lombok.Builder;
import lombok.Data;

/**
 * RabbitMQ 秒杀消息体 — @Data + @Builder
 *
 * 使用 Builder：
 *   MiaoshaMessage mm = MiaoshaMessage.builder()
 *       .miaoshaUser(user).goodsId(goodsId).build();
 */
@Data
@Builder
public class MiaoshaMessage {
    private MiaoshaUser miaoshaUser;
    private long goodsId;
}
