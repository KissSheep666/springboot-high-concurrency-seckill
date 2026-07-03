package com.tencent.miaosha.domain;

import com.tencent.miaosha.domain.enums.OrderStatus;
import lombok.Builder;
import lombok.Data;
import java.util.Date;

/**
 * 订单详情实体 — Lombok @Data + @Builder
 *
 * @Builder 实现了建造者模式：
 *   OrderInfo order = OrderInfo.builder()
 *       .userId(1L).goodsId(100L).goodsName("iPhone")
 *       .goodsCount(1).goodsPrice(0.01).status(OrderStatus.NEW.getCode())
 *       .build();
 */
@Data
@Builder
public class OrderInfo {
    private Long id;
    private Long userId;
    private Long goodsId;
    private Long deliveryAddrId;
    private String goodsName;
    private Integer goodsCount;
    private Double goodsPrice;
    private Integer orderChannel;
    private Integer status;
    private Date createDate;
    private Date payDate;
}
