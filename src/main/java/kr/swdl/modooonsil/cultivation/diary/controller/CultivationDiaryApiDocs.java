package kr.swdl.modooonsil.cultivation.diary.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.swdl.modooonsil.common.dto.PageResponse;
import kr.swdl.modooonsil.cultivation.diary.domain.DiaryPlan;
import kr.swdl.modooonsil.cultivation.diary.domain.FindAllCultivationDiaryVO;
import kr.swdl.modooonsil.cultivation.diary.dto.CreateDiaryResponse;
import kr.swdl.modooonsil.cultivation.diary.dto.CreateRequest;
import kr.swdl.modooonsil.cultivation.diary.dto.DiaryDetailResponse;
import kr.swdl.modooonsil.cultivation.diary.dto.StageOptionsResponse;
import kr.swdl.modooonsil.cultivation.diary.dto.UpdateRequest;
import kr.swdl.modooonsil.cultivation.diary.dto.UpdateTasksResponse;
import kr.swdl.modooonsil.security.CustomUserDetails;
import org.springframework.http.ProblemDetail;

import java.time.LocalDate;
import java.util.List;

/** {@link CultivationDiaryRestController}의 Swagger 문서. */
@Tag(name = "05. 재배일지", description = "진행 중인 작기의 재배일지와 작업 등록·조회·수정·삭제")
public interface CultivationDiaryApiDocs {

    @Operation(summary = "재배일지 목록", description = "검색 조건은 모두 선택이다.")
    @ApiResponse(responseCode = "200", description = "내 재배일지 목록")
    List<FindAllCultivationDiaryVO> list(
            @Parameter(hidden = true) CustomUserDetails user,
            @Parameter(description = "작기 이름 일부", example = "봄 딸기") String planName,
            @Parameter(description = "작물 이름", example = "국화") String cropName,
            @Parameter(description = "품종 이름", example = "백마") String varietyName,
            @Parameter(description = "작업일(yyyy-MM-dd)", example = "2026-12-17") LocalDate workedDate,
            @Parameter(description = "온실 이름 일부", example = "1동") String greenhouseName);

    @Operation(summary = "재배일지 목록(페이지)")
    @ApiResponse(responseCode = "200", description = "내 재배일지 한 페이지")
    PageResponse<FindAllCultivationDiaryVO> listPage(
            @Parameter(hidden = true) CustomUserDetails user,
            @Parameter(description = "작기 이름 일부", example = "봄 딸기") String planName,
            @Parameter(description = "작물 이름", example = "국화") String cropName,
            @Parameter(description = "품종 이름", example = "백마") String varietyName,
            @Parameter(description = "작업일(yyyy-MM-dd)", example = "2026-12-17") LocalDate workedDate,
            @Parameter(description = "온실 이름 일부", example = "1동") String greenhouseName,
            @Parameter(description = "페이지 번호(1부터)", example = "1") int page,
            @Parameter(description = "한 페이지 개수", example = "5") int size);

    @Operation(summary = "일지를 쓸 수 있는 작기 목록", description = "진행 중인 내 작기만 준다.")
    @ApiResponse(responseCode = "200", description = "진행 중인 작기 목록")
    List<DiaryPlan> plans(@Parameter(hidden = true) CustomUserDetails user);

    @Operation(summary = "작업일의 생육단계 선택지",
            description = "작업일 기준 현재·다음 생육단계와 그날 이미 일지가 있는지 알려 준다.")
    @ApiResponse(responseCode = "200", description = "생육단계 선택지")
    @ApiResponse(responseCode = "404", description = "진행 중인 내 작기가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    StageOptionsResponse stages(@Parameter(hidden = true) CustomUserDetails user,
                                @Parameter(description = "작기 ID", example = "1") Long planId,
                                @Parameter(description = "작업일(yyyy-MM-dd)", example = "2026-12-17", required = true) LocalDate workedDate);

    @Operation(summary = "재배일지 상세", description = "일지와 작업 목록을 함께 준다.")
    @ApiResponse(responseCode = "200", description = "일지와 작업 목록")
    @ApiResponse(responseCode = "404", description = "없거나 내 일지가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    DiaryDetailResponse detail(@Parameter(hidden = true) CustomUserDetails user,
                               @Parameter(description = "재배일지 ID", example = "1") Long diaryId);

    @Operation(summary = "재배일지 등록", description = "작업일 하나에 일지는 하나만 쓸 수 있다.")
    @ApiResponse(responseCode = "201", description = "등록된 일지 ID와 작업 ID 목록(요청한 작업 순서)")
    @ApiResponse(responseCode = "400", description = "입력값 오류",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "진행 중인 내 작기가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "해당 날짜에 이미 일지가 있음",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    CreateDiaryResponse create(@Parameter(hidden = true) CustomUserDetails user, CreateRequest request);

    @Operation(summary = "재배일지 작업 수정",
            description = "작업 목록 전체를 보낸다. taskId가 있으면 수정, 없으면 추가, 목록에 없는 기존 작업은 그 사진과 함께 삭제된다.")
    @ApiResponse(responseCode = "200", description = "저장된 작업 ID 목록(요청한 작업 순서)")
    @ApiResponse(responseCode = "400", description = "입력값 오류",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "없거나 내 일지가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    UpdateTasksResponse updateTasks(@Parameter(hidden = true) CustomUserDetails user,
                                    @Parameter(description = "재배일지 ID", example = "1") Long diaryId,
                                    UpdateRequest request);

    @Operation(summary = "재배일지 삭제", description = "일지에 붙은 작업 사진도 함께 지운다.")
    @ApiResponse(responseCode = "204", description = "삭제 완료")
    @ApiResponse(responseCode = "404", description = "없거나 내 일지가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    void delete(@Parameter(hidden = true) CustomUserDetails user,
                @Parameter(description = "재배일지 ID", example = "1") Long diaryId);
}
