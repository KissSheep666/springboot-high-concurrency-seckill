package com.tencent.miaosha.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * CORS 跨域配置 — 允许 Vue 前端跨域访问后端 API
 *
 * 前端开发时 Vite dev server 运行在 localhost:5173，
 * 后端运行在 localhost:8080，浏览器会阻止跨域请求。
 * 此配置允许前端域名访问后端接口。
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        // 允许前端开发服务器和生产构建的域名
        config.addAllowedOrigin("http://localhost:5173");
        config.addAllowedOrigin("http://localhost:8080");
        // 允许携带 Cookie（分布式 Session 需要）
        config.setAllowCredentials(true);
        // 允许所有请求方法和请求头
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
