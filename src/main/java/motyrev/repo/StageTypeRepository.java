package motyrev.repo;

import motyrev.domain.StageTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StageTypeRepository extends JpaRepository<StageTypeEntity, Integer> {
    StageTypeEntity findByStageTypeName(String stageTypeName);
}