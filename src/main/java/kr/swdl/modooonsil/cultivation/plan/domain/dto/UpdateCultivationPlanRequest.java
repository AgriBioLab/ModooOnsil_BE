package kr.swdl.modooonsil.cultivation.plan.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Schema(description = "작기 수정 요청. 바꿀 필드만 보낸다")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCultivationPlanRequest {

    @Pattern(
            regexp = ".*\\S.*",
            message = "작기명은 공백만 입력할 수 없습니다."
    )
    @Size(max = 100, message = "작기명은 100자 이하여야 합니다.")
    @Schema(description = "작기 이름(100자 이하)", example = "2026 겨울 국화")
    private String planName;

    @Positive(message = "온실 ID는 양수여야 합니다.")
    @Schema(description = "온실 ID", example = "1")
    private Long greenhouseId;

    @Positive(message = "재배 기준 ID는 양수여야 합니다.")
    @Schema(description = "재배 기준 ID", example = "1")
    private Long standardId;

    @Schema(description = "예정 시작 시각", example = "2026-12-20T00:00:00")
    private LocalDateTime plannedStartDate;

    @Schema(description = "예정 종료 시각", example = "2027-03-20T00:00:00")
    private LocalDateTime plannedEndDate;

    @Schema(hidden = true)
    @AssertTrue(message = "변경할 정보를 하나 이상 입력해야 합니다.")
    public boolean isAtLeastOneFieldProvided() {
        return planName != null
                || greenhouseId != null
                || standardId != null
                || plannedStartDate != null
                || plannedEndDate != null;
    }
}