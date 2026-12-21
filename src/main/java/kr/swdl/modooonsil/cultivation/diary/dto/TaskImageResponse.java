package kr.swdl.modooonsil.cultivation.diary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.swdl.modooonsil.cultivation.diary.task.domain.CultivationDiaryTaskImage;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Schema(description = "작업 사진")
@Getter
@AllArgsConstructor
public class TaskImageResponse {
    /** DB에 저장된 파일 키 앞에 붙여 브라우저가 바로 쓸 수 있는 주소로 만든다. UploadResourceConfig의 경로와 같아야 한다. */
    private static final String FILE_URL_PREFIX = "/files/";

    @Schema(description = "사진 ID", example = "1")
    private final Long taskImageId;
    @Schema(description = "사진이 속한 작업 ID", example = "1")
    private final Long taskId;
    @Schema(description = "사진 주소. img 태그의 src에 그대로 넣는다.", example = "/files/diary/1/3f2a9c1e.jpg")
    private final String imageUrl;
    @Schema(description = "올린 원래 파일 이름", example = "관수_1.jpg")
    private final String imageName;
    @Schema(description = "파일 형식", example = "image/jpeg")
    private final String imageType;
    @Schema(description = "파일 크기(바이트)", example = "204800")
    private final Long imageSize;
    @Schema(description = "올린 시각", example = "2026-12-17T09:00:00")
    private final LocalDateTime createdAt;

    public static TaskImageResponse of(CultivationDiaryTaskImage image) {
        return new TaskImageResponse(image.getTaskImageId(), image.getTaskId(), toUrl(image.getImageUrl()),
                image.getImageName(), image.getImageType(), image.getImageSize(), image.getCreatedAt());
    }

    /** 이미 전체 주소(http로 시작)로 저장된 값은 그대로 쓰고, 파일 키는 /files/ 주소로 바꾼다. */
    private static String toUrl(String key) {
        if (key == null || key.startsWith("http://") || key.startsWith("https://")) {
            return key;
        }
        return FILE_URL_PREFIX + key;
    }
}
