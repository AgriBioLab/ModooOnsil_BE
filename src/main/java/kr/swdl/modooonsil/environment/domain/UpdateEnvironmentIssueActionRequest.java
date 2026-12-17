package kr.swdl.modooonsil.environment.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 온실 환경 이슈 조치 상태 및 조치 내용 변경 요청 DTO.
 */
@Schema(description = "환경 이슈 조치 상태 변경 요청")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEnvironmentIssueActionRequest {
    @NotBlank(message = "조치 상태를 선택하세요.")
    @Schema(description = "조치 상태", example = "조치 완료", allowableValues = {"발생", "조치중", "조치 완료"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String issueStatus;
    @Schema(description = "조치 내용", example = "환기창을 열었습니다.")
    private String actionContent;
}
