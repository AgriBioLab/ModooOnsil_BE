package kr.swdl.modooonsil.cultivation.diary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.swdl.modooonsil.cultivation.diary.domain.FindCultivationDiaryDetailVO;
import kr.swdl.modooonsil.cultivation.diary.task.domain.CultivationDiaryTask;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.List;

@Schema(description = "재배일지 상세")
@Getter
@AllArgsConstructor
public class DiaryDetailResponse {
    @Schema(description = "재배일지")
    private final FindCultivationDiaryDetailVO diary;
    @Schema(description = "작업 목록")
    private final List<CultivationDiaryTask> tasks;
}
