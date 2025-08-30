package com.abc.shop_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.lang.NonNull;

@Configuration // 确保该类被Spring扫描并加载
public class CorsConfig {

    // 使用@Bean注解将CORS过滤器注册到Spring容器，避免"未使用"警告
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // 允许前端域名
        config.addAllowedOrigin("http://localhost:8080");

        // 允许所有请求方法
        config.addAllowedMethod("*");

        // 允许所有请求头
        config.addAllowedHeader("*");

        // 关闭凭证传递
        config.setAllowCredentials(false);

        // 预检请求缓存时间
        config.setMaxAge(3600L);

        // 应用到所有路径
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}
