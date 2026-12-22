package kr.swdl.modooonsil.common.taskGenerator;

import kr.swdl.modooonsil.cultivation.diary.dto.TaskDraftRequest;
import kr.swdl.modooonsil.cultivation.diary.dto.TaskDraftResponse;
import kr.swdl.modooonsil.cultivation.diary.task.service.CultivationDiaryTaskDraftService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@Disabled("무료 한도를 쓰므로 필요할 때만 직접 실행")
@SpringBootTest
class GeminiRealCallTest {

    @Autowired
    private CultivationDiaryTaskDraftService service;

    @Test
    void Gemini_AI_테스트() {
        TaskDraftResponse response = service.createDraft(new TaskDraftRequest(LocalDate.now(),
                "진딧물 보여서 오후 3시에 약 쳤고, 모레 한 번 더 칠 예정"));

        System.out.println(new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(response));
        assertThat(response.getTasks()).hasSize(1);
        assertThat(response.getTasks().getFirst().getTaskTime()).isEqualTo("15:00");
    }
}
