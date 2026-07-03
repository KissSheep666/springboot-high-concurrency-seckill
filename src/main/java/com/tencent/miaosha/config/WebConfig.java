package com.tencent.miaosha.config;

import com.tencent.miaosha.access.AccessInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

import java.util.List;

/**
 * Spring MVC 配置类
 *
 * 注册两个核心组件：
 *   1. UserArgumentResolver：自定义参数解析器，将 MiaoshaUser 自动注入到 Controller 方法中
 *   2. AccessInterceptor：防刷拦截器，实现 @AccessLimit 注解的限流逻辑
 *
 * 继承 WebMvcConfigurerAdapter（Spring Boot 1.x 方式，Spring Boot 2.x 已改为实现 WebMvcConfigurer 接口）
 */
@Configuration
public class WebConfig extends WebMvcConfigurerAdapter {

    @Autowired
    UserArgumentResolver resolver;

    @Autowired(required = false)
    AccessInterceptor accessInterceptor;

    /**
     * 注册自定义参数解析器
     *
     * Controller 方法中有 MiaoshaUser 参数时，
     * Spring MVC 会调用 UserArgumentResolver 自动填充用户信息
     */
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
        argumentResolvers.add(resolver);
    }

    /**
     * 注册拦截器
     *
     * 所有请求都会经过 AccessInterceptor.preHandle()，
     * 在其中执行用户身份解析和接口限流检查
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(accessInterceptor);
    }
}
