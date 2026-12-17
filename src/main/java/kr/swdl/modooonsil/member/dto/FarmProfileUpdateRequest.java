package kr.swdl.modooonsil.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Schema(description = "농장 정보 수정 요청")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FarmProfileUpdateRequest {
    @NotBlank
    @Size(max = 100)
    @Schema(description = "농장 이름", example = "새싹농장")
    private String farmName;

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
}
