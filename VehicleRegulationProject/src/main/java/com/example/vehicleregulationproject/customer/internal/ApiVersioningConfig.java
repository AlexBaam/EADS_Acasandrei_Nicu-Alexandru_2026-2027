package com.example.vehicleregulationproject.customer.internal;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Applies the v1 deprecation headers to every /api/v1/** endpoint. */
@Configuration
public class ApiVersioningConfig implements WebMvcConfigurer {

    private final ApiV1DeprecationInterceptor v1DeprecationInterceptor;

    public ApiVersioningConfig(ApiV1DeprecationInterceptor v1DeprecationInterceptor) {
        this.v1DeprecationInterceptor = v1DeprecationInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(v1DeprecationInterceptor).addPathPatterns("/api/v1/**");
    }
}
