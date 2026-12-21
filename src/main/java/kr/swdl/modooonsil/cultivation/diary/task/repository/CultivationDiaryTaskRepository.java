package kr.swdl.modooonsil.cultivation.diary.task.repository;

import kr.swdl.modooonsil.cultivation.diary.task.domain.CultivationDiaryTask;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CultivationDiaryTaskRepository {
    List<CultivationDiaryTask> findAllByDiaryId(Long memberId, Long diaryId);

    void addTasks(Long diaryId, List<CultivationDiaryTask> tasks);

    /**
     * 작업 한 건을 등록하고, DB가 만든 task_id를 task.taskId에 채워 준다.
     * 새 작업에 사진을 바로 붙이려면 ID가 필요해서 addTasks(여러 행 INSERT) 대신 이것을 작업마다 호출한다.
     */
    void addTask(Long diaryId, CultivationDiaryTask task);

    void updateTasks(Long memberId, Long diaryId, List<CultivationDiaryTask> tasks);

    void deleteTasks(Long memberId, Long diaryId, List<Long> taskIds);

}
