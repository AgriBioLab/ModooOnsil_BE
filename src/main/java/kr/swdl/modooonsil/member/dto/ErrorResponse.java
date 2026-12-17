package kr.swdl.modooonsil.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Schema(description = "회원 API 에러 응답")
@Getter
public class ErrorResponse {
    @Schema(description = "에러 메시지", example = "이미 사용 중인 아이디 또는 이메일입니다.")
    private final String message;

    public ErrorResponse(String message) {
        this.message = message;
    }
}

