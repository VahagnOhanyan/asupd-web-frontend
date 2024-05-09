package motyrev.repo;

import motyrev.domain.DailyWorkEntity;
import motyrev.domain.UserStageDailyEntity;
import motyrev.domain.UserStageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserStageDailyRepository extends JpaRepository<UserStageDailyEntity, Integer> {
    List<UserStageDailyEntity> findByDailyWorkId(DailyWorkEntity dailyWorkId);

    List<UserStageDailyEntity> findByUserStageId(UserStageEntity userStageId);
}