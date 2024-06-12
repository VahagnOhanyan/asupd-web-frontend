package motyrev.repo;

import motyrev.domain.StageEntity;
import motyrev.domain.StageNoteEntity;
import motyrev.domain.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StageNoteRepository extends JpaRepository<StageNoteEntity, Integer> {
    List<StageNoteEntity> findByUserId(UserEntity userId);

    List<StageNoteEntity> findByStageId(StageEntity stageId);
}