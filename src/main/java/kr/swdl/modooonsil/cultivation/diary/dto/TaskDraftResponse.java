package kr.swdl.modooonsil.cultivation.diary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Schema(description = "AI 작업 초안. 저장되지 않으며, 사용자가 확인한 뒤 일지 등록·수정으로 저장한다.")
@Getter
@AllArgsConstructor
public class TaskDraftResponse {
    @Schema(description = "작업 초안 목록. 작업을 찾지 못하면 빈 배열")
    private final List<TaskDraft> tasks;
    @Schema(description = "사용자가 확인할 내용. 없으면 빈 배열")
    private final List<TaskDraftWarning> warnings;
}
