package kr.swdl.modooonsil.cultivation.diary.controller;

import kr.swdl.modooonsil.cultivation.diary.dto.TaskImageResponse;
import kr.swdl.modooonsil.cultivation.diary.task.domain.CultivationDiaryTaskImage;
import kr.swdl.modooonsil.cultivation.diary.task.service.CultivationDiaryTaskImageService;
import kr.swdl.modooonsil.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cultivation-diaries/{diaryId}")
public class CultivationDiaryTaskImageController implements CultivationDiaryTaskImageApiDocs {

    private final CultivationDiaryTaskImageService imageService;

    @GetMapping("/images")
    public ResponseEntity<List<TaskImageResponse>> findAll(@AuthenticationPrincipal CustomUserDetails user,
                                                           @PathVariable Long diaryId) {
        return ResponseEntity.ok(toResponses(imageService.findAll(user.getMemberId(), diaryId)));
    }

    /**
     * files는 required = false로 받는다. 파일이 없을 때 스프링 기본 오류 대신 Service가 "올릴 사진을 선택하세요." 400을 준다.
     */
    @PostMapping(value = "/tasks/{taskId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<TaskImageResponse>> upload(@AuthenticationPrincipal CustomUserDetails user,
                                                          @PathVariable Long diaryId,
                                                          @PathVariable Long taskId,
                                                          @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        List<CultivationDiaryTaskImage> images = imageService.upload(user.getMemberId(), diaryId, taskId, files);

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponses(images));
    }

    @DeleteMapping("/images/{imageId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal CustomUserDetails user,
                                       @PathVariable Long diaryId,
                                       @PathVariable Long imageId) {
        imageService.delete(user.getMemberId(), diaryId, imageId);

        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> handleStatus(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(exception.getBody());
    }

    private List<TaskImageResponse> toResponses(List<CultivationDiaryTaskImage> images) {
        return images.stream().map(TaskImageResponse::of).toList();
    }
}
