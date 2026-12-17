package kr.swdl.modooonsil.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Schema(description = "농업인 인증 요청")
@Getter
@Setter
public class CertificationRequest {
    @NotBlank
    @Size(max = 20)
    @Schema(description = "사업자등록번호", example = "123-45-67890")
    private String businessNumber;
}
