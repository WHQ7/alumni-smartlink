package com.alumni.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 配置类
 * 配置 Swagger UI 文档
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI alumniPlatformOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("校友智联 API")
                        .description("""
                                ## API 文档
                                
                                校友智联统一后端 API 文档。
                                
                                ### 认证方式
                                使用 JWT Bearer Token 认证，在请求头中添加：
                                ```
                                Authorization: Bearer <token>
                                ```
                                
                                ### 主要模块
                                - **认证模块**: 用户注册、登录、个人信息管理
                                - **需求模块**: 需求发布、查询、管理
                                - **供给模块**: 供给发布、查询、管理
                                - **匹配模块**: 智能匹配、推荐系统
                                - **消息模块**: 实时消息、会话管理
                                - **社区模块**: 帖子发布、点赞、评论
                                - **管理模块**: 后台管理、数据统计
                                - **AI模块**: AI对话、关键词提取、标签生成
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("校友平台开发团队")
                                .email("support@alumni-platform.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("开发服务器"),
                        new Server()
                                .url("https://api.alumni-platform.com")
                                .description("生产服务器")))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("Bearer Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT 认证，格式: Bearer <token>")));
    }
}
