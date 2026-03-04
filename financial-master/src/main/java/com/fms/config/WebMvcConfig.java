package com.fms.config;


import com.fms.interceptoe.MyInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    @Autowired
    private MyInterceptor myInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(myInterceptor)
                .addPathPatterns("/**")
                // 排除的路径（不拦截登录接口）
                .excludePathPatterns(
                        "/user/login",
                        "/user/register",
                        "/client/home",
                        "/client/fruit/list",
                        "/client/activity/list",
                        "/client/coupon/available",
                        "/client/schedule/available",
                        "/error"
                );
    }
}
