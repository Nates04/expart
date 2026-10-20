package com.wust.config;

import com.wust.interceptor.LoginInterceptor;
import com.wust.interceptor.RefreshTokenInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 拦截器配置器
 * 配置 登录拦截器+刷新token拦截器
 */

@Configuration
public class MVCConfig implements WebMvcConfigurer {

    // 把srt传给RefreshTokenInterceptor
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 刷新token拦截器
        registry.addInterceptor(new RefreshTokenInterceptor(stringRedisTemplate))
                .addPathPatterns("/**")
                .order(0);
        // 登录拦截器
        registry.addInterceptor(new LoginInterceptor())
                .excludePathPatterns(
                        // 登录相关
                        "/users/code",          // 发送验证码
                        "/users/login",         // 登录
                        // 浏览类接口
                        "/hospitals/**",         // 医院列表
                        "/departments/**",       // 科室列表
                        "/doctors/**",           // 医生列表
                        "/dscs/**",         // 排班查询
                        // 静态资源
                        "/static/**",
                        "/favicon.ico"
                )
                .order(1);
    }
}
