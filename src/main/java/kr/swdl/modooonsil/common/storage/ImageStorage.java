package kr.swdl.modooonsil.common.storage;

import org.springframework.web.multipart.MultipartFile;

/**
 * 사진 파일을 저장하고 지우는 곳.
 * 지금은 서버 디스크(LocalImageStorage)에 저장한다. 나중에 S3로 옮기면 이 인터페이스의 구현만 바꾸면 되고,
 * Service 코드는 그대로 둘 수 있다.
 */
public interface ImageStorage {

    /**
     * 파일을 directory 아래에 새 이름(UUID)으로 저장하고, 나중에 찾을 때 쓸 키를 돌려준다.
     * 예: save("diary/1", file) → "diary/1/3f2a9c1e-....jpg"
     *
     * @throws IllegalArgumentException 빈 파일, 허용하지 않는 확장자, 잘못된 폴더 이름일 때
     */
    String save(String directory, MultipartFile file);

    /** save가 돌려준 키의 파일을 지운다. 파일이 이미 없으면 아무 일도 하지 않는다. */
    void delete(String key);
}
