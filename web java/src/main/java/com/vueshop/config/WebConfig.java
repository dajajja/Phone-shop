package com.vueshop.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 获取项目根目录路径
        String projectPath = System.getProperty("user.dir");
        String imagePath = "file:" + projectPath + "/uploads/images/";
        // 映射URL路径到实际文件路径
        registry.addResourceHandler("/uploads/images/**")
                .addResourceLocations(imagePath)
                .setCachePeriod(3600)
                .resourceChain(true);
    }
}
