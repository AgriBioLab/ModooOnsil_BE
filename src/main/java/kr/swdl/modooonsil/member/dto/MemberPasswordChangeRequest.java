package kr.swdl.modooonsil.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Schema(description = "비밀번호 변경 요청")
@Getter
@Setter
public class MemberPasswordChangeRequest {
    @NotBlank
    @Size(max = 20)
    @Schema(description = "현재 비밀번호", example = "password123", format = "password")
    private String currentPassword;

    @NotBlank
    @Size(min = 8, max = 20)
    @Schema(description = "새 비밀번호(8~20자)", example = "newpass1234", format = "password")
    private String newPassword;
}
