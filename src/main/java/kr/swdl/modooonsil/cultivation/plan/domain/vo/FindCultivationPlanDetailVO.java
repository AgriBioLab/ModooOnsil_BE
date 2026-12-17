package kr.swdl.modooonsil.cultivation.plan.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.swdl.modooonsil.common.BaseEntity;
import lombok.*;

import java.time.LocalDateTime;

@Schema(description = "작기")
@Getter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class FindCultivationPlanDetailVO extends BaseEntity {
    @Schema(description = "작기 ID", example = "1")
    private Long planId;
    @Schema(description = "온실 ID", example = "1")
    private Long greenhouseId;
    @Schema(description = "작물 ID", example = "1")
    private Long cropId;
    @Schema(description = "재배 기준 ID", example = "1")
    private Long standardId;
    @Schema(description = "작기 이름", example = "2026 겨울 국화")
    private String planName;
    @Schema(description = "온실 이름", example = "1온실")
    private String greenhouseName;
    @Schema(description = "작물 이름", example = "국화")
    private String cropName;
    @Schema(description = "품종 이름", example = "백마")
    private String varietyName;
    @Schema(description = "예정 시작 시각", example = "2026-12-20T00:00:00")
    private LocalDateTime plannedStartDate;
    @Schema(description = "예정 종료 시각", example = "2027-03-20T00:00:00")
    private LocalDateTime plannedEndDate;
    @Schema(description = "실제 시작 시각")
    private LocalDateTime actualStartDate;
    @Schema(description = "실제 종료 시각")
    private LocalDateTime actualEndDate;
    @Schema(description = "작기 상태", example = "미진행", allowableValues = {"미진행", "진행", "종료"})
    private String planStatus;
    @Schema(description = "종료 사유")
    private String endReason;
}
