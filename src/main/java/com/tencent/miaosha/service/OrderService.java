package com.tencent.miaosha.service;

import com.tencent.miaosha.dao.OrderDao;
import com.tencent.miaosha.domain.MiaoshaOrder;
import com.tencent.miaosha.domain.MiaoshaUser;
import com.tencent.miaosha.domain.OrderInfo;
import com.tencent.miaosha.domain.enums.OrderStatus;
import com.tencent.miaosha.redis.OrderKey;
import com.tencent.miaosha.redis.RedisService;
import com.tencent.miaosha.vo.GoodsVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;

/**
 * 订单服务（构造器注入 + Builder 模式）
 */
@Service
public class OrderService {

    private final OrderDao orderDao;
    private final RedisService redisService;

    public OrderService(OrderDao orderDao, RedisService redisService) {
        this.orderDao = orderDao;
        this.redisService = redisService;
    }

    /** 查询用户-商品的秒杀记录（先查 Redis） */
    public MiaoshaOrder getMiaoshaUserIdGoodsId(long userId, long goodsId) {
        return redisService.getKey(OrderKey.getKeyByUidGid, userId + "_" + goodsId, MiaoshaOrder.class);
    }

    /** 根据订单 ID 查详情 */
    public OrderInfo getOrderById(long orderId) {
        return orderDao.getOrderById(orderId);
    }

    /**
     * 创建订单（@Transactional + Builder 模式）
     *
     * 现代写法：OrderInfo.builder() 链式构建，替代 new + 一堆 set
     */
    @Transactional
    public OrderInfo createOrder(MiaoshaUser user, GoodsVo goods) {

        // Builder 模式构建订单
        OrderInfo orderInfo = OrderInfo.builder()
                .userId(user.getId())
                .goodsId(goods.getId())
                .goodsName(goods.getGoodsName())
                .goodsCount(1)
                .goodsPrice(goods.getGoodsPrice())
                .deliveryAddrId(0L)
                .orderChannel(1)
                .status(OrderStatus.NEW.getCode())   // 枚举替代魔法数字
                .createDate(new Date())
                .build();

        orderDao.insert(orderInfo);  // @SelectKey 自动回填 ID

        // 插入秒杀关联记录
        MiaoshaOrder miaoshaOrder = new MiaoshaOrder();
        miaoshaOrder.setUserId(user.getId());
        miaoshaOrder.setGoodsId(goods.getId());
        miaoshaOrder.setOrderId(orderInfo.getId());
        orderDao.insertMiaoshaOrder(miaoshaOrder);

        // 写入 Redis（供轮询查询）
        redisService.setKey(OrderKey.getKeyByUidGid, user.getId() + "_" + goods.getId(), miaoshaOrder);

        return orderInfo;
    }
}
