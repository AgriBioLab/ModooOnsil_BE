package kr.swdl.modooonsil.cultivation.diary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Schema(description = "작업 초안")
@Getter
@AllArgsConstructor
public class TaskDraft {
    @Schema(description = "작업명(100자 이하)", example = "진딧물 방제")
    private final String taskName;
    @Schema(description = "작업 유형", example = "방제", allowableValues = {"관수", "방제", "환경 조절", "생육 관리", "기타"})
    private final String taskType;
    @Schema(description = "작업 시각(HH:mm). 글에 시각이 없으면 null", example = "15:00", nullable = true)
    private final String taskTime;
    @Schema(description = "작업 상태. 알 수 없으면 null", example = "완료", allowableValues = {"완료", "미완료"}, nullable = true)
    private final String taskStatus;
    @Schema(description = "작업 내용(300자 이하)", example = "진딧물이 보여 약을 침")
    private final String taskContent;
    @Schema(description = "이 작업의 근거가 된 원문", example = "진딧물 보여서 오후 3시에 약 쳤고")
    private final String sourceText;
}
