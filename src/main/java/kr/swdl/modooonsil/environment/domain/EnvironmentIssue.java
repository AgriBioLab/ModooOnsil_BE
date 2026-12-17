package kr.swdl.modooonsil.environment.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 온실 환경 이슈 도메인 모델.
 */
@Schema(description = "환경 이슈")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnvironmentIssue {
    @Schema(description = "환경 이슈 ID", example = "1")
    private Long issueId;
    @Schema(description = "작기 ID", example = "1")
    private Long planId;
    @Schema(description = "이슈 항목", example = "온도")
    private String issueType;
    @Schema(description = "이슈 내용", example = "주간 온도가 기준보다 높습니다.")
    private String issueMessage;
    @Schema(description = "발생 시각", example = "2026-12-17T13:00:00")
    private LocalDateTime occurredAt;
    @Schema(description = "조치 상태", example = "발생", allowableValues = {"발생", "조치중", "조치 완료"})
    private String issueStatus;
    @Schema(description = "측정값", example = "31.2")
    private BigDecimal issueValue;
    @Schema(description = "조치 내용", example = "환기창을 열었습니다.")
    private String actionContent;
    @Schema(description = "조치 완료 시각")
    private LocalDateTime actionCompletedAt;
    @Schema(description = "수정 시각")
    private LocalDateTime updatedAt;
    @Schema(description = "삭제 시각")
    private LocalDateTime deletedAt;

    // 조회용 조인 필드
    @Schema(description = "작기 이름", example = "2026 겨울 국화")
    private String planName;
    @Schema(description = "온실 ID", example = "1")
    private Long greenhouseId;
    @Schema(description = "온실 이름", example = "1온실")
    private String greenhouseName;
    @Schema(description = "작물 이름", example = "국화")
    private String cropName;
    @Schema(description = "품종 이름", example = "백마")
    private String varietyName;
}
