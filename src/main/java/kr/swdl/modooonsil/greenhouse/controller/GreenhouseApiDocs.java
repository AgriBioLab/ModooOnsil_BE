package kr.swdl.modooonsil.greenhouse.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.swdl.modooonsil.common.dto.PageResponse;
import kr.swdl.modooonsil.greenhouse.domain.Greenhouse;
import kr.swdl.modooonsil.security.CustomUserDetails;
import org.springframework.http.ResponseEntity;

import java.util.List;

/** {@link GreenhouseRestController}의 Swagger 문서. */
@Tag(name = "03. 온실", description = "내 온실 등록·조회·수정·삭제")
public interface GreenhouseApiDocs {

    @Operation(summary = "온실 목록", description = "검색 조건은 모두 선택이며 이름은 일부만 맞아도 찾는다.")
    @ApiResponse(responseCode = "200", description = "내 온실 목록")
    ResponseEntity<List<Greenhouse>> findAll(
            @Parameter(hidden = true) CustomUserDetails userDetails,
            @Parameter(description = "온실 이름 일부", example = "1동") String greenhouseName,
            @Parameter(description = "온실 유형", example = "연동") String greenhouseType,
            @Parameter(description = "피복재", example = "비닐") String coverType,
            @Parameter(description = "배지", example = "코코피트") String mediumType);

    @Operation(summary = "온실 목록(페이지)")
    @ApiResponse(responseCode = "200", description = "내 온실 한 페이지")
    PageResponse<Greenhouse> findPage(
            @Parameter(hidden = true) CustomUserDetails userDetails,
            @Parameter(description = "온실 이름 일부", example = "1동") String greenhouseName,
            @Parameter(description = "온실 유형", example = "연동") String greenhouseType,
            @Parameter(description = "피복재", example = "비닐") String coverType,
            @Parameter(description = "배지", example = "코코피트") String mediumType,
            @Parameter(description = "페이지 번호(1부터)", example = "1") int page,
            @Parameter(description = "한 페이지 개수", example = "9") int size);

    @Operation(summary = "온실 상세")
    @ApiResponse(responseCode = "200", description = "온실 정보")
    @ApiResponse(responseCode = "404", description = "없거나 내 온실이 아님")
    ResponseEntity<Greenhouse> findById(@Parameter(hidden = true) CustomUserDetails userDetails,
                                        @Parameter(description = "온실 ID", example = "1") Long greenhouseId);

    @Operation(summary = "온실 등록", description = "로그인한 회원의 온실로 등록한다. greenhouseId·memberId는 보내지 않는다.")
    @ApiResponse(responseCode = "201", description = "등록된 온실")
    @ApiResponse(responseCode = "400", description = "입력값 오류")
    ResponseEntity<Greenhouse> addGreenhouse(@Parameter(hidden = true) CustomUserDetails userDetails,
                                             Greenhouse request);

    @Operation(summary = "온실 수정", description = "보낸 필드만 바꾸고 보내지 않은(null) 필드는 기존 값을 유지한다.")
    @ApiResponse(responseCode = "200", description = "수정된 온실")
    @ApiResponse(responseCode = "400", description = "입력값 오류")
    @ApiResponse(responseCode = "404", description = "없거나 내 온실이 아님")
    ResponseEntity<Greenhouse> updateGreenhouse(@Parameter(hidden = true) CustomUserDetails userDetails,
                                                @Parameter(description = "온실 ID", example = "1") Long greenhouseId,
                                                Greenhouse request);

    @Operation(summary = "온실 삭제", description = "논리 삭제한다(deletedAt 기록).")
    @ApiResponse(responseCode = "204", description = "삭제 완료")
    @ApiResponse(responseCode = "404", description = "없거나 내 온실이 아님")
    ResponseEntity<Void> deleteGreenhouse(@Parameter(hidden = true) CustomUserDetails userDetails,
                                          @Parameter(description = "온실 ID", example = "1") Long greenhouseId);
}
