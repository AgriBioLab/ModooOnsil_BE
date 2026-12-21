package kr.swdl.modooonsil.cultivation.template.service;

import kr.swdl.modooonsil.cultivation.diary.task.domain.CultivationDiaryTask;
import kr.swdl.modooonsil.cultivation.diary.task.repository.CultivationDiaryTaskRepository;
import kr.swdl.modooonsil.cultivation.template.domain.vo.TaskTemplate;
import kr.swdl.modooonsil.cultivation.template.repository.CultivationTaskTemplateRepository;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class CultivationTaskTemplateServiceTest {
    private static final long MEMBER_ID = 940001L;
    private static final long OTHER_MEMBER_ID = 940002L;
    private static final long EMPTY_MEMBER_ID = 940003L;
    private static final long TEMPLATE_ID = 940001L;
    private static final long DIARY_ID = 940001L;

    @Autowired
    private CultivationTaskTemplateService service;

    @Autowired
    private CultivationTaskTemplateRepository templates;

    @Autowired
    private CultivationDiaryTaskRepository diaryTasks;

    // ───────────────────────── 목록·검색 ─────────────────────────

    @Test
    void 검색어가_없으면_내_템플릿_전체를_최근_수정순으로_조회한다() {
        assertThat(findTemplateIds(MEMBER_ID, null)).containsExactly(940002L, 940003L, 940001L);
        assertThat(findTemplateIds(MEMBER_ID, "")).containsExactly(940002L, 940003L, 940001L);
        assertThat(findTemplateIds(MEMBER_ID, "   ")).containsExactly(940002L, 940003L, 940001L);
    }

    @Test
    void 검색어에_맞는_내_템플릿만_조회한다() {
        assertThat(findTemplateIds(MEMBER_ID, "관수")).containsExactly(940001L);
        assertThat(findTemplateIds(MEMBER_ID, "  관수  ")).containsExactly(940001L);
        assertThat(findTemplateIds(MEMBER_ID, "없는 검색어")).isEmpty();
    }

    @Test
    void 템플릿이_없는_회원은_빈_목록이다() {
        assertThat(findTemplateIds(EMPTY_MEMBER_ID, null)).isEmpty();
    }

    // ───────────────────────── 상세 ─────────────────────────

    @Test
    void 내_템플릿을_상세_조회한다() {
        TaskTemplate template = service.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID);

        assertThat(template.getTemplateName()).isEqualTo("오전 관수");
        assertThat(template.getTaskName()).isEqualTo("양액 관수");
        assertThat(template.getTaskType()).isEqualTo("관수");
        assertThat(template.getTaskContent()).isEqualTo("점적 관수 20분");
    }

    @Test
    void 없거나_다른_회원의_템플릿은_조회할_수_없다() {
        assertStatus(HttpStatus.NOT_FOUND, () -> service.findByMemberIdAndTemplateId(MEMBER_ID, 999999L));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.findByMemberIdAndTemplateId(OTHER_MEMBER_ID, TEMPLATE_ID));
    }

    // ───────────────────────── 이름 사용 가능 여부 ─────────────────────────

    @Test
    void 내가_쓰지_않는_이름만_사용할_수_있다() {
        assertThat(service.isTemplateNameAvailable(MEMBER_ID, "오후 관수", null)).isTrue();
        assertThat(service.isTemplateNameAvailable(MEMBER_ID, " 오전 관수 ", null)).isFalse();
        assertThat(service.isTemplateNameAvailable(EMPTY_MEMBER_ID, "오전 관수", null)).isTrue();
    }

    @Test
    void 수정_중인_템플릿의_이름은_사용할_수_있다() {
        assertThat(service.isTemplateNameAvailable(MEMBER_ID, "오전 관수", TEMPLATE_ID)).isTrue();
        assertThat(service.isTemplateNameAvailable(MEMBER_ID, "주간 방제", TEMPLATE_ID)).isFalse();
    }

    @Test
    void 이름이_비었거나_너무_길면_사용_가능_여부를_확인할_수_없다() {
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.isTemplateNameAvailable(MEMBER_ID, " ", null));
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.isTemplateNameAvailable(MEMBER_ID, "가".repeat(101), null));
    }

    // ───────────────────────── 등록 ─────────────────────────

    @Test
    void 템플릿을_등록하면_ID를_반환하고_앞뒤_공백을_지워_저장한다() {
        Long templateId = service.addTaskTemplate(template(null, MEMBER_ID, "  오후 관수  "));

        assertThat(templateId).isNotNull();
        TaskTemplate saved = service.findByMemberIdAndTemplateId(MEMBER_ID, templateId);
        assertThat(saved.getTemplateName()).isEqualTo("오후 관수");
        assertThat(saved.getTaskName()).isEqualTo("측창 닫기");
        assertThat(saved.getTaskType()).isEqualTo("환경 조절");
        assertThat(saved.getTaskContent()).isEqualTo("18시 이후 닫기");
    }

    @Test
    void 내_템플릿과_같은_이름으로_등록할_수_없다() {
        assertStatus(HttpStatus.CONFLICT, () -> service.addTaskTemplate(template(null, MEMBER_ID, "오전 관수")));
        assertStatus(HttpStatus.CONFLICT, () -> service.addTaskTemplate(template(null, MEMBER_ID, " 오전 관수 ")));

        assertThat(findTemplateIds(MEMBER_ID, null)).hasSize(3);
    }

    @Test
    void 등록할_때_보낸_템플릿_ID는_무시한다() {
        // 기존 템플릿의 ID를 함께 보내도 이름 중복 확인을 피할 수 없다.
        assertStatus(HttpStatus.CONFLICT,
                () -> service.addTaskTemplate(template(TEMPLATE_ID, MEMBER_ID, "오전 관수")));

        Long templateId = service.addTaskTemplate(template(TEMPLATE_ID, MEMBER_ID, "오후 관수"));

        assertThat(templateId).isNotEqualTo(TEMPLATE_ID);
        assertThat(service.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID).getTemplateName()).isEqualTo("오전 관수");
    }

    @Test
    void 잘못된_입력으로는_등록할_수_없다() {
        List<TaskTemplate> invalidTemplates = List.of(
                input(null, "작업명", "관수", "내용"),
                input("   ", "작업명", "관수", "내용"),
                input("가".repeat(101), "작업명", "관수", "내용"),
                input("새 템플릿", "가".repeat(101), "관수", "내용"),
                input("새 템플릿", "작업명", "수확", "내용"),
                input("새 템플릿", "작업명", "관수", "가".repeat(301)));

        for (TaskTemplate template : invalidTemplates) {
            assertStatus(HttpStatus.BAD_REQUEST, () -> service.addTaskTemplate(template));
        }
        assertThat(findTemplateIds(MEMBER_ID, null)).hasSize(3);
    }

    @Test
    void 최대_길이까지_등록할_수_있다() {
        Long templateId = service.addTaskTemplate(
                input("가".repeat(100), "나".repeat(100), "생육 관리", "다".repeat(300)));

        TaskTemplate saved = service.findByMemberIdAndTemplateId(MEMBER_ID, templateId);
        assertThat(saved.getTemplateName()).hasSize(100);
        assertThat(saved.getTaskName()).hasSize(100);
        assertThat(saved.getTaskContent()).hasSize(300);
    }

    @Test
    void 이름만_있어도_등록할_수_있다() {
        Long templateId = service.addTaskTemplate(input("이름만", null, null, " "));

        TaskTemplate saved = service.findByMemberIdAndTemplateId(MEMBER_ID, templateId);
        assertThat(saved.getTaskName()).isNull();
        assertThat(saved.getTaskType()).isNull();
        assertThat(saved.getTaskContent()).isNull();
    }

    @Test
    void 다른_회원이_쓰는_이름으로는_등록할_수_있다() {
        service.addTaskTemplate(template(null, EMPTY_MEMBER_ID, "오전 관수"));

        assertThat(findTemplateIds(EMPTY_MEMBER_ID, "오전 관수")).hasSize(1);
    }

    // ───────────────────────── 수정 ─────────────────────────

    @Test
    void 내_템플릿을_수정한다() {
        assertThat(service.updateTaskTemplate(template(TEMPLATE_ID, MEMBER_ID, "저녁 환기"))).isEqualTo(1);

        TaskTemplate updated = service.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID);
        assertThat(updated.getTemplateName()).isEqualTo("저녁 환기");
        assertThat(updated.getTaskName()).isEqualTo("측창 닫기");
        assertThat(updated.getUpdatedAt()).isNotNull();
    }

    @Test
    void 이름을_그대로_두고_다른_값을_수정할_수_있다() {
        assertThat(service.updateTaskTemplate(template(TEMPLATE_ID, MEMBER_ID, "오전 관수"))).isEqualTo(1);

        assertThat(service.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID).getTaskName()).isEqualTo("측창 닫기");
    }

    @Test
    void 내_다른_템플릿의_이름으로_수정할_수_없다() {
        assertStatus(HttpStatus.CONFLICT,
                () -> service.updateTaskTemplate(template(TEMPLATE_ID, MEMBER_ID, "주간 방제")));

        assertThat(service.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID).getTemplateName()).isEqualTo("오전 관수");
    }

    @Test
    void 잘못된_입력으로는_수정할_수_없다() {
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.updateTaskTemplate(template(TEMPLATE_ID, MEMBER_ID, " ")));

        assertThat(service.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID).getTemplateName()).isEqualTo("오전 관수");
    }

    @Test
    void 없거나_다른_회원의_템플릿은_수정할_수_없다() {
        assertStatus(HttpStatus.NOT_FOUND,
                () -> service.updateTaskTemplate(template(999999L, MEMBER_ID, "저녁 환기")));
        assertStatus(HttpStatus.NOT_FOUND,
                () -> service.updateTaskTemplate(template(TEMPLATE_ID, OTHER_MEMBER_ID, "저녁 환기")));

        assertThat(service.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID).getTemplateName()).isEqualTo("오전 관수");
    }

    // ───────────────────────── 삭제 ─────────────────────────

    @Test
    void 내_템플릿을_삭제해도_재배일지_작업은_그대로다() {
        List<Long> before = findDiaryTaskIds();
        assertThat(before).isNotEmpty();

        assertThat(service.deleteTaskTemplate(MEMBER_ID, TEMPLATE_ID)).isEqualTo(1);

        assertThat(findTemplateIds(MEMBER_ID, null)).containsExactly(940002L, 940003L);
        assertThat(findDiaryTaskIds()).isEqualTo(before);
        assertStatus(HttpStatus.NOT_FOUND, () -> service.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID));
    }

    @Test
    void 없거나_다른_회원의_템플릿은_삭제할_수_없다() {
        assertStatus(HttpStatus.NOT_FOUND, () -> service.deleteTaskTemplate(MEMBER_ID, 999999L));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.deleteTaskTemplate(OTHER_MEMBER_ID, TEMPLATE_ID));

        assertThat(findTemplateIds(MEMBER_ID, null)).hasSize(3);
    }

    // ───────────────────────── 실제 호출 환경 ─────────────────────────
    // 테스트의 쓰기 트랜잭션 안에서는 서비스의 readOnly 설정이 무시된다.
    // 컨트롤러가 부를 때처럼 바깥 트랜잭션 없이 호출해 서비스 자신의 트랜잭션 설정을 확인한다.

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void 바깥_트랜잭션_없이_등록할_수_있다() {
        try {
            Long templateId = service.addTaskTemplate(template(null, EMPTY_MEMBER_ID, "트랜잭션 확인"));

            assertThat(findTemplateIds(EMPTY_MEMBER_ID, null)).containsExactly(templateId);
        } finally {
            deleteCommittedTemplates();
        }
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void 바깥_트랜잭션_없이_수정할_수_있다() {
        TaskTemplate template = template(null, EMPTY_MEMBER_ID, "트랜잭션 확인");
        try {
            templates.addTaskTemplate(template);

            assertThat(service.updateTaskTemplate(
                    template(template.getTemplateId(), EMPTY_MEMBER_ID, "수정한 이름"))).isEqualTo(1);
        } finally {
            deleteCommittedTemplates();
        }
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void 바깥_트랜잭션_없이_삭제할_수_있다() {
        TaskTemplate template = template(null, EMPTY_MEMBER_ID, "트랜잭션 확인");
        try {
            templates.addTaskTemplate(template);

            assertThat(service.deleteTaskTemplate(EMPTY_MEMBER_ID, template.getTemplateId())).isEqualTo(1);
        } finally {
            deleteCommittedTemplates();
        }
    }

    /** 롤백되지 않는 테스트가 남긴 데이터를 지운다. 회원 940003은 원래 템플릿이 없다. */
    private void deleteCommittedTemplates() {
        templates.findAllByMemberIdAndSearchText(EMPTY_MEMBER_ID, null)
                .forEach(template -> templates.deleteTaskTemplate(EMPTY_MEMBER_ID, template.getTemplateId()));
    }

    private void assertStatus(HttpStatus expected, ThrowingCallable call) {
        assertThatThrownBy(call).isInstanceOfSatisfying(ResponseStatusException.class,
                error -> assertThat(error.getStatusCode()).isEqualTo(expected));
    }

    private List<Long> findTemplateIds(long memberId, String searchText) {
        return service.findAllByMemberIdAndSearchText(memberId, searchText).stream()
                .map(TaskTemplate::getTemplateId)
                .toList();
    }

    private List<Long> findDiaryTaskIds() {
        return diaryTasks.findAllByDiaryId(MEMBER_ID, DIARY_ID).stream()
                .map(CultivationDiaryTask::getTaskId)
                .toList();
    }

    private TaskTemplate input(String templateName, String taskName, String taskType, String taskContent) {
        return TaskTemplate.builder()
                .memberId(MEMBER_ID)
                .templateName(templateName)
                .taskName(taskName)
                .taskType(taskType)
                .taskContent(taskContent)
                .build();
    }

    private TaskTemplate template(Long templateId, long memberId, String templateName) {
        return TaskTemplate.builder()
                .templateId(templateId)
                .memberId(memberId)
                .templateName(templateName)
                .taskName("측창 닫기")
                .taskType("환경 조절")
                .taskContent("18시 이후 닫기")
                .build();
    }
}
