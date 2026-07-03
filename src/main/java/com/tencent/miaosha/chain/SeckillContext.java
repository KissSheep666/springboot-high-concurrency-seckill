package com.tencent.miaosha.chain;

import com.tencent.miaosha.domain.MiaoshaUser;
import lombok.Data;

/**
 * 秒杀校验上下文 — 在责任链各节点之间传递的数据载体
 *
 * 封装秒杀请求所需的所有信息，避免方法参数过多。
 * 随着链的推进，内部状态会被逐步修改。
 */
@Data
public class SeckillContext {

    /** 当前登录用户 */
    private final MiaoshaUser user;

    /** 秒杀商品 ID */
    private final long goodsId;

    /** 秒杀路径（隐藏地址） */
    private String path;

    /** 校验是否通过（任一 Handler 设为 false 则终止链） */
    private boolean passed = true;

    /** 失败原因（CodeMsg 错误码） */
    private Object errorMsg;

    public SeckillContext(MiaoshaUser user, long goodsId) {
        this.user = user;
        this.goodsId = goodsId;
    }
}
