package kr.swdl.modooonsil.greenhouse.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.swdl.modooonsil.common.BaseEntity;
import lombok.*;

@Schema(description = "온실")
@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Greenhouse extends BaseEntity {
    @Schema(description = "온실 ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long greenhouseId;
    @Schema(description = "소유 회원 ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long memberId;
    @Schema(description = "온실 이름", example = "1온실")
    private String greenhouseName;
    @Schema(description = "온실 유형", example = "연동", allowableValues = {"단동", "연동"})
    private String greenhouseType;
    @Schema(description = "피복재", example = "비닐")
    private String coverType;
    @Schema(description = "동 수", example = "1")
    private Integer buildingCount;
    @Schema(description = "측고(m)", example = "4.5")
    private Double sideHeight;
    @Schema(description = "폭(m)", example = "8")
    private Double width;
    @Schema(description = "길이(m)", example = "40")
    private Double length;
    @Schema(description = "등록 면적(㎡)", example = "320")
    private Double registeredArea;
    @Schema(description = "배지", example = "코코피트")
    private String mediumType;
    @Schema(description = "온실 이미지 주소", example = "/images/greenhouses/seed-rose-01.jpg")
    private String greenhouseImageUrl;
}
