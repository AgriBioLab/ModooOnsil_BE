package kr.swdl.modooonsil.cultivation.template.controller;

import kr.swdl.modooonsil.cultivation.template.domain.dto.TaskTemplateRequest;
import kr.swdl.modooonsil.cultivation.template.domain.dto.TaskTemplateResponse;
import kr.swdl.modooonsil.cultivation.template.domain.vo.TaskTemplate;
import kr.swdl.modooonsil.cultivation.template.service.CultivationTaskTemplateService;
import kr.swdl.modooonsil.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/task-templates")
public class CultivationTaskTemplateController implements CultivationTaskTemplateApiDocs {

    private final CultivationTaskTemplateService cultivationTaskTemplateService;

    @GetMapping
    public ResponseEntity<List<TaskTemplateResponse>> findAllByMemberIdAndSearchText(@AuthenticationPrincipal CustomUserDetails user,
                                                                                     @RequestParam(required = false) String keyword) {
        List<TaskTemplateResponse> result = cultivationTaskTemplateService
                .findAllByMemberIdAndSearchText(user.getMemberId(), keyword).stream()
                .map(TaskTemplateResponse::of)
                .toList();

        return ResponseEntity.ok(result);
    }

    @GetMapping("/availability")
    public ResponseEntity<Boolean> isTemplateNameAvailable(@AuthenticationPrincipal CustomUserDetails user,
                                                           @RequestParam String templateName,
                                                           @RequestParam(required = false) Long excludeId) {
        return ResponseEntity.ok(
                cultivationTaskTemplateService.isTemplateNameAvailable(user.getMemberId(), templateName, excludeId));
    }

    @GetMapping("/{templateId}")
    public ResponseEntity<TaskTemplateResponse> findByMemberIdAndTemplateId(@AuthenticationPrincipal CustomUserDetails user,
                                                                            @PathVariable Long templateId) {
        TaskTemplate taskTemplate = cultivationTaskTemplateService.findByMemberIdAndTemplateId(user.getMemberId(), templateId);

        return ResponseEntity.ok(TaskTemplateResponse.of(taskTemplate));
    }

    @PostMapping
    public ResponseEntity<Long> createTaskTemplate(@AuthenticationPrincipal CustomUserDetails user,
                                                   @RequestBody TaskTemplateRequest taskTemplateRequest) {
        Long taskTemplateId = cultivationTaskTemplateService.addTaskTemplate(
                toTaskTemplate(user.getMemberId(), null, taskTemplateRequest));

        return ResponseEntity.status(HttpStatus.CREATED).body(taskTemplateId);
    }

    @PutMapping("/{templateId}")
    public ResponseEntity<TaskTemplateResponse> updateTaskTemplate(@AuthenticationPrincipal CustomUserDetails user,
                                                                   @PathVariable Long templateId,
                                                                   @RequestBody TaskTemplateRequest taskTemplateRequest) {
        cultivationTaskTemplateService.updateTaskTemplate(
                toTaskTemplate(user.getMemberId(), templateId, taskTemplateRequest));

        return findByMemberIdAndTemplateId(user, templateId);
    }

    @DeleteMapping("/{templateId}")
    public ResponseEntity<Void> deleteTaskTemplate(@AuthenticationPrincipal CustomUserDetails user,
                                                   @PathVariable Long templateId) {
        cultivationTaskTemplateService.deleteTaskTemplate(user.getMemberId(), templateId);

        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> handleStatus(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(exception.getBody());
    }

    private TaskTemplate toTaskTemplate(Long memberId, Long templateId, TaskTemplateRequest request) {
        return TaskTemplate.builder()
                .templateId(templateId)
                .memberId(memberId)
                .templateName(request.getTemplateName())
                .taskName(request.getTaskName())
                .taskType(request.getTaskType())
                .taskContent(request.getTaskContent())
                .build();
    }
}
