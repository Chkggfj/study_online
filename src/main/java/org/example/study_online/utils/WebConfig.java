package org.example.study_online.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload-path}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(@org.springframework.lang.NonNull ResourceHandlerRegistry registry) {
        // 头像访问 - uploadPath已经是绝对路径
        registry.addResourceHandler("/upload/avatar/**")
                .addResourceLocations("file:" + uploadPath + "avatar/");

        // 课程课件访问
        registry.addResourceHandler("/upload/courseware/**")
                .addResourceLocations("file:" + uploadPath + "courseware/");
    }
}
