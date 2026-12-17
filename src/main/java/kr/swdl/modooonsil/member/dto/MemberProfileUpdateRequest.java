package kr.swdl.modooonsil.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Schema(description = "회원 정보 수정 요청")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MemberProfileUpdateRequest {
    @NotBlank
    @Size(max = 50)
    @Schema(description = "대표자 이름", example = "김농부")
    private String displayName;

    @Email
    @Size(max = 255)
    @Schema(description = "이메일", example = "farmer01@example.com")
    private String email;

    @Size(max = 20)
    @Schema(description = "연락처", example = "010-1234-5678")
    private String phone;
}
