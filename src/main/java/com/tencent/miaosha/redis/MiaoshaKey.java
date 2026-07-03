package com.tencent.miaosha.redis;

/**
 * 秒杀相关 Redis Key 前缀
 *
 * Key 列表：
 *   MiaoshaKey:go（goods over）→ 售罄标记，永不过期
 *   MiaoshaKey:mp（miaosha path）→ 秒杀隐藏路径，60s 有效
 *   MiaoshaKey:vc（verify code）→ 数学验证码结果，300s 有效
 *
 * 过期时间设计：
 *   路径 60s：秒杀窗口期足够完成操作，过期后需重新获取（安全考虑）
 *   验证码 300s：给用户足够时间看图+计算，但不过长防止被反复使用
 */
public class MiaoshaKey extends BasePrefix {

    private MiaoshaKey(String prefix) {
        super(prefix);
    }

    private MiaoshaKey(int expireSeconds, String prefix) {
        super(expireSeconds, prefix);
    }

    public static MiaoshaKey isGoodsOver = new MiaoshaKey("go");
    public static MiaoshaKey getMiaoshaPath = new MiaoshaKey(60, "mp");
    public static MiaoshaKey getMiaoshaVerifyCode = new MiaoshaKey(300, "vc");
}
