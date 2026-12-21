package kr.swdl.modooonsil.cultivation.diary.task.service;

import kr.swdl.modooonsil.cultivation.diary.dto.TaskInput;
import kr.swdl.modooonsil.cultivation.diary.service.CultivationDiaryService;
import kr.swdl.modooonsil.cultivation.diary.task.domain.CultivationDiaryTaskImage;
import kr.swdl.modooonsil.cultivation.diary.task.repository.CultivationDiaryTaskImageRepository;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * fixtures.sql 기준 데이터
 * - 회원 940001의 일지 940001: 작업 940001~940006, 사진 9장 → 1장만 더 올릴 수 있다.
 * - 회원 940001의 일지 940003: 작업 940011, 사진 0장
 * - 작업 940007은 일지 940002의 작업이다. 회원 940002는 일지 940001의 주인이 아니다.
 *
 * 사진 파일은 테스트마다 새로 만드는 임시 폴더에 저장한다(실제 uploads 폴더를 건드리지 않음).
 * 테스트가 끝나면 트랜잭션이 롤백되어, 서비스가 걸어 둔 정리 작업이 올린 파일을 지운다.
 */
@SpringBootTest
@Transactional
class CultivationDiaryTaskImageServiceTest {
    private static final long MEMBER_ID = 940001L;
    private static final long OTHER_MEMBER_ID = 940002L;
    private static final long DIARY_ID = 940001L;
    private static final long EMPTY_DIARY_ID = 940003L;
    private static final long EMPTY_DIARY_TASK_ID = 940011L;

    @TempDir
    static Path uploadDir;

    /** 스프링 설정 storage.upload-dir를 위 임시 폴더로 바꾼다. */
    @DynamicPropertySource
    static void uploadDir(DynamicPropertyRegistry registry) {
        registry.add("storage.upload-dir", () -> uploadDir.toString());
    }

    @Autowired
    private CultivationDiaryTaskImageService service;

    @Autowired
    private CultivationDiaryTaskImageRepository images;

    @Autowired
    private CultivationDiaryService diaryService;

    // ───────────────────────── 조회 ─────────────────────────

    @Test
    void 일지의_사진을_조회한다() {
        assertThat(service.findAll(MEMBER_ID, DIARY_ID)).hasSize(9);
        assertThat(service.findAll(MEMBER_ID, EMPTY_DIARY_ID)).isEmpty();
    }

    @Test
    void 남의_일지나_없는_일지의_사진은_404다() {
        assertStatus(() -> service.findAll(OTHER_MEMBER_ID, DIARY_ID), HttpStatus.NOT_FOUND);
        assertStatus(() -> service.findAll(MEMBER_ID, 999999L), HttpStatus.NOT_FOUND);
    }

    // ───────────────────────── 등록 ─────────────────────────

    @Test
    void 작업에_사진을_올리면_파일과_DB에_저장된다() {
        List<CultivationDiaryTaskImage> saved = service.upload(MEMBER_ID, EMPTY_DIARY_ID, EMPTY_DIARY_TASK_ID,
                List.of(photo("개화_1.jpg"), photo("개화_2.png")));

        assertThat(saved).extracting(CultivationDiaryTaskImage::getImageName)
                .containsExactly("개화_1.jpg", "개화_2.png");
        CultivationDiaryTaskImage first = saved.getFirst();
        assertThat(first.getTaskImageId()).isNotNull();
        assertThat(first.getImageType()).isEqualTo("image/jpeg");
        assertThat(first.getImageSize()).isEqualTo(4L);
        // DB에는 파일 키만 저장되고, 실제 파일은 업로드 폴더에 있다.
        assertThat(first.getImageUrl()).startsWith("diary/940003/");
        assertThat(uploadDir.resolve(first.getImageUrl())).exists();
    }

    @Test
    void 일지_합계_10장까지는_올릴_수_있다() {
        // 9장 + 1장 = 10장
        service.upload(MEMBER_ID, DIARY_ID, 940002L, List.of(photo("a.jpg")));

        assertThat(images.countByDiaryId(DIARY_ID)).isEqualTo(10);
    }

    @Test
    void 일지_합계가_10장을_넘으면_409이고_아무것도_저장하지_않는다() throws IOException {
        // 9장 + 2장 = 11장
        assertStatus(() -> service.upload(MEMBER_ID, DIARY_ID, 940002L, List.of(photo("a.jpg"), photo("b.jpg"))),
                HttpStatus.CONFLICT);

        assertThat(images.countByDiaryId(DIARY_ID)).isEqualTo(9);
        assertThat(savedFiles()).isEmpty();
    }

    @Test
    void 사진을_고르지_않으면_400이다() {
        assertStatus(() -> service.upload(MEMBER_ID, EMPTY_DIARY_ID, EMPTY_DIARY_TASK_ID, List.of()),
                HttpStatus.BAD_REQUEST);
        assertStatus(() -> service.upload(MEMBER_ID, EMPTY_DIARY_ID, EMPTY_DIARY_TASK_ID, null),
                HttpStatus.BAD_REQUEST);
    }

    @Test
    void 사진이_아닌_파일이_섞여_있으면_400이고_먼저_저장한_파일도_지운다() throws IOException {
        assertStatus(() -> service.upload(MEMBER_ID, EMPTY_DIARY_ID, EMPTY_DIARY_TASK_ID,
                List.of(photo("정상.jpg"), photo("문서.pdf"))), HttpStatus.BAD_REQUEST);

        assertThat(images.countByDiaryId(EMPTY_DIARY_ID)).isZero();
        assertThat(savedFiles()).isEmpty();
    }

    @Test
    void 남의_일지나_다른_일지의_작업에는_올릴_수_없다() {
        assertStatus(() -> service.upload(OTHER_MEMBER_ID, DIARY_ID, 940001L, List.of(photo("a.jpg"))),
                HttpStatus.NOT_FOUND);
        // 940007은 일지 940002의 작업이다.
        assertStatus(() -> service.upload(MEMBER_ID, DIARY_ID, 940007L, List.of(photo("a.jpg"))),
                HttpStatus.NOT_FOUND);
    }

    // ───────────────────────── 삭제 ─────────────────────────

    @Test
    void 사진_한_장을_지운다() {
        service.delete(MEMBER_ID, DIARY_ID, 940001L);

        assertThat(images.findById(MEMBER_ID, DIARY_ID, 940001L)).isNull();
        assertThat(images.countByDiaryId(DIARY_ID)).isEqualTo(8);
    }

    @Test
    void 지운_뒤에는_다시_올릴_수_있다() {
        service.upload(MEMBER_ID, DIARY_ID, 940002L, List.of(photo("a.jpg")));
        service.delete(MEMBER_ID, DIARY_ID, 940001L);

        service.upload(MEMBER_ID, DIARY_ID, 940002L, List.of(photo("b.jpg")));

        assertThat(images.countByDiaryId(DIARY_ID)).isEqualTo(10);
    }

    @Test
    void 남의_사진이나_없는_사진은_404다() {
        assertStatus(() -> service.delete(OTHER_MEMBER_ID, DIARY_ID, 940001L), HttpStatus.NOT_FOUND);
        assertStatus(() -> service.delete(MEMBER_ID, DIARY_ID, 999999L), HttpStatus.NOT_FOUND);
    }

    // ───────────────────────── 작업·일지 삭제와 함께 지우기 ─────────────────────────

    @Test
    void 작업_수정에서_빠진_작업의_사진도_지운다() {
        // 작업 940001(사진 3장)만 빼고 나머지 작업을 그대로 보낸다.
        diaryService.updateTasks(MEMBER_ID, DIARY_ID, List.of(
                task(940002L, "양액 관수", "관수", 10, 5, "미완료"),
                task(940003L, "병해충 예찰", "방제", 9, 10, "완료"),
                task(940004L, "병해충 예찰", "방제", 10, 15, "미완료"),
                task(940005L, "환기창 조절", "환경 조절", 9, 20, "완료"),
                task(940006L, "환기창 조절", "환경 조절", 10, 25, "미완료")));

        assertThat(images.countByDiaryId(DIARY_ID)).isEqualTo(6);
        assertThat(service.findAll(MEMBER_ID, DIARY_ID))
                .extracting(CultivationDiaryTaskImage::getTaskId)
                .doesNotContain(940001L);
    }

    @Test
    void 일지를_지우면_사진도_지운다() {
        diaryService.delete(MEMBER_ID, DIARY_ID);

        assertThat(images.countByDiaryId(DIARY_ID)).isZero();
    }

    private TaskInput task(Long taskId, String name, String type, int hour, int minute, String status) {
        return new TaskInput(taskId, name, type, LocalDateTime.of(2026, 10, 2, hour, minute), status, null);
    }

    private MultipartFile photo(String fileName) {
        String type = fileName.endsWith(".png") ? "image/png" : "image/jpeg";
        return new MockMultipartFile("files", fileName, type, new byte[]{1, 2, 3, 4});
    }

    /** 업로드 폴더에 남아 있는 파일 목록 */
    private List<Path> savedFiles() throws IOException {
        try (Stream<Path> paths = Files.walk(uploadDir)) {
            return paths.filter(Files::isRegularFile).toList();
        }
    }

    private void assertStatus(ThrowingCallable call, HttpStatus status) {
        assertThatThrownBy(call).isInstanceOfSatisfying(ResponseStatusException.class,
                error -> assertThat(error.getStatusCode()).isEqualTo(status));
    }
}
