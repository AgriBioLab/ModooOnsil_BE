package kr.swdl.modooonsil.cultivation.diary.task.service;

import kr.swdl.modooonsil.cultivation.diary.dto.TaskDraftRequest;
import kr.swdl.modooonsil.cultivation.diary.dto.TaskDraftResponse;
import kr.swdl.modooonsil.cultivation.diary.dto.TaskDraftWarning;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CultivationDiaryTaskDraftServiceTest {
    private static final LocalDate TODAY = LocalDate.now();

    @Test
    void AI_결과를_작업과_경고로_바꾼다() {
        TaskDraftResponse response = createDraft("""
                {"tasks":[{"taskName":"진딧물 방제","taskType":"방제","taskTime":"15:00","taskStatus":"완료",
                "taskContent":"진딧물이 보여 약을 침","sourceText":"진딧물 보여서 오후 3시에 약 쳤고"}],
                "excluded":[{"reason":"FUTURE_TASK","sourceText":"모레 한 번 더 칠 예정"}]}
                """);

        assertThat(response.getTasks()).singleElement().satisfies(task -> {
            assertThat(task.getTaskName()).isEqualTo("진딧물 방제");
            assertThat(task.getTaskType()).isEqualTo("방제");
            assertThat(task.getTaskTime()).isEqualTo("15:00");
            assertThat(task.getTaskStatus()).isEqualTo("완료");
            assertThat(task.getSourceText()).isEqualTo("진딧물 보여서 오후 3시에 약 쳤고");
        });
        assertThat(response.getWarnings()).extracting(TaskDraftWarning::getCode).containsExactly("FUTURE_TASK");
    }

    @Test
    void 시간과_상태가_없으면_null로_두고_경고한다() {
        TaskDraftResponse response = createDraft("""
                {"tasks":[{"taskName":"잎 따기","taskType":"생육 관리","taskTime":null,"taskStatus":null,
                "taskContent":"","sourceText":"잎 따기"}],"excluded":[]}
                """);

        assertThat(response.getTasks()).singleElement().satisfies(task -> {
            assertThat(task.getTaskTime()).isNull();
            assertThat(task.getTaskStatus()).isNull();
        });
        assertThat(response.getWarnings()).extracting(TaskDraftWarning::getCode)
                .containsExactly("TIME_MISSING", "STATUS_MISSING");
    }

    @Test
    void 저장할_수_없는_값은_고친다() {
        TaskDraftResponse response = createDraft("""
                {"tasks":[{"taskName":"%s","taskType":"없는 유형","taskTime":"25:00","taskStatus":"진행",
                "taskContent":"%s","sourceText":"원문"},{"taskName":" ","taskType":"관수"}],"excluded":[]}
                """.formatted("가".repeat(101), "나".repeat(301)));

        assertThat(response.getTasks()).singleElement().satisfies(task -> {
            assertThat(task.getTaskName()).hasSize(100);
            assertThat(task.getTaskType()).isEqualTo("기타");
            assertThat(task.getTaskTime()).isNull();
            assertThat(task.getTaskStatus()).isNull();
            assertThat(task.getTaskContent()).hasSize(300);
        });
    }

    @Test
    void 작업이_없으면_빈_목록과_경고를_돌려준다() {
        TaskDraftResponse response = createDraft("""
                {"tasks":[],"excluded":[{"reason":"NOT_A_TASK","sourceText":"오늘 날씨 흐림"}]}
                """);

        assertThat(response.getTasks()).isEmpty();
        assertThat(response.getWarnings()).extracting(TaskDraftWarning::getSourceText).containsExactly("오늘 날씨 흐림");
    }

    @Test
    void AI에_작업일과_글을_함께_보낸다() {
        AtomicReference<String> sent = new AtomicReference<>();
        new CultivationDiaryTaskDraftService(text -> {
            sent.set(text);
            return "{\"tasks\":[],\"excluded\":[]}";
        }).createDraft(new TaskDraftRequest(TODAY, " 어제 관수함 "));

        assertThat(sent.get()).isEqualTo("실제 작업일: " + TODAY + "\n어제 관수함");
    }

    @Test
    void 글이나_작업일이_잘못되면_AI를_부르지_않고_400() {
        CultivationDiaryTaskDraftService service = new CultivationDiaryTaskDraftService(text -> {
            throw new AssertionError("AI를 부르면 안 된다.");
        });

        assertStatus(() -> service.createDraft(new TaskDraftRequest(TODAY, " ")), HttpStatus.BAD_REQUEST);
        assertStatus(() -> service.createDraft(new TaskDraftRequest(TODAY, "가".repeat(501))), HttpStatus.BAD_REQUEST);
        assertStatus(() -> service.createDraft(new TaskDraftRequest(null, "관수함")), HttpStatus.BAD_REQUEST);
        assertStatus(() -> service.createDraft(new TaskDraftRequest(TODAY.plusDays(1), "관수함")), HttpStatus.BAD_REQUEST);
    }

    @Test
    void AI_결과가_JSON이_아니면_502() {
        assertStatus(() -> createDraft("작업을 정리했습니다."), HttpStatus.BAD_GATEWAY);
        assertStatus(() -> createDraft("{}"), HttpStatus.BAD_GATEWAY);
    }

    private TaskDraftResponse createDraft(String aiResult) {
        return new CultivationDiaryTaskDraftService(text -> aiResult)
                .createDraft(new TaskDraftRequest(TODAY, "진딧물 보여서 오후 3시에 약 쳤고, 모레 한 번 더 칠 예정"));
    }

    private void assertStatus(ThrowingCallable call, HttpStatus status) {
        assertThatThrownBy(call).isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode()).isEqualTo(status));
    }
}
