<<<<<<< HEAD

=======
# springboot-high-concurrency-seckill

> 高并发秒杀系统 — Spring Boot + Redis + RabbitMQ 实战

[![JDK](https://img.shields.io/badge/JDK-1.8+-green.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-1.5.8-brightgreen.svg)](https://spring.io/projects/spring-boot)

---

## 项目简介

一个完整的高并发秒杀电商系统，覆盖从**用户登录 → 商品浏览 → 秒杀抢购 → 订单生成**的完整业务链路。通过**多级缓存、MQ 削峰、Redis 原子操作、接口限流**等手段，实现高并发场景下的系统稳定性与数据一致性。

### 技术栈

| 层级 | 技术 |
|------|------|
| **核心框架** | Spring Boot 1.5.8 + Spring MVC |
| **持久层** | MyBatis + MySQL 8.0 + Druid 连接池 |
| **缓存** | Redis（Jedis 客户端） |
| **消息队列** | RabbitMQ |
| **前端** | Thymeleaf + Bootstrap + jQuery |
| **校验** | JSR303 自定义校验器 |
| **压测工具** | JMeter |

---

## 技术架构

```
┌───────────────────────────────────────────────────┐
│              前端（Thymeleaf + Bootstrap）          │
│       login.html → goods_list.html → detail.html  │
└───────────────────────┬───────────────────────────┘
                        │
┌───────────────────────▼───────────────────────────┐
│                Spring MVC Controller              │
│  LoginController | GoodsController | MiaoshaController  │
└───────────────────────┬───────────────────────────┘
                        │
┌───────────────────────▼───────────────────────────┐
│                    Service 层                      │
│  MiaoshaUserService | GoodsService | MiaoshaService    │
│                    OrderService                    │
└──────────┬────────────────────┬──────────────────┘
           │                    │
┌──────────▼──────────┐  ┌──────▼──────────┐
│       Redis          │  │   RabbitMQ       │
│  · 分布式 Session     │  │ · miaosha.queue  │
│  · 页面/对象缓存      │  │ · 异步下单削峰    │
│  · 库存预减           │  └─────────────────┘
│  · 限流计数器         │
└──────────┬──────────┘
           │
┌──────────▼──────────┐
│       MySQL          │
│  goods / miaosha_goods│
│  order_info / miaosha_order / miaosha_user │
└─────────────────────┘
```

### 秒杀请求核心链路

```
用户请求 → Redis 预减库存(decr,原子操作) → 库存不足 → 内存标记售罄 → 返回失败
                ↓ 库存充足
        判断是否已秒杀(防重复) → 已秒杀 → 返回失败
                ↓ 未秒杀
        RabbitMQ 入队 → 立即返回 "排队中"
                ↓
        MQ Consumer 消费 → 二次校验库存 → 减库存 + 生成订单(@Transactional) → 写入 Redis
                ↓
        客户端轮询 /miaosha/result → 拿到订单ID(成功) / -1(失败) / 0(排队中)
```

---

## 核心功能

- **用户模块**：两次 MD5 加盐加密登录 + 分布式 Session（Redis + Cookie + UUID Token）
- **商品模块**：商品列表 + 商品详情 + 秒杀状态倒计时
- **秒杀模块**：隐藏地址获取 + 数学验证码 + Redis 预减库存 + MQ 异步下单
- **订单模块**：订单详情查询 + 客户端轮询秒杀结果
- **参数校验**：JSR303 自定义手机号校验器（@IsMobile） + 全局异常处理

---

## 数据库设计

共 5 张表：

```sql
-- 商品表
goods (id, goods_name, goods_title, goods_img, goods_detail, goods_price, goods_stock)

-- 秒杀商品表（关联 goods，额外包含秒杀价格、秒杀库存、秒杀时段）
miaosha_goods (id, goods_id, miaosha_price, stock_count, start_date, end_date)

-- 用户表
miaosha_user (id, nickname, password, salt, head, register_date, last_login_date, login_count)

-- 订单详情表
order_info (id, user_id, goods_id, delivery_addr_id, goods_name, goods_count, 
            goods_price, order_channel, status, create_date, pay_date)

-- 秒杀订单表（关联 order_info，记录用户-商品的秒杀关系）
miaosha_order (id, user_id, goods_id, order_id)
```

**脚本文件**：[`miaosha.sql`](./miaosha.sql)

---

## 性能优化

### 优化总览

| 序号 | 优化手段 | 核心实现 | 效果 |
|------|---------|---------|------|
| ① | **两次 MD5 加密** | 客户端固定盐 → 服务端随机盐（每个用户不同） | 防明文传输 + 防彩虹表反推 |
| ② | **分布式 Session** | UUID Token → Redis 存储 → Cookie 回传 → UserArgumentResolver 自动注入 | 支持多实例部署 |
| ③ | **JSR303 + 全局异常** | @IsMobile 自定义注解 + @ControllerAdvice 统一拦截 | 业务代码与校验逻辑解耦 |
| ④ | **页面缓存（三级缓存）** | Thymeleaf 手动渲染 HTML → Redis 存储，60s 过期 | 大幅减少 DB 查询 + 渲染开销 |
| ⑤ | **对象缓存** | 用户信息、Token 等热数据缓存到 Redis | 减少数据库访问 |
| ⑥ | **页面静态化** | 纯 HTML + AJAX 异步获取动态数据 | 前后端分离，浏览器端缓存 |
| ⑦ | **Redis 预减库存** | jedis.decr() 原子操作 + HashMap 内存标记售罄 | 拦截无效请求，保护 DB |
| ⑧ | **RabbitMQ 异步下单** | 秒杀请求入队 miaosha.queue → Consumer 异步消费 → DB 行锁兜底 | 削峰填谷，平滑流量 |

### 三级缓存体系

```
第一级：浏览器本地缓存（页面静态化，纯HTML）
   ↓ 未命中
第二级：Redis 页面缓存（Thymeleaf 渲染好的 HTML，60s 过期）
   ↓ 未命中
第三级：数据库（MySQL）
```

---

## 安全防刷

| 机制 | 实现方式 | 目的 |
|------|---------|------|
| **秒杀地址隐藏** | 秒杀开始前从服务端获取随机路径 md5(uuid + salt)，60s 有效 | 防止提前知道 URL 写脚本 |
| **数学公式验证码** | 随机算式（如 3+2-1×4），服务端 ScriptEngine 计算结果存 Redis | 人机识别 + 分散请求 |
| **接口限流** | 自定义 @AccessLimit 注解 + 拦截器 + Redis 计数器（滑动窗口） | 防止恶意刷接口 |

```java
// 限流注解使用示例
@AccessLimit(seconds = 5, maxCount = 5, needLogin = true)  // 5秒内最多5次
@RequestMapping(value = "/path", method = RequestMethod.GET)
@ResponseBody
public Result<String> getMiaoshaPath(...) { ... }
```

---

## 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- Redis 3.0+
- RabbitMQ 3.8+

### 启动步骤

```bash
# 1. 克隆项目
git clone git@github.com:KissSheep666/springboot-high-concurrency-seckill.git

# 2. 导入数据库
mysql -uroot -p < miaosha.sql

# 3. 修改配置（数据库/Redis/RabbitMQ 连接信息）
vim src/main/resources/application.properties

# 4. 启动项目
./mvnw spring-boot:run

# 5. 访问
# 登录页：http://localhost:8080/login/to_login
# 测试账号：13000000000 / 123456
```

### 关键配置项

```properties
# 数据库
spring.datasource.url=jdbc:mysql://localhost:3306/miaosha?characterEncoding=utf-8
spring.datasource.username=root
spring.datasource.password=123456

# Redis
spring.redis.host=localhost
spring.redis.port=6379

# RabbitMQ
spring.rabbitmq.host=127.0.0.1
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

---

## 压测结果

| 场景 | 线程数 × 循环 | QPS | 超卖 |
|------|:-----------:|:-----:|:----:|
| 优化前 | 5000 × 10 | **1312** | 无 |
| 优化后 | 5000 × 10 | **2154** | 无 |

> 测试工具：JMeter

---

## 致谢

本项目基于慕课网若鱼老师的秒杀课程进行学习与开发，在此基础上进行了代码优化与文档完善。

> 课程地址：[Java秒杀系统方案优化-高性能高并发实战](https://coding.imooc.com/class/168.html)

---

## License

MIT © [KissSheep666](https://github.com/KissSheep666)
>>>>>>> 2dd57cb (docs: rewrite README with architecture diagram, quick start, and optimization details)
