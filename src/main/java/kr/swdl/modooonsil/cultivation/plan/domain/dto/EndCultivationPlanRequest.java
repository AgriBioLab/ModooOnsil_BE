package kr.swdl.modooonsil.cultivation.plan.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Schema(description = "작기 종료 요청")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EndCultivationPlanRequest {

    @NotBlank(message = "작기 종료 사유를 입력해야 합니다.")
    @Size(max = 1000, message = "작기 종료 사유는 1000자 이하여야 합니다.")
    @Schema(description = "종료 사유(1000자 이하)", example = "수확 완료")
    private String endReason;
}