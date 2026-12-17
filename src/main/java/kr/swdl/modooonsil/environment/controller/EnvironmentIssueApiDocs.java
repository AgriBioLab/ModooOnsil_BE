package kr.swdl.modooonsil.environment.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.swdl.modooonsil.common.dto.PageResponse;
import kr.swdl.modooonsil.environment.domain.EnvironmentIssue;
import kr.swdl.modooonsil.environment.domain.UpdateEnvironmentIssueActionRequest;
import kr.swdl.modooonsil.security.CustomUserDetails;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.util.List;

/** {@link EnvironmentIssueRestController}의 Swagger 문서. */
@Tag(name = "07. 환경 이슈", description = "환경 기준을 벗어난 이슈 조회와 조치 상태 변경")
public interface EnvironmentIssueApiDocs {

    @Operation(summary = "환경 이슈 목록")
    @ApiResponse(responseCode = "200", description = "내 환경 이슈 목록")
    @ApiResponse(responseCode = "400", description = "planId가 양수가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<List<EnvironmentIssue>> findAll(
            @Parameter(hidden = true) CustomUserDetails userDetails,
            @Parameter(description = "작기 ID", example = "1") Long planId,
            @Parameter(description = "조치 상태. 비우거나 all이면 전체", schema = @Schema(allowableValues = {"발생", "조치중", "조치 완료", "all"})) String issueStatus);

    @Operation(summary = "환경 이슈 목록(페이지)")
    @ApiResponse(responseCode = "200", description = "내 환경 이슈 한 페이지")
    @ApiResponse(responseCode = "400", description = "planId가 양수가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<PageResponse<EnvironmentIssue>> findPage(
            @Parameter(hidden = true) CustomUserDetails userDetails,
            @Parameter(description = "작기 ID", example = "1") Long planId,
            @Parameter(description = "조치 상태. 비우거나 all이면 전체", schema = @Schema(allowableValues = {"발생", "조치중", "조치 완료", "all"})) String issueStatus,
            @Parameter(description = "페이지 번호(1부터)", example = "1") int page,
            @Parameter(description = "한 페이지 개수", example = "10") int size);

    @Operation(summary = "환경 이슈 상세")
    @ApiResponse(responseCode = "200", description = "환경 이슈")
    @ApiResponse(responseCode = "404", description = "없거나 내 이슈가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<EnvironmentIssue> findById(@Parameter(hidden = true) CustomUserDetails userDetails,
                                              @Parameter(description = "환경 이슈 ID", example = "1") Long issueId);

    @Operation(summary = "환경 이슈 조치 상태 변경", description = "'조치 완료'로 바꾸면 조치 완료 시각을 기록한다.")
    @ApiResponse(responseCode = "200", description = "변경된 환경 이슈")
    @ApiResponse(responseCode = "400", description = "허용되지 않은 조치 상태",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "없거나 내 이슈가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<EnvironmentIssue> updateAction(@Parameter(hidden = true) CustomUserDetails userDetails,
                                                  @Parameter(description = "환경 이슈 ID", example = "1") Long issueId,
                                                  UpdateEnvironmentIssueActionRequest request);
}
