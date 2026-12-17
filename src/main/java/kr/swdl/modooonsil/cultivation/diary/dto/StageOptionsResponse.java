package kr.swdl.modooonsil.cultivation.diary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Schema(description = "작업일의 생육단계 선택지")
@Getter
@AllArgsConstructor
public class StageOptionsResponse {
    @Schema(description = "현재 생육단계", example = "영양생장기")
    private final String currentStage;
    @Schema(description = "바꿀 수 있는 다음 생육단계. 없으면 null", example = "꽃눈유도기")
    private final String nextStage;
    @Schema(description = "그 작업일에 이미 일지가 있는지", example = "false")
    private final boolean duplicate;
}
