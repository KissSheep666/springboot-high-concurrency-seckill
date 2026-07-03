package com.tencent.miaosha.service;

import com.tencent.miaosha.dao.GoodsDao;
import com.tencent.miaosha.domain.MiaoshaGoods;
import com.tencent.miaosha.vo.GoodsVo;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GoodsService {

    private final GoodsDao goodsDao;

    public GoodsService(GoodsDao goodsDao) {
        this.goodsDao = goodsDao;
    }

    public List<GoodsVo> listGoodsVo() {
        return goodsDao.listGoodsVo();
    }

    public GoodsVo getGoodsVoByGoodsId(long goodsId) {
        return goodsDao.getGoodsVoByGoodsId(goodsId);
    }

    public void reduceStock(GoodsVo goods) {
        MiaoshaGoods g = new MiaoshaGoods();
        g.setGoodsId(goods.getId());
        goodsDao.reduceStock(g.getGoodsId());
    }
}
