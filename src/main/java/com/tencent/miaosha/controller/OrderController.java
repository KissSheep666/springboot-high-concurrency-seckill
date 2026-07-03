package com.tencent.miaosha.controller;

import com.tencent.miaosha.domain.MiaoshaUser;
import com.tencent.miaosha.domain.OrderInfo;
import com.tencent.miaosha.service.GoodsService;
import com.tencent.miaosha.service.OrderService;
import com.tencent.miaosha.utils.CodeMsg;
import com.tencent.miaosha.utils.Result;
import com.tencent.miaosha.vo.GoodsVo;
import com.tencent.miaosha.vo.OrderDetailVo;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器（RESTful 版）
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;
    private final GoodsService goodsService;

    public OrderController(OrderService orderService, GoodsService goodsService) {
        this.orderService = orderService;
        this.goodsService = goodsService;
    }

    @GetMapping("/detail")
    public Result<OrderDetailVo> info(@RequestParam("orderId") long orderId, MiaoshaUser user) {
        if (user == null) return Result.error(CodeMsg.SESSION_ERROR);

        OrderInfo order = orderService.getOrderById(orderId);
        if (order == null) return Result.error(CodeMsg.ORDER_NOT_EXIST);

        GoodsVo goods = goodsService.getGoodsVoByGoodsId(order.getGoodsId());
        OrderDetailVo vo = new OrderDetailVo();
        vo.setOrder(order);
        vo.setGoods(goods);
        return Result.success(vo);
    }
}
