package kr.swdl.modooonsil.cultivation.diary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Schema(description = "AI 작업 초안에서 사용자가 확인할 내용")
@Getter
@AllArgsConstructor
public class TaskDraftWarning {
    @Schema(description = "종류", example = "FUTURE_TASK",
            allowableValues = {"TIME_MISSING", "STATUS_MISSING", "FUTURE_TASK", "OTHER_DAY_TASK", "NOT_A_TASK"})
    private final String code;
    @Schema(description = "해당하는 원문", example = "모레 한 번 더 칠 예정")
    private final String sourceText;
    @Schema(description = "화면에 보여 줄 안내", example = "앞으로 할 작업은 추가하지 않았습니다.")
    private final String message;
}
