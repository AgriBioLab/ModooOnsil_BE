package kr.swdl.modooonsil.cultivation.diary.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Schema(description = "재배일지")
@Getter
@Setter
@NoArgsConstructor
public class FindCultivationDiaryDetailVO {
    @Schema(description = "재배일지 ID", example = "1")
    private Long diaryId;
    @Schema(description = "작기 ID", example = "1")
    private Long planId;
    @Schema(description = "작기 이름", example = "2026 겨울 국화")
    private String planName;
    @Schema(description = "작물 이름", example = "국화")
    private String cropName;
    @Schema(description = "품종 이름", example = "백마")
    private String varietyName;
    @Schema(description = "온실 이름", example = "1온실")
    private String greenhouseName;
    @Schema(description = "작업일", example = "2026-12-17T00:00:00")
    private LocalDateTime workedAt;
    @Schema(description = "생육단계", example = "영양생장기")
    private String growthStage;
    @Schema(description = "생육단계를 바꾼 이유")
    private String stageChangeReason;
    @Schema(description = "생성 시각", example = "2026-12-17T09:00:00")
    private LocalDateTime createdAt;
    @Schema(description = "수정 시각")
    private LocalDateTime updatedAt;
}
