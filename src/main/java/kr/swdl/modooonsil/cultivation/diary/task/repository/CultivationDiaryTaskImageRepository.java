package kr.swdl.modooonsil.cultivation.diary.task.repository;

import kr.swdl.modooonsil.cultivation.diary.task.domain.CultivationDiaryTaskImage;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 작업 사진 쿼리 모음. SQL은 mappers/cultivation/cultivationDiaryTaskImage.xml에 있다.
 * 모든 조회·삭제는 회원 ID로 일지 주인을 확인하므로, 남의 일지 사진은 조회되지도 지워지지도 않는다.
 * 일지당 10장 제한 같은 규칙은 여기서 막지 않고 Service에서 검사한다.
 */
@Mapper
public interface CultivationDiaryTaskImageRepository {

    /** 일지에 붙은 사진 전체. 작업 시간 → 작업 ID → 사진 ID(올린 순서) 순으로 정렬한다. */
    List<CultivationDiaryTaskImage> findAllByDiaryId(Long memberId, Long diaryId);

    /** 사진 한 장. 없거나 남의 사진이면 null. 삭제 전에 파일 키를 알아낼 때 쓴다. */
    CultivationDiaryTaskImage findById(Long memberId, Long diaryId, Long taskImageId);

    /**
     * 10장 검사 전에 일지 행을 잠근다(SELECT ... FOR UPDATE).
     * 같은 일지에 동시에 사진을 올려도 한 요청씩 차례로 세게 되어 10장을 넘지 않는다.
     * 반드시 @Transactional 안에서 호출해야 한다. 없거나 남의 일지면 null.
     */
    Long lockDiary(Long memberId, Long diaryId);

    /** 일지에 붙은 사진 수(삭제된 작업의 사진은 세지 않는다). */
    int countByDiaryId(Long diaryId);

    /** 작업이 이 회원의 이 일지에 속해 있는지 확인한다. */
    boolean existsTask(Long memberId, Long diaryId, Long taskId);

    /** 한 작업에 사진 여러 장을 등록한다. */
    void addImages(Long taskId, List<CultivationDiaryTaskImage> images);

    /** 사진 한 장을 지운다. 지운 행 수(0 또는 1)를 돌려준다. */
    int deleteImage(Long memberId, Long diaryId, Long taskImageId);

    /** 작업을 지울 때 그 작업들의 사진을 함께 지운다. 지운 행 수를 돌려준다. */
    int deleteImagesByTaskIds(Long memberId, Long diaryId, List<Long> taskIds);

    /** 일지를 지울 때 일지의 사진을 모두 지운다. 지운 행 수를 돌려준다. */
    int deleteImagesByDiaryId(Long memberId, Long diaryId);
}
