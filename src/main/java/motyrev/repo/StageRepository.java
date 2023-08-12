package motyrev.repo;

import motyrev.domain.StageEntity;
import motyrev.domain.StageTypeEntity;
import motyrev.domain.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StageRepository extends JpaRepository<StageEntity, Integer> {
    List<StageEntity> findByTaskIdAndStageTypeId(TaskEntity taskId, StageTypeEntity stageTypeId);
    List<StageEntity> findByTaskId(TaskEntity taskId);
}