package kr.swdl.modooonsil.cultivation.template.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.swdl.modooonsil.cultivation.template.domain.dto.TaskTemplateRequest;
import kr.swdl.modooonsil.cultivation.template.domain.dto.TaskTemplateResponse;
import kr.swdl.modooonsil.security.CustomUserDetails;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.util.List;

/** {@link CultivationTaskTemplateController}의 Swagger 문서. */
@Tag(name = "08. 작업 템플릿", description = "재배일지 작업에 불러 쓸 내 템플릿 등록·조회·수정·삭제")
public interface CultivationTaskTemplateApiDocs {

    @Operation(summary = "작업 템플릿 목록",
            description = "템플릿 이름·작업명·작업 유형·작업 내용에서 검색어를 찾는다. 검색어가 없으면 전체를 준다. 최근에 수정하거나 등록한 순서다.")
    @ApiResponse(responseCode = "200", description = "내 작업 템플릿 목록")
    ResponseEntity<List<TaskTemplateResponse>> findAllByMemberIdAndSearchText(
            @Parameter(hidden = true) CustomUserDetails user,
            @Parameter(description = "검색어(일부만 맞아도 찾음)", example = "관수") String keyword);

    @Operation(summary = "템플릿 이름 사용 가능 여부",
            description = "내 템플릿 중 같은 이름이 없으면 true다. 수정 화면에서는 excludeId로 수정 중인 템플릿을 제외한다.")
    @ApiResponse(responseCode = "200", description = "사용할 수 있으면 true")
    @ApiResponse(responseCode = "400", description = "이름이 비었거나 100자를 넘음",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<Boolean> isTemplateNameAvailable(
            @Parameter(hidden = true) CustomUserDetails user,
            @Parameter(description = "확인할 템플릿 이름", example = "오전 관수", required = true) String templateName,
            @Parameter(description = "중복 확인에서 뺄 템플릿 ID", example = "1") Long excludeId);

    @Operation(summary = "작업 템플릿 상세")
    @ApiResponse(responseCode = "200", description = "작업 템플릿 정보")
    @ApiResponse(responseCode = "404", description = "없거나 내 템플릿이 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<TaskTemplateResponse> findByMemberIdAndTemplateId(
            @Parameter(hidden = true) CustomUserDetails user,
            @Parameter(description = "작업 템플릿 ID", example = "1") Long templateId);

    @Operation(summary = "작업 템플릿 등록", description = "템플릿 이름만 필수다. 내 템플릿끼리는 이름이 겹칠 수 없다.")
    @ApiResponse(responseCode = "201", description = "등록된 작업 템플릿 ID")
    @ApiResponse(responseCode = "400", description = "입력값 오류",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "이미 있는 템플릿 이름",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<Long> createTaskTemplate(@Parameter(hidden = true) CustomUserDetails user,
                                            TaskTemplateRequest taskTemplateRequest);

    @Operation(summary = "작업 템플릿 수정", description = "모든 항목을 보낸 값으로 바꾼다. 보내지 않은(null) 항목은 비워진다.")
    @ApiResponse(responseCode = "200", description = "수정된 작업 템플릿")
    @ApiResponse(responseCode = "400", description = "입력값 오류",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "없거나 내 템플릿이 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "이미 있는 템플릿 이름",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<TaskTemplateResponse> updateTaskTemplate(
            @Parameter(hidden = true) CustomUserDetails user,
            @Parameter(description = "작업 템플릿 ID", example = "1") Long templateId,
            TaskTemplateRequest taskTemplateRequest);

    @Operation(summary = "작업 템플릿 삭제", description = "완전히 삭제한다. 이미 작성한 재배일지의 작업은 그대로 남는다.")
    @ApiResponse(responseCode = "204", description = "삭제 완료")
    @ApiResponse(responseCode = "404", description = "없거나 내 템플릿이 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<Void> deleteTaskTemplate(
            @Parameter(hidden = true) CustomUserDetails user,
            @Parameter(description = "작업 템플릿 ID", example = "1") Long templateId);
}
