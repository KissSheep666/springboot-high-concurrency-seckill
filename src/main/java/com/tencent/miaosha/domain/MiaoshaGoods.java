package com.tencent.miaosha.domain;

import lombok.Data;
import java.util.Date;

/** 秒杀商品实体 */
@Data
public class MiaoshaGoods {
    private Long id;
    private Long goodsId;
    private Double miaoshaPrice;
    private Integer stockCount;
    private Date startDate;
    private Date endDate;
}
