package com.tencent.miaosha.chain;

import com.tencent.miaosha.redis.GoodsKey;
import com.tencent.miaosha.redis.RedisService;
import com.tencent.miaosha.utils.CodeMsg;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 库存校验 Handler — Redis 预减库存 + 内存标记售罄
 *
 * 职责：
 *   1. 检查内存标记（ConcurrentHashMap）是否已售罄
 *   2. Redis DECR 原子预减库存
 *   3. 库存不足时标记售罄
 */
@Component
public class StockCheckHandler implements SeckillHandler {

    private final RedisService redisService;

    /** 内存标记：ConcurrentHashMap 替代 HashMap，保证线程安全 */
    private final ConcurrentHashMap<Long, Boolean> localOverMap = new ConcurrentHashMap<>();

    @Autowired
    public StockCheckHandler(RedisService redisService) {
        this.redisService = redisService;
    }

    /**
     * 初始化库存到内存标记（由 Controller 层在 afterPropertiesSet 中调用）
     */
    public void initStock(long goodsId, int stockCount) {
        redisService.setKey(GoodsKey.getMiaoshaGoodsStock, "" + goodsId, stockCount);
        localOverMap.put(goodsId, false);
    }

    @Override
    public boolean handle(SeckillContext ctx) {
        long goodsId = ctx.getGoodsId();

        // 第一关：内存标记，售罄直接返回（连 Redis 都不访问）
        Boolean isOver = localOverMap.get(goodsId);
        if (isOver != null && isOver) {
            ctx.setPassed(false);
            ctx.setErrorMsg(CodeMsg.MIAO_SHA_OVER);
            return false;
        }

        // 第二关：Redis 原子预减库存
        long stock = redisService.decr(GoodsKey.getMiaoshaGoodsStock, "" + goodsId);
        if (stock < 0) {
            localOverMap.put(goodsId, true);  // 标记售罄
            ctx.setPassed(false);
            ctx.setErrorMsg(CodeMsg.MIAO_SHA_OVER);
            return false;
        }
        return true;
    }
}
