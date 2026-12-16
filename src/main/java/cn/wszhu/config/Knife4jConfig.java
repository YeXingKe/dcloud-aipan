package cn.wszhu.config;


import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class Knife4jConfig {

    /**
     * 认证方案名称，需登录的接口上使用 @SecurityRequirement(name = "token") 引用
     */
    public static final String TOKEN_SECURITY_SCHEME = "token";

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI网盘系统 API")
                        .version("1.0")
                        .description("""
                                AI网盘系统接口文档。

                                **作者：** mason

                                **邮箱：** ws_zhu@foxmail.com

                                **网站：** http://www.wszhu.cn
                                """)
                        .termsOfService("http://www.wszhu.cn")
                        .license(new License().name("Apache 2.0").url("http://www.wszhu.cn"))
                        .contact(new Contact()
                                .name("mason")
                                .email("ws_zhu@foxmail.com")
                                .url("http://www.wszhu.cn")))
                // 全局认证配置，token 从请求头中获取，与 LoginInterceptor 保持一致
                .components(new Components()
                        .addSecuritySchemes(TOKEN_SECURITY_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("token")
                                .description("登录接口返回的 JWT token，放入请求头 token 中")));
    }

    @Bean
    public GroupedOpenApi defaultApi() {
        return GroupedOpenApi.builder()
                .group("default")
                .displayName("AI网盘接口")
                .packagesToScan("cn.wszhu.controller")
                .build();
    }
}
