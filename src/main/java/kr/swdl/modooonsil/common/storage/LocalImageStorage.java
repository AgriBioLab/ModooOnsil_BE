package kr.swdl.modooonsil.common.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 사진을 서버 디스크의 업로드 폴더(storage.upload-dir, 기본값 uploads)에 저장한다.
 * Docker에서는 UPLOAD_DIR=/app/uploads로 바꾸고 그 폴더를 볼륨으로 연결해야 컨테이너를 다시 만들어도 사진이 남는다.
 */
@Component
public class LocalImageStorage implements ImageStorage {
    /** HEIC는 크롬·안드로이드에서 화면에 띄울 수 없어서 받지 않는다(아이폰은 사진을 고를 때 보통 JPEG로 바꿔 올린다). */
    private static final Set<String> EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    /** 폴더 이름은 영문 소문자·숫자·하이픈과 /만 허용한다. 예: diary/1 */
    private static final Pattern DIRECTORY = Pattern.compile("[a-z0-9-]+(/[a-z0-9-]+)*");

    private final Path root;

    public LocalImageStorage(@Value("${storage.upload-dir:uploads}") String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public String save(String directory, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("빈 파일은 저장할 수 없습니다.");
        }
        if (directory == null || !DIRECTORY.matcher(directory).matches()) {
            throw new IllegalArgumentException("저장 폴더 이름이 올바르지 않습니다.");
        }
        String extension = extensionOf(file.getOriginalFilename());
        if (!EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("jpg, jpeg, png, webp 파일만 올릴 수 있습니다.");
        }

        // 원래 파일 이름은 겹치거나 이상한 문자가 있을 수 있어서 쓰지 않고, UUID로 새 이름을 만든다.
        String key = directory + "/" + UUID.randomUUID() + "." + extension;
        Path target = resolve(key);
        try (InputStream input = file.getInputStream()) {
            Files.createDirectories(target.getParent());
            Files.copy(input, target);
        } catch (IOException e) {
            throw new UncheckedIOException("사진 파일을 저장하지 못했습니다.", e);
        }
        return key;
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(resolve(key));
        } catch (IOException e) {
            throw new UncheckedIOException("사진 파일을 지우지 못했습니다.", e);
        }
    }

    /** 키를 실제 파일 경로로 바꾼다. "../" 같은 키로 업로드 폴더 밖의 파일을 건드리지 못하게 막는다. */
    private Path resolve(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("파일 키가 비어 있습니다.");
        }
        Path path = root.resolve(key).normalize();
        if (!path.startsWith(root) || path.equals(root)) {
            throw new IllegalArgumentException("업로드 폴더 밖의 파일은 다룰 수 없습니다.");
        }
        return path;
    }

    private String extensionOf(String fileName) {
        if (fileName == null) {
            return "";
        }
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
