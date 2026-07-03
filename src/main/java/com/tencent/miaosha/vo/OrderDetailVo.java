package com.tencent.miaosha.vo;

import com.tencent.miaosha.domain.OrderInfo;
import lombok.Data;

/** 订单详情 VO */
@Data
public class OrderDetailVo {
    private GoodsVo goods;
    private OrderInfo order;
}
