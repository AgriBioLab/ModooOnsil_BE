package kr.swdl.modooonsil.cultivation.plan.repository;

import kr.swdl.modooonsil.cultivation.plan.domain.vo.FindAllCultivationPlanVO;
import kr.swdl.modooonsil.cultivation.plan.domain.vo.FindCultivationPlanDetailVO;
import kr.swdl.modooonsil.cultivation.plan.domain.vo.UpdateCultivationPlan;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CultivationPlanRepositoryTest {

    @Autowired
    CultivationPlanRepository cultivationPlanRepository;

    @Test
    void 작기계획_목록_온실명_조회() {
        Long memberId = 940001L;

        FindAllCultivationPlanVO vo = FindAllCultivationPlanVO.builder()
                .memberId(memberId)
                .greenhouseName("온실")
                .build();

        List<FindAllCultivationPlanVO> list = cultivationPlanRepository.findAll(vo);
        assertFalse(list.isEmpty());
        for (FindAllCultivationPlanVO plan : list)
            assertTrue(plan.getGreenhouseName().contains("온실"));
    }

    @Test
    void 작기계획_목록_품목명_조회() {
        Long memberId = 940001L;

        FindAllCultivationPlanVO vo = FindAllCultivationPlanVO.builder()
                .memberId(memberId)
                .cropName("장미")
                .build();

        List<FindAllCultivationPlanVO> list = cultivationPlanRepository.findAll(vo);
        assertFalse(list.isEmpty());
        for (FindAllCultivationPlanVO plan : list)
            assertTrue(plan.getCropName().contains("장미"));
    }

    @Test
    void 작기계획_목록_작기계획상태_조회() {
        Long memberId = 940001L;

        FindAllCultivationPlanVO vo = FindAllCultivationPlanVO.builder()
                .memberId(memberId)
                .planStatus("진행")
                .build();

        List<FindAllCultivationPlanVO> list = cultivationPlanRepository.findAll(vo);
        assertFalse(list.isEmpty());
        for (FindAllCultivationPlanVO plan : list)
            assertTrue(plan.getPlanStatus().contains("진행"));
    }

    @Test
    void 작기계획_목록_계획기간_조회() {
        Long memberId = 940001L;
        LocalDateTime testStartDate = LocalDateTime.of(2026, 10, 1, 0, 0);
        LocalDateTime testEndDate = LocalDateTime.of(2027, 10, 1, 0, 0);

        FindAllCultivationPlanVO vo = FindAllCultivationPlanVO.builder()
                .memberId(memberId)
                .plannedStartDate(testStartDate)
                .plannedEndDate(testEndDate)
                .build();

        List<FindAllCultivationPlanVO> list = cultivationPlanRepository.findAll(vo);
        assertFalse(list.isEmpty());
        for (FindAllCultivationPlanVO plan : list) {
            assertEquals(memberId, plan.getMemberId());
            assertFalse(plan.getPlannedEndDate().isBefore(testStartDate));
            assertFalse(plan.getPlannedStartDate().isAfter(testEndDate));
        }
    }

    @Test
    void 작기계획_목록_실제기간_조회() {
        Long memberId = 940001L;
        LocalDateTime testStartDate = LocalDateTime.of(2026, 10, 1, 0, 0);
        LocalDateTime testEndDate = LocalDateTime.of(2027, 10, 1, 0, 0);

        FindAllCultivationPlanVO vo = FindAllCultivationPlanVO.builder()
                .memberId(memberId)
                .actualStartDate(testStartDate)
                .actualEndDate(testEndDate)
                .build();

        List<FindAllCultivationPlanVO> list = cultivationPlanRepository.findAll(vo);
        for (FindAllCultivationPlanVO plan : list) {
            assertEquals(memberId, plan.getMemberId());
            assertFalse(plan.getActualStartDate().isAfter(testEndDate));
            if (plan.getActualEndDate() != null)
                assertFalse(plan.getActualEndDate().isBefore(testStartDate));
        }
    }

    @Test
    void 작기계획_상세조회() {
        Long memberId = 940001L;
        Long planId = 940001L;

        FindCultivationPlanDetailVO vo = cultivationPlanRepository.findByMemberIdAndPlanId(memberId, planId);
        assertNotNull(vo);
        assertEquals(planId, vo.getPlanId());
        assertEquals("장미 가을 작기 · 환경 및 이슈 시연", vo.getPlanName());
    }

    @Test
    void 작기계획_수정() {
        UpdateCultivationPlan updateCultivationPlan = UpdateCultivationPlan.builder()
                .planId(940003L)
                .memberId(940001L)
                .greenhouseId(940001L)
                .standardId(940001L)
                .planName("테스트 작기계획")
                .plannedStartDate(LocalDateTime.of(2026, 11, 17, 0, 0, 0))
                .plannedEndDate(LocalDateTime.of(2027, 11, 17, 0, 0, 0))
                .build();

        cultivationPlanRepository.updateCultivationPlan(updateCultivationPlan);

        FindCultivationPlanDetailVO getCultivationPlan = cultivationPlanRepository.findByMemberIdAndPlanId(updateCultivationPlan.getMemberId(), updateCultivationPlan.getPlanId());
        assertEquals(updateCultivationPlan.getPlanId(), getCultivationPlan.getPlanId());
        assertEquals(updateCultivationPlan.getPlanName(), getCultivationPlan.getPlanName());
        assertEquals(updateCultivationPlan.getPlannedStartDate(), getCultivationPlan.getPlannedStartDate());
    }

}