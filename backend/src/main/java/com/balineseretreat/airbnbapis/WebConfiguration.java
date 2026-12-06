package com.balineseretreat.airbnbapis;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfiguration implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:8080",
                        "https://balineseretreat.com",
                        "https://www.balineseretreat.com",
                        "https://airbnb-website-wmrq.onrender.com")
                .allowedMethods("GET", "HEAD")
                .maxAge(3600);
    }
}
