package kr.swdl.modooonsil.cultivation.diary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Schema(description = "재배일지 작업 수정 요청")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRequest {
    @Schema(description = "남길 작업 전체 목록", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<TaskInput> tasks;
}
