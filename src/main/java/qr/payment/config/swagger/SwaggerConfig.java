package qr.payment.config.swagger;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    /**
     * Swagger 기본정보 세팅 후 -> http://localhost:8080/swagger-ui/index.html
     * @return OpenAPI
     */
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .components(new Components())
                .info(apiInfo());
    }

    private Info apiInfo() {
        return new Info()
                .title("파일럿 QR 결제 API")
                .description("해외 QR 결제 파일럿 프로젝트 입니다.")
                .version("v1.0.0");
    }

    /**
     * 특정 API 경로 그룹핑
     * @return GroupedOpenApi
     */
    @Bean
    public GroupedOpenApi paymentsApi() {
        return GroupedOpenApi.builder()
                .group("payments")
                .pathsToMatch("/api/v1/payments/**")
                .build();
    }

}
