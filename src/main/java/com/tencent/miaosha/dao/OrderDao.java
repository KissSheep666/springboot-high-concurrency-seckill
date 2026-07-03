package com.tencent.miaosha.dao;

import com.tencent.miaosha.domain.MiaoshaOrder;
import com.tencent.miaosha.domain.OrderInfo;
import org.apache.ibatis.annotations.*;

/**
 * 订单数据访问层
 *
 * MyBatis 注解 + 动态 SQL 拼接
 * 使用了 @SelectKey 实现插入后自动回填自增主键
 */
@Mapper
public interface OrderDao {

    /** 表名常量，避免硬编码 */
    String TABLE_NAME = "order_info";
    /** 插入字段列表 */
    String INSERT_FIELDS = " user_id, goods_id, delivery_addr_id, goods_name, "
                         + "goods_count, goods_price, order_channel, status, create_date, pay_date ";
    /** 查询字段列表（包含自增主键 id） */
    String SELECT_FIELDS = " id," + INSERT_FIELDS;

    /**
     * 查询秒杀订单（用于判断用户是否已秒杀过此商品）
     *
     * 这是防重复秒杀的关键查询：
     *   每次秒杀前都会查这个接口，判断该用户是否已经秒杀过该商品。
     *   如果已有记录，直接返回 REPEAT_MIAO_SHA 错误。
     */
    @Select("select * from miaosha_order where user_id = #{id} and goods_id = #{goodsId}")
    MiaoshaOrder getMiaoshaUserIdGoodsId(@Param("id") long id, @Param("goodsId") long goodsId);

    /**
     * 插入订单主表 + 自动回填主键 ID
     *
     * @SelectKey 的作用：
     *   执行 INSERT 后，调用 SELECT LAST_INSERT_ID() 获取 MySQL 自增主键，
     *   自动回填到 orderInfo 对象的 id 属性上。
     *
     *   before = false：INSERT 之后执行（因为需要 LAST_INSERT_ID）
     *   keyProperty = "id"：回填到 OrderInfo.id
     */
    @Insert({"insert into ", TABLE_NAME, "(", INSERT_FIELDS,
            ") values(#{userId},#{goodsId},#{deliveryAddrId},#{goodsName},",
            "#{goodsCount},#{goodsPrice},#{orderChannel},#{status},#{createDate},#{payDate})"})
    @SelectKey(keyColumn = "id", keyProperty = "id", resultType = long.class,
               before = false, statement = "select last_insert_id()")
    long insert(OrderInfo orderInfo);

    /**
     * 插入秒杀订单关联表
     *
     * 为什么 miaosha_order 和 order_info 分开？
     *   miaosha_order：只存三字段 (user_id, goods_id, order_id)，查询极快
     *   order_info：存储完整订单信息（商品名、价格、状态等），字段多
     *   判断"是否已秒杀"只需查 miaosha_order，不用扫 order_info 全表
     */
    @Insert("insert into miaosha_order(user_id, goods_id, order_id) "
          + "values(#{userId},#{goodsId},#{orderId})")
    void insertMiaoshaOrder(MiaoshaOrder miaoshaOrder);

    /** 根据订单 ID 查询订单详情（含所有字段） */
    @Select("select * from order_info where id = #{orderId}")
    OrderInfo getOrderById(@Param("orderId") long orderId);
}
