package com.tencent.miaosha.vo;

import com.tencent.miaosha.domain.Goods;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;

/** 秒杀商品 VO（继承 Goods，追加秒杀字段） */
@Data
@EqualsAndHashCode(callSuper = true)
public class GoodsVo extends Goods {
    private Double miaoshaPrice;
    private Integer stockCount;
    private Date startDate;
    private Date endDate;
}
