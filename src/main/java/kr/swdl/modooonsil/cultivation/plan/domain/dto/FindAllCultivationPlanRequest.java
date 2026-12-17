package kr.swdl.modooonsil.cultivation.plan.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Schema(description = "작기 검색 조건")
@Getter
@Builder
@AllArgsConstructor
public class FindAllCultivationPlanRequest {

    @Schema(description = "작기 이름 일부", example = "겨울")
    private final String planName;

    @Schema(description = "온실 이름 일부", example = "1온실")
    private final String greenhouseName;

    @Schema(description = "작물 이름", example = "국화")
    private final String cropName;

    @Schema(description = "품종 이름", example = "백마")
    private final String varietyName;

    @Schema(description = "작기 상태", allowableValues = {"미진행", "진행", "종료"})
    private final String planStatus;
}
