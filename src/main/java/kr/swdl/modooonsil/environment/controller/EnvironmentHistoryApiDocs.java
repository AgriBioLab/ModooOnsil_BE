package kr.swdl.modooonsil.environment.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.swdl.modooonsil.environment.domain.EnvironmentHistory;
import kr.swdl.modooonsil.security.CustomUserDetails;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

/** {@link EnvironmentHistoryRestController}의 Swagger 문서. */
@Tag(name = "06. 환경 이력", description = "작기별 온실 환경 측정값(최신값, 기간별 이력)")
public interface EnvironmentHistoryApiDocs {

    @Operation(summary = "환경 이력(기간)", description = "기간을 비우면 전체 이력을 준다.")
    @ApiResponse(responseCode = "200", description = "기간 안의 환경 이력")
    @ApiResponse(responseCode = "400", description = "종료일이 시작일보다 빠름",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "없거나 내 작기가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<List<EnvironmentHistory>> findEnvironmentsByPlanId(
            @Parameter(hidden = true) CustomUserDetails userDetails,
            @Parameter(description = "작기 ID", example = "1") Long planId,
            @Parameter(description = "조회 시작일(yyyy-MM-dd)", example = "2026-12-01") LocalDate startDate,
            @Parameter(description = "조회 종료일(yyyy-MM-dd)", example = "2026-12-17") LocalDate endDate);

    @Operation(summary = "환경 최신값", description = "가장 최근 측정값 하나를 준다.")
    @ApiResponse(responseCode = "200", description = "최신 측정값")
    @ApiResponse(responseCode = "404", description = "없거나 내 작기가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<EnvironmentHistory> findCurrentEnvironmentByPlanId(
            @Parameter(hidden = true) CustomUserDetails userDetails,
            @Parameter(description = "작기 ID", example = "1") Long planId);
}
