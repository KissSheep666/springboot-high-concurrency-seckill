package com.tencent.miaosha.service;

import com.tencent.miaosha.domain.MiaoshaOrder;
import com.tencent.miaosha.domain.MiaoshaUser;
import com.tencent.miaosha.domain.OrderInfo;
import com.tencent.miaosha.redis.MiaoshaKey;
import com.tencent.miaosha.redis.RedisService;
import com.tencent.miaosha.utils.MD5Utils;
import com.tencent.miaosha.utils.UUIDUtil;
import com.tencent.miaosha.vo.GoodsVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

@Service
public class MiaoshaService {

    private final GoodsService goodsService;
    private final OrderService orderService;
    private final RedisService redisService;

    public MiaoshaService(GoodsService goodsService, OrderService orderService, RedisService redisService) {
        this.goodsService = goodsService;
        this.orderService = orderService;
        this.redisService = redisService;
    }

    @Transactional
    public OrderInfo miaosha(MiaoshaUser user, GoodsVo goods) {
        goodsService.reduceStock(goods);
        return orderService.createOrder(user, goods);
    }

    /** 轮询结果：>0=订单ID, -1=失败, 0=排队中 */
    public long getMiaoshaResult(Long userId, long goodsId) {
        MiaoshaOrder order = orderService.getMiaoshaUserIdGoodsId(userId, goodsId);
        if (order != null) return order.getOrderId();
        return redisService.exists(MiaoshaKey.isGoodsOver, "" + goodsId) ? -1 : 0;
    }

    public boolean checkVerifyCode(MiaoshaUser user, long goodsId, int verifyCode) {
        if (user == null || goodsId <= 0) return false;
        Integer codeInRedis = redisService.getKey(MiaoshaKey.getMiaoshaVerifyCode,
                user.getId() + "," + goodsId, Integer.class);
        if (codeInRedis == null || codeInRedis - verifyCode != 0) return false;
        redisService.delete(MiaoshaKey.getMiaoshaVerifyCode, user.getId() + "," + goodsId);
        return true;
    }

    public String createMiaoshaPath(MiaoshaUser user, long goodsId) {
        if (user == null || goodsId < 0) return null;
        String path = MD5Utils.md5(UUIDUtil.uuid() + "123456");
        redisService.setKey(MiaoshaKey.getMiaoshaPath, user.getId() + "_" + goodsId, path);
        return path;
    }

    public BufferedImage createVerfiyCode(MiaoshaUser user, long goodsId) {
        if (user == null || goodsId <= 0) return null;
        int width = 100, height = 32;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics g = image.getGraphics();
        g.setColor(new Color(0xDCDCDC)); g.fillRect(0, 0, width, height);
        g.setColor(Color.black); g.drawRect(0, 0, width - 1, height - 1);
        Random rdm = new Random();
        for (int i = 0; i < 50; i++) g.drawOval(rdm.nextInt(width), rdm.nextInt(height), 0, 0);
        String verifyCode = generateVerifyCode(rdm);
        g.setColor(new Color(0, 100, 0)); g.setFont(new Font("Candara", Font.BOLD, 24));
        g.drawString(verifyCode, 8, 24); g.dispose();
        redisService.setKey(MiaoshaKey.getMiaoshaVerifyCode, user.getId() + "," + goodsId, calc(verifyCode));
        return image;
    }

    private static int calc(String expr) {
        try { return (Integer) new ScriptEngineManager().getEngineByName("JavaScript").eval(expr); }
        catch (Exception e) { return 0; }
    }

    private final char[] opt = {'+', '-', '*'};
    private String generateVerifyCode(Random rdm) {
        return "" + rdm.nextInt(10) + opt[rdm.nextInt(3)]
                + rdm.nextInt(10) + opt[rdm.nextInt(3)]
                + rdm.nextInt(10) + opt[rdm.nextInt(3)] + rdm.nextInt(10);
    }
}
