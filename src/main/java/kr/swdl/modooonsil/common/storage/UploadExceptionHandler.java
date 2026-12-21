package kr.swdl.modooonsil.common.storage;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * 업로드 용량(application.yml의 spring.servlet.multipart)을 넘으면 컨트롤러에 닿기 전에 예외가 난다.
 * 그래서 컨트롤러 안의 @ExceptionHandler가 아니라 전역 핸들러에서 413 응답으로 바꾼다.
 */
@RestControllerAdvice
public class UploadExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ProblemDetail> handleMaxUploadSize() {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONTENT_TOO_LARGE,
                "사진은 한 장에 10MB, 한 번에 50MB까지 올릴 수 있습니다.");
        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE).body(problem);
    }
}
