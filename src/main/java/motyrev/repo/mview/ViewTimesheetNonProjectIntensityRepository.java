package motyrev.repo.mview;

import motyrev.domain.mview.ViewTimesheetNonProjectIntensityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ViewTimesheetNonProjectIntensityRepository extends JpaRepository<ViewTimesheetNonProjectIntensityEntity, Long> {
  List<ViewTimesheetNonProjectIntensityEntity> findByUserIdNumberIgnoreCaseAndDailyWorkDateBetween(String userIdNumber, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);

    List<ViewTimesheetNonProjectIntensityEntity> findByUserIdNumberAndUserStageTypeIdAndDailyWorkDateBetween(String userIdNumber, Integer userStageTypeId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}