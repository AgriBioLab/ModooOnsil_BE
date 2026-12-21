package kr.swdl.modooonsil.cultivation.diary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Schema(description = "재배일지 작업 수정 결과")
@Getter
@AllArgsConstructor
public class UpdateTasksResponse {
    @Schema(description = "저장된 작업 ID 목록. 요청한 작업 순서와 같아서, 새로 추가한 작업도 이 ID로 사진을 올린다.", example = "[11, 12]")
    private final List<Long> taskIds;
}
