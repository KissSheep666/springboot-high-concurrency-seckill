package com.tencent.miaosha.access;

import com.alibaba.fastjson.JSON;
import com.tencent.miaosha.domain.MiaoshaUser;
import com.tencent.miaosha.redis.AccessKey;
import com.tencent.miaosha.redis.RedisService;
import com.tencent.miaosha.service.MiaoshaUserService;
import com.tencent.miaosha.utils.CodeMsg;
import com.tencent.miaosha.utils.Result;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;

/**
 * 接口防刷拦截器
 *
 * 职责：
 *   1. 从 Cookie/请求参数中提取 Token，解析出当前登录用户存入 ThreadLocal
 *   2. 检查方法上的 @AccessLimit 注解，实现基于 Redis 计数器的接口限流
 *
 * 设计模式：拦截器 + 自定义注解 = 声明式限流
 *   只需在 Controller 方法上加 @AccessLimit(seconds=5, maxCount=5)
 *   无需在业务代码中写限流逻辑，实现业务与安全的解耦
 *
 * 限流原理：
 *   Redis Key = 请求URI + "_" + userId（用户级别限流）
 *   第一次请求：set Key=1，设置过期时间=seconds
 *   后续请求：incr Key，判断 count > maxCount
 *   Key 过期后自动清零，开始新的时间窗口（滑动窗口的简化实现）
 */
@Service
public class AccessInterceptor extends HandlerInterceptorAdapter {

    @Autowired
    RedisService redisService;

    @Autowired
    MiaoshaUserService miaoshaUserService;

    /**
     * 请求前置处理
     *
     * 执行时机：Controller 方法执行之前
     *
     * 做了两件事：
     *   1. 解析用户身份：从 Cookie/参数中拿 Token → 查 Redis 获取 MiaoshaUser → 存入 ThreadLocal
     *   2. 接口限流检查：读取 @AccessLimit 注解 → Redis 计数器判断是否超限
     *
     * @return true=放行, false=拦截并返回错误信息
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // ========== 第一步：解析用户身份 ==========
        if (handler instanceof HandlerMethod) {
            // 从请求中获取当前登录用户
            MiaoshaUser miaoshaUser = getUser(request, response);
            // 存入 ThreadLocal，供后续 UserArgumentResolver 使用
            UserContext.setUser(miaoshaUser);

            HandlerMethod hm = (HandlerMethod) handler;

            // ========== 第二步：检查是否有 @AccessLimit 注解 ==========
            AccessLimit accessLimit = hm.getMethodAnnotation(AccessLimit.class);
            if (accessLimit == null) {
                return true;  // 没有注解，不需要限流，直接放行
            }

            // 读取注解参数
            int seconds = accessLimit.seconds();      // 限流时间窗口（秒）
            int maxCount = accessLimit.maxCount();     // 窗口内最大请求次数
            boolean needLogin = accessLimit.needLogin(); // 是否需要登录

            // 构建 Redis Key：请求路径
            String key = request.getRequestURI();

            if (needLogin) {
                // 需要登录 → 限流 Key 加上用户ID（用户级别限流）
                if (miaoshaUser == null) {
                    // 未登录，拒绝访问
                    render(response, CodeMsg.SESSION_ERROR);
                    return false;
                }
                // 最终 Key 如：/miaosha/path_13000000000
                key += "_" + miaoshaUser.getId();
            }

            // ========== 第三步：Redis 计数器实现限流 ==========
            // AccessKey.withExpire(seconds)：创建一个过期时间为 seconds 秒的 Key 前缀
            AccessKey ak = AccessKey.withExpire(seconds);

            // 查询当前计数
            Integer count = redisService.getKey(ak, key, Integer.class);

            if (count == null) {
                // 第一次访问，初始化计数器 = 1，并设置过期时间 = seconds
                redisService.setKey(ak, key, 1);
            } else if (count < maxCount) {
                // 未超限，计数器 +1
                redisService.incr(ak, key);
            } else {
                // 超限！返回错误信息
                render(response, CodeMsg.ACCESS_LIMIT_REACHED);
                return false;
            }
        }
        return true;
    }

    /**
     * 向客户端输出 JSON 错误信息
     *
     * 直接使用 HttpServletResponse.getOutputStream() 写入，
     * 不经过 Spring MVC 的视图渲染流程，避免被其他拦截器处理
     */
    private void render(HttpServletResponse response, CodeMsg cm) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        OutputStream outputStream = response.getOutputStream();
        String str = JSON.toJSONString(Result.error(cm));
        outputStream.write(str.getBytes("UTF-8"));
        outputStream.flush();
        outputStream.close();
    }

    /**
     * 从 HTTP 请求中获取当前登录用户
     *
     * 优先级：URL 参数中的 Token > Cookie 中的 Token
     *
     * 为什么支持两种方式？
     *   Cookie 用于浏览器自动携带，参数用于移动端或某些无法传 Cookie 的场景
     */
    private MiaoshaUser getUser(HttpServletRequest request, HttpServletResponse response) {
        // 1.尝试从 URL 参数获取 Token（移动端或特殊场景）
        String paramToken = request.getParameter(MiaoshaUserService.COOKIE_NAME_TOKEN);
        // 2.尝试从 Cookie 获取 Token（浏览器自动携带）
        String cookieToken = getCookieValue(request, MiaoshaUserService.COOKIE_NAME_TOKEN);

        // 两种都没有 → 未登录
        if (StringUtils.isEmpty(cookieToken) && StringUtils.isEmpty(paramToken)) {
            return null;
        }

        // 优先使用 URL 参数中的 Token
        String token = StringUtils.isEmpty(paramToken) ? cookieToken : paramToken;
        // 用 Token 查 Redis 获取用户信息
        return miaoshaUserService.getByToken(response, token);
    }

    @Override
    public void postHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse,
                           Object o, ModelAndView modelAndView) throws Exception {
        // 请求处理后的回调，本项目暂未使用
    }

    @Override
    public void afterCompletion(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse,
                                 Object o, Exception e) throws Exception {
        // 请求完成后的回调，本项目暂未使用
        // 注意：生产环境应该在这里调用 UserContext.remove() 清理 ThreadLocal，防止内存泄漏
    }

    /**
     * 从 Cookie 数组中提取指定名称的 Cookie 值
     */
    private String getCookieValue(HttpServletRequest request, String cookiName) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null || cookies.length <= 0) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (cookie.getName().equals(cookiName)) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
