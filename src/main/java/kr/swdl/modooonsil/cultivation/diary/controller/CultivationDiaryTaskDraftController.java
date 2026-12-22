package kr.swdl.modooonsil.cultivation.diary.controller;

import kr.swdl.modooonsil.cultivation.diary.dto.TaskDraftRequest;
import kr.swdl.modooonsil.cultivation.diary.dto.TaskDraftResponse;
import kr.swdl.modooonsil.cultivation.diary.task.service.CultivationDiaryTaskDraftService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cultivation-diaries/task-drafts")
public class CultivationDiaryTaskDraftController implements CultivationDiaryTaskDraftApiDocs {

    private final CultivationDiaryTaskDraftService taskDraftService;

    @PostMapping
    public ResponseEntity<TaskDraftResponse> createDraft(@RequestBody TaskDraftRequest request) {
        return ResponseEntity.ok(taskDraftService.createDraft(request));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> handleStatus(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(exception.getBody());
    }
}
