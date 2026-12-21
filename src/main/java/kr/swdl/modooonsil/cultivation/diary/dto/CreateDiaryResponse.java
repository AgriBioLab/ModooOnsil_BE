package kr.swdl.modooonsil.cultivation.diary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Schema(description = "재배일지 등록 결과")
@Getter
@AllArgsConstructor
public class CreateDiaryResponse {
    @Schema(description = "등록된 재배일지 ID", example = "1")
    private final Long diaryId;
    @Schema(description = "등록된 작업 ID 목록. 요청한 작업 순서와 같아서, 이 ID로 작업별 사진을 올린다.", example = "[11, 12]")
    private final List<Long> taskIds;
}
