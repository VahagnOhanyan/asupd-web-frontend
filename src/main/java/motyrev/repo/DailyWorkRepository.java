package motyrev.repo;

import motyrev.domain.DailyWorkEntity;
import motyrev.domain.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

public interface DailyWorkRepository extends JpaRepository<DailyWorkEntity, Integer> {
    List<DailyWorkEntity> findByUserIdAndDailyWorkDate(UserEntity userId, Date dailyWorkDate);
    Optional<DailyWorkEntity> findByDailyWorkId(int dailyWorkId);
    List<DailyWorkEntity> findByUserId(UserEntity userId);

}