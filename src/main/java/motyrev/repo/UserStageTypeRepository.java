package motyrev.repo;

import motyrev.domain.UserStageTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserStageTypeRepository extends JpaRepository<UserStageTypeEntity, Integer> {
    UserStageTypeEntity findByUserStageTypeName(String userStageTypeName);
}