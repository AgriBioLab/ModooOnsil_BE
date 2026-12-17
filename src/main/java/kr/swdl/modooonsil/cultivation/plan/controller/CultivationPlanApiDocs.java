package kr.swdl.modooonsil.cultivation.plan.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.swdl.modooonsil.common.dto.PageResponse;
import kr.swdl.modooonsil.cultivation.plan.domain.dto.CreateCultivationPlanRequest;
import kr.swdl.modooonsil.cultivation.plan.domain.dto.EndCultivationPlanRequest;
import kr.swdl.modooonsil.cultivation.plan.domain.dto.FindAllCultivationPlanRequest;
import kr.swdl.modooonsil.cultivation.plan.domain.dto.UpdateCultivationPlanRequest;
import kr.swdl.modooonsil.cultivation.plan.domain.vo.FindAllCultivationPlanVO;
import kr.swdl.modooonsil.cultivation.plan.domain.vo.FindCultivationPlanDetailVO;
import kr.swdl.modooonsil.security.CustomUserDetails;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.util.List;

/** {@link CultivationPlanRestController}의 Swagger 문서. 작기 상태는 미진행 → 진행 → 종료 순서로 바뀐다. */
@Tag(name = "04. 작기 계획", description = "작기 등록·조회·수정·삭제와 시작·종료")
public interface CultivationPlanApiDocs {

    @Operation(summary = "작기 목록", description = "검색 조건은 모두 선택이다.")
    @ApiResponse(responseCode = "200", description = "내 작기 목록")
    ResponseEntity<List<FindAllCultivationPlanVO>> findAll(@Parameter(hidden = true) CustomUserDetails userDetails,
                                                           @ParameterObject FindAllCultivationPlanRequest request);

    @Operation(summary = "작기 목록(페이지)")
    @ApiResponse(responseCode = "200", description = "내 작기 한 페이지")
    PageResponse<FindAllCultivationPlanVO> findPage(@Parameter(hidden = true) CustomUserDetails userDetails,
                                                    @ParameterObject FindAllCultivationPlanRequest request,
                                                    @Parameter(description = "페이지 번호(1부터)", example = "1") int page,
                                                    @Parameter(description = "한 페이지 개수", example = "5") int size);

    @Operation(summary = "작기 상세")
    @ApiResponse(responseCode = "200", description = "작기 정보")
    @ApiResponse(responseCode = "404", description = "없거나 내 작기가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<FindCultivationPlanDetailVO> findByPlanId(@Parameter(hidden = true) CustomUserDetails userDetails,
                                                             @Parameter(description = "작기 ID", example = "1") Long planId);

    @Operation(summary = "작기 등록", description = "미진행 상태로 등록한다. 성공 응답은 201이 아니라 200이다.")
    @ApiResponse(responseCode = "200", description = "등록된 작기")
    @ApiResponse(responseCode = "400", description = "입력값 오류(예정 종료일이 시작일보다 빠름 등)")
    @ApiResponse(responseCode = "409", description = "해당 온실에 이미 진행 중인 작기가 있음",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<FindCultivationPlanDetailVO> addCultivationPlan(@Parameter(hidden = true) CustomUserDetails userDetails,
                                                                   CreateCultivationPlanRequest request);

    @Operation(summary = "작기 수정",
            description = "미진행 작기만 수정할 수 있다. 보낸 필드만 바꾸며 하나 이상 보내야 한다.")
    @ApiResponse(responseCode = "200", description = "수정된 작기")
    @ApiResponse(responseCode = "400", description = "입력값 오류 또는 바꿀 필드가 없음")
    @ApiResponse(responseCode = "404", description = "없거나 내 작기가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "미진행 상태가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<FindCultivationPlanDetailVO> updateCultivationPlan(@Parameter(hidden = true) CustomUserDetails userDetails,
                                                                      @Parameter(description = "작기 ID", example = "1") Long planId,
                                                                      UpdateCultivationPlanRequest request);

    @Operation(summary = "작기 시작", description = "미진행 작기를 진행으로 바꾸고 실제 시작일을 기록한다.")
    @ApiResponse(responseCode = "200", description = "시작된 작기")
    @ApiResponse(responseCode = "404", description = "없거나 내 작기가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "미진행 상태가 아니거나 온실에 진행 중인 작기가 있음",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<FindCultivationPlanDetailVO> startCultivationPlan(@Parameter(hidden = true) CustomUserDetails userDetails,
                                                                     @Parameter(description = "작기 ID", example = "1") Long planId);

    @Operation(summary = "작기 종료", description = "진행 중인 작기를 종료로 바꾸고 종료 사유와 실제 종료일을 기록한다.")
    @ApiResponse(responseCode = "200", description = "종료된 작기")
    @ApiResponse(responseCode = "400", description = "종료 사유가 없음")
    @ApiResponse(responseCode = "404", description = "없거나 내 작기가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "진행 중인 작기가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<FindCultivationPlanDetailVO> endCultivationPlan(@Parameter(hidden = true) CustomUserDetails userDetails,
                                                                   @Parameter(description = "작기 ID", example = "1") Long planId,
                                                                   EndCultivationPlanRequest request);

    @Operation(summary = "작기 삭제", description = "미진행 작기만 논리 삭제한다.")
    @ApiResponse(responseCode = "204", description = "삭제 완료")
    @ApiResponse(responseCode = "404", description = "없거나 내 작기가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "미진행 상태가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<Void> deleteCultivationPlan(@Parameter(hidden = true) CustomUserDetails userDetails,
                                               @Parameter(description = "작기 ID", example = "1") Long planId);
}
