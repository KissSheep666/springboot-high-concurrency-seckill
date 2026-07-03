package com.tencent.miaosha.controller;

import com.tencent.miaosha.domain.MiaoshaUser;
import com.tencent.miaosha.service.GoodsService;
import com.tencent.miaosha.utils.Result;
import com.tencent.miaosha.vo.GoodsDetailVo;
import com.tencent.miaosha.vo.GoodsVo;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器（RESTful 版）
 *
 * 去掉页面缓存（Thymeleaf 手动渲染），只返回 JSON。
 * 前端 Vue 3 负责页面渲染和缓存策略。
 */
@RestController
@RequestMapping("/goods")
public class GoodsController {

    private final GoodsService goodsService;

    public GoodsController(GoodsService goodsService) {
        this.goodsService = goodsService;
    }

    /** 商品列表（JSON 接口，新增） */
    @GetMapping("/list")
    public Result<List<GoodsVo>> list(MiaoshaUser user) {
        List<GoodsVo> list = goodsService.listGoodsVo();
        return Result.success(list);
    }

    /** 商品详情（JSON，含秒杀状态） */
    @GetMapping("/detail/{goodsId}")
    public Result<GoodsDetailVo> detail(@PathVariable("goodsId") long goodsId, MiaoshaUser user) {
        GoodsVo goodsVo = goodsService.getGoodsVoByGoodsId(goodsId);
        long now = System.currentTimeMillis();
        long startAt = goodsVo.getStartDate().getTime();
        long endAt = goodsVo.getEndDate().getTime();

        int status, remain;
        if (now < startAt)        { status = 0; remain = (int) ((startAt - now) / 1000); }
        else if (now > endAt)     { status = 2; remain = -1; }
        else                      { status = 1; remain = 0; }

        GoodsDetailVo vo = new GoodsDetailVo();
        vo.setGoodsVo(goodsVo);
        vo.setMiaoshaUser(user);
        vo.setMiaoshaStatus(status);
        vo.setRemainSeconds(remain);
        return Result.success(vo);
    }
}
