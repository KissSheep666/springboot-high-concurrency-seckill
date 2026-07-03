package com.tencent.miaosha.domain;

import lombok.Data;

/** 秒杀订单关联实体 */
@Data
public class MiaoshaOrder {
    private Long id;
    private Long userId;
    private Long orderId;
    private Long goodsId;
}
