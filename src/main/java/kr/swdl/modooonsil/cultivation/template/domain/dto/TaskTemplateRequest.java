package kr.swdl.modooonsil.cultivation.template.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "작업 템플릿 등록·수정 요청")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskTemplateRequest {
    @Schema(description = "템플릿 이름(100자 이하)", example = "오전 관수", requiredMode = Schema.RequiredMode.REQUIRED)
    private String templateName;
    @Schema(description = "작업명(100자 이하)", example = "양액 관수")
    private String taskName;
    @Schema(description = "작업 유형", example = "관수", allowableValues = {"관수", "방제", "환경 조절", "생육 관리", "기타"})
    private String taskType;
    @Schema(description = "작업 내용(300자 이하)", example = "점적 관수 20분")
    private String taskContent;
}
