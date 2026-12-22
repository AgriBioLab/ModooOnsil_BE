package kr.swdl.modooonsil.cultivation.diary.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.swdl.modooonsil.cultivation.diary.dto.TaskDraftRequest;
import kr.swdl.modooonsil.cultivation.diary.dto.TaskDraftResponse;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

@Tag(name = "10. AI 작업 초안", description = "한 일을 적은 글로 재배일지 작업 초안 만들기")
public interface CultivationDiaryTaskDraftApiDocs {

    @Operation(summary = "AI 작업 초안 만들기",
            description = "글을 작업 목록으로 바꿔 돌려준다. 저장하지 않으므로, 사용자가 확인한 뒤 일지 등록·수정 API로 저장한다. "
                    + "글에 시간이나 상태가 없으면 null로 주고 warnings에 안내를 담는다.")
    @ApiResponse(responseCode = "200", description = "작업 초안과 경고. 작업을 찾지 못하면 tasks는 빈 배열")
    @ApiResponse(responseCode = "400", description = "글이 비었거나 500자를 넘음, 작업일이 없거나 미래",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "429", description = "Gemini 호출 한도를 넘음",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "502", description = "Gemini 오류 또는 잘못된 응답",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "504", description = "Gemini 응답 시간 초과",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<TaskDraftResponse> createDraft(TaskDraftRequest request);
}
