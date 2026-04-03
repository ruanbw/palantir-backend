package com.centerser.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 配置
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Flow Filtering System API 文档")
                        .version("1.0.0")
                        .description("流体过滤系统 API 文档"))
                .addSecurityItem(new SecurityRequirement().addList("Authentication"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .name("Authentication")
                                        .description("Sa-Token 认证令牌")));
    }
}
