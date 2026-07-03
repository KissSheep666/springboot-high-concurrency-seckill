package com.tencent.miaosha.vo;

import com.tencent.miaosha.domain.MiaoshaUser;
import lombok.Data;

/** 商品详情 VO（含秒杀状态和倒计时） */
@Data
public class GoodsDetailVo {
    private GoodsVo goodsVo;
    private MiaoshaUser miaoshaUser;
    /** 0=未开始, 1=进行中, 2=已结束 */
    private int miaoshaStatus;
    /** 距秒杀开始的秒数，-1=已结束, 0=进行中 */
    private int remainSeconds;
}
