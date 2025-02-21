package motyrev.repo.view;

import motyrev.domain.view.TaskIntensity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface TaskIntensityRepository extends JpaRepository<TaskIntensity, Long> {
  List<TaskIntensity> findByTaskId(Integer taskId);

  List<TaskIntensity> findByTaskIdAndStageTypeNameIn(Integer taskId, Collection<String> stageTypeNames);

  List<TaskIntensity> findByTaskIdAndDailyWorkDateBetween(Integer taskId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);

  List<TaskIntensity> findByTaskIdAndStageTypeNameInAndDailyWorkDateBetween(Integer taskId, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}