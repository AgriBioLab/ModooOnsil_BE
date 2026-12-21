package kr.swdl.modooonsil.cultivation.diary.task.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.swdl.modooonsil.common.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 작업에 붙은 사진 한 장 (cultivation_diary_task_image 테이블 한 행).
 * 파일 자체는 ImageStorage가 디스크에 저장하고, DB에는 파일을 찾을 수 있는 키와 원본 정보만 저장한다.
 */
@Schema(description = "작업 사진")
@Getter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CultivationDiaryTaskImage extends BaseEntity {
    @Schema(description = "사진 ID", example = "1")
    private Long taskImageId;
    @Schema(description = "사진이 속한 작업 ID", example = "1")
    private Long taskId;
    @Schema(description = "저장된 파일의 키. 예: diary/1/3f2a...jpg", example = "diary/1/3f2a9c1e.jpg")
    private String imageUrl;
    @Schema(description = "사용자가 올린 원래 파일 이름", example = "관수_1.jpg")
    private String imageName;
    @Schema(description = "파일 형식(MIME 타입)", example = "image/jpeg")
    private String imageType;
    @Schema(description = "파일 크기(바이트)", example = "204800")
    private Long imageSize;
}
