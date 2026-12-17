package kr.swdl.modooonsil.cropstandard.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.swdl.modooonsil.cropstandard.domain.CropOption;
import kr.swdl.modooonsil.cropstandard.domain.CropStandard;
import org.springframework.http.ResponseEntity;

import java.util.List;

/** {@link CropStandardRestController}의 Swagger 문서. */
@Tag(name = "02. 작물 기준", description = "작물·품종 목록과 생육단계별 환경 기준")
public interface CropStandardApiDocs {

    @Operation(summary = "작물·품종 목록", description = "작기 등록 화면의 작물 선택지.")
    @ApiResponse(responseCode = "200", description = "작물·품종 목록")
    ResponseEntity<List<CropOption>> findCrops();

    @Operation(summary = "생육단계별 환경 기준", description = "작물 하나의 생육단계 순서대로 환경 기준을 준다.")
    @ApiResponse(responseCode = "200", description = "생육단계별 기준 목록. 없는 작물이면 빈 목록")
    ResponseEntity<List<CropStandard>> findStandards(@Parameter(description = "작물 ID", example = "1") Long cropId);
}
