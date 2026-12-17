package kr.swdl.modooonsil.cultivation.diary.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Schema(description = "일지를 쓸 수 있는 작기")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiaryPlan {
    @Schema(description = "작기 ID", example = "1")
    private Long planId;
    @Schema(description = "작기 이름", example = "2026 겨울 국화")
    private String planName;
    @Schema(description = "온실 이름", example = "1온실")
    private String greenhouseName;
    @Schema(description = "작물 이름", example = "국화")
    private String cropName;
    @Schema(description = "품종 이름", example = "백마")
    private String varietyName;
    @Schema(description = "실제 시작 시각", example = "2026-12-01T00:00:00")
    private LocalDateTime actualStartDate;
}
