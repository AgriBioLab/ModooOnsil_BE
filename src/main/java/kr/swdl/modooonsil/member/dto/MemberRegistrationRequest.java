package kr.swdl.modooonsil.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Schema(description = "회원가입 요청")
@Getter
@Setter
public class MemberRegistrationRequest {
    @NotBlank
    @Size(max = 100)
    @Schema(description = "농장 이름", example = "새싹농장")
    private String farmName;
    @NotBlank
    @Size(max = 50)
    @Schema(description = "대표자 이름", example = "김농부")
    private String displayName;
    @NotBlank
    @Pattern(regexp = "[a-z][a-z0-9]{5,19}")
    @Schema(description = "아이디. 영문 소문자로 시작하는 소문자·숫자 6~20자", example = "farmer01")
    private String username;
    @NotBlank
    @Size(min = 8, max = 20)
    @Schema(description = "비밀번호(8~20자)", example = "password123", format = "password")
    private String password;
    @Email
    @Size(max = 255)
    @Schema(description = "이메일", example = "farmer01@example.com")
    private String email;
    @Size(max = 20)
    @Schema(description = "연락처", example = "010-1234-5678")
    private String phone;
    @Size(max = 255)
    @Schema(description = "농장 주소", example = "충청남도 천안시 동남구 1")
    private String address;
    @Size(max = 255)
    @Schema(description = "농장 상세 주소", example = "2동")
    private String addressDetail;
    @Size(max = 100)
    @Schema(description = "주 작물", example = "국화")
    private String mainCrop;
    @Size(max = 500)
    @Schema(description = "농장 소개", example = "국화와 장미를 재배합니다.")
    private String description;
    @Size(max = 20)
    @Schema(description = "사업자등록번호. 보내면 인증 대기중으로 가입", example = "123-45-67890")
    private String businessNumber;
}
