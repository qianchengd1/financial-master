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
                        "/client/fruit/*",
                        "/client/activity/list",
                        "/client/coupon/available",
                        "/client/coupon/claimable",
                        "/client/schedule/available",
                        "/error",
                        "/common/upload",
                        "/upload/**",
                        "/home"
                );
    }

    @Override
    public void addResourceHandlers(org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry registry) {
        // 使用绝对路径，确保无论从哪个目录启动都能找到图片
        // 优先检查 financial-master/upload 目录（Maven项目标准结构）
        String basePath = System.getProperty("user.dir") + "/upload/";
        java.io.File uploadDir = new java.io.File(basePath);
        if (!uploadDir.exists()) {
            // 如果当前目录没有upload，尝试上级目录
            basePath = System.getProperty("user.dir") + "/../upload/";
        }
        // 映射 /upload/** 请求到本地文件夹
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + basePath);
    }
}
