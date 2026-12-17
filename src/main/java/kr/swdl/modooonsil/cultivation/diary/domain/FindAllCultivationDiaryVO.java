package kr.swdl.modooonsil.cultivation.diary.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Schema(description = "재배일지 목록 항목")
@Getter
@Setter
@NoArgsConstructor
public class FindAllCultivationDiaryVO {
    @Schema(description = "재배일지 ID", example = "1")
    private Long diaryId;
    @Schema(description = "작업일", example = "2026-12-17T00:00:00")
    private LocalDateTime workedAt;
    @Schema(description = "작물 이름", example = "국화")
    private String cropName;
    @Schema(description = "품종 이름", example = "백마")
    private String varietyName;
    @Schema(description = "작기 이름", example = "2026 겨울 국화")
    private String planName;
    @Schema(description = "온실 이름", example = "1온실")
    private String greenhouseName;
    @Schema(description = "생육단계", example = "영양생장기")
    private String growthStage;
    @Schema(description = "작업 수", example = "3")
    private int taskCount;
    @Schema(description = "미완료 작업 수", example = "1")
    private int incompleteTaskCount;
}
