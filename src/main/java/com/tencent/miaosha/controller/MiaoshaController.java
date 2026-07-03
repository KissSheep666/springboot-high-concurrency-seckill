package com.tencent.miaosha.controller;

import com.tencent.miaosha.access.AccessLimit;
import com.tencent.miaosha.chain.*;
import com.tencent.miaosha.domain.MiaoshaUser;
import com.tencent.miaosha.rabbitmq.MQSender;
import com.tencent.miaosha.rabbitmq.MiaoshaMessage;
import com.tencent.miaosha.redis.GoodsKey;
import com.tencent.miaosha.redis.RedisService;
import com.tencent.miaosha.service.GoodsService;
import com.tencent.miaosha.service.MiaoshaService;
import com.tencent.miaosha.utils.CodeMsg;
import com.tencent.miaosha.utils.Result;
import com.tencent.miaosha.vo.GoodsVo;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.OutputStream;
import java.util.List;

/**
 * 秒杀核心控制器（现代化重构版）
 *
 * 改进点：
 *   1. @RestController：不再需要每个方法加 @ResponseBody
 *   2. 构造器注入：final 字段，不可变，便于测试
 *   3. @PostMapping/@GetMapping：RESTful 语义清晰
 *   4. 责任链模式：if-else 校验逻辑拆分到 3 个 Handler
 *   5. ConcurrentHashMap：StockCheckHandler 内部线程安全
 */
@RestController
@RequestMapping("/miaosha")
public class MiaoshaController implements InitializingBean {

    private final GoodsService goodsService;
    private final MiaoshaService miaoshaService;
    private final RedisService redisService;
    private final MQSender mqSender;

    /** 责任链 — 三个校验 Handler */
    private final LoginCheckHandler loginCheckHandler;
    private final StockCheckHandler stockCheckHandler;
    private final RepeatCheckHandler repeatCheckHandler;

    public MiaoshaController(GoodsService goodsService, MiaoshaService miaoshaService,
                              RedisService redisService, MQSender mqSender,
                              LoginCheckHandler loginCheckHandler,
                              StockCheckHandler stockCheckHandler,
                              RepeatCheckHandler repeatCheckHandler) {
        this.goodsService = goodsService;
        this.miaoshaService = miaoshaService;
        this.redisService = redisService;
        this.mqSender = mqSender;
        this.loginCheckHandler = loginCheckHandler;
        this.stockCheckHandler = stockCheckHandler;
        this.repeatCheckHandler = repeatCheckHandler;
    }

    /**
     * 系统初始化：库存预热到 Redis + 初始化内存标记
     */
    @Override
    public void afterPropertiesSet() {
        List<GoodsVo> goodsList = goodsService.listGoodsVo();
        if (goodsList == null) return;
        for (GoodsVo goods : goodsList) {
            stockCheckHandler.initStock(goods.getId(), goods.getStockCount());
        }
    }

    /**
     * 秒杀接口（责任链 + MQ 异步下单）
     *
     * 校验链：登录 → 库存（内存+Redis） → 防重复
     * 通过后：发送到 RabbitMQ 异步下单，立即返回"排队中"
     *
     * @param path    隐藏秒杀路径
     * @param goodsId 商品 ID
     * @param user    当前登录用户（UserArgumentResolver 自动注入）
     */
    @PostMapping("/{path}/do_miaosha")
    public Result<Integer> miaosha(@PathVariable("path") String path,
                                    @RequestParam("goodsId") long goodsId,
                                    MiaoshaUser user) {

        // ===== 构造责任链上下文 =====
        SeckillContext ctx = new SeckillContext(user, goodsId);
        ctx.setPath(path);

        // ===== 依次执行校验链（短路：任意失败则立即返回） =====
        if (!loginCheckHandler.handle(ctx)) return Result.error((CodeMsg) ctx.getErrorMsg());
        if (!stockCheckHandler.handle(ctx)) return Result.error((CodeMsg) ctx.getErrorMsg());
        if (!repeatCheckHandler.handle(ctx)) return Result.error((CodeMsg) ctx.getErrorMsg());

        // ===== 校验全通过 → MQ 异步下单 =====
        MiaoshaMessage mm = MiaoshaMessage.builder()
                .miaoshaUser(user)
                .goodsId(goodsId)
                .build();
        mqSender.sendMiaoshaMessage(mm);

        // 0 = 排队中
        return Result.success(0);
    }

    /** 客户端轮询秒杀结果 */
    @GetMapping("/result")
    public Result<Long> miaoshaResult(@RequestParam("goodsId") long goodsId, MiaoshaUser user) {
        if (user == null) return Result.error(CodeMsg.SESSION_ERROR);
        long result = miaoshaService.getMiaoshaResult(user.getId(), goodsId);
        return Result.success(result);
    }

    /** 获取隐藏秒杀路径（需先通过验证码校验 + 限流） */
    @AccessLimit(seconds = 5, maxCount = 5, needLogin = true)
    @GetMapping("/path")
    public Result<String> getMiaoshaPath(@RequestParam("goodsId") long goodsId,
                                          @RequestParam(value = "verifyCode", defaultValue = "0") int verifyCode,
                                          MiaoshaUser user) {
        if (user == null) return Result.error(CodeMsg.SESSION_ERROR);
        if (!miaoshaService.checkVerifyCode(user, goodsId, verifyCode))
            return Result.error(CodeMsg.REQUEST_ILLEGAL);
        String path = miaoshaService.createMiaoshaPath(user, goodsId);
        return Result.success(path);
    }

    /** 生成数学验证码图片 */
    @GetMapping("/verifyCode")
    public void getVerifyCode(@RequestParam("goodsId") long goodsId,
                               MiaoshaUser user, HttpServletResponse response) {
        if (user == null) return;
        try {
            BufferedImage image = miaoshaService.createVerfiyCode(user, goodsId);
            OutputStream out = response.getOutputStream();
            ImageIO.write(image, "JPEG", out);
            out.flush();
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== 旧版接口（保留兼容，但不再使用） =====

    @PostMapping("/{path}/do_miaosha1")
    public Result<?> miaoshaLegacy(@PathVariable("path") String path,
                                    @RequestParam("goodsId") long goodsId, MiaoshaUser user) {
        if (user == null) return Result.error(CodeMsg.SESSION_ERROR);
        GoodsVo goods = goodsService.getGoodsVoByGoodsId(goodsId);
        if (goods.getStockCount() < 0) return Result.error(CodeMsg.MIAO_SHA_OVER);
        return Result.success(miaoshaService.miaosha(user, goods));
    }
}
