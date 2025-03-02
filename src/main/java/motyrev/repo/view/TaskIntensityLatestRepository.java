package motyrev.repo.view;

import motyrev.domain.mview.TaskIntensity;
import motyrev.domain.view.TaskIntensityLatest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface TaskIntensityLatestRepository extends JpaRepository<TaskIntensityLatest, Long> {
    List<TaskIntensity> findByTaskIdAndStageTypeNameIn(Integer taskId, Collection<String> stageTypeNames);
    List<TaskIntensity> findByTaskIdAndStageTypeNameInAndDailyWorkDateBetween(Integer taskId, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);

}