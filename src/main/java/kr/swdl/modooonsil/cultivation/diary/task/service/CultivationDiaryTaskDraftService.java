package kr.swdl.modooonsil.cultivation.diary.task.service;

import kr.swdl.modooonsil.common.taskGenerator.TaskGenerator;
import kr.swdl.modooonsil.cultivation.diary.dto.TaskDraft;
import kr.swdl.modooonsil.cultivation.diary.dto.TaskDraftRequest;
import kr.swdl.modooonsil.cultivation.diary.dto.TaskDraftResponse;
import kr.swdl.modooonsil.cultivation.diary.dto.TaskDraftWarning;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CultivationDiaryTaskDraftService {
    private static final int MAX_TEXT_LENGTH = 500;
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_CONTENT_LENGTH = 300;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final TaskGenerator taskGenerator;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public TaskDraftResponse createDraft(TaskDraftRequest request) {
        validate(request);
        String json = taskGenerator.generate(
                "실제 작업일: " + request.getWorkedDate() + "\n" + request.getText().strip());
        return toResponse(parse(json));
    }

    private void validate(TaskDraftRequest request) {
        if (request.getWorkedDate() == null || request.getWorkedDate().isAfter(LocalDate.now())) {
            throw invalid("실제 작업일을 확인하세요.");
        }
        if (request.getText() == null || request.getText().isBlank()
                || request.getText().strip().length() > MAX_TEXT_LENGTH) {
            throw invalid("작업 내용을 500자 이내로 입력하세요.");
        }
    }

    private AiResult parse(String json) {
        try {
            AiResult result = objectMapper.readValue(json, AiResult.class);
            if (result != null && result.tasks() != null) {
                return result;
            }
        } catch (JacksonException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI 분석에 실패했습니다. 다시 시도하거나 직접 입력하세요.", e);
        }
        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI 분석에 실패했습니다. 다시 시도하거나 직접 입력하세요.");
    }

    private TaskDraftResponse toResponse(AiResult result) {
        List<TaskDraft> tasks = new ArrayList<>();
        List<TaskDraftWarning> warnings = new ArrayList<>();

        for (AiTask task : result.tasks()) {
            if (task == null || task.taskName() == null || task.taskName().isBlank()) {
                continue;
            }
            String name = cut(task.taskName(), MAX_NAME_LENGTH);
            String type = task.taskType() != null && CultivationDiaryTaskService.TYPES.contains(task.taskType())
                    ? task.taskType() : "기타";
            String time = toTime(task.taskTime());
            String status = task.taskStatus() != null && CultivationDiaryTaskService.STATUSES.contains(task.taskStatus())
                    ? task.taskStatus() : null;
            tasks.add(new TaskDraft(name, type, time, status,
                    cut(task.taskContent(), MAX_CONTENT_LENGTH), task.sourceText()));

            if (time == null) {
                warnings.add(new TaskDraftWarning("TIME_MISSING", task.sourceText(), "'" + name + "' 작업의 시간을 입력하세요."));
            }
            if (status == null) {
                warnings.add(new TaskDraftWarning("STATUS_MISSING", task.sourceText(), "'" + name + "' 작업의 상태를 선택하세요."));
            }
        }

        if (result.excluded() != null) {
            for (AiExcluded excluded : result.excluded()) {
                if (excluded != null) {
                    warnings.add(toWarning(excluded));
                }
            }
        }
        return new TaskDraftResponse(tasks, warnings);
    }

    private TaskDraftWarning toWarning(AiExcluded excluded) {
        return switch (excluded.reason()) {
            case "FUTURE_TASK" -> new TaskDraftWarning("FUTURE_TASK", excluded.sourceText(), "앞으로 할 작업은 추가하지 않았습니다.");
            case "OTHER_DAY_TASK" -> new TaskDraftWarning("OTHER_DAY_TASK", excluded.sourceText(), "작업일이 다른 작업은 추가하지 않았습니다.");
            case null, default -> new TaskDraftWarning("NOT_A_TASK", excluded.sourceText(), "작업이 아닌 내용은 추가하지 않았습니다.");
        };
    }

    private String toTime(String time) {
        if (time == null) {
            return null;
        }
        try {
            return LocalTime.parse(time.strip(), TIME_FORMAT).format(TIME_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String cut(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        String stripped = value.strip();
        return stripped.length() <= maxLength ? stripped : stripped.substring(0, maxLength);
    }

    private ResponseStatusException invalid(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    // prompts/task-draft-schema.json과 필드가 같아야 한다.
    private record AiResult(List<AiTask> tasks, List<AiExcluded> excluded) {
    }

    private record AiTask(String taskName, String taskType, String taskTime, String taskStatus,
                          String taskContent, String sourceText) {
    }

    private record AiExcluded(String reason, String sourceText) {
    }
}
