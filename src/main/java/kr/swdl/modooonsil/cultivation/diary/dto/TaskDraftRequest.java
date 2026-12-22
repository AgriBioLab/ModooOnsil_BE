package kr.swdl.modooonsil.cultivation.diary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Schema(description = "AI 작업 초안 요청")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskDraftRequest {
    @Schema(description = "실제 작업일", example = "2026-12-22", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate workedDate;
    @Schema(description = "한 일을 적은 글(500자 이하)", example = "진딧물 보여서 오후 3시에 약 쳤고, 모레 한 번 더 칠 예정", requiredMode = Schema.RequiredMode.REQUIRED)
    private String text;
}
