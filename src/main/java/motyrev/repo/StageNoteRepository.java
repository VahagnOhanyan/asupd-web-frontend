package motyrev.repo;

import motyrev.domain.StageEntity;
import motyrev.domain.StageNoteEntity;
import motyrev.domain.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface StageNoteRepository extends JpaRepository<StageNoteEntity, Integer> {
    List<StageNoteEntity> findByUserId(UserEntity userId);

    List<StageNoteEntity> findByStageId(StageEntity stageId);

    @Transactional
    @Modifying
    @Query("update StageNoteEntity s set s.stageId = ?1 where s.stageNoteText = ?2")
    int updateStageIdByStageNoteText(StageEntity stageId, String stageNoteText);

    @Transactional
    @Modifying
    @Query("update StageNoteEntity s set s.stageNoteText = ?1 where s.stageId = ?2")
    int updateStageNoteTextByStageId(String stageNoteText, StageEntity stageId);

    List<StageNoteEntity> findByUserIdAndStageId(UserEntity userId, StageEntity stageId);
}