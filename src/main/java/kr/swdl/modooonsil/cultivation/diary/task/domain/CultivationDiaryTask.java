package kr.swdl.modooonsil.cultivation.diary.task.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.swdl.modooonsil.common.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Schema(description = "작업")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CultivationDiaryTask extends BaseEntity {
    @Schema(description = "작업 ID", example = "1")
    private Long taskId;
    @Schema(description = "재배일지 ID", example = "1")
    private Long diaryId;
    @Schema(description = "작업 유형", example = "관수", allowableValues = {"관수", "방제", "환경 조절", "생육 관리", "기타"})
    private String taskType;
    @Schema(description = "작업명", example = "오전 관수")
    private String taskName;
    @Schema(description = "작업 시각", example = "2026-12-17T09:00:00")
    private LocalDateTime taskTime;
    @Schema(description = "작업 상태", example = "완료", allowableValues = {"완료", "미완료"})
    private String taskStatus;
    @Schema(description = "작업 내용", example = "점적 관수 20분")
    private String taskContent;
}
