package motyrev.repo.m_view;

import motyrev.domain.m_view.TaskIntensity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface TaskIntensityRepository extends JpaRepository<TaskIntensity, Long> {

  List<TaskIntensity> findByTaskIdAndStageTypeNameIn(Integer taskId, Collection<String> stageTypeNames);
  List<TaskIntensity> findByTaskIdAndStageTypeNameInAndDailyWorkDateBetween(Integer taskId, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}