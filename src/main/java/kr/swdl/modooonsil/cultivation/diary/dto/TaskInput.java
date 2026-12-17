package kr.swdl.modooonsil.cultivation.diary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Schema(description = "작업 입력")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskInput {
    @Schema(description = "작업 ID. 수정할 때 기존 작업이면 넣고, 새 작업이면 비움", example = "1")
    private Long taskId;
    @Schema(description = "작업명(100자 이하)", example = "오전 관수", requiredMode = Schema.RequiredMode.REQUIRED)
    private String taskName;
    @Schema(description = "작업 유형", example = "관수", allowableValues = {"관수", "방제", "환경 조절", "생육 관리", "기타"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String taskType;
    @Schema(description = "작업 시각. 날짜는 작업일과 같아야 함", example = "2026-12-17T09:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime taskTime;
    @Schema(description = "작업 상태", example = "완료", allowableValues = {"완료", "미완료"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String taskStatus;
    @Schema(description = "작업 내용", example = "점적 관수 20분")
    private String taskContent;
}
