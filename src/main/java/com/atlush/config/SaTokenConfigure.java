package com.atlush.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 配置类
 * 注册全局拦截器，配置权限验证规则
 *
 * @author atlush
 */
@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    /**
     * 注册 Sa-Token 拦截器，定义详细的认证规则
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 Sa-Token 拦截器，定义详细认证规则
        registry.addInterceptor(new SaInterceptor(handler -> {
            // 指定一条 match 规则
            SaRouter
                    .match("/**")                    // 拦截的 path 列表，可以写多个 */
                    .notMatch(                       // 排除的 path 列表
                            "/auth/login",           // 登录接口
                            "/auth/register",        // 注册接口
                            "/swagger-ui/**",        // Swagger UI
                            "/swagger-ui.html",      // Swagger UI
                            "/api-docs/**",          // Swagger API 文档
                            "/v3/api-docs/**",       // OpenAPI 3.0 文档
                            "/doc.html",             // Knife4j 文档
                            "/favicon.ico",          // 网站图标
                            "/error"                 // 错误页面
                    )
                    .check(r -> StpUtil.checkLogin()); // 要执行的校验动作，可以写完整的 lambda 表达式
        })).addPathPatterns("/**");
    }
}
