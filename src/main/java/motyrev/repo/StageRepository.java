package motyrev.repo;

import motyrev.domain.StageEntity;
import motyrev.domain.StageTypeEntity;
import motyrev.domain.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StageRepository extends JpaRepository<StageEntity, Integer> {
    Optional<StageEntity> findByTaskIdAndStageTypeId(TaskEntity taskId, StageTypeEntity stageTypeId);
    List<StageEntity> findByTaskId(TaskEntity taskId);
}