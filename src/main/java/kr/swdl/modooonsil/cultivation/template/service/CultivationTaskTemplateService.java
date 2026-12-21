package kr.swdl.modooonsil.cultivation.template.service;

import kr.swdl.modooonsil.cultivation.template.domain.vo.TaskTemplate;
import kr.swdl.modooonsil.cultivation.template.repository.CultivationTaskTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CultivationTaskTemplateService {

    private static final Set<String> TYPES = Set.of("관수", "방제", "환경 조절", "생육 관리", "기타");

    private final CultivationTaskTemplateRepository cultivationTaskTemplateRepository;

    public List<TaskTemplate> findAllByMemberIdAndSearchText(Long memberId, String searchText) {
        return cultivationTaskTemplateRepository.findAllByMemberIdAndSearchText(memberId, stripToNull(searchText));
    }

    public TaskTemplate findByMemberIdAndTemplateId(Long memberId, Long templateId) {
        TaskTemplate template = cultivationTaskTemplateRepository.findByMemberIdAndTemplateId(memberId, templateId);
        if (template == null) {
            throw missingTemplate();
        }
        return template;
    }

    public boolean isTemplateNameAvailable(Long memberId, String templateName, Long excludeId) {
        return !cultivationTaskTemplateRepository.existTemplateName(TaskTemplate.builder()
                .memberId(memberId).templateName(requireTemplateName(templateName)).templateId(excludeId)
                .build());
    }

    @Transactional
    public int updateTaskTemplate(TaskTemplate taskTemplate) {
        TaskTemplate template = validate(taskTemplate, taskTemplate.getTemplateId());
        int updated = cultivationTaskTemplateRepository.updateTaskTemplate(template);
        if (updated == 0) {
            throw missingTemplate();
        }
        return updated;
    }

    @Transactional
    public int deleteTaskTemplate(Long memberId, Long templateId) {
        int deleted = cultivationTaskTemplateRepository.deleteTaskTemplate(memberId, templateId);
        if (deleted == 0) {
            throw missingTemplate();
        }
        return deleted;
    }

    @Transactional
    public Long addTaskTemplate(TaskTemplate taskTemplate) {
        // 요청에 templateId가 있어도 무시한다. 남겨 두면 그 템플릿이 이름 중복 확인에서 빠진다.
        TaskTemplate template = validate(taskTemplate, null);
        cultivationTaskTemplateRepository.addTaskTemplate(template);
        return template.getTemplateId();
    }

    private TaskTemplate validate(TaskTemplate input, Long templateId) {
        String templateName = requireTemplateName(input.getTemplateName());
        String taskName = stripToNull(input.getTaskName());
        String taskType = stripToNull(input.getTaskType());
        String taskContent = stripToNull(input.getTaskContent());

        if (taskName != null && taskName.length() > 100) {
            throw invalid("작업명을 100자 이내로 입력하세요.");
        }
        if (taskType != null && !TYPES.contains(taskType)) {
            throw invalid("작업 유형을 확인하세요.");
        }
        if (taskContent != null && taskContent.length() > 300) {
            throw invalid("작업 내용을 300자 이내로 입력하세요.");
        }

        TaskTemplate template = TaskTemplate.builder()
                .templateId(templateId).memberId(input.getMemberId()).templateName(templateName)
                .taskName(taskName).taskType(taskType).taskContent(taskContent)
                .build();
        if (cultivationTaskTemplateRepository.existTemplateName(template)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 존재하는 템플릿 이름입니다.");
        }
        return template;
    }

    private String requireTemplateName(String value) {
        String templateName = stripToNull(value);
        if (templateName == null || templateName.length() > 100) {
            throw invalid("템플릿 이름을 100자 이내로 입력하세요.");
        }
        return templateName;
    }

    private String stripToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private ResponseStatusException missingTemplate() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "템플릿을 찾을 수 없습니다.");
    }

    private ResponseStatusException invalid(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
