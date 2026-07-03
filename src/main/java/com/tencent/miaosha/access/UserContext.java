package com.tencent.miaosha.access;

import com.tencent.miaosha.domain.MiaoshaUser;

/**
 * 用户上下文 — 基于 ThreadLocal 的当前线程用户持有者
 *
 * 这是 ThreadLocal 在实际项目中的经典应用：
 *   每个 HTTP 请求由 Tomcat 的一个线程处理，
 *   拦截器 preHandle 时把用户信息存入 ThreadLocal，
 *   后续 Controller/Service 通过 UserContext.getUser() 获取，
 *   请求结束后 ThreadLocal 自动随线程回收（或手动 remove）。
 *
 * 为什么用 ThreadLocal？
 *   避免在每个方法之间显式传递用户对象。
 *   如果没有 ThreadLocal：
 *     Controller → Service → Dao，每个方法都要加 MiaoshaUser 参数
 *   有了 ThreadLocal：
 *     Controller 方法签名直接写 (MiaoshaUser user)，Spring MVC 自动注入
 *     也可以在 Service 的任何地方通过 UserContext.getUser() 获取
 *
 * 注意事项（面试常见追问）：
 *   1. 请求结束后应该调用 remove() 清理，防止内存泄漏
 *      （Tomcat 线程池复用，上一个请求的用户信息可能被下一个请求读到）
 *   2. 使用线程池异步时，子线程拿不到父线程的 ThreadLocal
 *      （需要手动传递或用 InheritableThreadLocal）
 */
public class UserContext {

    /** 使用 ThreadLocal 为每个请求线程隔离用户数据 */
    private static ThreadLocal<MiaoshaUser> userHolder = new ThreadLocal<>();

    public static void setUser(MiaoshaUser user) {
        userHolder.set(user);
    }

    public static MiaoshaUser getUser() {
        return userHolder.get();
    }

    /** 清理 ThreadLocal，防止内存泄漏。在拦截器 afterCompletion 中调用 */
    public static void remove() {
        userHolder.remove();
    }
}
