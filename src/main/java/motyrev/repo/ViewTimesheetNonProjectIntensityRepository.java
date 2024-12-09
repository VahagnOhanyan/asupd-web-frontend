package motyrev.repo;

import motyrev.domain.ViewTimesheetNonProjectIntensityEntity;
import motyrev.domain.ViewTimesheetTaskIntensityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ViewTimesheetNonProjectIntensityRepository extends JpaRepository<ViewTimesheetNonProjectIntensityEntity, Long> {
  List<ViewTimesheetNonProjectIntensityEntity> findByUserIdNumberIgnoreCaseAndDailyWorkDateBetween(String userIdNumber, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);

}