package kr.swdl.modooonsil.cultivation.diary.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.swdl.modooonsil.cultivation.diary.dto.TaskImageResponse;
import kr.swdl.modooonsil.security.CustomUserDetails;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** {@link CultivationDiaryTaskImageController}의 Swagger 문서. */
@Tag(name = "09. 작업 사진", description = "재배일지 작업별 사진 등록·조회·삭제 (일지당 최대 10장)")
public interface CultivationDiaryTaskImageApiDocs {

    @Operation(summary = "일지 사진 목록",
            description = "일지의 모든 작업 사진을 작업 시간 순, 같은 작업 안에서는 올린 순으로 준다. 화면에서는 taskId로 묶어서 쓴다.")
    @ApiResponse(responseCode = "200", description = "일지의 사진 목록")
    @ApiResponse(responseCode = "404", description = "없거나 내 일지가 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<List<TaskImageResponse>> findAll(
            @Parameter(hidden = true) CustomUserDetails user,
            @Parameter(description = "재배일지 ID", example = "1") Long diaryId);

    @Operation(summary = "작업 사진 등록",
            description = "multipart/form-data로 files 파트에 사진을 한 장 이상 담아 보낸다. jpg·jpeg·png·webp만 되고, "
                    + "모든 작업을 합쳐 일지당 10장까지다. 응답은 그 작업의 사진 전체다.")
    @ApiResponse(responseCode = "201", description = "등록 후 그 작업의 사진 목록")
    @ApiResponse(responseCode = "400", description = "사진이 없거나 허용하지 않는 형식",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "없거나 내 일지·작업이 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "일지 사진이 10장을 넘음",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "413", description = "한 장 10MB 또는 한 번에 50MB를 넘음",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<List<TaskImageResponse>> upload(
            @Parameter(hidden = true) CustomUserDetails user,
            @Parameter(description = "재배일지 ID", example = "1") Long diaryId,
            @Parameter(description = "작업 ID", example = "1") Long taskId,
            @Parameter(description = "올릴 사진 파일들",
                    content = @Content(mediaType = "multipart/form-data",
                            array = @ArraySchema(schema = @Schema(type = "string", format = "binary"))))
            List<MultipartFile> files);

    @Operation(summary = "작업 사진 삭제", description = "사진 한 장을 완전히 지운다. 지운 만큼 다시 올릴 수 있다.")
    @ApiResponse(responseCode = "204", description = "삭제 완료")
    @ApiResponse(responseCode = "404", description = "없거나 내 사진이 아님",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<Void> delete(
            @Parameter(hidden = true) CustomUserDetails user,
            @Parameter(description = "재배일지 ID", example = "1") Long diaryId,
            @Parameter(description = "사진 ID", example = "1") Long imageId);
}
