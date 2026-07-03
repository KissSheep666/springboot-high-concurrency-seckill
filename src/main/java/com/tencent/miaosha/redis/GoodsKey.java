package com.tencent.miaosha.redis;

/**
 * 商品相关 Redis Key 前缀
 *
 * Key 列表：
 *   GoodsKey:gl（goods list）→ 商品列表页面 HTML，60s 过期
 *   GoodsKey:gd（goods detail）→ 商品详情页面 HTML，60s 过期
 *   GoodsKey:gs（goods stock）→ 秒杀库存数量，永不过期（由 afterPropertiesSet 初始化）
 *
 * 为什么库存 Key 永不过期？
 *   库存是秒杀系统的核心数据，过期后 Redis 中库存消失，
 *   下一次请求会查不到库存，导致所有请求落到数据库。
 */
public class GoodsKey extends BasePrefix {

    public GoodsKey(int expireSeconds, String prefix) {
        super(expireSeconds, prefix);
    }

    public GoodsKey(String prefix) {
        super(prefix);
    }

    public static GoodsKey getGoodsList = new GoodsKey(60, "gl");
    public static GoodsKey getGoodsDetail = new GoodsKey(60, "gd");
    public static GoodsKey getMiaoshaGoodsStock = new GoodsKey("gs");
}
