package kr.swdl.modooonsil.cultivation.diary.task.service;

import kr.swdl.modooonsil.common.storage.ImageStorage;
import kr.swdl.modooonsil.cultivation.diary.repository.CultivationDiaryRepository;
import kr.swdl.modooonsil.cultivation.diary.task.domain.CultivationDiaryTaskImage;
import kr.swdl.modooonsil.cultivation.diary.task.repository.CultivationDiaryTaskImageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 작업 사진 등록·조회·삭제.
 *
 * 사진은 "DB 행"과 "디스크 파일" 두 군데에 저장된다. DB는 트랜잭션으로 되돌릴 수 있지만 파일은 되돌릴 수 없어서
 * 둘이 어긋나지 않게 아래 순서를 지킨다.
 * - 등록: 파일을 먼저 저장하고 DB에 넣는다. 중간에 실패해 DB가 롤백되면 저장했던 파일을 지운다.
 * - 삭제: DB에서 먼저 지우고, 커밋이 끝난 뒤에 파일을 지운다. 커밋 전에 지웠다가 롤백되면 DB에는 있는데 파일만 사라진다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CultivationDiaryTaskImageService {
    /** 일지 하나에 붙일 수 있는 사진 수(모든 작업 합산). MOD-38 UI 명세 기준 */
    public static final int MAX_IMAGES_PER_DIARY = 10;

    private final CultivationDiaryTaskImageRepository repository;
    private final CultivationDiaryRepository diaryRepository;
    private final ImageStorage storage;

    /** 일지의 사진 전체. 일지가 없거나 남의 일지면 404 */
    public List<CultivationDiaryTaskImage> findAll(Long memberId, Long diaryId) {
        if (diaryRepository.findByMemberIdAndDiaryId(memberId, diaryId) == null) {
            throw notFound("재배일지를 찾을 수 없습니다.");
        }
        return repository.findAllByDiaryId(memberId, diaryId);
    }

    /**
     * 작업에 사진을 올리고, 그 작업의 사진 전체를 돌려준다.
     * 400: 사진이 없거나 형식이 맞지 않음 / 404: 일지·작업이 없거나 남의 것 / 409: 일지 합계 10장 초과
     */
    @Transactional
    public List<CultivationDiaryTaskImage> upload(Long memberId, Long diaryId, Long taskId, List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw badRequest("올릴 사진을 선택하세요.");
        }
        // 일지 행을 잠가서, 같은 일지에 동시에 올리는 요청이 있어도 한 번에 하나씩 장수를 센다.
        if (repository.lockDiary(memberId, diaryId) == null) {
            throw notFound("재배일지를 찾을 수 없습니다.");
        }
        if (!repository.existsTask(memberId, diaryId, taskId)) {
            throw notFound("작업을 찾을 수 없습니다.");
        }
        int current = repository.countByDiaryId(diaryId);
        if (current + files.size() > MAX_IMAGES_PER_DIARY) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "사진은 일지당 %d장까지 올릴 수 있습니다. (현재 %d장)".formatted(MAX_IMAGES_PER_DIARY, current));
        }

        List<String> savedKeys = new ArrayList<>();
        // 이 메서드가 끝난 뒤 DB 커밋이 실패(롤백)해도 파일이 남지 않도록 미리 정리 작업을 걸어 둔다.
        deleteFilesIfRolledBack(savedKeys);

        List<CultivationDiaryTaskImage> images = new ArrayList<>();
        for (MultipartFile file : files) {
            String key;
            try {
                key = storage.save("diary/" + diaryId, file);
            } catch (IllegalArgumentException e) {
                // 앞에서 이미 저장한 파일은 바로 지우고 400으로 알려 준다.
                deleteFiles(savedKeys);
                savedKeys.clear();
                throw badRequest(e.getMessage());
            }
            savedKeys.add(key);
            images.add(CultivationDiaryTaskImage.builder()
                    .taskId(taskId)
                    .imageUrl(key)
                    .imageName(file.getOriginalFilename())
                    .imageType(file.getContentType())
                    .imageSize(file.getSize())
                    .build());
        }
        repository.addImages(taskId, images);

        return repository.findAllByDiaryId(memberId, diaryId).stream()
                .filter(image -> image.getTaskId().equals(taskId))
                .toList();
    }

    /** 사진 한 장을 지운다. 없거나 남의 사진이면 404 */
    @Transactional
    public void delete(Long memberId, Long diaryId, Long taskImageId) {
        CultivationDiaryTaskImage image = repository.findById(memberId, diaryId, taskImageId);
        if (image == null) {
            throw notFound("사진을 찾을 수 없습니다.");
        }
        repository.deleteImage(memberId, diaryId, taskImageId);
        deleteFilesAfterCommit(List.of(image.getImageUrl()));
    }

    /**
     * 작업을 지울 때 그 작업들의 사진도 지운다. 작업 수정(CultivationDiaryTaskService.save) 안에서만 부른다.
     * MANDATORY: 이미 시작된 트랜잭션 안에서만 실행되고, 없으면 오류를 낸다.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void deleteByTaskIds(Long memberId, Long diaryId, Collection<Long> taskIds) {
        if (taskIds.isEmpty()) {
            return;
        }
        List<String> keys = repository.findAllByDiaryId(memberId, diaryId).stream()
                .filter(image -> taskIds.contains(image.getTaskId()))
                .map(CultivationDiaryTaskImage::getImageUrl)
                .toList();
        repository.deleteImagesByTaskIds(memberId, diaryId, List.copyOf(taskIds));
        deleteFilesAfterCommit(keys);
    }

    /** 일지를 지울 때 그 일지의 사진을 모두 지운다. 일지 삭제(CultivationDiaryService.delete) 안에서만 부른다. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void deleteByDiaryId(Long memberId, Long diaryId) {
        List<String> keys = repository.findAllByDiaryId(memberId, diaryId).stream()
                .map(CultivationDiaryTaskImage::getImageUrl)
                .toList();
        repository.deleteImagesByDiaryId(memberId, diaryId);
        deleteFilesAfterCommit(keys);
    }

    /** 트랜잭션이 커밋된 뒤에 파일을 지운다. */
    private void deleteFilesAfterCommit(List<String> keys) {
        if (keys.isEmpty()) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                deleteFiles(keys);
            }
        });
    }

    /** 트랜잭션이 롤백되면 keys의 파일을 지운다. keys는 나중에 채워져도 된다(롤백 시점의 내용을 쓴다). */
    private void deleteFilesIfRolledBack(List<String> keys) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    deleteFiles(keys);
                }
            }
        });
    }

    /** 파일 삭제가 실패해도 요청 전체를 실패시키지 않는다. DB는 이미 정리됐으니 남은 파일은 로그로 남긴다. */
    private void deleteFiles(List<String> keys) {
        for (String key : keys) {
            try {
                storage.delete(key);
            } catch (RuntimeException e) {
                log.warn("사진 파일을 지우지 못했습니다. key={}", key, e);
            }
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
