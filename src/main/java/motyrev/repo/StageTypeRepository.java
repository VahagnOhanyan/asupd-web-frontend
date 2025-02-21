package motyrev.repo;

import motyrev.domain.StageTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StageTypeRepository extends JpaRepository<StageTypeEntity, Integer> {
    Optional<StageTypeEntity> findByStageTypeName(String stageTypeName);
}