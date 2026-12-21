package kr.swdl.modooonsil.cultivation.template.repository;

import kr.swdl.modooonsil.cultivation.template.domain.vo.TaskTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class CultivationTaskTemplateRepositoryTest {
    private static final long MEMBER_ID = 940001L;
    private static final long OTHER_MEMBER_ID = 940002L;
    private static final long EMPTY_MEMBER_ID = 940003L;
    private static final long TEMPLATE_ID = 940001L;

    @Autowired
    private CultivationTaskTemplateRepository templateRepository;

    // ───────────────────────── findAll (목록·검색) ─────────────────────────

    @Test
    void 내_템플릿_목록을_최근_수정순으로_조회한다() {
        // COALESCE(updated_at, created_at) DESC: 12-10 → 12-03 → 12-01
        List<TaskTemplate> templates = templateRepository.findAllByMemberIdAndSearchText(MEMBER_ID, null);

        assertThat(templates).extracting(TaskTemplate::getTemplateId)
                .containsExactly(940002L, 940003L, 940001L);
        assertThat(templates).extracting(TaskTemplate::getMemberId).containsOnly(MEMBER_ID);
        assertThat(templates).extracting(TaskTemplate::getCreatedAt).doesNotContainNull();
        assertNotNull(templates.get(0).getUpdatedAt());
    }

    @Test
    void 키워드가_빈_문자열이면_전체를_조회한다() {
        assertThat(findTemplateIds(MEMBER_ID, ""))
                .containsExactly(940002L, 940003L, 940001L);
    }

    @Test
    void 템플릿이_없는_회원은_빈_목록이다() {
        assertThat(findTemplateIds(EMPTY_MEMBER_ID, "")).isEmpty();
    }

    @Test
    void 템플릿_이름으로_검색한다() {
        assertThat(findTemplateIds(MEMBER_ID, "주간")).containsExactly(940002L);
    }

    @Test
    void 작업명으로_검색한다() {
        assertThat(findTemplateIds(MEMBER_ID, "양액")).containsExactly(940001L);
    }

    @Test
    void 작업유형으로_검색한다() {
        assertThat(findTemplateIds(MEMBER_ID, "환경 조절")).containsExactly(940003L);
    }

    @Test
    void 작업내용으로_검색한다() {
        assertThat(findTemplateIds(MEMBER_ID, "트랩")).containsExactly(940002L);
    }

    @Test
    void 검색은_내_템플릿만_대상으로_한다() {
        // 회원 940002의 940004 '오전 관수'는 나오지 않아야 한다.
        assertThat(findTemplateIds(MEMBER_ID, "관수")).containsExactly(940001L);
    }

    // ───────────────────────── findById (상세) ─────────────────────────

    @Test
    void 내_템플릿을_ID로_조회한다() {
        TaskTemplate curTemplates = templateRepository.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID);

        assertNotNull(curTemplates);
        assertEquals(MEMBER_ID, curTemplates.getMemberId());
        assertNotNull(curTemplates.getCreatedAt());
        assertEquals("오전 관수", curTemplates.getTemplateName());
        assertEquals("양액 관수", curTemplates.getTaskName());
        assertEquals("관수", curTemplates.getTaskType());
        assertEquals("점적 관수 20분", curTemplates.getTaskContent());
    }

    @Test
    void 다른_회원의_템플릿은_조회되지_않는다() {
        assertThat(templateRepository.findByMemberIdAndTemplateId(OTHER_MEMBER_ID, TEMPLATE_ID)).isNull();
    }

    @Test
    void 없는_템플릿은_null이다() {
        assertThat(templateRepository.findByMemberIdAndTemplateId(MEMBER_ID, 999999L)).isNull();
    }

    // ───────────────────────── existsByName (이름 중복) ─────────────────────────

    @Test
    void 같은_회원에게_같은_이름이_있으면_true() {
        assertThat(existsName(MEMBER_ID, "오전 관수", null)).isTrue();
    }

    @Test
    void 수정_중인_자기_자신은_중복에서_제외한다() {
        assertThat(existsName(MEMBER_ID, "오전 관수", TEMPLATE_ID)).isFalse();
    }

    @Test
    void 수정할_이름을_내_다른_템플릿이_쓰고_있으면_true() {
        assertThat(existsName(MEMBER_ID, "주간 방제", TEMPLATE_ID)).isTrue();
    }

    @Test
    void 다른_회원의_이름과_같아도_중복이_아니다() {
        assertThat(existsName(EMPTY_MEMBER_ID, "오전 관수", null)).isFalse();
    }

    // ───────────────────────── addTemplate (등록) ─────────────────────────

    @Test
    void 템플릿을_등록하면_ID가_채워진다() {
        TaskTemplate newTemplate = TaskTemplate.builder()
                .memberId(MEMBER_ID)
                .templateName("오후 관수")
                .taskName("양액 관수")
                .taskType("관수")
                .taskContent("점적 10분")
                .build();

        templateRepository.addTaskTemplate(newTemplate);

        assertThat(newTemplate.getTemplateId()).isNotNull();

        TaskTemplate curTemplates = templateRepository.findByMemberIdAndTemplateId(MEMBER_ID, newTemplate.getTemplateId());

        assertNotNull(curTemplates);
        assertEquals(newTemplate.getTemplateId(), curTemplates.getTemplateId());
        assertEquals(MEMBER_ID, curTemplates.getMemberId());
        assertEquals(newTemplate.getTemplateName(), curTemplates.getTemplateName());
        assertEquals(newTemplate.getTaskName(), curTemplates.getTaskName());
        assertEquals(newTemplate.getTaskType(), curTemplates.getTaskType());
        assertEquals(newTemplate.getTaskContent(), curTemplates.getTaskContent());
        assertNotNull(curTemplates.getCreatedAt());
        assertNull(curTemplates.getUpdatedAt());
    }

    @Test
    void 작업명_작업유형_작업내용이_없어도_등록된다() {
        TaskTemplate newTemplate = TaskTemplate.builder()
                .memberId(MEMBER_ID)
                .templateName("이름만 있는 템플릿")
                .build();

        templateRepository.addTaskTemplate(newTemplate);

        TaskTemplate saved = templateRepository.findByMemberIdAndTemplateId(MEMBER_ID, newTemplate.getTemplateId());

        assertNotNull(saved);
        assertEquals("이름만 있는 템플릿", saved.getTemplateName());
        assertNull(saved.getTaskName());
        assertNull(saved.getTaskType());
        assertNull(saved.getTaskContent());
    }

    // ───────────────────────── updateTemplate (수정) ─────────────────────────

    @Test
    void 내_템플릿을_수정한다() {
        assertEquals(1, templateRepository.updateTaskTemplate(changedTemplate(MEMBER_ID)));

        TaskTemplate updated = templateRepository.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID);

        assertNotNull(updated);
        assertEquals("저녁 환기", updated.getTemplateName());
        assertEquals("측창 닫기", updated.getTaskName());
        assertEquals("환경 조절", updated.getTaskType());
        assertNull(updated.getTaskContent());
        assertNotNull(updated.getUpdatedAt());

        // updated_at이 갱신되어 목록 맨 앞으로 오고, 다른 템플릿은 그대로다.
        assertThat(findTemplateIds(MEMBER_ID, "")).containsExactly(940001L, 940002L, 940003L);
        assertEquals("주간 방제",
                templateRepository.findByMemberIdAndTemplateId(MEMBER_ID, 940002L).getTemplateName());
    }

    @Test
    void 다른_회원의_템플릿은_수정되지_않는다() {
        assertEquals(0, templateRepository.updateTaskTemplate(changedTemplate(OTHER_MEMBER_ID)));

        TaskTemplate unchanged = templateRepository.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID);

        assertNotNull(unchanged);
        assertEquals("오전 관수", unchanged.getTemplateName());
        assertEquals("양액 관수", unchanged.getTaskName());
        assertEquals("관수", unchanged.getTaskType());
        assertEquals("점적 관수 20분", unchanged.getTaskContent());
        assertNull(unchanged.getUpdatedAt());
    }

    // ───────────────────────── deleteTemplate (하드 삭제) ─────────────────────────

    @Test
    void 내_템플릿을_삭제한다() {
        assertEquals(1, templateRepository.deleteTaskTemplate(MEMBER_ID, TEMPLATE_ID));

        assertThat(templateRepository.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID)).isNull();
        assertThat(findTemplateIds(MEMBER_ID, "")).containsExactly(940002L, 940003L);
    }

    @Test
    void 다른_회원의_템플릿은_삭제되지_않는다() {
        assertEquals(0, templateRepository.deleteTaskTemplate(OTHER_MEMBER_ID, TEMPLATE_ID));
        assertEquals(0, templateRepository.deleteTaskTemplate(MEMBER_ID, 999999L));

        assertThat(templateRepository.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID)).isNotNull();
    }

    private List<Long> findTemplateIds(long memberId, String searchText) {
        return templateRepository.findAllByMemberIdAndSearchText(memberId, searchText).stream()
                .map(TaskTemplate::getTemplateId)
                .toList();
    }

    private boolean existsName(long memberId, String templateName, Long excludedTemplateId) {
        return templateRepository.existTemplateName(TaskTemplate.builder()
                .memberId(memberId)
                .templateName(templateName)
                .templateId(excludedTemplateId)
                .build());
    }

    private TaskTemplate changedTemplate(long memberId) {
        return TaskTemplate.builder()
                .templateId(TEMPLATE_ID)
                .memberId(memberId)
                .templateName("저녁 환기")
                .taskName("측창 닫기")
                .taskType("환경 조절")
                .taskContent(null)
                .build();
    }
}
