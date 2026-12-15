package cn.wszhu.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class Knife4jConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("⼩滴课堂AI⽹盘系统 API")
                        .version("1.0")
                        .description("AI⽹盘系统")
                        .termsOfService("http://www.wszhu.cn")
                        .license(new License().name("Apache 2.0").url("http://www.wszhu.cn"))// 添加作者信息
                        .contact(new Contact()
                        .name("mason") // 替换为作者的名字
                        .email("ws_zhu@foxmail.com") // 替换为作者的电⼦邮件
//                        .url("https://xdclass.net") // 替换为作者的⽹站或个⼈资料链接
        )
 ) ;
    }
}
