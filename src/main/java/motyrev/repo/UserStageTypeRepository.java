package motyrev.repo;

import motyrev.domain.UserStageTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserStageTypeRepository extends JpaRepository<UserStageTypeEntity, Integer> {
    Optional<UserStageTypeEntity> findByUserStageTypeName(String userStageTypeName);
}