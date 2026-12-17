package kr.swdl.modooonsil.cropstandard.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Schema(description = "작물·품종 선택지")
@Getter
@AllArgsConstructor
public final class CropOption {
    @Schema(description = "작물 ID", example = "1")
    private final Long cropId;
    @Schema(description = "작물 이름", example = "국화")
    private final String cropName;
    @Schema(description = "품종 이름", example = "백마")
    private final String varietyName;
}
