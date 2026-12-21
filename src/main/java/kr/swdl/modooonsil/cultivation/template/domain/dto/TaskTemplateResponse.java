package kr.swdl.modooonsil.cultivation.template.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.swdl.modooonsil.cultivation.template.domain.vo.TaskTemplate;
import lombok.*;

@Schema(description = "작업 템플릿")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskTemplateResponse {
    @Schema(description = "작업 템플릿 ID", example = "1")
    private Long templateId;
    @Schema(description = "회원 ID", example = "1")
    private Long memberId;
    @Schema(description = "템플릿 이름", example = "오전 관수")
    private String templateName;
    @Schema(description = "작업명", example = "양액 관수")
    private String taskName;
    @Schema(description = "작업 유형", example = "관수", allowableValues = {"관수", "방제", "환경 조절", "생육 관리", "기타"})
    private String taskType;
    @Schema(description = "작업 내용", example = "점적 관수 20분")
    private String taskContent;

    public static TaskTemplateResponse of(TaskTemplate taskTemplate) {
        return TaskTemplateResponse.builder()
                .templateId(taskTemplate.getTemplateId())
                .memberId(taskTemplate.getMemberId())
                .templateName(taskTemplate.getTemplateName())
                .taskName(taskTemplate.getTaskName())
                .taskType(taskTemplate.getTaskType())
                .taskContent(taskTemplate.getTaskContent())
                .build();
    }
}
