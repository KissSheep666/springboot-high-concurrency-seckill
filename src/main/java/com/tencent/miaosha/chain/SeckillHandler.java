package com.tencent.miaosha.chain;

/**
 * 秒杀校验责任链 — Handler 接口
 *
 * 每个 Handler 负责一项独立的校验：
 *   1. LoginCheckHandler：登录状态校验
 *   2. StockCheckHandler：库存检查（Redis 预减 + 内存标记）
 *   3. RepeatCheckHandler：防重复秒杀检查
 *
 * 链的执行顺序由 Controller 编排（非自动链式调用，因为各步骤之间需要短路返回）。
 * Controller 中依次调用各 Handler，任意一个返回 false 则停止并返回错误。
 */
@FunctionalInterface
public interface SeckillHandler {

    /**
     * 执行校验
     *
     * @param ctx 秒杀上下文（携带用户、商品ID、校验状态）
     * @return true=校验通过, false=校验失败（ctx.errorMsg 中存有失败原因）
     */
    boolean handle(SeckillContext ctx);
}
