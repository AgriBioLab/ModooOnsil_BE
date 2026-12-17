package kr.swdl.modooonsil.cultivation.diary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "재배일지 등록 요청")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRequest {
    @Schema(description = "진행 중인 작기 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long planId;
    @Schema(description = "작업일", example = "2026-12-17", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate workedDate;
    @Schema(description = "생육단계", example = "영양생장기", allowableValues = {"영양생장기", "꽃눈유도기", "생식생장기"})
    private String growthStage;
    @Schema(description = "생육단계를 바꾼 이유", example = "꽃눈이 보이기 시작함")
    private String stageChangeReason;
    @Schema(description = "작업 목록", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<TaskInput> tasks;
}
