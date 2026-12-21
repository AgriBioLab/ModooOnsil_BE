package kr.swdl.modooonsil.common.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * DB가 필요 없어서 Spring 없이 실행한다.
 * {@code @TempDir}가 테스트마다 빈 임시 폴더를 만들고 끝나면 지워 주므로 실제 uploads 폴더는 건드리지 않는다.
 */
class LocalImageStorageTest {
    private static final byte[] IMAGE_BYTES = {1, 2, 3, 4};

    @TempDir
    private Path uploadDir;

    private LocalImageStorage storage;

    @BeforeEach
    void setUp() {
        storage = new LocalImageStorage(uploadDir.toString());
    }

    @Test
    void 사진을_새_이름으로_저장하고_키를_돌려준다() throws IOException {
        String key = storage.save("diary/1", photo("관수 사진.JPG"));

        // 원래 이름 대신 UUID를 쓰고, 확장자는 소문자로 맞춘다.
        assertThat(key).startsWith("diary/1/").endsWith(".jpg").doesNotContain("관수");
        assertArrayEquals(IMAGE_BYTES, Files.readAllBytes(uploadDir.resolve(key)));
    }

    @Test
    void 같은_파일을_두_번_올려도_키가_겹치지_않는다() {
        String first = storage.save("diary/1", photo("a.png"));
        String second = storage.save("diary/1", photo("a.png"));

        assertNotEquals(first, second);
    }

    @Test
    void 빈_파일은_저장하지_않는다() {
        MockMultipartFile empty = new MockMultipartFile("files", "a.jpg", "image/jpeg", new byte[0]);

        assertThrows(IllegalArgumentException.class, () -> storage.save("diary/1", empty));
    }

    @Test
    void 허용하지_않는_확장자는_저장하지_않는다() {
        assertThrows(IllegalArgumentException.class, () -> storage.save("diary/1", photo("script.html")));
        assertThrows(IllegalArgumentException.class, () -> storage.save("diary/1", photo("확장자없음")));
        // HEIC는 크롬·안드로이드에서 볼 수 없어서 받지 않는다.
        assertThrows(IllegalArgumentException.class, () -> storage.save("diary/1", photo("아이폰.heic")));
    }

    @Test
    void 업로드_폴더_밖으로_나가는_폴더_이름은_막는다() {
        assertThrows(IllegalArgumentException.class, () -> storage.save("../outside", photo("a.jpg")));
        assertThrows(IllegalArgumentException.class, () -> storage.save("/etc", photo("a.jpg")));
    }

    @Test
    void 저장한_사진을_지운다() {
        String key = storage.save("diary/1", photo("a.jpg"));

        storage.delete(key);

        assertFalse(Files.exists(uploadDir.resolve(key)));
    }

    @Test
    void 이미_없는_파일을_지워도_오류가_나지_않는다() {
        assertDoesNotThrow(() -> storage.delete("diary/1/none.jpg"));
    }

    @Test
    void 업로드_폴더_밖의_파일은_지우지_않는다() {
        assertThrows(IllegalArgumentException.class, () -> storage.delete("../secret.txt"));
    }

    private MockMultipartFile photo(String fileName) {
        return new MockMultipartFile("files", fileName, "image/jpeg", IMAGE_BYTES);
    }
}
