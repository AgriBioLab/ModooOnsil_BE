package kr.swdl.modooonsil.cultivation.plan.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Schema(description = "작기 등록 요청")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCultivationPlanRequest {

    @NotBlank(message = "작기명을 입력해야 합니다.")
    @Size(max = 100, message = "작기명은 100자 이하여야 합니다.")
    @Schema(description = "작기 이름(100자 이하)", example = "2026 겨울 국화")
    private String planName;

    @NotNull(message = "온실 ID를 입력해야 합니다.")
    @Positive(message = "온실 ID는 양수여야 합니다.")
    @Schema(description = "온실 ID", example = "1")
    private Long greenhouseId;

    @NotNull(message = "재배 기준 ID를 입력해야 합니다.")
    @Positive(message = "재배 기준 ID는 양수여야 합니다.")
    @Schema(description = "재배 기준 ID", example = "1")
    private Long standardId;

    @NotNull(message = "예정 시작일을 입력해야 합니다.")
    @Schema(description = "예정 시작 시각", example = "2026-12-20T00:00:00")
    private LocalDateTime plannedStartDate;

    @NotNull(message = "예정 종료일을 입력해야 합니다.")
    @Schema(description = "예정 종료 시각. 시작보다 늦어야 함", example = "2027-03-20T00:00:00")
    private LocalDateTime plannedEndDate;

    @Schema(hidden = true)
    @AssertTrue(message = "예정 종료일은 예정 시작일보다 늦어야 합니다.")
    public boolean isValidPlanDateRange() {
        if (plannedStartDate == null || plannedEndDate == null) {
            return true;
        }

        return plannedStartDate.isBefore(plannedEndDate);
    }
}