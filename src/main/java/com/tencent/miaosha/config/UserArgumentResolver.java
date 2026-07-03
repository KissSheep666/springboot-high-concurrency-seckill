package com.tencent.miaosha.config;

import com.tencent.miaosha.access.UserContext;
import com.tencent.miaosha.domain.MiaoshaUser;
import com.tencent.miaosha.service.MiaoshaUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

/**
 * 自定义参数解析器 — 自动注入当前登录用户
 *
 * 解决的问题：
 *   如果没有这个解析器，每个 Controller 方法都要手动从 Cookie 中取 Token，
 *   再查 Redis 拿用户信息，代码大量重复。
 *
 * 有了这个解析器：
 *   Controller 方法签名为 public Result xxx(MiaoshaUser miaoshaUser)
 *   Spring MVC 自动调用此解析器，从 ThreadLocal 中取出用户注入。
 *
 * 与 AccessInterceptor 的协作：
 *   AccessInterceptor.preHandle() → 从 Cookie/参数中取 Token → 查 Redis →
 *   得到 MiaoshaUser → 存入 ThreadLocal (UserContext.setUser)
 *   ↓
 *   UserArgumentResolver.resolveArgument() → 从 ThreadLocal 取出 → 注入参数
 *
 * 这样 Controller 只需声明参数类型为 MiaoshaUser，就能拿到当前登录用户。
 */
@Service
public class UserArgumentResolver implements HandlerMethodArgumentResolver {

    @Autowired
    MiaoshaUserService miaoshaUserService;

    /**
     * 判断是否需要解析此参数
     *
     * 只有参数类型是 MiaoshaUser 时才走此解析器
     */
    @Override
    public boolean supportsParameter(MethodParameter methodParameter) {
        Class<?> clazz = methodParameter.getParameterType();
        return clazz == MiaoshaUser.class;
    }

    /**
     * 解析参数值
     *
     * 直接从 ThreadLocal 中取出用户信息（由 AccessInterceptor 预处理时存入）
     * 这样就不用每次都在 resolveArgument 中查 Cookie 和 Redis
     */
    @Override
    public Object resolveArgument(MethodParameter methodParameter,
                                   ModelAndViewContainer modelAndViewContainer,
                                   NativeWebRequest nativeWebRequest,
                                   WebDataBinderFactory webDataBinderFactory) throws Exception {
        return UserContext.getUser();
    }

    /**
     * 从 Cookie 中提取 Token 值
     * （当前未使用，因为 Token 解析已由 AccessInterceptor 完成）
     */
    private String getCookieValue(HttpServletRequest request, String cookieNameToken) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (cookie.getName().equals(cookieNameToken)) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
