package com.tencent.miaosha.access;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * 接口限流注解（自定义注解 + AOP 思想的简化实现）
 *
 * 使用方式：在 Controller 方法上加此注解即可启用限流
 *
 * 例：
 *   @AccessLimit(seconds = 5, maxCount = 5, needLogin = true)
 *   表示：5 秒内最多允许 5 次请求，需要登录
 *
 * 实现原理：
 *   AccessInterceptor 在 preHandle 中读取此注解，
 *   用 Redis 计数器实现滑动时间窗口限流。
 *
 * 设计优势（声明式限流）：
 *   1. 业务代码和限流逻辑完全解耦
 *   2. 灵活配置：不同接口可以有不同的限流参数
 *   3. 统一管理：所有限流逻辑集中在一个拦截器中
 *
 * @Retention(RUNTIME)：运行时保留注解（反射可读）
 * @Target(METHOD)：只能用在方法上
 */
@Retention(RUNTIME)
@Target(METHOD)
public @interface AccessLimit {

    /**
     * 限流时间窗口（秒）
     *
     * Redis Key 的过期时间 = seconds，过期后计数器自动归零
     */
    int seconds();

    /**
     * 时间窗口内允许的最大请求次数
     *
     * 超过此值将返回 ACCESS_LIMIT_REACHED 错误
     */
    int maxCount();

    /**
     * 是否需要登录
     *
     * true → 限流 Key 包含 userId（用户级别限流）
     * false → 限流 Key 只用 URI（全局级别限流）
     */
    boolean needLogin() default true;
}
