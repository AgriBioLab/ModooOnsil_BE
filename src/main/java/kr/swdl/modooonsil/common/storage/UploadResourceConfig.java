package kr.swdl.modooonsil.common.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

/**
 * 업로드 폴더의 파일을 /files/** 주소로 내려준다.
 * 예: uploads/diary/1/abc.jpg → GET /files/diary/1/abc.jpg
 * img 태그는 JWT 헤더를 보낼 수 없어서 SecurityConfig에서 GET /files/**를 로그인 없이 열어 두었다.
 * 대신 파일 이름이 UUID라 주소를 알아맞힐 수 없다.
 */
@Configuration
public class UploadResourceConfig implements WebMvcConfigurer {
    public static final String FILE_URL_PATTERN = "/files/**";

    private final String uploadLocation;

    public UploadResourceConfig(@Value("${storage.upload-dir:uploads}") String uploadDir) {
        // toUri()는 Windows 경로(D:\...)도 file:///D:/.../ 형태로 바꿔 준다. 폴더 주소는 /로 끝나야 한다.
        String uri = Path.of(uploadDir).toAbsolutePath().normalize().toUri().toString();
        this.uploadLocation = uri.endsWith("/") ? uri : uri + "/";
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(FILE_URL_PATTERN).addResourceLocations(uploadLocation);
    }
}
