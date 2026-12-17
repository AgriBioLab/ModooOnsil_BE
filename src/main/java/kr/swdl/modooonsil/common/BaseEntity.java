package kr.swdl.modooonsil.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.time.LocalDateTime;

@Schema(description = "생성·수정·삭제 시각 공통 필드")
@Getter
public abstract class BaseEntity {
    @Schema(description = "생성 시각", example = "2026-12-17T09:00:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;
    @Schema(description = "수정 시각", example = "2026-12-17T10:00:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
    @Schema(description = "삭제 시각. 삭제되지 않았으면 null", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime deletedAt;
}
