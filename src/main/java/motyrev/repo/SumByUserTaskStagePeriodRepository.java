package motyrev.repo;

import motyrev.code.dto.SumByUserTaskStagePeriodDto;
import motyrev.domain.SumByUserTaskStagePeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SumByUserTaskStagePeriodRepository extends JpaRepository<SumByUserTaskStagePeriod, Long> {

  @Query("select distinct new motyrev.code.dto.SumByUserTaskStagePeriodDto(s.sum) from SumByUserTaskStagePeriod s " +
          "where s.userFullname = ?1 and s.taskNumber = ?2 and s.stageTypeName in ?3 and s.dailyWorkDate between ?4 and ?5")
  List<SumByUserTaskStagePeriodDto> findDistinctByUserFullnameAndTaskNumberAndStageTypeNameInAndDailyWorkDateBetween(String userFullname, String taskNumber, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}