package com.kpl.backend.config; // 注意：包名必须和你的项目一致！

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 对所有接口生效
                .allowedOriginPatterns("*") // 允许所有域名（包括你的Vercel前端）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // 允许所有请求方式
                .allowCredentials(true) // 允许携带Token/Cookie（你的登录功能需要）
                .maxAge(3600) // 预检请求有效期
                .allowedHeaders("*"); // 允许所有请求头
    }
}