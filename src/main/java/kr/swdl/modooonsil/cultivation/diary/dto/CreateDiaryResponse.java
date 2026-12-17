package kr.swdl.modooonsil.cultivation.diary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Schema(description = "재배일지 등록 결과")
@Getter
@AllArgsConstructor
public class CreateDiaryResponse {
    @Schema(description = "등록된 재배일지 ID", example = "1")
    private final Long diaryId;
}
