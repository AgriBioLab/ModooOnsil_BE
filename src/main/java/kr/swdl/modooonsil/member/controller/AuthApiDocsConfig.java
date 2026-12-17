package kr.swdl.modooonsil.member.controller;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.headers.Header;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 로그인·로그아웃 Swagger 문서.
 * 두 주소는 컨트롤러가 아니라 Security 필터(JwtAuthorizationFilter, logout)가 처리해서 springdoc이 찾지 못하므로 직접 등록한다.
 */
@Configuration
public class AuthApiDocsConfig {

    @Bean
    public OpenApiCustomizer authPathsCustomizer() {
        return openApi -> {
            openApi.path("/api/auth/login", new PathItem().post(loginOperation()));
            openApi.path("/api/auth/logout", new PathItem().post(logoutOperation()));
        };
    }

    private Operation loginOperation() {
        ObjectSchema body = new ObjectSchema();
        body.addProperty("username", new StringSchema().description("아이디").example("farmer01"));
        body.addProperty("password", new StringSchema().description("비밀번호").format("password").example("password123"));
        body.setRequired(List.of("username", "password"));

        ObjectSchema okBody = new ObjectSchema();
        okBody.addProperty("message", new StringSchema().example("loginOK"));

        return new Operation()
                .tags(List.of(MemberApiDocs.TAG))
                .operationId("login")
                .summary("로그인")
                .description("성공하면 응답 헤더 Authorization에 `Bearer {JWT}`를 담아 준다. 토큰 값을 Authorize에 넣는다.")
                // 공개 API
                .security(List.of())
                .requestBody(new RequestBody().required(true)
                        .content(new Content().addMediaType("application/json", new MediaType().schema(body))))
                .responses(new ApiResponses()
                        .addApiResponse("200", new ApiResponse()
                                .description("로그인 성공")
                                .addHeaderObject("Authorization", new Header()
                                        .description("Bearer {JWT}")
                                        .schema(new StringSchema()))
                                .content(new Content().addMediaType("application/json", new MediaType().schema(okBody))))
                        .addApiResponse("401", new ApiResponse().description("아이디 또는 비밀번호 불일치, 본문을 읽을 수 없음")));
    }

    private Operation logoutOperation() {
        return new Operation()
                .tags(List.of(MemberApiDocs.TAG))
                .operationId("logout")
                .summary("로그아웃")
                .description("서버에 저장된 로그인 상태가 없으므로 200만 돌려준다. 토큰 삭제는 FE가 한다.")
                .responses(new ApiResponses()
                        .addApiResponse("200", new ApiResponse().description("로그아웃 성공")));
    }
}
