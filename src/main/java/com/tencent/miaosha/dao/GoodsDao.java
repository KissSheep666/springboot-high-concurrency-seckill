package com.tencent.miaosha.dao;

import com.tencent.miaosha.domain.MiaoshaGoods;
import com.tencent.miaosha.vo.GoodsVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 商品数据访问层
 *
 * 使用 MyBatis 注解方式，SQL 直接写在接口方法上（无需 XML Mapper 文件）。
 * 适用于 SQL 简单、表关联少的场景。
 *
 * 注意：这个接口就是 Mapper 层，只是命名习惯不同（Dao vs Mapper）。
 */
@Mapper
public interface GoodsDao {

    /**
     * 查询秒杀商品列表（联表查询）
     *
     * LEFT JOIN：以 miaosha_goods 为主表，关联 goods 获取商品基本信息
     * 结果映射到 GoodsVo（包含了 goods 的所有字段 + miaosha_goods 的秒杀字段）
     */
    @Select("select g.*, mg.miaosha_price, mg.stock_count, mg.start_date, mg.end_date "
          + "from miaosha_goods mg left join goods g on mg.goods_id = g.id")
    List<GoodsVo> listGoodsVo();

    /**
     * 根据商品 ID 查询秒杀商品详情
     *
     * #{goodsId} 是 MyBatis 的参数占位符，相当于 PreparedStatement 的 ?
     * 底层使用参数化查询，防止 SQL 注入
     */
    @Select("select g.*, mg.miaosha_price, mg.stock_count, mg.start_date, mg.end_date "
          + "from miaosha_goods mg left join goods g on mg.goods_id = g.id "
          + "where g.id = #{goodsId}")
    GoodsVo getGoodsVoByGoodsId(long goodsId);

    /**
     * 减库存（防超卖的核心 SQL）
     *
     * WHERE stock_count > 0 是防超卖的数据库最后一道防线：
     *   - InnoDB 在 UPDATE 时会对匹配的行加行级锁（X 锁）
     *   - 当库存 = 0 时，WHERE 条件不成立，UPDATE 影响行数为 0
     *   - 多个并发 UPDATE 被串行化，绝对不会出现 stock_count 变为负数
     *
     * 三层防超卖：
     *   第一层：Redis DECR 预减库存（Controller 层，原子操作）
     *   第二层：MQ Consumer 二次校验（查数据库库存）
     *   第三层：这条 SQL 的 WHERE stock_count > 0（InnoDB 行锁兜底）
     */
    @Update("update miaosha_goods set stock_count = stock_count - 1 "
          + "where goods_id = #{goodsId} and stock_count > 0")
    void reduceStock(long goodsId);
}
