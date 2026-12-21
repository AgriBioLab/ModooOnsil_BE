package kr.swdl.modooonsil.cultivation.diary.task.repository;

import kr.swdl.modooonsil.cultivation.diary.task.domain.CultivationDiaryTaskImage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * fixtures.sql 기준 데이터
 * - 회원 940001의 일지 940001: 작업 940001~940006, 사진 9장(940001~940009). 940010은 예전에 소프트 삭제된 사진이라 제외된다.
 * - 회원 940001의 일지 940002: 작업 940007에 사진 1장(940011)
 * - 회원 940001의 일지 940003: 사진 없음
 * - 회원 940002는 일지 940001의 주인이 아니다.
 */
@SpringBootTest
@Transactional
class CultivationDiaryTaskImageRepositoryTest {
    private static final long MEMBER_ID = 940001L;
    private static final long OTHER_MEMBER_ID = 940002L;
    private static final long DIARY_ID = 940001L;
    private static final long OTHER_DIARY_ID = 940002L;
    private static final long NO_IMAGE_DIARY_ID = 940003L;

    @Autowired
    private CultivationDiaryTaskImageRepository imageRepository;

    // ───────────────────────── findAllByDiaryId (일지 사진 목록) ─────────────────────────

    @Test
    void 일지의_사진을_작업시간_순으로_조회한다() {
        // 작업 시간: 940001(09:00) → 940003(09:10) → 940005(09:20) → 940006(10:25)
        List<CultivationDiaryTaskImage> images = imageRepository.findAllByDiaryId(MEMBER_ID, DIARY_ID);

        assertThat(images).extracting(CultivationDiaryTaskImage::getTaskImageId)
                .containsExactly(940001L, 940002L, 940003L, 940004L, 940005L,
                        940006L, 940007L, 940008L, 940009L);

        CultivationDiaryTaskImage first = images.get(0);
        assertEquals(940001L, first.getTaskId());
        assertEquals("https://test.example/diary/940001-1.jpg", first.getImageUrl());
        assertEquals("관수_1.jpg", first.getImageName());
        assertEquals("image/jpeg", first.getImageType());
        assertEquals(204800L, first.getImageSize());
        assertNotNull(first.getCreatedAt());
    }

    @Test
    void 남의_일지_사진은_조회되지_않는다() {
        assertThat(imageRepository.findAllByDiaryId(OTHER_MEMBER_ID, DIARY_ID)).isEmpty();
    }

    @Test
    void 사진이_없는_일지는_빈_목록이다() {
        assertThat(imageRepository.findAllByDiaryId(MEMBER_ID, NO_IMAGE_DIARY_ID)).isEmpty();
    }

    // ───────────────────────── findById (사진 한 장) ─────────────────────────

    @Test
    void 내_사진을_ID로_조회한다() {
        CultivationDiaryTaskImage image = imageRepository.findById(MEMBER_ID, DIARY_ID, 940003L);

        assertNotNull(image);
        assertEquals(940001L, image.getTaskId());
        assertEquals("image/png", image.getImageType());
    }

    @Test
    void 남의_사진이나_다른_일지의_사진은_null이다() {
        assertNull(imageRepository.findById(OTHER_MEMBER_ID, DIARY_ID, 940001L));
        // 940011은 일지 940002의 사진이므로 일지 940001로 찾으면 없다.
        assertNull(imageRepository.findById(MEMBER_ID, DIARY_ID, 940011L));
        // 940010은 예전에 소프트 삭제된 사진이다.
        assertNull(imageRepository.findById(MEMBER_ID, DIARY_ID, 940010L));
    }

    // ───────────────────────── lockDiary · countByDiaryId (10장 검사) ─────────────────────────

    @Test
    void 내_일지는_잠그고_ID를_돌려준다() {
        assertEquals(DIARY_ID, imageRepository.lockDiary(MEMBER_ID, DIARY_ID));
    }

    @Test
    void 남의_일지나_없는_일지는_잠그지_못하고_null이다() {
        assertNull(imageRepository.lockDiary(OTHER_MEMBER_ID, DIARY_ID));
        assertNull(imageRepository.lockDiary(MEMBER_ID, 999999L));
    }

    @Test
    void 일지의_사진_수를_센다() {
        assertEquals(9, imageRepository.countByDiaryId(DIARY_ID));
        assertEquals(1, imageRepository.countByDiaryId(OTHER_DIARY_ID));
        assertEquals(0, imageRepository.countByDiaryId(NO_IMAGE_DIARY_ID));
    }

    // ───────────────────────── existsTask (작업 주인 확인) ─────────────────────────

    @Test
    void 내_일지의_작업이면_true다() {
        assertTrue(imageRepository.existsTask(MEMBER_ID, DIARY_ID, 940001L));
    }

    @Test
    void 다른_일지의_작업이거나_남의_작업이면_false다() {
        // 940007은 일지 940002의 작업이다.
        assertFalse(imageRepository.existsTask(MEMBER_ID, DIARY_ID, 940007L));
        assertFalse(imageRepository.existsTask(OTHER_MEMBER_ID, DIARY_ID, 940001L));
    }

    // ───────────────────────── addImages (등록) ─────────────────────────

    @Test
    void 작업에_사진_여러_장을_등록한다() {
        CultivationDiaryTaskImage first = image("diary/940001/a.jpg", "새사진_1.jpg");
        CultivationDiaryTaskImage second = image("diary/940001/b.jpg", "새사진_2.jpg");

        imageRepository.addImages(940002L, List.of(first, second));

        // DB는 10장을 막지 않는다. 10장 제한은 Service에서 검사한다.
        assertEquals(11, imageRepository.countByDiaryId(DIARY_ID));
        assertThat(imageRepository.findAllByDiaryId(MEMBER_ID, DIARY_ID))
                .filteredOn(saved -> saved.getTaskId() == 940002L)
                .extracting(CultivationDiaryTaskImage::getImageName)
                .containsExactly("새사진_1.jpg", "새사진_2.jpg");
    }

    // ───────────────────────── 삭제 (하드 DELETE) ─────────────────────────

    @Test
    void 내_사진_한_장을_지운다() {
        assertEquals(1, imageRepository.deleteImage(MEMBER_ID, DIARY_ID, 940001L));

        assertEquals(8, imageRepository.countByDiaryId(DIARY_ID));
        assertNull(imageRepository.findById(MEMBER_ID, DIARY_ID, 940001L));
    }

    @Test
    void 남의_사진이나_다른_일지의_사진은_지우지_않는다() {
        assertEquals(0, imageRepository.deleteImage(OTHER_MEMBER_ID, DIARY_ID, 940001L));
        assertEquals(0, imageRepository.deleteImage(MEMBER_ID, DIARY_ID, 940011L));

        assertEquals(9, imageRepository.countByDiaryId(DIARY_ID));
        assertEquals(1, imageRepository.countByDiaryId(OTHER_DIARY_ID));
    }

    @Test
    void 작업을_지울_때_그_작업들의_사진을_지운다() {
        // 작업 940001(3장) + 940003(2장)
        assertEquals(5, imageRepository.deleteImagesByTaskIds(MEMBER_ID, DIARY_ID, List.of(940001L, 940003L)));

        assertEquals(4, imageRepository.countByDiaryId(DIARY_ID));
    }

    @Test
    void 남의_작업_사진은_지우지_않는다() {
        assertEquals(0, imageRepository.deleteImagesByTaskIds(OTHER_MEMBER_ID, DIARY_ID, List.of(940001L)));
        // 940007은 일지 940002의 작업이므로 일지 940001 기준으로는 지워지지 않는다.
        assertEquals(0, imageRepository.deleteImagesByTaskIds(MEMBER_ID, DIARY_ID, List.of(940007L)));
    }

    @Test
    void 일지를_지울_때_그_일지의_사진만_모두_지운다() {
        // 예전에 소프트 삭제된 940010도 같이 지워져 10건이다.
        assertEquals(10, imageRepository.deleteImagesByDiaryId(MEMBER_ID, DIARY_ID));

        assertEquals(0, imageRepository.countByDiaryId(DIARY_ID));
        assertEquals(1, imageRepository.countByDiaryId(OTHER_DIARY_ID));
    }

    @Test
    void 남의_일지_사진은_한꺼번에_지우지_않는다() {
        assertEquals(0, imageRepository.deleteImagesByDiaryId(OTHER_MEMBER_ID, DIARY_ID));
        assertEquals(9, imageRepository.countByDiaryId(DIARY_ID));
    }

    private CultivationDiaryTaskImage image(String key, String name) {
        return CultivationDiaryTaskImage.builder()
                .imageUrl(key)
                .imageName(name)
                .imageType("image/jpeg")
                .imageSize(1024L)
                .build();
    }
}
