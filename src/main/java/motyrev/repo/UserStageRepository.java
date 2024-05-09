package motyrev.repo;

import motyrev.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserStageRepository extends JpaRepository<UserStageEntity, Integer> {


    UserStageEntity findByUserIdAndUserStageTypeId(UserEntity userId, UserStageTypeEntity userStageTypeId);
}