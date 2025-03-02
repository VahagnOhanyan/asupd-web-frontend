package motyrev.repo.view;

import motyrev.code.dto.resource_report.workbook.sum.SumByUserTaskStagePeriodDto;
import motyrev.domain.view.SumByUserTaskStagePeriodLatest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface SumByUserTaskStagePeriodLatestRepository extends JpaRepository<SumByUserTaskStagePeriodLatest, Long> {
    @Query("select new motyrev.code.dto.resource_report.workbook.sum.SumByUserTaskStagePeriodDto(s.sum) from SumByUserTaskStagePeriod s " +
            "where s.userFullname = ?1 and s.taskNumber = ?2 and s.stageTypeName in ?3 and s.dailyWorkDate between ?4 and ?5")
    List<SumByUserTaskStagePeriodDto> findByUserFullnameAndTaskNumberAndStageTypeNameInAndDailyWorkDateBetween(String userFullname, String taskNumber, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);

}