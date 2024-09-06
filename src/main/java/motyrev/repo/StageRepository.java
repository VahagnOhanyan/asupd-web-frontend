package motyrev.repo;

import motyrev.domain.StageEntity;
import motyrev.domain.StageTypeEntity;
import motyrev.domain.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface StageRepository extends JpaRepository<StageEntity, Integer> {
    Optional<StageEntity> findByTaskIdAndStageTypeId(TaskEntity taskId, StageTypeEntity stageTypeId);
    List<StageEntity> findByTaskId(TaskEntity taskId);

    @Transactional
    @Modifying
    @Query("update StageEntity s set s.taskId = ?1 where s.stageId = ?2")
    int updateTaskIdByStageId(TaskEntity taskId, int stageId);


    @Transactional
    @Modifying
    @Query("update StageEntity s set s.stageTypeId = ?1 where s.stageId = ?2")
    int updateStageTypeIdByStageId(StageTypeEntity stageTypeId, int stageId);

    @Transactional
    @Modifying
    @Query("update StageEntity s set s.stageNote = ?1 where s.stageId = ?2")
    int updateStageNoteByStageId(String stageNote, int stageId);
}