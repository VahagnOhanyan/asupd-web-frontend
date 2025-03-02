package motyrev.repo.mview;

import motyrev.domain.mview.ViewTimesheetTaskIntensityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ViewTimesheetTaskIntensityRepository extends JpaRepository<ViewTimesheetTaskIntensityEntity, Long> {
    List<ViewTimesheetTaskIntensityEntity> findByUserIdNumberIgnoreCaseAndDailyWorkDateBetween(String userIdNumber, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);

    List<ViewTimesheetTaskIntensityEntity> findByUserIdNumberIgnoreCaseAndTaskNumberIgnoreCaseAndDailyWorkDateBetween(String userIdNumber, String taskNumber, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);

}