package kr.swdl.modooonsil.common.swagger;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger(OpenAPI) 공통 설정. 컨트롤러별 문서는 각 controller 패키지의 *ApiDocs 인터페이스에 둔다.
 * 운영에서는 SWAGGER_ENABLED=false(기본값)로 문서와 UI가 등록되지 않는다.
 */
@Configuration
public class OpenApiConfig {

    /** 보안 스킴 이름. 공개 API는 메서드에 빈 @SecurityRequirements를 달아 자물쇠를 뺀다. */
    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI modooOnsilOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("모두의 온실 API")
                        .version("v1")
                        .description("""
                                모두의 온실 BE REST API.

                                1. `01. 인증·회원`의 로그인을 실행한다.
                                2. 응답 헤더 `Authorization`의 `Bearer ` 뒤 토큰 값을 복사한다.
                                3. 오른쪽 위 Authorize에 토큰만 붙여 넣는다.

                                로그인이 필요한 API에 토큰이 없거나 만료되면 본문 없이 401을 돌려준다.
                                """))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                // 모든 API에 기본으로 자물쇠를 건다.
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
    }
}
