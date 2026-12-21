package kr.swdl.modooonsil.cultivation.diary.task.service;

import kr.swdl.modooonsil.cultivation.diary.dto.TaskInput;
import kr.swdl.modooonsil.cultivation.diary.task.domain.CultivationDiaryTask;
import kr.swdl.modooonsil.cultivation.diary.task.repository.CultivationDiaryTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CultivationDiaryTaskService {
    private static final Set<String> TYPES = Set.of("관수", "방제", "환경 조절", "생육 관리", "기타");
    private static final Set<String> STATUSES = Set.of("완료", "미완료");
    private final CultivationDiaryTaskRepository repository;
    private final CultivationDiaryTaskImageService imageService;

    public List<CultivationDiaryTask> findAll(Long memberId, Long diaryId) {
        return repository.findAllByDiaryId(memberId, diaryId);
    }

    /**
     * 작업 목록을 저장하고, 요청한 작업 순서대로 작업 ID 목록을 돌려준다.
     * 새 작업(taskId가 null)도 저장 후 생성된 ID가 들어가므로, FE는 이 ID로 바로 사진을 올릴 수 있다.
     * 수정(editing=true)일 때 요청에서 빠진 기존 작업은 지우고, 그 작업의 사진도 함께 지운다.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public List<Long> save(Long memberId, Long diaryId, LocalDate workedDate, List<TaskInput> tasks, boolean editing) {
        if (tasks == null) {
            throw invalid("작업 목록을 입력하세요.");
        }
        Set<Long> removedIds = new HashSet<>();
        if (editing) {
            findAll(memberId, diaryId).forEach(task -> removedIds.add(task.getTaskId()));
        }

        List<CultivationDiaryTask> added = new ArrayList<>();
        List<CultivationDiaryTask> updated = new ArrayList<>();
        // 요청 순서를 그대로 기억해 두었다가, 저장이 끝난 뒤 이 순서대로 ID를 돌려준다.
        List<CultivationDiaryTask> saved = new ArrayList<>();
        for (TaskInput input : tasks) {
            CultivationDiaryTask task = validate(input, workedDate);
            saved.add(task);
            if (task.getTaskId() == null) {
                added.add(task);
            } else if (removedIds.remove(task.getTaskId())) {
                updated.add(task);
            } else {
                throw invalid("작업 식별자가 중복되었거나 이 일지에 속하지 않습니다.");
            }
        }

        if (!removedIds.isEmpty()) {
            imageService.deleteByTaskIds(memberId, diaryId, removedIds);
            repository.deleteTasks(memberId, diaryId, List.copyOf(removedIds));
        }
        if (!updated.isEmpty()) repository.updateTasks(memberId, diaryId, updated);
        // 한 건씩 넣어야 DB가 만든 ID가 각 task 객체에 채워진다.
        added.forEach(task -> repository.addTask(diaryId, task));

        return saved.stream().map(CultivationDiaryTask::getTaskId).toList();
    }

    private CultivationDiaryTask validate(TaskInput input, LocalDate workedDate) {
        if (input == null || input.getTaskName() == null || input.getTaskName().isBlank()
                || input.getTaskName().strip().length() > 100 || input.getTaskType() == null
                || !TYPES.contains(input.getTaskType()) || input.getTaskStatus() == null
                || !STATUSES.contains(input.getTaskStatus()) || input.getTaskTime() == null) {
            throw invalid("모든 작업의 작업명·유형·시간·상태를 확인하세요.");
        }
        if (!input.getTaskTime().toLocalDate().equals(workedDate)) {
            throw invalid("작업시간이 실제 작업일과 일치하지 않습니다.");
        }
        return CultivationDiaryTask.builder()
                .taskId(input.getTaskId()).taskName(input.getTaskName().strip()).taskType(input.getTaskType())
                .taskTime(input.getTaskTime()).taskStatus(input.getTaskStatus()).taskContent(input.getTaskContent())
                .build();
    }

    private ResponseStatusException invalid(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
