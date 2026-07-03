package com.tencent.miaosha.redis;

/**
 * 订单相关 Redis Key 前缀
 *
 * Key 格式：OrderKey:moug + userId + "_" + goodsId
 *
 * 语义："moug" = Miaosha Order User Goods（秒杀订单-用户-商品映射）
 *
 * 客户端轮询 /miaosha/result 时先查这个 Key：
 *   - 存在 → 秒杀成功，返回 orderId
 *   - 不存在 → 继续检查售罄标记
 */
public class OrderKey extends BasePrefix {

    public OrderKey(String prefix) {
        super(prefix);
    }

    /** 用户-商品 → 秒杀订单的映射 */
    public static OrderKey getKeyByUidGid = new OrderKey("moug");
}
