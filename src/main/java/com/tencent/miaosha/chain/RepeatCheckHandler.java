package com.tencent.miaosha.chain;

import com.tencent.miaosha.domain.MiaoshaOrder;
import com.tencent.miaosha.service.OrderService;
import com.tencent.miaosha.utils.CodeMsg;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 防重复秒杀 Handler — 检查用户是否已经秒杀过此商品
 */
@Component
public class RepeatCheckHandler implements SeckillHandler {

    private final OrderService orderService;

    @Autowired
    public RepeatCheckHandler(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public boolean handle(SeckillContext ctx) {
        MiaoshaOrder order = orderService.getMiaoshaUserIdGoodsId(
                ctx.getUser().getId(), ctx.getGoodsId());
        if (order != null) {
            ctx.setPassed(false);
            ctx.setErrorMsg(CodeMsg.REPEAT_MIAO_SHA);
            return false;
        }
        return true;
    }
}
