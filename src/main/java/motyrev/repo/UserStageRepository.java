package motyrev.repo;

import motyrev.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserStageRepository extends JpaRepository<UserStageEntity, Integer> {


    Optional<UserStageEntity> findByUserIdAndUserStageTypeId(UserEntity userId, UserStageTypeEntity userStageTypeId);
}